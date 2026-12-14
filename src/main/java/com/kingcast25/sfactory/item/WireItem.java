package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

/**
 * Click two things to wire them together, or a wired pair to remove the wire. Sneak-click removes every wire.
 * Clicking the ground places a Power Pole there and goes on wiring from it.
 * A wire uses up one item, which comes back when the wire is removed or an end of it is broken.
 * Anything with power can be wired, but one end must be a Power Pole, because the poles store the wires.
 */
public class WireItem extends Item {

    private static final String TAG_START = "wire_start";

    public WireItem(Properties props) {
        super(props);
    }

    // -------------------------------------------------------------------------
    // What can be wired (also used by WireRenderer on the client)
    // -------------------------------------------------------------------------

    /** Where a wire to the block at {@code pos} attaches: pole base, machine power port or the block itself. Null if it has no power. */
    public static @Nullable BlockPos connectionPoint(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof PowerPoleBlock) {
            return PowerPoleBlock.bottomPosOf(pos, state.getValue(PowerPoleBlock.PART));
        }
        if (level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame) {
            pos = frame.controllerPos;
            state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof AbstractMultiblockControllerBlock)) return null;
        }
        if (state.getBlock() instanceof AbstractMultiblockControllerBlock machine) {
            if (!state.getValue(AbstractMultiblockControllerBlock.FORMED)) return null;
            return machine.getTemplate().getWorldEntries(pos, state.getValue(AbstractMultiblockControllerBlock.FACING)).stream()
                    .filter(e -> e.role() == MultiblockTemplate.BlockRole.POWER_IN)
                    .map(MultiblockTemplate.WorldEntry::pos).findFirst().orElse(null);
        }
        return level.getCapability(Capabilities.Energy.BLOCK, pos, null) != null ? pos : null;
    }

    public static boolean inRange(BlockPos a, BlockPos b) {
        return a.distSqr(b) <= PowerPoleBlockEntity.MAX_RANGE_SQ;
    }

    /** Whether a wire may join these two connection points. */
    public static boolean canConnect(Level level, BlockPos a, BlockPos b) {
        return !a.equals(b) && inRange(a, b) && (pole(level, a) != null || pole(level, b) != null);
    }

    /** The connection point clicked first, or null. */
    public static @Nullable BlockPos getStart(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                .getLong(TAG_START).map(BlockPos::of).orElse(null);
    }

    private static @Nullable PowerPoleBlockEntity pole(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PowerPoleBlockEntity pole ? pole : null;
    }

    // -------------------------------------------------------------------------
    // Clicking
    // -------------------------------------------------------------------------

    /** Runs before the block's own click, so that wiring a machine doesn't open its menu. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        BlockPos point = connectionPoint(level, ctx.getClickedPos());
        if (player != null && point == null && Stream.of(Direction.values()).anyMatch(side -> level.getCapability(Capabilities.Energy.BLOCK, ctx.getClickedPos(), side) != null)) {
            if (!level.isClientSide()) player.sendOverlayMessage(Component.literal("Only some sides of this take a wire, put a Power Interface on one"));
            return InteractionResult.SUCCESS;
        }
        if (player == null || point == null) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        player.sendOverlayMessage(player.isShiftKeyDown() ? removeAll(level, player, stack, point) : click(level, player, stack, point));
        return InteractionResult.SUCCESS;
    }

    /** Clicking the ground: put a pole there from the inventory, wire it to the start if there is one, and go on from it. */
    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (player == null || ctx.getClickedFace() != Direction.UP) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        ItemStack wire = ctx.getItemInHand(), poles = poles(player);
        BlockPos start = getStart(wire), spot = poleSpot(level, ctx.getClickedPos());
        if (start != null && connectionPoint(level, start) == null) start = null;
        String problem = poles.isEmpty() ? "You need a Power Pole to place one here"
                : spot == null ? "Not enough room for a Power Pole"
                : start != null && !inRange(start, spot) ? "Too far, 8 blocks at most"
                : start != null && pole(level, start) instanceof PowerPoleBlockEntity pole && pole.isFull() ? full(pole) : null;
        if (problem != null) {
            player.sendOverlayMessage(Component.literal(problem));
            return InteractionResult.FAIL;
        }
        BlockHitResult hit = new BlockHitResult(Vec3.atBottomCenterOf(spot), Direction.UP, spot, false);
        if (!((BlockItem) poles.getItem()).place(new BlockPlaceContext(player, ctx.getHand(), poles, hit)).consumesAction()) return InteractionResult.FAIL;
        Component done = start != null ? click(level, player, wire, spot) : Component.literal("Placed a Power Pole");
        if (!wire.isEmpty()) setStart(wire, spot);
        player.sendOverlayMessage(Component.empty().append(done).append(", click again to carry on from it"));
        return InteractionResult.SUCCESS;
    }

    /** Where a pole would stand when the ground at {@code clicked} is used, or null if it doesn't fit. */
    public static @Nullable BlockPos poleSpot(Level level, BlockPos clicked) {
        BlockPos spot = level.getBlockState(clicked).canBeReplaced() ? clicked : clicked.above();
        for (int i = 0; i < 3; i++) if (!level.getBlockState(spot.above(i)).canBeReplaced()) return null;
        return spot;
    }

    /** The first Power Poles of any Mk. that the player carries. In creative there is always one. */
    public static ItemStack poles(Player player) {
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof PowerPoleBlock) return stack;
        }
        return player.hasInfiniteMaterials() ? new ItemStack(ModItems.POWER_POLE.get()) : ItemStack.EMPTY;
    }

    private static String full(PowerPoleBlockEntity pole) {
        return "This " + (pole.getBlockState().getBlock() instanceof PowerPoleBlock ? "pole" : "block") + " holds " + pole.maxWires() + " wires at most"
                + (pole.getBlockState().getBlock() instanceof PowerPoleBlock && pole.maxWires() < 8 ? ", click it with a Power Pole Mk.2 to upgrade it" : "");
    }

    private static Component removeAll(Level level, Player player, ItemStack stack, BlockPos point) {
        setStart(stack, null);
        int removed = disconnect(level, point);
        giveBack(player, removed);
        return Component.literal(removed == 1 ? "Removed 1 wire" : "Removed " + removed + " wires");
    }

    /** Removes every wire from a connection point and returns how many there were. */
    static int disconnect(Level level, BlockPos point) {
        PowerPoleBlockEntity clicked = pole(level, point);
        int range = (int) Math.sqrt(PowerPoleBlockEntity.MAX_RANGE_SQ);
        // only poles know their wires, so for anything else look for the poles wired to it
        List<BlockPos> others = clicked != null ? List.copyOf(clicked.connections)
                : BlockPos.betweenClosedStream(point.offset(-range, -range, -range), point.offset(range, range, range))
                        .filter(p -> pole(level, p) instanceof PowerPoleBlockEntity pole && pole.connections.contains(point))
                        .map(BlockPos::immutable).toList();
        for (BlockPos other : others) unlink(level, point, other);
        return others.size();
    }

    private static void giveBack(Player player, int wires) {
        if (wires > 0 && !player.hasInfiniteMaterials()) {
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.POWER_WIRE.get(), wires), Prediction.SERVER_ONLY);
        }
    }

    private static Component click(Level level, Player player, ItemStack stack, BlockPos point) {
        BlockPos start = getStart(stack);
        if (start == null || !inRange(start, point) || connectionPoint(level, start) == null) {
            setStart(stack, point);
            String tooFar = start != null && !inRange(start, point) ? "Too far, 8 blocks at most. " : "";
            return Component.literal(tooFar + "Wiring from ").append(name(level, point)).append(": click the other end");
        }
        if (start.equals(point)) {
            setStart(stack, null);
            return Component.literal("Wire cancelled");
        }
        PowerPoleBlockEntity a = pole(level, start), b = pole(level, point);
        if (a == null && b == null) {
            return Component.empty().append(name(level, start)).append(" can't power ").append(name(level, point)).append(" directly, wire it to a Power Pole");
        }

        setStart(stack, null);
        Component names = Component.empty().append(name(level, start)).append(" and ").append(name(level, point));
        if ((a != null ? a : b).connections.contains(a != null ? point : start)) {
            unlink(level, start, point);
            giveBack(player, 1);
            return Component.literal("Removed the wire between ").append(names);
        }
        if (a != null && a.isFull()) return Component.literal(full(a));
        if (b != null && b.isFull()) return Component.literal(full(b));
        if (a != null) a.addConnection(point);
        if (b != null) b.addConnection(start);
        stack.consume(1, player);
        return Component.literal("Connected ").append(names);
    }

    private static void unlink(Level level, BlockPos a, BlockPos b) {
        if (pole(level, a) instanceof PowerPoleBlockEntity pole) pole.removeConnection(b);
        if (pole(level, b) instanceof PowerPoleBlockEntity pole) pole.removeConnection(a);
    }

    private static Component name(Level level, BlockPos point) {
        BlockPos pos = level.getBlockEntity(point) instanceof MachineFrameBlockEntity frame ? frame.controllerPos : point;
        return level.getBlockState(pos).getBlock().getName();
    }

    private static void setStart(ItemStack stack, @Nullable BlockPos start) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (start == null) tag.remove(TAG_START);
            else tag.putLong(TAG_START, start.asLong());
        });
    }
}
