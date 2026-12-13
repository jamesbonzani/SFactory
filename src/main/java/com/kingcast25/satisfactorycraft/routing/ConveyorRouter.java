package com.kingcast25.satisfactorycraft.routing;

import com.kingcast25.satisfactorycraft.block.ConveyorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * A* pathfinder for conveyor belts. It prefers short routes with few turns and slopes that stay on the ground,
 * and only makes moves that {@link ConveyorBlock#determineShape} turns into belts that really connect.
 */
public class ConveyorRouter {

    public static final int MAX_PATH = 64;
    /** How many steps to look at before giving up. */
    private static final int MAX_NODES = 20_000;

    private static final int TURN_COST = 2, SLOPE_COST = 1, SLOPE_CHANGE_COST = 2, FLOATING_COST = 1;

    /** A place where a route may begin or end. {@code corner}: this belt already turns, so it can't also be a ramp. */
    public record Stop(BlockPos pos, Direction facing, boolean corner) {
        public Stop(BlockPos pos, Direction facing) { this(pos, facing, false); }
    }

    /** How a belt continues from the one before it. */
    private enum Step { FLAT, TURN, UP, DOWN }

    private record Node(BlockPos pos, Direction facing, Step step) {
        boolean slope() { return step == Step.UP || step == Step.DOWN; }
    }

    private record Entry(int total, int travelled, Node node) implements Comparable<Entry> {
        @Override
        public int compareTo(Entry o) {
            return total != o.total ? Integer.compare(total, o.total) : Integer.compare(o.travelled, travelled);
        }
    }

    /**
     * The best route from any of {@code starts} to any of {@code goals}, or null if there is none.
     *
     * @param gentleSlope true lets flat and sloped belts alternate, false keeps slopes together
     */
    public static @Nullable ConveyorRoute route(Level level, List<Stop> starts, List<Stop> goals, boolean gentleSlope) {
        List<Stop> openGoals = goals.stream().filter(g -> isFree(level, g.pos())).toList();
        if (openGoals.isEmpty()) return null;

        Map<Node, Node> cameFrom = new HashMap<>();
        Map<Node, Integer> cost = new HashMap<>();
        PriorityQueue<Entry> open = new PriorityQueue<>();
        for (Stop start : starts) {
            if (!isFree(level, start.pos()) || distance(start.pos(), openGoals) >= MAX_PATH) continue;
            Node node = new Node(start.pos(), start.facing(), start.corner() ? Step.TURN : Step.FLAT);
            cost.put(node, 0);
            open.add(new Entry(distance(start.pos(), openGoals), 0, node));
        }

        Set<Node> closed = new HashSet<>();
        while (!open.isEmpty() && closed.size() < MAX_NODES) {
            Node current = open.poll().node();
            if (!closed.add(current)) continue;
            for (Stop goal : openGoals) {
                if (goal.pos().equals(current.pos()) && goal.facing() == current.facing()) return trace(cameFrom, current);
            }
            Set<BlockPos> used = new HashSet<>(trace(cameFrom, current).positions());
            if (used.size() >= MAX_PATH) continue;

            for (Node next : steps(level, current, used)) {
                int travelled = cost.get(current) + cost(level, current, next, gentleSlope);
                if (closed.contains(next) || travelled >= cost.getOrDefault(next, Integer.MAX_VALUE)) continue;
                cost.put(next, travelled);
                cameFrom.put(next, current);
                open.add(new Entry(travelled + distance(next.pos(), openGoals), travelled, next));
            }
        }
        return null;
    }

    private static List<Node> steps(Level level, Node node, Set<BlockPos> used) {
        List<Node> steps = new ArrayList<>();
        Direction facing = node.facing();
        BlockPos front = node.pos().relative(facing), up = front.above(), down = front.below();

        boolean frontFree = isFree(level, front) && !used.contains(front);
        if (frontFree && !joinsOtherBelt(level, front, node.pos())) {
            steps.add(new Node(front, facing, Step.FLAT));
            steps.add(new Node(front, facing.getClockWise(), Step.TURN));
            steps.add(new Node(front, facing.getCounterClockWise(), Step.TURN));
        }
        // Up turns this belt into a ramp, which a corner or the bottom of a slope can't be. The ramp needs headroom.
        if ((node.step() == Step.FLAT || node.step() == Step.UP)
                && isFree(level, node.pos().above()) && !used.contains(node.pos().above())
                && !used.contains(front) && !(level.getBlockState(front).getBlock() instanceof ConveyorBlock)
                && isFree(level, up) && !used.contains(up) && !joinsOtherBelt(level, up, node.pos())) {
            steps.add(new Node(up, facing, Step.UP));
        }
        // Down makes the next belt the ramp; items enter it at this belt's height, so that space must be free too.
        if (frontFree && isFree(level, down) && !used.contains(down) && !joinsOtherBelt(level, down, node.pos())) {
            steps.add(new Node(down, facing, Step.DOWN));
        }
        return steps;
    }

    private static int cost(Level level, Node from, Node to, boolean gentleSlope) {
        int cost = 1;
        if (to.step() == Step.TURN) cost += TURN_COST;
        if (to.slope()) cost += SLOPE_COST;
        if (!gentleSlope && from.slope() != to.slope()) cost += SLOPE_CHANGE_COST;
        if (isFree(level, to.pos().below())) cost += FLOATING_COST;
        return cost;
    }

    private static boolean isFree(Level level, BlockPos pos) {
        return level.getBlockState(pos).canBeReplaced();
    }

    /** Whether a belt outside this route runs into {@code pos}; a belt placed there would bend towards it. */
    private static boolean joinsOtherBelt(Level level, BlockPos pos, BlockPos from) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = pos.relative(side);
            BlockState state = level.getBlockState(neighbor);
            if (!neighbor.equals(from) && state.getBlock() instanceof ConveyorBlock
                    && state.getValue(ConveyorBlock.FACING) == side.getOpposite()) return true;
        }
        return false;
    }

    /** The fewest belts needed to the nearest goal. Every belt moves one block sideways and at most one up or down. */
    private static int distance(BlockPos from, List<Stop> goals) {
        int best = Integer.MAX_VALUE;
        for (Stop goal : goals) {
            BlockPos to = goal.pos();
            best = Math.min(best, Math.max(Math.abs(to.getY() - from.getY()),
                    Math.abs(to.getX() - from.getX()) + Math.abs(to.getZ() - from.getZ())));
        }
        return best;
    }

    private static ConveyorRoute trace(Map<Node, Node> cameFrom, Node end) {
        List<BlockPos> positions = new ArrayList<>();
        List<Direction> facings = new ArrayList<>();
        for (Node node = end; node != null; node = cameFrom.get(node)) {
            positions.add(node.pos());
            facings.add(node.facing());
        }
        Collections.reverse(positions);
        Collections.reverse(facings);
        return new ConveyorRoute(positions, facings);
    }
}
