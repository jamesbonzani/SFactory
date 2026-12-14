package com.kingcast25.sfactory.fluid;

import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import com.kingcast25.sfactory.block.AbstractPipeBlock;
import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** All pipe networks of one level. Loaded pipes report here, and networks are put together again after every change. */
public final class PipeNetworks {

    /** Ticks between two passes of fluid. */
    public static final int INTERVAL = 5;

    private static final Map<Level, PipeNetworks> LEVELS = new IdentityHashMap<>();

    private final Map<BlockPos, PipeBlockEntity> pipes = new HashMap<>();
    private final Map<BlockPos, PipeNetwork> networks = new HashMap<>();
    /** How high fluid can rise behind buffers, which join one network to the next. */
    private final Map<BlockPos, PipeNetwork.Head> heads = new HashMap<>();
    /** Pipes that aren't part of a network yet. */
    private final Set<BlockPos> loose = new HashSet<>();

    /** Call when a pipe appears, or turns, or connects to something else. */
    public static void changed(PipeBlockEntity pipe) {
        if (!(pipe.getLevel() instanceof ServerLevel level)) return;
        PipeNetworks all = LEVELS.computeIfAbsent(level, l -> new PipeNetworks());
        all.takeApart(pipe.getBlockPos());
        all.pipes.put(pipe.getBlockPos(), pipe);
        all.loose.add(pipe.getBlockPos());
    }

    public static void removed(PipeBlockEntity pipe) {
        if (!(pipe.getLevel() instanceof ServerLevel level)) return;
        PipeNetworks all = LEVELS.get(level);
        if (all == null || !all.pipes.remove(pipe.getBlockPos(), pipe)) return;
        all.takeApart(pipe.getBlockPos());
        all.loose.remove(pipe.getBlockPos());
    }

    /** What goes through this pipe, or why nothing does. */
    public static Component describe(PipeBlockEntity pipe) {
        PipeNetworks all = LEVELS.get(pipe.getLevel());
        PipeNetwork network = all == null ? null : all.networks.get(pipe.getBlockPos());
        return network == null ? Component.empty() : network.describe(pipe.getBlockPos());
    }

    /** Fluid that another mod pushes into this side of a pipe. Returns how much was taken. */
    static int push(PipeBlockEntity pipe, Direction side, FluidResource resource, int amount, TransactionContext transaction) {
        PipeNetworks all = LEVELS.get(pipe.getLevel());
        PipeNetwork network = all == null ? null : all.networks.get(pipe.getBlockPos());
        return network == null ? 0 : network.push(pipe.getBlockPos(), side, resource, amount, transaction);
    }

    private void takeApart(BlockPos pos) {
        PipeNetwork network = networks.get(pos);
        if (network == null) return;
        for (PipeBlockEntity pipe : network.pipes()) {
            networks.remove(pipe.getBlockPos());
            loose.add(pipe.getBlockPos());
        }
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        PipeNetworks all = LEVELS.get(level);
        if (all == null) return;
        while (!all.loose.isEmpty()) all.build(level, all.loose.iterator().next());
        if (level.getGameTime() % INTERVAL == 0) new HashSet<>(all.networks.values()).forEach(PipeNetwork::tick);
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) LEVELS.remove(level);
    }

    /** Joins everything connected to this pipe, as far as it is loaded. */
    private void build(ServerLevel level, BlockPos start) {
        List<PipeBlockEntity> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(Set.of(start));
        Queue<BlockPos> queue = new ArrayDeque<>(seen);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.remove();
            takeApart(pos);
            loose.remove(pos);
            PipeBlockEntity pipe = pipeAt(level, pos);
            if (pipe == null) continue;
            found.add(pipe);
            for (Direction side : Direction.values()) {
                PipeBlockEntity beside = pipeAt(level, pos.relative(side));
                if (beside != null && connects(pipe, side) && connects(beside, side.getOpposite()) && seen.add(beside.getBlockPos())) {
                    queue.add(beside.getBlockPos());
                }
            }
        }
        if (found.isEmpty()) return;
        PipeNetwork network = new PipeNetwork(level, found, heads);
        for (PipeBlockEntity pipe : found) networks.put(pipe.getBlockPos(), network);
    }

    /**
     * Pipes that reported here come first: while a chunk loads, they do so before the chunk counts as loaded.
     * Asking the level as well wakes up pipes from before they had block entities.
     */
    private @Nullable PipeBlockEntity pipeAt(ServerLevel level, BlockPos pos) {
        PipeBlockEntity known = pipes.get(pos);
        if (known != null || !level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof PipeBlockEntity found)) return known;
        pipes.put(found.getBlockPos(), found);
        return found;
    }

    private static boolean connects(PipeBlockEntity pipe, Direction side) {
        return pipe.getBlockState().getBlock() instanceof AbstractPipeBlock block && block.connects(pipe.getBlockState(), side);
    }

    private PipeNetworks() {}
}
