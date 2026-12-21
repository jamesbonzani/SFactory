package com.kingcast25.sfactory.fluid;

import com.kingcast25.sfactory.block.entity.PipeMeterBlockEntity;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import java.util.stream.IntStream;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.AbstractPipeBlock;
import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Pipes, pumps and valves that are joined together, and the tanks at their ends. The pipes hold no fluid themselves:
 * every {@link PipeNetworks#INTERVAL} ticks it goes straight from one tank to another, along a route on which every pipe
 * has its own flow limit. A line carries one fluid at a time.
 *
 * <p>Fluid rises {@link #SOURCE_LIFT} blocks above the machine it comes from; a pump takes it higher. Storage adds
 * nothing: what leaves it rises as high as what comes in, see {@link Head}.
 */
public final class PipeNetwork {

    public static final int SOURCE_LIFT = 10;

    private static final int PASSES_PER_MINUTE = 1200 / PipeNetworks.INTERVAL;
    /** How many passes a pipe stays full after its source ran dry. */
    private static final int DRY_PASSES = 20;

    /** A tank beside a pipe. */
    private record End(int node, Direction side, BlockPos pos) {}

    /** The way from one tank to another, as indexes of pipes. */
    private record Route(int to, int[] path) {}

    /** Where fluid from one tank gets to. {@code head} is the level it rises to in each pipe, or {@link #NOWHERE}. */
    private record Reach(int[] head, List<Route> routes) {}

    private static final int NOWHERE = Integer.MIN_VALUE;

    /**
     * The level to which fluid can rise behind a tank that only stores it, and when a machine or pump last supplied that.
     * The time travels along, so that tanks in a circle can't keep up each other's level.
     */
    record Head(int level, long suppliedAt) {}

    /** In ticks, longer than a slow source takes to give something again. */
    private static final int HEAD_LASTS = 200;

    private final ServerLevel level;
    private final List<PipeBlockEntity> pipes;
    private final Map<BlockPos, Integer> index = new HashMap<>();
    private final List<End> ends = new ArrayList<>();
    /** What is at each end in this pass, if anything. */
    private final List<@Nullable ResourceHandler<FluidResource>> tanks = new ArrayList<>();
    private final Reach[] reaches;
    /** The level that each reach was worked out for. */
    private final int[] reachedFrom;
    /** Which ends both take and give, like a buffer and unlike a machine. */
    private boolean[] storage;
    private final Map<BlockPos, Head> heads;
    /** The pass in which each tank last had something to give. */
    private final int[] lastOffer;

    /** mB through each pipe in this pass, the part of it that only levelled out two buffers, and the average of the rest over the last few. */
    private final int[] used, levelled;
    private final float[] average;

    private int pass = DRY_PASSES;
    private Fluid fluid = Fluids.EMPTY;
    private @Nullable Fluid second;

    PipeNetwork(ServerLevel level, List<PipeBlockEntity> pipes, Map<BlockPos, Head> heads) {
        this.level = level;
        this.heads = heads;
        this.pipes = pipes;
        for (int i = 0; i < pipes.size(); i++) index.put(pipes.get(i).getBlockPos(), i);
        for (int i = 0; i < pipes.size(); i++) {
            BlockPos pos = pipes.get(i).getBlockPos();
            for (Direction side : Direction.values()) {
                BlockPos beside = pos.relative(side);
                if (index.containsKey(beside) || !block(i).connects(pipes.get(i).getBlockState(), side)) continue;
                ends.add(new End(i, side, beside));
            }
        }
        reaches = new Reach[ends.size()];
        reachedFrom = new int[ends.size()];
        storage = new boolean[ends.size()];
        lastOffer = new int[ends.size()];
        used = new int[pipes.size()];
        levelled = new int[pipes.size()];
        average = new float[pipes.size()];
    }

    List<PipeBlockEntity> pipes() { return pipes; }

    private AbstractPipeBlock block(int node) { return (AbstractPipeBlock) pipes.get(node).getBlockState().getBlock(); }

    // ---------------------------------------------------------------- flow

    void tick() {
        pass++;
        tanks.clear();
        for (End end : ends) tanks.add(tank(end));
        List<Integer> sources = findSources();
        if (second == null && !sources.isEmpty()) {
            FluidResource resource = FluidResource.of(fluid);
            for (int i = 0; i < ends.size(); i++) storage[i] = isStorage(tanks.get(i), resource, null);
            for (int from : sources) passOnHead(from);

            // machines first, then what is left goes into storage; storage only fills up the machines, and levels out
            for (int from : sources) if (!storage[from]) { give(from, resource, false); give(from, resource, true); }
            for (int from : sources) if (storage[from]) { give(from, resource, false); give(from, resource, true); }
        }
        for (int i = 0; i < used.length; i++) {
            average[i] += (used[i] - levelled[i] - average[i]) / 4; // buffers levelling out bring nothing new, so that isn't shown
            if (used[i] > 0) pipes.get(i).onFlow();
            if (pipes.get(i) instanceof PipeMeterBlockEntity meter) meter.measure(Math.round(average[i] * PASSES_PER_MINUTE / 1000));
        }
        Arrays.fill(used, 0); // not at the start, so what was pushed in between two passes counts
        Arrays.fill(levelled, 0);
        if (pass % 4 == 0) showFluid();
    }

    private @Nullable ResourceHandler<FluidResource> tank(End end) {
        return level.isLoaded(end.pos) ? level.getCapability(Capabilities.Fluid.BLOCK, end.pos, end.side.getOpposite()) : null;
    }

    // ---------------------------------------------------------------- pushed in by other mods

    private record Before(int[] used, int[] lastOffer, Fluid fluid) {}

    /** Other mods often try something out first and take it back. */
    private final SnapshotJournal<Before> journal = new SnapshotJournal<>() {
        @Override protected Before createSnapshot() { return new Before(used.clone(), lastOffer.clone(), fluid); }
        @Override protected void revertToSnapshot(Before before) {
            System.arraycopy(before.used, 0, used, 0, used.length);
            System.arraycopy(before.lastOffer, 0, lastOffer, 0, lastOffer.length);
            fluid = before.fluid;
        }
    };
    private boolean pushing;

    /** Passes fluid on to the tanks on this line, machines first. Returns how much they took. */
    int push(BlockPos pipe, Direction side, FluidResource resource, int amount, TransactionContext transaction) {
        int from = -1;
        for (int i = 0; i < ends.size(); i++) if (ends.get(i).side == side && pipes.get(ends.get(i).node).getBlockPos().equals(pipe)) from = i;
        // a line of another mod can lead back here, so {@code pushing} stops it from going round and round
        if (from < 0 || pushing || resource.isEmpty() || resource.getFluid() != fluid && IntStream.range(0, ends.size()).anyMatch(this::isActive)) return 0;
        pushing = true;
        try {
            int left = amount;
            for (boolean toStorage : new boolean[]{false, true}) {
                for (Route route : reach(from).routes) {
                    int most = Math.min(left, room(route.path));
                    ResourceHandler<FluidResource> target = most > 0 ? tank(ends.get(route.to)) : null;
                    if (target == null || isStorage(target, resource, transaction) != toStorage) continue;
                    int moved = target.insert(resource, most, transaction);
                    if (moved == 0) continue;
                    journal.updateSnapshots(transaction);
                    for (int node : route.path) used[node] += moved;
                    lastOffer[from] = pass;
                    fluid = resource.getFluid();
                    left -= moved;
                }
            }
            return amount - left;
        } finally {
            pushing = false;
        }
    }

    /** Tanks with something to give. Also sets which fluid this line carries, and {@link #second} if there are two. */
    private List<Integer> findSources() {
        List<Integer> sources = new ArrayList<>();
        Fluid found = null;
        second = null;
        for (int n = 0; n < ends.size(); n++) {
            int i = (n + pass) % ends.size(); // every tank gets its turn to be first
            ResourceHandler<FluidResource> tank = tanks.get(i);
            FluidResource resource = tank == null ? null : ResourceHandlerUtil.findExtractableResource(tank, r -> true, null);
            if (resource == null) continue;
            if (found == null) found = resource.getFluid();
            else if (found != resource.getFluid()) second = resource.getFluid();
            sources.add(i);
            lastOffer[i] = pass;
        }
        if (found != null) fluid = found;
        return sources;
    }

    /** Whether this tank both takes and gives the fluid, like a buffer and unlike a machine. */
    private static boolean isStorage(@Nullable ResourceHandler<FluidResource> tank, FluidResource resource, @Nullable TransactionContext outer) {
        if (tank == null) return false;
        try (Transaction tx = Transaction.open(outer)) {
            return tank.insert(resource, 1, tx) > 0 ? tank.extract(resource, 1, tx) > 0
                    : tank.extract(resource, 1, tx) > 0 && tank.insert(resource, 1, tx) > 0;
        }
    }

    private void give(int from, FluidResource resource, boolean toStorage) {
        ResourceHandler<FluidResource> source = tanks.get(from);
        List<Route> routes = reach(from).routes;
        for (int n = 0; n < routes.size(); n++) {
            Route route = routes.get((n + pass) % routes.size());
            ResourceHandler<FluidResource> target = tanks.get(route.to);
            if (target == null || storage[route.to] != toStorage) continue;
            int amount = room(route.path);
            boolean levelling = storage[from] && toStorage && reach(route.to).routes.stream().anyMatch(back -> back.to == from);
            if (levelling) amount = Math.min(amount, toLevelOut(source, target, resource));
            if (amount <= 0) continue;
            int moved;
            try (Transaction tx = Transaction.openRoot()) {
                moved = ResourceHandlerUtil.move(source, target, r -> r.getFluid() == resource.getFluid(), amount, tx);
                tx.commit();
            }
            for (int node : route.path) {
                used[node] += moved;
                if (levelling) levelled[node] += moved;
            }
        }
    }

    /** How much still fits through all the pipes on this route in this pass. */
    private int room(int[] path) {
        int room = Integer.MAX_VALUE;
        for (int node : path) room = Math.min(room, pipes.get(node).flowPerMinute() * 1000 / PASSES_PER_MINUTE - used[node]);
        return room;
    }

    private static int toLevelOut(ResourceHandler<FluidResource> from, ResourceHandler<FluidResource> to, FluidResource resource) {
        long[] a = contents(from, resource), b = contents(to, resource);
        if (a[1] == 0 || b[1] == 0) return 0;
        return (int) Math.min(Integer.MAX_VALUE, ((double) a[0] / a[1] - (double) b[0] / b[1]) / 2 * Math.min(a[1], b[1]));
    }

    /** Amount and capacity. */
    private static long[] contents(ResourceHandler<FluidResource> tank, FluidResource resource) {
        long amount = 0, capacity = 0;
        for (int i = 0; i < tank.size(); i++) {
            FluidResource inside = tank.getResource(i);
            if (!inside.isEmpty() && inside.getFluid() != resource.getFluid()) continue;
            amount += tank.getAmountAsLong(i);
            capacity += tank.getCapacityAsLong(i, resource);
        }
        return new long[]{amount, capacity};
    }

    // ---------------------------------------------------------------- routes

    private Reach reach(int from) {
        int level = headOf(from).level;
        if (reaches[from] == null || reachedFrom[from] != level) {
            reaches[from] = search(from, level);
            reachedFrom[from] = level;
        }
        return reaches[from];
    }

    /** How high fluid from this end rises before it meets a pump. */
    private Head headOf(int end) {
        BlockPos pos = ends.get(end).pos;
        long now = level.getGameTime();
        if (!Config.PUMPS_NEEDED.get()) return new Head(Integer.MAX_VALUE, now);
        if (!storage[end]) return new Head(pos.getY() + Config.lift(SOURCE_LIFT), now);
        Head supplied = heads.get(pos);
        if (supplied != null && now - supplied.suppliedAt <= HEAD_LASTS && supplied.level > pos.getY()) return supplied;
        heads.remove(pos);
        return new Head(pos.getY(), now);
    }

    /** Tells the storage behind this source how high its fluid can rise. */
    private void passOnHead(int from) {
        Head own = headOf(from);
        long now = this.level.getGameTime();
        for (Route route : reach(from).routes) {
            if (!storage[route.to]) continue;
            int level = reaches[from].head[route.path[route.path.length - 1]];
            Head head = new Head(level, level > own.level ? now : own.suppliedAt); // higher means that a pump did it
            heads.merge(ends.get(route.to).pos, head, (old, next) -> next.level > old.level || now - old.suppliedAt > HEAD_LASTS
                    || next.level == old.level && next.suppliedAt > old.suppliedAt ? next : old);
        }
    }

    /** One way to get to a pipe. The same pipe can be reached again with more lift, for example behind a pump. */
    private record Step(int node, int head, @Nullable Step before, int length) {}

    // ponytail: one fixed route per pair of tanks, so two parallel pipes don't carry twice as much; spread over several routes if that matters
    private Reach search(int from, int level) {
        int[] best = new int[pipes.size()];
        Arrays.fill(best, NOWHERE);
        Map<Integer, Route> routes = new HashMap<>();
        End source = ends.get(from);
        Queue<Step> queue = new ArrayDeque<>();
        visit(queue, best, source.node, source.side.getOpposite(), level, null);
        while (!queue.isEmpty()) {
            Step step = queue.remove();
            PipeBlockEntity pipe = pipes.get(step.node);
            for (Direction side : Direction.values()) {
                if (!block(step.node).lets(pipe.getBlockState(), side)) continue;
                Integer next = index.get(pipe.getBlockPos().relative(side));
                if (next != null) visit(queue, best, next, side, step.head, step);
            }
            for (int i = 0; i < ends.size(); i++) {
                End end = ends.get(i);
                if (end.node != step.node || i == from || end.pos.equals(source.pos) || routes.containsKey(i)) continue;
                if (end.pos.getY() <= step.head && block(step.node).lets(pipe.getBlockState(), end.side)) routes.put(i, new Route(i, path(step)));
            }
        }
        return new Reach(best, new ArrayList<>(routes.values()));
    }

    /** Fluid with {@code head} enters a pipe while moving towards {@code moving}. */
    private void visit(Queue<Step> queue, int[] best, int node, Direction moving, int head, @Nullable Step before) {
        PipeBlockEntity pipe = pipes.get(node);
        int y = pipe.getBlockPos().getY();
        if (y > head || pipe.flowPerMinute() == 0 || !block(node).takes(pipe.getBlockState(), moving)) return;
        if (pipe.lift() > 0) head = Math.max(head, y + pipe.lift());
        if (head <= best[node]) return;
        best[node] = head;
        queue.add(new Step(node, head, before, before == null ? 1 : before.length + 1));
    }

    private static int[] path(Step last) {
        int[] path = new int[last.length];
        for (Step step = last; step != null; step = step.before) path[step.length - 1] = step.node;
        return path;
    }

    // ---------------------------------------------------------------- what the player sees

    /** Fills the windows of all pipes that a source reaches, and empties the others. */
    private void showFluid() {
        boolean[] wet = new boolean[pipes.size()];
        for (int i = 0; i < ends.size(); i++) {
            if (!isActive(i)) continue;
            int[] head = reach(i).head;
            for (int node = 0; node < wet.length; node++) wet[node] |= head[node] != NOWHERE;
        }
        for (int i = 0; i < wet.length; i++) pipes.get(i).show(wet[i] ? fluid : Fluids.EMPTY);
    }

    private boolean isActive(int end) { return pass - lastOffer[end] < DRY_PASSES; }

    /** What goes through the pipe at {@code pos}, or why nothing does. */
    Component describe(BlockPos pos) {
        int node = index.get(pos);
        if (second != null) {
            return Component.literal("Two fluids in one line: ").append(name(fluid)).append(" and ").append(name(second));
        }
        int head = NOWHERE, lowest = Integer.MAX_VALUE, highest = NOWHERE;
        for (int i = 0; i < ends.size(); i++) {
            if (!isActive(i)) continue;
            head = Math.max(head, reach(i).head[node]);
            highest = Math.max(highest, Math.max(headOf(i).level, Arrays.stream(reach(i).head).max().orElse(NOWHERE)));
            lowest = Math.min(lowest, ends.get(i).pos.getY());
        }
        if (lowest == Integer.MAX_VALUE) return Component.literal("Empty, nothing supplies this line");
        if (head == NOWHERE) {
            int missing = pos.getY() - highest;
            return Component.empty().append(name(fluid)).append(missing > 0
                    ? " cannot rise this high: add a Pump, " + missing + (missing == 1 ? " block" : " blocks") + " too high"
                    : " cannot get here: check for a closed Valve, a Pump facing the other way, or a pipe that goes too high");
        }
        int flow = Math.round(average[node] * PASSES_PER_MINUTE / 1000);
        Component text = Component.empty().append(name(fluid)).append(": " + RecipeInfo.number(flow, true) + " of " + RecipeInfo.withUnit(pipes.get(node).flowPerMinute(), true));
        return head == Integer.MAX_VALUE ? text : text.copy().append(", can rise " + (head - pos.getY()) + " more blocks");
    }

    private static Component name(Fluid fluid) { return fluid.getFluidType().getDescription(); }
}
