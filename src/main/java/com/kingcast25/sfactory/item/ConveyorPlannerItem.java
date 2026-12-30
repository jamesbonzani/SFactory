package com.kingcast25.sfactory.item;

import net.minecraft.sounds.SoundSource;
import com.kingcast25.sfactory.init.ModSounds;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.ConveyorShape;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.routing.ConveyorRoute;
import com.kingcast25.sfactory.routing.ConveyorRouter;
import com.kingcast25.sfactory.routing.ConveyorRouter.Stop;
import com.kingcast25.sfactory.routing.ConveyorStops;
import com.kingcast25.sfactory.routing.RouteMode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Conveyor Planner — right-click to set a start position, right-click again to auto-route
 * a conveyor belt path using A* pathfinding (max 64 segments).
 *
 * NBT keys (in CUSTOM_DATA):
 *   tier        int   0 = Mk.1, 1 = Mk.2, 2 = Mk.3
 *   start       long  the block clicked first
 *   startFace   int   which face of it was clicked
 *   mode        int   RouteMode ordinal
 */
public class ConveyorPlannerItem extends Item {

    private static final String TAG_TIER          = "tier";
    private static final String TAG_START         = "start";
    private static final String TAG_START_FACE    = "startFace";
    private static final String TAG_MODE          = "mode";

    public ConveyorPlannerItem(Properties props) {
        super(props.stacksTo(1));
    }

    // =========================================================================
    // NBT helpers
    // =========================================================================

