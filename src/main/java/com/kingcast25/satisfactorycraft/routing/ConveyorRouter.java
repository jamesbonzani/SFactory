package com.kingcast25.satisfactorycraft.routing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * A* pathfinder for conveyor belt routing.
 *
 * State: RouterNode(pos, facing, wasSlope)
 *   - pos     = position of this belt
 *   - facing  = direction the belt faces (item flow direction)
 *   - wasSlope = true if this step was a vertical move (go-up / go-down)
 *
 * Five moves from each state:
 *   straight, turn-right (CW), turn-left (CCW), go-up, go-down
 */
public class ConveyorRouter {

    public static final int MAX_PATH  = 64;
    /** Maximum A* node expansions per search pass before giving up. */
    private static final int MAX_NODES = 50_000;

    // -------------------------------------------------------------------------
    // Internal types
    // -------------------------------------------------------------------------

    record RouterNode(BlockPos pos, Direction facing, boolean wasSlope) {}

    private record PQEntry(int f, RouterNode node) implements Comparable<PQEntry> {
        @Override
        public int compareTo(PQEntry o) {
            return Integer.compare(this.f, o.f);
        }
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Route from startPos/startFacing to endPos/endFacing.
     * Tries strict (exact endFacing match) first; falls back to relaxed (any facing at endPos).
     *
     * @param gentleSlope false = grouped (slope transitions penalised), true = gentle (no penalty)
     * @return the optimal route, or null if unreachable within MAX_PATH segments
     */
    @Nullable
    public static ConveyorRoute route(Level level,
                                       BlockPos startPos, Direction startFacing,
                                       BlockPos endPos, Direction endFacing,
                                       boolean gentleSlope) {
        // Fast-path: start == end
        if (startPos.equals(endPos)) {
            return new ConveyorRoute(List.of(startPos), List.of(startFacing));
        }

        // Fast-fail: minimum segment count already exceeds the limit
        if (heuristic(startPos, endPos) > MAX_PATH) return null;

        // Try strict end-facing first
        ConveyorRoute result = astar(level, startPos, startFacing, endPos, endFacing, gentleSlope, true);
        if (result != null) return result;

        // Relax: accept any facing at endPos
        return astar(level, startPos, startFacing, endPos, endFacing, gentleSlope, false);
    }

    // -------------------------------------------------------------------------
    // A* core
    // -------------------------------------------------------------------------

    @Nullable
    private static ConveyorRoute astar(Level level,
                                        BlockPos startPos, Direction startFacing,
                                        BlockPos endPos, Direction endFacing,
                                        boolean gentleSlope, boolean strict) {

        RouterNode startNode = new RouterNode(startPos, startFacing, false);

        Map<RouterNode, RouterNode> cameFrom = new HashMap<>();
        Map<RouterNode, Integer> gScore = new HashMap<>();
        gScore.put(startNode, 0);

        PriorityQueue<PQEntry> open = new PriorityQueue<>();
        open.add(new PQEntry(heuristic(startPos, endPos), startNode));

        Set<RouterNode> closed = new HashSet<>();
        int nodesExpanded = 0;

        while (!open.isEmpty()) {
            PQEntry entry = open.poll();
            RouterNode current = entry.node();

            if (closed.contains(current)) continue;
            closed.add(current);
            if (++nodesExpanded > MAX_NODES) return null;

            int g = gScore.getOrDefault(current, Integer.MAX_VALUE);

            // Goal check (before the length prune so we accept paths of exactly MAX_PATH)
            boolean isGoal = strict
                    ? current.pos().equals(endPos) && current.facing() == endFacing
                    : current.pos().equals(endPos);

            if (isGoal) {
                return reconstructPath(cameFrom, current);
            }

            // Walk cameFrom chain to collect positions already in this path
            Set<BlockPos> pathPositions = getPathPositions(cameFrom, current);

            // Prune by PHYSICAL belt count (not weighted cost) to honour the 64-segment limit
            if (pathPositions.size() >= MAX_PATH) continue;

            for (RouterNode next : generateNeighbors(level, current, pathPositions)) {
                if (closed.contains(next)) continue;

                int tentativeG = g + moveCost(current, next, gentleSlope);
                if (tentativeG < gScore.getOrDefault(next, Integer.MAX_VALUE)) {
                    cameFrom.put(next, current);
                    gScore.put(next, tentativeG);
                    int f = tentativeG + heuristic(next.pos(), endPos);
                    open.add(new PQEntry(f, next));
                }
            }
        }

        return null; // unreachable
    }

