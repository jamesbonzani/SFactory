package com.kingcast25.sfactory.routing;

import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.LiftBlock;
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
import java.util.function.Predicate;

/**
 * A* pathfinder for conveyor belts. It prefers short routes with few turns and slopes that stay on the ground,
 * and only makes moves that {@link ConveyorBlock#determineShape} turns into belts that really connect.
 */
public class ConveyorRouter {

    public static final int MAX_PATH = 64;
    /** How many steps to look at before giving up. */
    private static final int MAX_NODES = 20_000;

    private static final int SLOPE_COST = 1, SLOPE_CHANGE_COST = 2;
    /** A lift costs this plus two for each block of height, so a ramp wins wherever there is room for one. */
    private static final int LIFT_COST = 4;
    /** Costs are counted in quarters of a belt, so that avoiding a space can cost less than a whole one. */
    private static final int BELT = 4, AVOID_COST = 1;

    /** A place where a route may begin or end. {@code corner}: this belt already turns, so it can't also be a ramp. */
    public record Stop(BlockPos pos, Direction facing, boolean corner) {
        public Stop(BlockPos pos, Direction facing) { this(pos, facing, false); }
    }

    /** How a belt continues from the one before it. */
    private enum Step { FLAT, TURN, UP, DOWN, LIFT }

    private record Node(BlockPos pos, Direction facing, Step step) {
        boolean slope() { return step == Step.UP || step == Step.DOWN; }
    }

    /** The route to a node, as a chain back to its start. Routes share their beginnings, so searching copies nothing. */
    private record Path(Node node, int entryY, @Nullable Path before, int length) {
        boolean uses(BlockPos pos) {
            for (Path p = this; p != null; p = p.before) {
                BlockPos at = p.node.pos();
                if (at.getX() == pos.getX() && at.getZ() == pos.getZ()
                        && pos.getY() >= Math.min(p.entryY, at.getY()) && pos.getY() <= Math.max(p.entryY, at.getY())) return true;
            }
            return false;
        }
    }

    private record Entry(int total, int travelled, Node node) implements Comparable<Entry> {
        @Override
        public int compareTo(Entry o) {
            return total != o.total ? Integer.compare(total, o.total) : Integer.compare(o.travelled, travelled);
        }
    }

    /** The best route from any of {@code starts} to any of {@code goals}, or null if there is none. Uses at most {@code lifts} blocks for one lift. */
    public static @Nullable ConveyorRoute route(Level level, List<Stop> starts, List<Stop> goals, RouteMode mode, int lifts) {
        if (mode != RouteMode.OTHER_CORNER) return route(level, starts, goals, mode, lifts, Set.of());
        ConveyorRoute usual = route(level, starts, goals, RouteMode.DEFAULT, lifts, Set.of());
        return usual == null ? null : route(level, starts, goals, mode, lifts, Set.copyOf(usual.positions()));
    }

    private static @Nullable ConveyorRoute route(Level level, List<Stop> starts, List<Stop> goals, RouteMode mode, int lifts, Set<BlockPos> avoid) {
        List<Stop> openGoals = goals.stream().filter(g -> isFree(level, g.pos())).toList();
        if (openGoals.isEmpty()) return null;

        Map<Node, Path> paths = new HashMap<>();
        Map<Node, Integer> cost = new HashMap<>();
        PriorityQueue<Entry> open = new PriorityQueue<>();
        for (Stop start : starts) {
            if (!isFree(level, start.pos()) || openGoals.stream().allMatch(g -> distance(start.pos(), g.pos()) >= MAX_PATH)) continue;
            Node node = new Node(start.pos(), start.facing(), start.corner() ? Step.TURN : Step.FLAT);
            cost.put(node, 0);
            paths.put(node, new Path(node, node.pos().getY(), null, 1));
            open.add(new Entry(estimate(node, openGoals, mode), 0, node));
        }

        Set<Node> closed = new HashSet<>();
        while (!open.isEmpty() && closed.size() < MAX_NODES) {
            Node current = open.poll().node();
            if (!closed.add(current)) continue;
            Path path = paths.get(current);
            for (Stop goal : openGoals) {
                if (current.step() != Step.LIFT && goal.pos().equals(current.pos()) && goal.facing() == current.facing()) return trace(path);
            }
            if (path.length() >= MAX_PATH) continue;
            Predicate<BlockPos> used = path::uses;

            List<Node> steps = steps(level, current, used);
            if (current.step() != Step.LIFT) addLifts(steps, level, current, openGoals, lifts, used);
            for (Node next : steps) {
                int travelled = cost.get(current) + cost(level, current, next, mode) + (avoid.contains(next.pos()) ? AVOID_COST : 0);
                if (closed.contains(next) || travelled >= cost.getOrDefault(next, Integer.MAX_VALUE)) continue;
                cost.put(next, travelled);
                int entryY = next.step() == Step.LIFT ? current.pos().getY() : next.pos().getY();
                paths.put(next, new Path(next, entryY, path, path.length() + Math.abs(next.pos().getY() - entryY) + 1));
                open.add(new Entry(travelled + estimate(next, openGoals, mode), travelled, next));
            }
        }
        return null;
    }

