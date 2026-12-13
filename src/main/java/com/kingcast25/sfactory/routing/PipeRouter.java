package com.kingcast25.sfactory.routing;

import com.kingcast25.sfactory.block.AbstractPipeBlock;
import com.kingcast25.sfactory.block.InlinePipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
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

    /** Where a pipe can go to reach the clicked block: the open ends of a pump or valve, beside anything else, or into grass and the like. */
    public static List<BlockPos> stops(Level level, BlockPos clicked, Direction face) {
        BlockState state = level.getBlockState(clicked);
        if (isFree(level, clicked)) return List.of(clicked);
        List<BlockPos> stops = new ArrayList<>(List.of(clicked.relative(face)));
        if (state.getBlock() instanceof InlinePipeBlock) {
            Direction facing = state.getValue(InlinePipeBlock.FACING);
            if (face.getAxis() != facing.getAxis()) stops = new ArrayList<>(List.of(clicked.relative(facing), clicked.relative(facing.getOpposite())));
        }
        stops.removeIf(pos -> !isFree(level, pos));
        return stops;
    }

    /** The best route between the two clicked blocks, or null if there is none. */
    public static @Nullable ConveyorRoute route(Level level, BlockPos from, Direction fromFace, BlockPos to, Direction toFace, RouteMode mode) {
        List<BlockPos> starts = stops(level, from, fromFace), goals = stops(level, to, toFace);
        if (mode != RouteMode.OTHER_CORNER) return route(level, starts, goals, List.of(from, to), mode, Set.of());
        ConveyorRoute usual = route(level, starts, goals, List.of(from, to), RouteMode.DEFAULT, Set.of());
        return usual == null ? null : route(level, starts, goals, List.of(from, to), mode, Set.copyOf(usual.positions()));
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
            if (!ends.contains(beside) && !(level.getBlockState(beside).getBlock() instanceof AbstractPipeBlock)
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