    // -------------------------------------------------------------------------
    // Move generation
    // -------------------------------------------------------------------------

    private static List<RouterNode> generateNeighbors(Level level,
                                                        RouterNode node,
                                                        Set<BlockPos> pathPositions) {
        List<RouterNode> neighbors = new ArrayList<>();
        BlockPos pos = node.pos();
        Direction facing = node.facing();
        BlockPos front = pos.relative(facing);

        if (!isReplaceable(level, front, pathPositions)) {
            // front is blocked — only vertical moves possible (they skip front)
        } else {
            // 1. Straight
            neighbors.add(new RouterNode(front, facing, false));
            // 2. Turn right (CW) — belt placed at front, facing CW
            neighbors.add(new RouterNode(front, facing.getClockWise(), false));
            // 3. Turn left (CCW) — belt placed at front, facing CCW
            neighbors.add(new RouterNode(front, facing.getCounterClockWise(), false));
        }

        // 4. Go up: the target (front.above) must be placeable.
        //    front itself does NOT need to be air — ConveyorBlock.determineShape only requires
        //    front to not be another conveyor belt, so solid terrain blocks are fine.
        //    We only reject front if it's already part of this route (would break shape detection).
        BlockPos upPos = front.above();
        if (!pathPositions.contains(front) && isReplaceable(level, upPos, pathPositions)) {
            neighbors.add(new RouterNode(upPos, facing, true));
        }

        // 5. Go down: same logic — only the target (front.below) must be placeable.
        BlockPos downPos = front.below();
        if (!pathPositions.contains(front) && isReplaceable(level, downPos, pathPositions)) {
            neighbors.add(new RouterNode(downPos, facing, true));
        }

        return neighbors;
    }

    private static boolean isReplaceable(Level level, BlockPos pos, Set<BlockPos> pathPositions) {
        if (pathPositions.contains(pos)) return false;
        return level.getBlockState(pos).canBeReplaced();
    }

    // -------------------------------------------------------------------------
    // Cost and heuristic
    // -------------------------------------------------------------------------

    /** Per-move cost, with slope-transition penalty when not in gentle mode. */
    private static int moveCost(RouterNode from, RouterNode to, boolean gentleSlope) {
        int base = 1;
        // Slope moves always cost slightly more than flat so A* never uses gratuitous
        // up-down alternation when straight segments are available.
        if (to.wasSlope()) base += 1;
        // Penalise flat↔slope transitions when in grouped mode (not gentle)
        if (!gentleSlope && from.wasSlope() != to.wasSlope()) {
            base += 2;
        }
        return base;
    }

    /**
     * Admissible heuristic: max(|dy|, |dx|+|dz|).
     * Vertical travel can happen simultaneously with any horizontal move, so
     * the minimum segment count is the larger of vertical distance and horizontal distance.
     */
    private static int heuristic(BlockPos from, BlockPos to) {
        int dx = Math.abs(to.getX() - from.getX());
        int dy = Math.abs(to.getY() - from.getY());
        int dz = Math.abs(to.getZ() - from.getZ());
        return Math.max(dy, dx + dz);
    }

    // -------------------------------------------------------------------------
    // Path helpers
    // -------------------------------------------------------------------------

    /** Walks the cameFrom chain to collect all positions used in the current path. */
    private static Set<BlockPos> getPathPositions(Map<RouterNode, RouterNode> cameFrom, RouterNode current) {
        Set<BlockPos> positions = new HashSet<>();
        RouterNode node = current;
        while (node != null) {
            positions.add(node.pos());
            node = cameFrom.get(node);
        }
        return positions;
    }

    /** Reconstructs the full route by following cameFrom back from the goal node. */
    private static ConveyorRoute reconstructPath(Map<RouterNode, RouterNode> cameFrom, RouterNode end) {
        List<BlockPos> positions = new ArrayList<>();
        List<Direction> facings = new ArrayList<>();
        RouterNode node = end;
        while (node != null) {
            positions.add(0, node.pos());
            facings.add(0, node.facing());
            node = cameFrom.get(node);
        }
        return new ConveyorRoute(positions, facings);
    }
}
