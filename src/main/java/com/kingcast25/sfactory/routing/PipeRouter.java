package com.kingcast25.sfactory.routing;

import com.kingcast25.sfactory.block.AbstractPipeBlock;
import com.kingcast25.sfactory.block.FluidExtractorBlock;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.PipeBlock;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/** A* pathfinder for pipes. They can go any way, so unlike for belts only length and looks matter. */
public final class PipeRouter {

    private static final int MAX_NODES = 20_000;
    /** A pipe beside a tank that isn't at its end joins that tank, so that is only a last resort. */
    private static final int TANK_COST = 12;
    private static final int PIPE = 4, AVOID_COST = 1;

    private record Node(BlockPos pos, Direction facing) {}

    private record Entry(int total, int travelled, Node node) implements Comparable<Entry> {
        @Override
        public int compareTo(Entry o) {
            return total != o.total ? Integer.compare(total, o.total) : Integer.compare(o.travelled, travelled);
        }
    }

    /**
     * Where a pipe can go to reach the clicked block: beside the face that was clicked if that can be joined; else a machine's fluid ports
     * (those that give if {@code out}, if it has any) or any side that can; else, for the ground, where a block would go.
     */
    public static List<BlockPos> stops(Level level, BlockPos clicked, Direction face, boolean out) {
        if (isFree(level, clicked)) return List.of(clicked);
        boolean pipe = level.getBlockState(clicked).getBlock() instanceof PipeBlock; // it can go on from any side
        if (!pipe && isFree(level, clicked.relative(face)) && PipeBlock.fits(level, clicked, face.getOpposite())) return List.of(clicked.relative(face));
        BlockPos controller = controller(level, clicked);
        List<BlockPos> stops = new ArrayList<>();
        if (controller != null) {
            Direction facing = level.getBlockState(controller).getValue(AbstractMultiblockControllerBlock.FACING);
            List<MultiblockTemplate.Entry> ports = ports(level, controller, out);
            if (ports.isEmpty()) ports = ports(level, controller, !out);
            for (MultiblockTemplate.Entry port : ports) { // they are on the machine's left and right sides
                BlockPos side = new BlockPos(Integer.signum(port.offset().getX()), 0, 0);
                stops.add(controller.offset(MultiblockTemplate.rotateOffset(port.offset().offset(side), facing)));
            }
            stops.removeIf(pos -> !isFree(level, pos));
            if (!stops.isEmpty()) return stops;
            for (MultiblockTemplate.Entry port : ports) addSides(level, controller.offset(MultiblockTemplate.rotateOffset(port.offset(), facing)), stops);
        } else addSides(level, clicked, stops);
        if (stops.isEmpty() && isFree(level, clicked.relative(face))) stops.add(clicked.relative(face));
        return stops;
    }

    private static void addSides(Level level, BlockPos pos, List<BlockPos> stops) {
        for (Direction side : Direction.values()) {
            if (isFree(level, pos.relative(side)) && PipeBlock.fits(level, pos, side.getOpposite())) stops.add(pos.relative(side));
        }
    }

    /** The controller of the machine that this block is part of, or null. */
    private static @Nullable BlockPos controller(Level level, BlockPos pos) {
        BlockPos controller = level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame ? frame.controllerPos : pos;
        BlockState machine = level.getBlockState(controller);
        return machine.getBlock() instanceof AbstractMultiblockControllerBlock && machine.getValue(AbstractMultiblockControllerBlock.FORMED) ? controller : null;
    }

    private static List<MultiblockTemplate.Entry> ports(Level level, BlockPos controller, boolean out) {
        MultiblockTemplate.BlockRole role = out ? MultiblockTemplate.BlockRole.FLUID_OUT : MultiblockTemplate.BlockRole.FLUID_IN;
        BlockState machine = level.getBlockState(controller);
        return ((AbstractMultiblockControllerBlock) machine.getBlock()).getTemplate(machine).entries().stream().filter(entry -> entry.role() == role).toList();
    }

    /** Whether {@code pos} is the clicked block, or part of the same machine. */
    private static boolean belongs(Level level, BlockPos pos, BlockPos clicked) {
        if (pos.equals(clicked)) return true;
        BlockPos controller = controller(level, pos);
        return controller != null && controller.equals(controller(level, clicked));
    }

    /**
     * The sides on which the end of a route at {@code pos} opens: to what was clicked, or if that can't be joined (the ground, or a line's end),
     * to tanks beside it and a pipe straight ahead. Other pipes stay apart.
     *
     * @param behind the block that the route comes from, if any
     */
    public static List<Direction> joins(Level level, BlockPos pos, BlockPos clicked, @Nullable BlockPos behind) {
        List<Direction> fitting = Arrays.stream(Direction.values()).filter(side -> PipeBlock.fits(level, pos.relative(side), side)).toList();
        List<Direction> toClicked = fitting.stream().filter(side -> belongs(level, pos.relative(side), clicked)).toList();
        if (!toClicked.isEmpty()) return toClicked;
        return fitting.stream().filter(side -> !(level.getBlockState(pos.relative(side)).getBlock() instanceof AbstractPipeBlock)
                || behind != null && pos.relative(side.getOpposite()).equals(behind)).toList();
    }

