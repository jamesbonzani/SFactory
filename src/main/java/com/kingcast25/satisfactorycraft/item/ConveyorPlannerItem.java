package com.kingcast25.satisfactorycraft.item;

import com.kingcast25.satisfactorycraft.block.ConveyorBlock;
import com.kingcast25.satisfactorycraft.block.ConveyorShape;
import com.kingcast25.satisfactorycraft.block.MachineFrameBlock;
import com.kingcast25.satisfactorycraft.init.ModBlocks;
import com.kingcast25.satisfactorycraft.init.ModItems;
import com.kingcast25.satisfactorycraft.routing.ConveyorRoute;
import com.kingcast25.satisfactorycraft.routing.ConveyorRouter;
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

import java.util.List;
import java.util.function.Consumer;

/**
 * Conveyor Planner — right-click to set a start position, right-click again to auto-route
 * a conveyor belt path using A* pathfinding (max 64 segments).
 *
 * NBT keys (in CUSTOM_DATA):
 *   tier        int   0 = Mk.1, 1 = Mk.2
 *   hasStart    byte  1 if a start position is stored
 *   startX/Y/Z  int   start belt position
 *   startFacing int   Direction ordinal for start facing
 *   gentleSlope byte  1 = gentle mode, 0 = grouped mode
 */
public class ConveyorPlannerItem extends Item {

    private static final String TAG_TIER          = "tier";
    private static final String TAG_HAS_START     = "hasStart";
    private static final String TAG_START_X       = "startX";
    private static final String TAG_START_Y       = "startY";
    private static final String TAG_START_Z       = "startZ";
    private static final String TAG_START_FACING  = "startFacing";
    private static final String TAG_GENTLE_SLOPE  = "gentleSlope";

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

    public static boolean isGentleSlope(ItemStack stack) {
        return getTag(stack).getIntOr(TAG_GENTLE_SLOPE, 0) != 0;
    }

    public static void setGentleSlope(ItemStack stack, boolean gentle) {
        CompoundTag tag = getTag(stack);
        tag.putInt(TAG_GENTLE_SLOPE, gentle ? 1 : 0);
        setTag(stack, tag);
    }

    public static boolean hasStart(ItemStack stack) {
        return getTag(stack).getIntOr(TAG_HAS_START, 0) != 0;
    }

    public static BlockPos getStartPos(ItemStack stack) {
        CompoundTag tag = getTag(stack);
        return new BlockPos(
                tag.getIntOr(TAG_START_X, 0),
                tag.getIntOr(TAG_START_Y, 0),
                tag.getIntOr(TAG_START_Z, 0));
    }

    public static Direction getStartFacing(ItemStack stack) {
        int ordinal = getTag(stack).getIntOr(TAG_START_FACING, Direction.NORTH.ordinal());
        Direction[] dirs = Direction.values();
        return (ordinal >= 0 && ordinal < dirs.length) ? dirs[ordinal] : Direction.NORTH;
    }

    public static void setStart(ItemStack stack, BlockPos pos, Direction facing) {
        CompoundTag tag = getTag(stack);
        tag.putInt(TAG_HAS_START, 1);
        tag.putInt(TAG_START_X, pos.getX());
        tag.putInt(TAG_START_Y, pos.getY());
        tag.putInt(TAG_START_Z, pos.getZ());
        tag.putInt(TAG_START_FACING, facing.ordinal());
        setTag(stack, tag);
    }

    public static void clearStart(ItemStack stack) {
        CompoundTag tag = getTag(stack);
        tag.putInt(TAG_HAS_START, 0);
        setTag(stack, tag);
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
                player.displayClientMessage(Component.literal("Planner: start cleared"), true);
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
            if (clickedState.getBlock() instanceof ConveyorBlock conveyor) {
                // Copy that belt's tier
                int newTier = (conveyor.tier == ConveyorBlock.Tier.MK1) ? 0 : 1;
                setTier(stack, newTier);
                player.displayClientMessage(
                        Component.literal("Planner: tier set to " + tierName(newTier)), true);
            } else {
                // Any non-conveyor block: clear start
                clearStart(stack);
                player.displayClientMessage(Component.literal("Planner: start cleared"), true);
            }
            return InteractionResult.SUCCESS;
        }

        // -----------------------------------------------------------------------
        // Resolve connection point and facing
        // -----------------------------------------------------------------------
        Direction connectionDir;
        BlockPos connectionPoint;

        if (clickedState.getBlock() instanceof MachineFrameBlock) {
            connectionDir   = resolveConnectionDirection(level, clickedPos, clickedFace);
            connectionPoint = clickedPos.relative(connectionDir);
        } else {
            connectionDir   = horizontalFacing(clickedFace, player);
            connectionPoint = clickedPos.relative(clickedFace);
        }

        // -----------------------------------------------------------------------
        // First click: set start
        // -----------------------------------------------------------------------
        if (!hasStart(stack)) {
            setStart(stack, connectionPoint, connectionDir);
            String portMsg = buildPortMessage(clickedState, connectionDir, true);
            player.displayClientMessage(
                    Component.literal(portMsg != null ? portMsg : "Planner: start set at " + connectionPoint.toShortString()),
                    true);
            return InteractionResult.SUCCESS;
        }

        // -----------------------------------------------------------------------
        // Second click: route and place belts
        // -----------------------------------------------------------------------
        BlockPos startPos      = getStartPos(stack);
        Direction startFacing  = getStartFacing(stack);
        int tier               = getTier(stack);
        boolean gentle         = isGentleSlope(stack);