    private static CompoundTag getTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null ? data.copyTag() : new CompoundTag();
    }

    private static void setTag(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static int getTier(ItemStack stack) {
        return getTag(stack).getIntOr(TAG_TIER, 0);
    }

    public static void setTier(ItemStack stack, int tier) {
        CompoundTag tag = getTag(stack);
        tag.putInt(TAG_TIER, tier);
        setTag(stack, tag);
    }

    public static RouteMode getMode(ItemStack stack) {
        return RouteMode.fromIndex(getTag(stack).getIntOr(TAG_MODE, 0));
    }

    public static void setMode(ItemStack stack, RouteMode mode) {
        CompoundTag tag = getTag(stack);
        tag.putInt(TAG_MODE, mode.ordinal());
        setTag(stack, tag);
    }

    /** Steps through the modes. Leaving the line modes also stops the line, so that the next click starts afresh. */
    public static RouteMode nextMode(ItemStack stack, boolean back) {
        RouteMode mode = RouteMode.fromIndex(getMode(stack).ordinal() + (back ? -1 : 1));
        if (getMode(stack).isLine() && !mode.isLine()) clearStart(stack);
        setMode(stack, mode);
        return mode;
    }

    public static boolean hasStart(ItemStack stack) {
        return getTag(stack).contains(TAG_START);
    }

    private static void setStart(ItemStack stack, BlockPos pos, Direction face) {
        CompoundTag tag = getTag(stack);
        tag.putLong(TAG_START, pos.asLong());
        tag.putInt(TAG_START_FACE, face.get3DDataValue());
        setTag(stack, tag);
    }

    private static void clearStart(ItemStack stack) {
        CompoundTag tag = getTag(stack);
        tag.remove(TAG_START);
        tag.remove(TAG_START_FACE);
        setTag(stack, tag);
    }

    // =========================================================================
    // Planning (also used by the preview on the client)
    // =========================================================================

    /** The route from the first clicked block to this one, or null if there is none. Only uses lifts that the player carries. */
    public static @Nullable ConveyorRoute plan(Player player, ItemStack stack, BlockPos pos, Direction face) {
        CompoundTag tag = getTag(stack);
        BlockPos start = BlockPos.of(tag.getLongOr(TAG_START, 0));
        Direction startFace = Direction.from3DDataValue(tag.getIntOr(TAG_START_FACE, 1));
        if (getMode(stack).isLine()) return ((ConveyorPlannerItem) stack.getItem()).line(player, start, startFace, getMode(stack) == RouteMode.VERTICAL);
        return ((ConveyorPlannerItem) stack.getItem()).route(player, stack, start, startFace, pos, face);
    }

    protected @Nullable ConveyorRoute route(Player player, ItemStack stack, BlockPos start, Direction startFace, BlockPos pos, Direction face) {
        Level level = player.level();
        List<Stop> starts = ConveyorStops.of(level, start, startFace, true), goals = ConveyorStops.of(level, pos, face, false);
        int ports = connects(level, start, startFace, true) + connects(level, pos, face, false);
        int portsReversed = connects(level, start, startFace, false) + connects(level, pos, face, true);
        if (starts.isEmpty() || goals.isEmpty() || ports < portsReversed) {
            // clicked the other way round, e.g. a machine's input first
            starts = ConveyorStops.of(level, pos, face, true);
            goals = ConveyorStops.of(level, start, startFace, false);
        }
        return ConveyorRouter.route(level, starts, goals, getMode(stack),
                player.isCreative() || BuildingStock.count(player, ModItems.CONVEYOR_LIFT.get()) >= 2 ? LiftBlock.MAX_HEIGHT : 0);
    }

    /**
     * A straight line from the first clicked block to where the player looks, up to the first block in the way: belts, or a lift if
     * {@code vertical}. It runs towards what was clicked if that only takes items in there. Null if nothing can go that way.
     */
    protected @Nullable ConveyorRoute line(Player player, BlockPos start, Direction startFace, boolean vertical) {
        Level level = player.level();
        List<Stop> stops = ConveyorStops.of(level, start, startFace, true);
        boolean towards = stops.isEmpty() || connects(level, start, startFace, true) < connects(level, start, startFace, false);
        if (towards) stops = ConveyorStops.of(level, start, startFace, false);
        Stop first = stops.stream().filter(stop -> level.getBlockState(stop.pos()).canBeReplaced()).findFirst().orElse(null);
        if (first == null) return null;
        List<BlockPos> cells = cells(player, first.pos(), vertical, vertical ? LiftBlock.MAX_HEIGHT : ConveyorRouter.MAX_PATH);
        if (cells.size() < 2) return null;
        Direction along = Direction.getNearest(cells.get(1).subtract(cells.get(0)), Direction.UP), flow = towards ? along.getOpposite() : along;
        // on open ground a belt may go any way, and a lift faces away from the player
        Direction facing = !vertical ? flow : stops.stream().filter(stop -> stop.pos().equals(first.pos())).map(Stop::facing).distinct().count() == 4 ? player.getDirection() : first.facing();
        if (!vertical && (towards ? flow == first.facing().getOpposite() : stops.stream().noneMatch(stop -> stop.pos().equals(first.pos()) && stop.facing() == flow) && !turns(level, first.pos(), flow))) return null;
        List<Direction> facings = new ArrayList<>(Collections.nCopies(cells.size(), facing));
        // the last belt before a port turns into it
        if (towards && stops.stream().filter(stop -> stop.pos().equals(first.pos())).count() == 1) facings.set(0, first.facing());
        if (towards) {
            Collections.reverse(cells);
            Collections.reverse(facings);
        }
        return new ConveyorRoute(cells, facings, Collections.nCopies(cells.size(), vertical ? flow.getStepY() : 0));
    }

    /** Whether a belt here would bend towards something beside it that puts items out, such as a lift. */
    private static boolean turns(Level level, BlockPos pos, Direction facing) {
        ConveyorShape shape = ConveyorBlock.determineShape(level, pos, facing);
        return shape == ConveyorShape.CORNER_LEFT || shape == ConveyorShape.CORNER_RIGHT;
    }

    /** The free spaces in a line from {@code from} to where the player looks: up or down, or along the axis that goes further that way. */
    protected static List<BlockPos> cells(Player player, BlockPos from, boolean vertical, int most) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle(), centre = Vec3.atCenterOf(from);
        double away = (centre.y - eye.y) / look.y; // to where the player looks at the height of the line
        Vec3 aim = away > 0 && away < 2 * most ? eye.add(look.scale(away)).subtract(centre) : look;
        Direction axis = vertical ? Direction.UP : Direction.getApproximateNearest(aim.x, 0, aim.z);
        int along = aim != look && !vertical ? (int) Math.round(Math.abs(aim.get(axis.getAxis()))) : ConstructionToolItem.reach(from, axis, eye, look, most - 1);
        List<BlockPos> cells = new ArrayList<>();
        for (int i = 0; i <= Math.min(Math.abs(along), most - 1); i++) {
            BlockPos pos = from.relative(axis, along < 0 ? -i : i);
            if (!player.level().isInWorldBounds(pos) || !player.level().getBlockState(pos).canBeReplaced()) break;
            cells.add(pos);
        }
        return cells;
    }

    private static int connects(Level level, BlockPos pos, Direction face, boolean out) {
        return ConveyorStops.besidePort(level, pos, face, out).isEmpty() ? 0 : 1;
    }

    /** Whether the player carries enough lifts, and belts or pipes of the planner's tier. */
    public static boolean canAfford(Player player, ItemStack stack, ConveyorRoute route) {
        return player.isCreative() || BuildingStock.count(player, lineItem(stack)) >= route.beltCount()
                && BuildingStock.count(player, ModItems.CONVEYOR_LIFT.get()) >= route.liftItems();
    }

    /** e.g. "12 Mk.1 belts", plus how many the player has if that is too few. */
    public static String describe(Player player, ItemStack stack, ConveyorRoute route) {
        String text = count(stack, route) + " (" + getMode(stack).displayName + ")";
        return canAfford(player, stack, route) ? text : "Needs " + text + ", you have " + BuildingStock.count(player, lineItem(stack))
                + (route.liftItems() > 0 ? " + " + BuildingStock.count(player, ModItems.CONVEYOR_LIFT.get()) : "");
    }

    public static final String NO_ROUTE = "No route: blocked, or longer than " + ConveyorRouter.MAX_PATH + " blocks";

    /** What to tell a player who gets no route. */
    public static String noRoute(ItemStack stack) { return getMode(stack).isLine() ? "No line that way: look where it should end" : NO_ROUTE; }

    /** What this planner places, one for each tier. */
    protected List<? extends Block> blocks() { return Arrays.stream(ConveyorBlock.Tier.values()).map(tier -> ModBlocks.conveyor(tier.ordinal())).toList(); }

    protected String noun() { return "belt"; }

    private static Item lineItem(ItemStack stack) {
        return ((ConveyorPlannerItem) stack.getItem()).blocks().get(getTier(stack)).asItem();
    }

    public static void cycleTier(ItemStack stack) {
        setTier(stack, (getTier(stack) + 1) % ((ConveyorPlannerItem) stack.getItem()).blocks().size());
    }

    // =========================================================================
    // Interaction
    // =========================================================================

    /**
     * Fires BEFORE the block's useWithoutItem, so machine-frame blocks (which open
     * their GUI in useWithoutItem) don't intercept the planner's right-click.
     * Delegates straight to useOn — all logic lives there.
     */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        return useOn(ctx);
    }

    /** Shift + right-click in air → clear stored start. A line may end in the air. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            if (!player.isShiftKeyDown() && hasStart(stack) && getMode(stack).isLine()) return build(player, stack, player.blockPosition(), Direction.UP);
            if (player.isShiftKeyDown() && hasStart(stack)) {
                clearStart(stack);
                player.sendOverlayMessage(Component.literal("Planner: start cleared"));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.FAIL;

        BlockPos clickedPos  = ctx.getClickedPos();
        Direction clickedFace = ctx.getClickedFace();
        ItemStack stack = ctx.getItemInHand();
        BlockState clickedState = level.getBlockState(clickedPos);

        // -----------------------------------------------------------------------
        // Shift + right-click
        // -----------------------------------------------------------------------
        if (player.isShiftKeyDown()) {
            int newTier = blocks().indexOf(clickedState.getBlock());
            if (newTier >= 0 && !hasStart(stack)) {
                // Copy that belt's tier
                setTier(stack, newTier);
                player.sendOverlayMessage(
                        Component.literal("Planner: tier set to " + tierName(newTier)));
            } else {
                // Any other block, or a line is being built: clear start
                clearStart(stack);
                player.sendOverlayMessage(Component.literal("Planner: start cleared"));
            }
            return InteractionResult.SUCCESS;
        }

        // First click: remember what was clicked
        if (!hasStart(stack)) {
            setStart(stack, clickedPos, clickedFace);
            player.sendOverlayMessage(Component.literal("Planner: now click where the " + noun() + " should go"));
            return InteractionResult.SUCCESS;
        }

        return build(player, stack, clickedPos, clickedFace);
    }

    /** Second click: route and place belts. On failure the start is kept, so the player can try another end. */
    private InteractionResult build(Player player, ItemStack stack, BlockPos clickedPos, Direction clickedFace) {
        Level level = player.level();
        ConveyorRoute route = plan(player, stack, clickedPos, clickedFace);
        if (route == null || !canAfford(player, stack, route)) {
            player.sendOverlayMessage(Component.literal(route == null ? noRoute(stack) : describe(player, stack, route)));
            return InteractionResult.FAIL;
        }
        if (!player.isCreative()) {
            BuildingStock.take(player, lineItem(stack), route.beltCount());
            BuildingStock.take(player, ModItems.CONVEYOR_LIFT.get(), route.liftItems());
        }

        boolean line = getMode(stack).isLine();
        BlockPos start = BlockPos.of(getTag(stack).getLongOr(TAG_START, 0)), last = route.positions().getLast();
        place(level, stack, route, start, line ? last : clickedPos);
        Undo.remember(player, Component.literal(count(stack, route)), route.positions());
        clearStart(stack);
        level.playSound(null, line ? last : clickedPos, ModSounds.BUILD.get(), SoundSource.BLOCKS, 1, 1);
        // a line goes on from its end, unless it ran towards what was clicked or ended at something
        Direction on = route.lifts().getLast() != 0 ? route.facings().getLast() : Direction.getNearest(last.subtract(route.positions().get(Math.max(0, route.length() - 2))), Direction.UP);
        boolean goesOn = line && last.distManhattan(start) > route.positions().getFirst().distManhattan(start) && level.getBlockState(last.relative(on)).canBeReplaced();
        if (goesOn) setStart(stack, last, on);
        player.sendOverlayMessage(Component.literal("Placed " + count(stack, route) + (goesOn ? ", click again to carry on from there or sneak-click to stop" : "")));
        return InteractionResult.SUCCESS;
    }

    /** {@code start} and {@code end} are the blocks that were clicked. */
    protected void place(Level level, ItemStack stack, ConveyorRoute route, BlockPos start, BlockPos end) {
        Block beltBlock = blocks().get(getTier(stack));
        // Place belts start → end; compute shape at placement time so slopes auto-detect correctly
        for (int i = 0; i < route.length(); i++) {
            BlockPos bPos = route.positions().get(i);
            Direction bFacing = route.facings().get(i);
            if (route.lifts().get(i) != 0) {
                level.setBlockAndUpdate(bPos, LiftBlock.fitted(level, bPos, ModBlocks.CONVEYOR_LIFT.get().defaultBlockState()
                        .setValue(LiftBlock.FACING, bFacing).setValue(LiftBlock.IN, bFacing.getOpposite()).setValue(LiftBlock.UP, route.lifts().get(i) > 0)));
                continue;
            }
            boolean fromStorage = i == 0 && ConveyorStops.isStorage(level, bPos.relative(bFacing.getOpposite()));
            level.setBlockAndUpdate(bPos, ConveyorBlock.fitted(level, bPos, beltBlock.defaultBlockState()
                    .setValue(ConveyorBlock.FACING, bFacing)
                    .setValue(ConveyorBlock.IMPORTING, fromStorage)));
        }
    }

    // =========================================================================
    // Tooltip
    // =========================================================================

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay,
                                 Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
        int tier    = getTier(stack);
        tooltipAdder.accept(Component.literal("Tier: " + tierName(tier)).withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.literal("Route: " + getMode(stack).displayName).withStyle(ChatFormatting.GRAY));
        if (hasStart(stack)) {
            tooltipAdder.accept(Component.literal("Start set, sneak-click to clear it").withStyle(ChatFormatting.AQUA));
        }
        tooltipAdder.accept(Component.empty().append(BuildGunItem.keyHint("key.sfactory.cycle_machine_tier", "Cycle tier  "))
                .append(BuildGunItem.keyHint("key.sfactory.toggle_planner_mode", "Change route mode (sneak: back)")).withStyle(ChatFormatting.DARK_GRAY));
        tooltipAdder.accept(BuildGunItem.keyHint("key.sfactory.undo", "Undo last build").withStyle(ChatFormatting.DARK_GRAY));
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    /** e.g. "12 Mk.1 belts + 4 lifts" */
    private static String count(ItemStack stack, ConveyorRoute route) {
        int belts = route.beltCount(), lifts = route.liftItems();
        if (belts == 0) return lifts + " lifts";
        return belts + " " + tierName(getTier(stack)) + " " + ((ConveyorPlannerItem) stack.getItem()).noun() + (belts == 1 ? "" : "s") + (lifts > 0 ? " + " + lifts + " lifts" : "");
    }

    public static String tierName(int tier) {
        return "Mk." + (tier + 1);
    }
}