    /** The best route between the two clicked blocks, or null if there is none. */
    public static @Nullable ConveyorRoute route(Level level, BlockPos from, Direction fromFace, BlockPos to, Direction toFace, RouteMode mode) {
        // fluid goes from the first click to the second, unless one of them can only do the opposite
        boolean back = onlyTakes(level, from) || level.getBlockState(to).getBlock() instanceof FluidExtractorBlock;
        List<BlockPos> starts = stops(level, from, fromFace, !back), goals = stops(level, to, toFace, back);
        if (mode != RouteMode.OTHER_CORNER) return route(level, starts, goals, List.of(from, to), mode, Set.of());
        ConveyorRoute usual = route(level, starts, goals, List.of(from, to), RouteMode.DEFAULT, Set.of());
        return usual == null ? null : route(level, starts, goals, List.of(from, to), mode, Set.copyOf(usual.positions()));
    }

    private static boolean onlyTakes(Level level, BlockPos pos) {
        BlockPos controller = controller(level, pos);
        return controller != null && ports(level, controller, true).isEmpty();
    }

    private static @Nullable ConveyorRoute route(Level level, List<BlockPos> starts, List<BlockPos> goals, List<BlockPos> ends, RouteMode mode, Set<BlockPos> avoid) {
        Map<Node, Node> cameFrom = new HashMap<>();
        Map<Node, Integer> cost = new HashMap<>();
        PriorityQueue<Entry> open = new PriorityQueue<>();
        for (BlockPos start : starts) {
            if (distance(start, goals) >= ConveyorRouter.MAX_PATH) continue;
            for (Direction facing : Direction.values()) {
                Node node = new Node(start, facing);
                cost.put(node, 0);
                open.add(new Entry(distance(start, goals) * PIPE, 0, node));
            }
        }
        Set<Node> closed = new HashSet<>();
        while (!open.isEmpty() && closed.size() < MAX_NODES) {
            Node current = open.poll().node;
            if (!closed.add(current)) continue;
            if (goals.contains(current.pos)) {
                ConveyorRoute route = trace(cameFrom, current);
                return route.length() > ConveyorRouter.MAX_PATH ? null : route;
            }
            for (Direction side : Direction.values()) {
                Node next = new Node(current.pos.relative(side), side);
                if (closed.contains(next) || side == current.facing.getOpposite() || !isFree(level, next.pos)) continue;
                int step = 1 + (side == current.facing ? 0 : mode.turnCost) + (isFree(level, next.pos.below()) ? mode.floatingCost : 0)
                        + (touchesTank(level, next.pos, ends) ? TANK_COST : 0);
                int travelled = cost.get(current) + step * PIPE + (avoid.contains(next.pos) ? AVOID_COST : 0);
                if (travelled >= cost.getOrDefault(next, Integer.MAX_VALUE)) continue;
                cost.put(next, travelled);
                cameFrom.put(next, current);
                open.add(new Entry(travelled + distance(next.pos, goals) * PIPE, travelled, next));
            }
        }
        return null;
    }

    private static boolean isFree(Level level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos).canBeReplaced();
    }

    private static boolean touchesTank(Level level, BlockPos pos, List<BlockPos> ends) {
        for (Direction side : Direction.values()) {
            BlockPos beside = pos.relative(side);
            if (ends.stream().noneMatch(end -> belongs(level, beside, end)) && !(level.getBlockState(beside).getBlock() instanceof AbstractPipeBlock)
                    && level.getCapability(Capabilities.Fluid.BLOCK, beside, side.getOpposite()) != null) return true;
        }
        return false;
    }

    private static int distance(BlockPos from, List<BlockPos> goals) {
        return goals.stream().mapToInt(from::distManhattan).min().orElse(Integer.MAX_VALUE / PIPE);
    }

    private static ConveyorRoute trace(Map<Node, Node> cameFrom, Node end) {
        List<BlockPos> positions = new ArrayList<>();
        List<Direction> facings = new ArrayList<>();
        for (Node node = end; node != null; node = cameFrom.get(node)) {
            positions.add(node.pos);
            facings.add(node.facing);
        }
        Collections.reverse(positions);
        Collections.reverse(facings);
        return new ConveyorRoute(positions, facings, Collections.nCopies(positions.size(), 0));
    }

    private PipeRouter() {}
}