        // End-facing: last belt approaches end from the connection direction
        Direction endFacing;
        if (clickedState.getBlock() instanceof MachineFrameBlock) {
            endFacing = connectionDir.getOpposite();
        } else if (clickedFace.getAxis() == Direction.Axis.Y) {
            endFacing = directionTowards(startPos, connectionPoint);
        } else {
            endFacing = clickedFace.getOpposite();
        }

        Item beltItem  = tier == 0 ? ModItems.CONVEYOR_MK1.get() : ModItems.CONVEYOR_MK2.get();
        Block beltBlock = tier == 0 ? ModBlocks.CONVEYOR_MK1.get() : ModBlocks.CONVEYOR_MK2.get();

        ConveyorRoute route = ConveyorRouter.route(level, startPos, startFacing, connectionPoint, endFacing, gentle);

        if (route == null) {
            player.displayClientMessage(
                    Component.literal("Planner: no path found (max " + ConveyorRouter.MAX_PATH + " segments)!"), true);
            clearStart(stack);
            return InteractionResult.FAIL;
        }

        // Survival check
        if (!player.isCreative()) {
            int needed    = route.length();
            int available = countInInventory(player, beltItem);
            if (available < needed) {
                player.displayClientMessage(
                        Component.literal("Planner: need " + needed + " " + tierName(tier)
                                + " belts, have " + available + "!"), true);
                return InteractionResult.FAIL;
            }
            shrinkFromInventory(player, beltItem, needed);
        }

        // Place belts start → end; compute shape at placement time so slopes auto-detect correctly
        for (int i = 0; i < route.length(); i++) {
            BlockPos bPos = route.positions().get(i);
            Direction bFacing = route.facings().get(i);
            ConveyorShape bShape = ConveyorBlock.determineShape(level, bPos, bFacing);
            level.setBlockAndUpdate(bPos,
                    beltBlock.defaultBlockState()
                            .setValue(ConveyorBlock.FACING, bFacing)
                            .setValue(ConveyorBlock.SHAPE, bShape));
        }

        clearStart(stack);
        String portMsg = buildPortMessage(clickedState, connectionDir, false);
        String baseMsg = portMsg != null ? portMsg : "Planner: " + route.length() + " belts placed!";
        player.displayClientMessage(Component.literal(baseMsg), true);
        return InteractionResult.SUCCESS;
    }

    // =========================================================================
    // Tooltip
    // =========================================================================

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay,
                                 Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
        int tier    = getTier(stack);
        boolean gentle = isGentleSlope(stack);
        tooltipAdder.accept(Component.literal("Tier: " + tierName(tier)).withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.literal("Slope: " + (gentle ? "Gentle" : "Grouped")).withStyle(ChatFormatting.GRAY));
        if (hasStart(stack)) {
            BlockPos p = getStartPos(stack);
            tooltipAdder.accept(Component.literal("Start: " + p.toShortString()).withStyle(ChatFormatting.AQUA));
        }
        tooltipAdder.accept(Component.literal("[R] Cycle tier  [M] Toggle slope mode").withStyle(ChatFormatting.DARK_GRAY));
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static String tierName(int tier) {
        return tier == 0 ? "Mk.1" : "Mk.2";
    }

    /**
     * If the clicked face is horizontal, use it; otherwise use the player's horizontal facing
     * (only for start-click UP/DOWN fallback).
     */
    private static Direction horizontalFacing(Direction face, Player player) {
        return face.getAxis().isHorizontal() ? face : player.getDirection();
    }

    /**
     * Finds a free horizontal face of portPos to use as the connection direction.
     * Prefers the preferred direction; scans all 4 horizontal faces if preferred is blocked.
     */
    private static Direction resolveConnectionDirection(Level level, BlockPos portPos, Direction preferred) {
        Direction pref = preferred.getAxis().isHorizontal() ? preferred : Direction.NORTH;
        if (level.getBlockState(portPos.relative(pref)).canBeReplaced()) {
            return pref;
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(portPos.relative(d)).canBeReplaced()) {
                return d;
            }
        }
        return pref; // fallback even if blocked
    }

    /**
     * Returns a human-readable message for machine-frame port connections, or null for
     * non-machine-frame blocks.
     */
    @Nullable
    private static String buildPortMessage(BlockState state, Direction dir, boolean isStart) {
        if (!(state.getBlock() instanceof MachineFrameBlock)) return null;
        MachineFrameBlock.PortType pt = state.getValue(MachineFrameBlock.PORT_TYPE);
        if (pt == MachineFrameBlock.PortType.OUTPUT) {
            return isStart ? "Planner: starting from machine output" : "Planner: connected to machine output";
        } else if (pt == MachineFrameBlock.PortType.INPUT || pt == MachineFrameBlock.PortType.INPUT2) {
            return isStart ? "Planner: starting from machine input" : "Planner: connected to machine input";
        }
        return null;
    }

    /** Primary horizontal direction from {@code from} toward {@code to}. */
    private static Direction directionTowards(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX();
        int dz = to.getZ() - from.getZ();
        if (Math.abs(dx) >= Math.abs(dz)) {
            return dx >= 0 ? Direction.EAST : Direction.WEST;
        } else {
            return dz >= 0 ? Direction.SOUTH : Direction.NORTH;
        }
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
