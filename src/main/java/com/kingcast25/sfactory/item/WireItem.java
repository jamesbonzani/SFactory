package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.PowerConnectorBlock;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.TransformerBlock;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.block.entity.TransformerBlockEntity;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.init.ModBlocks;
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
import java.util.Set;
import java.util.stream.Stream;

/**
 * Click two things to wire them together, or a wired pair to remove the wire. Sneak-click removes every wire.
 * Clicking the ground places a Power Pole there, clicking a wall or ceiling a Power Connector, and goes on wiring from it.
 * A wire uses up one item for every 8 blocks, which come back when the wire is removed or an end of it is broken.
 * Anything with power can be wired, but one end must be a Power Pole, because the poles store the wires.
 * Transmission Towers are poles with a long reach that only wire to each other and to Transformers, MV to MV and HV to HV.
 */
public class WireItem extends Item {

    private static final String TAG_START = "wire_start";
    private static final int BLOCKS_PER_WIRE = 8;
    private static final String TOWERS_ONLY = "Transmission Towers only wire to towers and Transformers of their kind, MV or HV";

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
            return machine.getTemplate(state).getWorldEntries(pos, state.getValue(AbstractMultiblockControllerBlock.FACING)).stream()
                    .filter(e -> e.role() == MultiblockTemplate.BlockRole.POWER_IN)
                    .map(MultiblockTemplate.WorldEntry::pos).findFirst().orElse(null);
        }
        return level.getCapability(Capabilities.Energy.BLOCK, pos, null) != null ? pos : null;
    }

    public static boolean inRange(BlockPos a, BlockPos b) {
        return a.distSqr(b) <= PowerPoleBlockEntity.MAX_RANGE_SQ;
    }

    public static boolean isTower(Level level, BlockPos pos) { return level.getBlockState(pos).getBlock() instanceof PowerPoleBlock pole && pole.towerRange > 0; }

    /** How far wires of its kind of tower or Transformer (MV or HV) reach, 0 for anything else. */
    private static int towerRange(Level level, BlockPos pos) {
        return switch (level.getBlockState(pos).getBlock()) {
            case PowerPoleBlock pole -> pole.towerRange;
            case TransformerBlock transformer -> transformer.towerRange;
            default -> 0;
        };
    }

    /** Whether a wire between these belongs to a line of towers: from a tower to a tower or a Transformer of its kind. */
    public static boolean isTowerLine(Level level, BlockPos a, BlockPos b) {
        return (isTower(level, a) || isTower(level, b)) && towerRange(level, a) == towerRange(level, b);
    }

    /** How long a wire between these may be, 0 if they can't be wired: a tower only to towers and Transformers of its kind. */
    public static int reach(Level level, BlockPos a, BlockPos b) {
        if (!isTower(level, a) && !isTower(level, b)) return PowerPoleBlockEntity.RANGE;
        return isTowerLine(level, a, b) ? towerRange(level, a) : 0;
    }

    public static boolean inRange(Level level, BlockPos a, BlockPos b) { return a.distSqr(b) <= (long) reach(level, a, b) * reach(level, a, b); }

    /** How much Power Wire a wire between these takes: one for every 8 blocks. */
    public static int cost(BlockPos a, BlockPos b) { return Math.max(1, (int) Math.ceil(Math.sqrt(a.distSqr(b)) / BLOCKS_PER_WIRE)); }

    /** A Transformer takes only one wire from a tower. */
    private static boolean secondTowerWire(Level level, BlockPos a, BlockPos b) {
        return isTower(level, b) && pole(level, a) instanceof TransformerBlockEntity transformer && transformer.connections.stream().anyMatch(c -> isTower(level, c))
                || isTower(level, a) && pole(level, b) instanceof TransformerBlockEntity other && other.connections.stream().anyMatch(c -> isTower(level, c));
    }

    /** Whether a wire may join these two connection points. */
    public static boolean canConnect(Level level, BlockPos a, BlockPos b) {
        return !a.equals(b) && reach(level, a, b) > 0 && inRange(level, a, b) && (pole(level, a) != null || pole(level, b) != null) && !secondTowerWire(level, a, b);
    }

    /**
     * Whether to outline a connection point for the next click, given those that are {@code wired} to a pole: machines only while they
     * have no wire, poles only with room for one. After the first click ({@code start}), only what can be joined to it and isn't yet.
     */
    public static boolean suggests(Level level, BlockPos point, @Nullable BlockPos start, Set<BlockPos> wired) {
        PowerPoleBlockEntity pole = pole(level, point);
        if (pole == null ? wired.contains(point) : pole.isFull()) return false;
        return start == null || canConnect(level, start, point) && (pole == null || !pole.connections.contains(start));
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
            if (!level.isClientSide()) player.sendOverlayMessage(Component.literal("This only takes a wire on some sides. Put a Power Interface on one"));
            return InteractionResult.SUCCESS;
        }
        if (player == null || point == null) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        player.sendOverlayMessage(player.isShiftKeyDown() ? removeAll(level, player, stack, point) : click(level, player, stack, point));
        return InteractionResult.SUCCESS;
    }

    /** Clicking any other block: put a pole or connector there from the inventory, wire it to the start if there is one, and go on from it. */
    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        ItemStack wire = ctx.getItemInHand();
        BlockPos start = getStart(wire);
        if (start != null && connectionPoint(level, start) == null) start = null;
        Direction face = placeFace(level, ctx.getClickedPos(), ctx.getClickedFace());
        ItemStack poles = poles(player, level, start, face);
        BlockPos spot = poleSpot(level, ctx.getClickedPos(), face, poles);
        int range = placeRange(level, start, poles);
        boolean fromTower = start != null && isTower(level, start);
        String problem = poles.isEmpty() ? fromTower && face != Direction.UP ? TOWERS_ONLY
                        : "You need a " + (fromTower ? towerRange(level, start) == PowerPoleBlockEntity.HV_RANGE ? "HV Transmission Tower" : "MV Transmission Tower" : face == Direction.UP ? "Power Pole or Power Connector" : "Power Connector") + " to place one here"
                : spot == null ? "Not enough room here"
                : start != null && start.distSqr(spot) > range * range ? "Too far, " + range + " blocks at most"
                : start != null && pole(level, start) instanceof PowerPoleBlockEntity pole && pole.isFull() ? full(pole) : null;
        if (problem != null) {
            player.sendOverlayMessage(Component.literal(problem));
            return InteractionResult.FAIL;
        }
        BlockHitResult hit = new BlockHitResult(Vec3.atBottomCenterOf(spot), face, spot, false);
        if (!((BlockItem) poles.getItem()).place(new BlockPlaceContext(player, ctx.getHand(), poles, hit)).consumesAction()) return InteractionResult.FAIL;
        Component done = start != null ? click(level, player, wire, spot) : Component.literal("Placed a ").append(level.getBlockState(spot).getBlock().getName());
        if (!wire.isEmpty()) setStart(wire, spot);
        player.sendOverlayMessage(Component.empty().append(done).append(", click again to carry on from it"));
        return InteractionResult.SUCCESS;
    }

    /** The face to build on: grass and the like count as the ground they stand on. */
    public static Direction placeFace(Level level, BlockPos clicked, Direction face) { return level.getBlockState(clicked).canBeReplaced() ? Direction.UP : face; }

    /** Where one of {@code poles} would go when this face of {@code clicked} is used, or null if it doesn't fit. */
    public static @Nullable BlockPos poleSpot(Level level, BlockPos clicked, Direction face, ItemStack poles) {
        BlockPos spot = level.getBlockState(clicked).canBeReplaced() ? clicked : clicked.relative(face);
        int height = connector(poles) != null ? 1 : 3;
        for (int i = 0; i < height; i++) if (!level.getBlockState(spot.above(i)).canBeReplaced()) return null;
        return spot;
    }

    /**
     * What a click on this face places, wired from {@code start}: Transmission Towers from a tower or a Transformer, else the first
     * Power Poles or Power Connectors of any Mk. in the inventory. Only connectors go on walls and ceilings.
     * A Transformer also goes on with these if there are no towers. In creative there are always some.
     */
    public static ItemStack poles(Player player, Level level, @Nullable BlockPos start, Direction face) {
        if (face != Direction.UP) return start != null && isTower(level, start) ? ItemStack.EMPTY : poles(player, 0, face);
        int towers = start == null ? 0 : towerRange(level, start);
        ItemStack found = poles(player, towers, face);
        return found.isEmpty() && towers > 0 && !isTower(level, start) ? poles(player, 0, face) : found;
    }

    private static ItemStack poles(Player player, int towerRange, Direction face) {
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof PowerPoleBlock pole && pole.towerRange == towerRange && face == Direction.UP
                    || towerRange == 0 && connector(stack) != null) return stack;
        }
        return !player.hasInfiniteMaterials() ? ItemStack.EMPTY
                : new ItemStack(towerRange == PowerPoleBlockEntity.HV_RANGE ? ModItems.HV_TRANSMISSION_TOWER.get() : towerRange > 0 ? ModItems.TRANSMISSION_TOWER.get() : face == Direction.UP ? ModItems.POWER_POLE.get() : ModBlocks.POWER_CONNECTOR.get().asItem());
    }

    /** The connector for walls and ceilings that this item places, or null. Not those that go through a wall. */
    public static @Nullable PowerConnectorBlock connector(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof PowerConnectorBlock connector && !connector.through ? connector : null;
    }

    /** How far from {@code start} these poles may be placed. */
    public static int placeRange(Level level, @Nullable BlockPos start, ItemStack poles) {
        int range = poles.getItem() instanceof BlockItem item && item.getBlock() instanceof PowerPoleBlock pole ? pole.towerRange : 0;
        return range > 0 && start != null && towerRange(level, start) == range ? range : PowerPoleBlockEntity.RANGE;
    }

    private static String full(PowerPoleBlockEntity pole) {
        return "This " + (pole.getBlockState().getBlock() instanceof PowerPoleBlock ? "pole" : "block") + " holds " + pole.maxWires() + " wires at most"
                + (pole.getBlockState().is(ModBlocks.POWER_POLE.get()) ? ", click it with a Power Pole Mk.2 to upgrade it"
                : pole.getBlockState().is(ModBlocks.POWER_POLE_MK2.get()) ? ", click it with a Power Pole Mk.3 to upgrade it" : "");
    }

    private static Component removeAll(Level level, Player player, ItemStack stack, BlockPos point) {
        setStart(stack, null);
        int removed = disconnect(level, point);
        giveBack(player, removed);
        return Component.literal(removed == 1 ? "Removed 1 wire" : "Removed " + removed + " wires");
    }

    /** Removes every wire from a connection point and returns the Power Wire they took. */
    static int disconnect(Level level, BlockPos point) {
        PowerPoleBlockEntity clicked = pole(level, point);
        int range = (int) Math.sqrt(PowerPoleBlockEntity.MAX_RANGE_SQ);
        // only poles know their wires, so for anything else look for the poles wired to it
        List<BlockPos> others = clicked != null ? List.copyOf(clicked.connections)
                : BlockPos.betweenClosedStream(point.offset(-range, -range, -range), point.offset(range, range, range))
                        .filter(p -> pole(level, p) instanceof PowerPoleBlockEntity pole && pole.connections.contains(point))
                        .map(BlockPos::immutable).toList();
        for (BlockPos other : others) unlink(level, point, other);
        return others.stream().mapToInt(other -> cost(point, other)).sum();
    }

    private static void giveBack(Player player, int wires) {
        if (wires > 0 && !player.hasInfiniteMaterials()) {
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.POWER_WIRE.get(), wires), Prediction.SERVER_ONLY);
        }
    }

    private static Component click(Level level, Player player, ItemStack stack, BlockPos point) {
        BlockPos start = getStart(stack);
        if (start != null && connectionPoint(level, start) == null) start = null;
        if (start != null && !start.equals(point) && reach(level, start, point) == 0) {
            return Component.literal(TOWERS_ONLY);
        }
        if (start == null || !inRange(level, start, point)) {
            setStart(stack, point);
            String tooFar = start != null ? "Too far, " + reach(level, start, point) + " blocks at most. " : "";
            return Component.literal(tooFar + "Wiring from ").append(name(level, point)).append(": click the other end");
        }
        if (start.equals(point)) {
            setStart(stack, null);
            return Component.literal("Wire cancelled");
        }
        PowerPoleBlockEntity a = pole(level, start), b = pole(level, point);
        if (a == null && b == null) {
            return Component.empty().append(name(level, start)).append(" cannot power ").append(name(level, point)).append(" directly, wire it to a Power Pole");
        }

        setStart(stack, null);
        Component names = Component.empty().append(name(level, start)).append(" and ").append(name(level, point));
        if ((a != null ? a : b).connections.contains(a != null ? point : start)) {
            unlink(level, start, point);
            giveBack(player, cost(start, point));
            return Component.literal("Removed the wire between ").append(names);
        }
        if (a != null && a.isFull()) return Component.literal(full(a));
        if (b != null && b.isFull()) return Component.literal(full(b));
        if (secondTowerWire(level, start, point)) return Component.literal("A Transformer takes only one wire from a Transmission Tower");
        int cost = cost(start, point);
        if (!player.hasInfiniteMaterials() && stack.getCount() < cost) return Component.literal("This wire takes " + cost + " Power Wire, one for every " + BLOCKS_PER_WIRE + " blocks");
        if (a != null) a.addConnection(point);
        if (b != null) b.addConnection(start);
        stack.consume(cost, player);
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
