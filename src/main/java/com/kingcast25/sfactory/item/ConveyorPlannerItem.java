package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.ConveyorBlock;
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
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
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
                player.isCreative() ? ConveyorRouter.MAX_PATH : countInInventory(player, ModItems.CONVEYOR_LIFT.get()));
    }

    private static int connects(Level level, BlockPos pos, Direction face, boolean out) {
        return ConveyorStops.besidePort(level, pos, face, out).isEmpty() ? 0 : 1;
    }

    /** Whether the player carries enough lifts, and belts or pipes of the planner's tier. */
    public static boolean canAfford(Player player, ItemStack stack, ConveyorRoute route) {
        return player.isCreative() || countInInventory(player, lineItem(stack)) >= route.beltCount()
                && countInInventory(player, ModItems.CONVEYOR_LIFT.get()) >= route.liftCount();
    }

    /** e.g. "12 Mk.1 belts", plus how many the player has if that is too few. */
    public static String describe(Player player, ItemStack stack, ConveyorRoute route) {
        String text = count(stack, route) + " (" + getMode(stack).displayName + ")";
        return canAfford(player, stack, route) ? text : "Needs " + text + ", you have " + countInInventory(player, lineItem(stack))
                + (route.liftCount() > 0 ? " + " + countInInventory(player, ModItems.CONVEYOR_LIFT.get()) : "");
    }

    public static final String NO_ROUTE = "No route: blocked, or longer than " + ConveyorRouter.MAX_PATH + " blocks";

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

    /** Shift + right-click in air → clear stored start. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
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
            if (newTier >= 0) {
                // Copy that belt's tier
                setTier(stack, newTier);
                player.sendOverlayMessage(
                        Component.literal("Planner: tier set to " + tierName(newTier)));
            } else {
                // Any other block: clear start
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

        // Second click: route and place belts. On failure the start is kept, so the player can try another end.
        ConveyorRoute route = plan(player, stack, clickedPos, clickedFace);
        if (route == null || !canAfford(player, stack, route)) {
            player.sendOverlayMessage(Component.literal(route == null ? NO_ROUTE : describe(player, stack, route)));
            return InteractionResult.FAIL;
        }
        if (!player.isCreative()) {
            shrinkFromInventory(player, lineItem(stack), route.beltCount());
            shrinkFromInventory(player, ModItems.CONVEYOR_LIFT.get(), route.liftCount());
        }

        place(level, stack, route, BlockPos.of(getTag(stack).getLongOr(TAG_START, 0)), clickedPos);
        clearStart(stack);
        player.sendOverlayMessage(Component.literal("Placed " + count(stack, route)));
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
                        .setValue(LiftBlock.FACING, bFacing).setValue(LiftBlock.UP, route.lifts().get(i) > 0)));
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
                .append(BuildGunItem.keyHint("key.sfactory.toggle_planner_mode", "Change route mode")).withStyle(ChatFormatting.DARK_GRAY));
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    /** e.g. "12 Mk.1 belts + 4 lifts" */
    private static String count(ItemStack stack, ConveyorRoute route) {
        int belts = route.beltCount(), lifts = route.liftCount();
        return belts + " " + tierName(getTier(stack)) + " " + ((ConveyorPlannerItem) stack.getItem()).noun() + (belts == 1 ? "" : "s") + (lifts > 0 ? " + " + lifts + " lifts" : "");
    }

    public static String tierName(int tier) {
        return "Mk." + (tier + 1);
    }

    private static int countInInventory(Player player, Item item) {
        int count = 0;
        for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
            if (s.is(item)) count += s.getCount();
        }
        return count;
    }

    private static void shrinkFromInventory(Player player, Item item, int count) {
        int remaining = count;
        for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
            if (remaining <= 0) break;
            if (s.is(item)) {
                int n = Math.min(remaining, s.getCount());
                s.shrink(n);
                remaining -= n;
            }
        }
    }
}
