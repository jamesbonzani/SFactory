package com.kingcast25.satisfactorycraft.fluid;

import com.kingcast25.satisfactorycraft.block.FluidExtractorBlock;
import com.kingcast25.satisfactorycraft.block.PipeBlock;
import com.kingcast25.satisfactorycraft.block.PumpBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Credit-based BFS fluid pipe network scanner.
 *
 * <p>Rules:
 * <ul>
 *   <li>Each PumpBlock traversed grants +8 credits.</li>
 *   <li>Each upward step (UP direction) costs 1 credit.</li>
 *   <li>If credits would go below 0 after a step, that path is pruned.</li>
 *   <li>If a position is reachable via a path with equal or higher credits, it is skipped.</li>
 * </ul>
 *
 * <p>Boundary blocks (non-pipe, non-pump) adjacent to the network are collected as
 * potential {@code consumers}. Callers query {@code Capabilities.Fluid.BLOCK} on each
 * consumer to decide whether to push fluid.
 */
public class FluidPipeNetwork {

    /** Maximum credits a single path can accumulate (caps cycling through pump loops). */
    private static final int MAX_CREDITS = 256;

    public record ScanResult(List<BlockPos> consumers) {}

    private record BfsNode(BlockPos pos, int credits) {}

    /**
     * Scan the pipe network connected to {@code sourcePos}.
     * Does NOT traverse into the source block itself.
     */
    public static ScanResult scan(Level level, BlockPos sourcePos) {
        Set<BlockPos> boundary = new HashSet<>();
        Map<BlockPos, Integer> bestCredits = new HashMap<>();

        Queue<BfsNode> queue = new ArrayDeque<>();
        bestCredits.put(sourcePos, Integer.MAX_VALUE); // mark source as visited

        // Seed from all faces of the source
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = sourcePos.relative(dir);
            if (!level.isLoaded(neighbor)) continue;
            BlockState ns = level.getBlockState(neighbor);
            Block nb = ns.getBlock();

            if (canTraverse(nb)) {
                int credits = 0;
                if (dir == Direction.UP) credits -= 1;
                if (nb instanceof PumpBlock) credits += 8;
                credits = Math.min(credits, MAX_CREDITS);
                if (credits < 0) continue;

                Integer best = bestCredits.get(neighbor);
                if (best == null || credits > best) {
                    bestCredits.put(neighbor, credits);
                    queue.add(new BfsNode(neighbor, credits));
                }
            } else if (!neighbor.equals(sourcePos)) {
                boundary.add(neighbor);
            }
        }

        while (!queue.isEmpty()) {
            BfsNode node = queue.poll();
            BlockPos current = node.pos();
            int currentCredits = node.credits();

            // Check if this node was superseded by a higher-credit path
            Integer best = bestCredits.get(current);
            if (best != null && best > currentCredits) continue;

            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (next.equals(sourcePos)) continue;

                if (!level.isLoaded(next)) continue;
                BlockState ns = level.getBlockState(next);
                Block nb = ns.getBlock();

                if (canTraverse(nb)) {
                    int newCredits = currentCredits;
                    if (dir == Direction.UP) newCredits -= 1;
                    if (nb instanceof PumpBlock) newCredits += 8;
                    newCredits = Math.min(newCredits, MAX_CREDITS);
                    if (newCredits < 0) continue;

                    Integer prevBest = bestCredits.get(next);
                    if (prevBest == null || newCredits > prevBest) {
                        bestCredits.put(next, newCredits);
                        queue.add(new BfsNode(next, newCredits));
                    }
                } else if (!(nb instanceof FluidExtractorBlock)) {
                    // Any non-traversable, non-source block at the network boundary
                    boundary.add(next);
                }
            }
        }

        return new ScanResult(new ArrayList<>(boundary));
    }

    private static boolean canTraverse(Block block) {
        return block instanceof PipeBlock || block instanceof PumpBlock;
    }
}