    private static List<Node> steps(Level level, Node node, Predicate<BlockPos> used) {
        List<Node> steps = new ArrayList<>();
        Direction facing = node.facing();
        BlockPos front = node.pos().relative(facing), up = front.above(), down = front.below();

        boolean frontFree = isFree(level, front) && !used.test(front);
        if (frontFree && !joinsOtherBelt(level, front, node.pos())) {
            steps.add(new Node(front, facing, Step.FLAT));
            if (node.step() == Step.LIFT) return steps; // a belt that turns or slopes would miss the lift's end
            steps.add(new Node(front, facing.getClockWise(), Step.TURN));
            steps.add(new Node(front, facing.getCounterClockWise(), Step.TURN));
        }
        // Up turns this belt into a ramp, which a corner or the bottom of a slope can't be. The ramp needs headroom.
        if ((node.step() == Step.FLAT || node.step() == Step.UP)
                && isFree(level, node.pos().above()) && !used.test(node.pos().above())
                && !used.test(front) && !(level.getBlockState(front).getBlock() instanceof ConveyorBlock)
                && isFree(level, up) && !used.test(up) && !joinsOtherBelt(level, up, node.pos())) {
            steps.add(new Node(up, facing, Step.UP));
        }
        // Down makes the next belt the ramp; items enter it at this belt's height, so that space must be free too.
        if (node.step() != Step.LIFT && frontFree && isFree(level, down) && !used.test(down) && !joinsOtherBelt(level, down, node.pos())) {
            steps.add(new Node(down, facing, Step.DOWN));
        }
        return steps;
    }

    /**
     * A lift right in front, to the height of a goal. The new node is the block that items leave from.
     * ponytail: never to a height in between, so a lift can't hop over an obstacle; a ramp can.
     */
    private static void addLifts(List<Node> steps, Level level, Node node, List<Stop> goals, int lifts, Predicate<BlockPos> used) {
        BlockPos entry = node.pos().relative(node.facing());
        goals.stream().mapToInt(goal -> goal.pos().getY()).distinct().forEach(y -> {
            int height = Math.abs(y - entry.getY());
            if (height < 2 || height >= lifts) return;
            BlockPos exit = entry.atY(y);
            for (BlockPos pos : BlockPos.betweenClosed(entry, exit)) if (!isFree(level, pos) || used.test(pos)) return;
            // it must not become part of a lift that is already there
            if (level.getBlockState(entry.atY(Math.max(y, entry.getY()) + 1)).getBlock() instanceof LiftBlock
                    || level.getBlockState(entry.atY(Math.min(y, entry.getY()) - 1)).getBlock() instanceof LiftBlock) return;
            steps.add(new Node(exit, node.facing(), Step.LIFT));
        });
    }

    private static int cost(Level level, Node from, Node to, RouteMode mode) {
        if (to.step() == Step.LIFT) return (LIFT_COST + 2 * Math.abs(to.pos().getY() - from.pos().getY())) * BELT;
        int cost = 1;
        if (to.step() == Step.TURN) cost += mode.turnCost;
        if (to.slope()) cost += SLOPE_COST;
        if (from.slope() != to.slope()) cost += SLOPE_CHANGE_COST;
        if (isFree(level, to.pos().below())) cost += mode.floatingCost;
        return cost * BELT;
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

    /** The fewest belts needed. Every belt moves one block sideways and at most one up or down. */
    private static int distance(BlockPos from, BlockPos to) {
        return Math.max(Math.abs(to.getY() - from.getY()),
                Math.abs(to.getX() - from.getX()) + Math.abs(to.getZ() - from.getZ()));
    }

    /** The least it can cost to reach the nearest goal. */
    private static int estimate(Node node, List<Stop> goals, RouteMode mode) {
        int best = Integer.MAX_VALUE;
        for (Stop goal : goals) {
            BlockPos way = goal.pos().subtract(node.pos());
            best = Math.min(best, distance(node.pos(), goal.pos()) + Math.abs(way.getY()) * SLOPE_COST
                    + minTurns(node.facing(), goal.facing(), way) * mode.turnCost);
        }
        return best * BELT;
    }

    private static int minTurns(Direction from, Direction to, BlockPos way) {
        int ahead = way.getX() * from.getStepX() + way.getZ() * from.getStepZ();
        int along = way.getX() * to.getStepX() + way.getZ() * to.getStepZ();
        if (from == to) return ahead >= 0 && ahead == Math.abs(way.getX()) + Math.abs(way.getZ()) ? 0 : 2;
        if (from == to.getOpposite()) return 2;
        return ahead > 0 && along >= 0 ? 1 : 3;
    }

    private static ConveyorRoute trace(Path end) {
        List<BlockPos> positions = new ArrayList<>();
        List<Direction> facings = new ArrayList<>();
        List<Integer> lifts = new ArrayList<>();
        for (Path path = end; path != null; path = path.before()) {
            Node node = path.node();
            int entryY = path.entryY();
            int lift = Integer.signum(node.pos().getY() - entryY);
            for (int y = node.pos().getY(); ; y -= lift) {
                positions.add(node.pos().atY(y));
                facings.add(node.facing());
                lifts.add(lift);
                if (y == entryY) break;
            }
        }
        Collections.reverse(positions);
        Collections.reverse(facings);
        Collections.reverse(lifts);
        return new ConveyorRoute(positions, facings, lifts);
    }
}
