package com.kingcast25.sfactory.block.entity;

import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import com.kingcast25.sfactory.network.OverviewPayload;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.kingcast25.sfactory.block.PowerConnectorBlock;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.TransformerBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.item.WireItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

import com.kingcast25.sfactory.world.PoleWires;
import com.kingcast25.sfactory.world.PowerFlow;
import net.minecraft.server.level.ServerLevel;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.function.ToIntFunction;

public class PowerPoleBlockEntity extends BlockEntity {

    public static final int RANGE = 16, MAX_RANGE_SQ = RANGE * RANGE; // max wire length
    /** Between Transmission Towers, and from one to a Transformer: MV and HV. */
    public static final int MV_RANGE = 64, HV_RANGE = 128;
    /** What an HV Transformer or tower passes on, enough for six Steam Turbines. */
    public static final int HV_CAPACITY = 500_000;

    /** What blocks that aren't {@link PowerPoleBlock}s hold: Power Interfaces, Breakers and Power Links. */
    private static final int OTHER_CAPACITY = 20_000;
    /** What a pole holds when nothing goes through it. */
    public static final int IDLE = 100;

    /** Everything this pole is wired to. A wired pole lists this one too. */
    public final List<BlockPos> connections = new ArrayList<>();

    public final Buffer energyCap = new Buffer();

    /** What this block passes on in a tick, before the config changes it. */
    private static int rated(BlockState state) {
        return state.getBlock() instanceof PowerPoleBlock pole ? pole.capacity : state.getBlock() instanceof PowerConnectorBlock connector ? connector.capacity
                : state.getBlock() instanceof TransformerBlock transformer ? transformer.capacity : OTHER_CAPACITY;
    }

    /**
     * Passes on at most what the pole's Mk. says in a tick, which changes when it is upgraded in place.
     * It holds only about two ticks of what goes through it ({@link #share}), so a line is no battery.
     */
    public class Buffer extends SimpleEnergyHandler {
        Buffer() { super(OTHER_CAPACITY, OTHER_CAPACITY, OTHER_CAPACITY); }

        private void fit(BlockState state) {
            capacity = maxInsert = maxExtract = Config.poleCapacity(rated(state));
        }

        /** Room for twice {@code flow}, FE per tick, and a little more so an idle line can start. */
        private void size(double flow) {
            fit(getBlockState()); // the config may have changed
            capacity = (int) Math.min(maxInsert, IDLE + 2 * Math.ceil(flow));
            energy = Math.min(energy, capacity);
        }

        @Override protected void onEnergyChanged(int previousAmount) {
            setChanged();
            if (!counting) return;
            count(getAmountAsInt() - previousAmount);
            pushed += getAmountAsInt() - previousAmount;
        }
    }

    /** What came into the line and left it at this pole, for {@link com.kingcast25.sfactory.world.Overview}. Not what poles give each other. */
    public final Average madePower = new Average(), usedPower = new Average();
    private int madeNow, usedNow;

    /** Ticks in a step of the power graph, and how many steps it shows: 10 minutes. */
    public static final int STEP = 200, STEPS = 60;
    /** FE that came in and left in each step, and which step that was. Not saved, so the graph starts over when the world loads. */
    private final long[] madeSteps = new long[STEPS], usedSteps = new long[STEPS], stepOf = new long[STEPS];

    private void record(long time, int made, int used) {
        int slot = (int) (time / STEP % STEPS);
        if (stepOf[slot] != time / STEP) {
            stepOf[slot] = time / STEP;
            madeSteps[slot] = usedSteps[slot] = 0;
        }
        madeSteps[slot] += made;
        usedSteps[slot] += used;
    }

    /** FE that came into the line here ({@code made}) or left it in the step {@code step} (game time / {@link #STEP}). */
    public long inStep(long step, boolean made) {
        int slot = (int) Math.floorMod(step, STEPS); // steps before the world began are negative
        return stepOf[slot] != step ? 0 : made ? madeSteps[slot] : usedSteps[slot];
    }
    /** What others put in or took out by themselves since the last tick. */
    protected int pushed;

    /** For everything this pole gives power to or takes it from, except other poles. */
    public final Map<BlockPos, Meter> meters = new HashMap<>();

    public static class Meter {
        /** What the machine gave per tick, negative for what it took. */
        public final Average power = new Average();
        private int now;
        private boolean inUse;
    }

    protected void measure(BlockPos machine, int change) {
        Meter meter = meters.computeIfAbsent(machine, m -> new Meter());
        meter.now += change;
        meter.inUse = true;
    }

    protected int averagePower(BlockPos machine) { return meters.containsKey(machine) ? (int) Math.round(meters.get(machine).power.get()) : 0; }

    private void readMeters() {
        meters.values().removeIf(meter -> {
            if (!meter.inUse) return true;
            meter.power.add(meter.now);
            meter.now = 0;
            return meter.inUse = false;
        });
    }
    /** What our generators gave this pole in the last tick. Not what came from batteries, links or other mods, which could go round in a circle. */
    private long generated() {
        if (!((ServerLevel) level).shouldTickBlocksAt(worldPosition)) return 0; // its meters stand still
        return meters.entrySet().stream().filter(e -> e.getValue().now > 0 && Overview.building(level, e.getKey()) instanceof Monitored m && m.mostPower() < 0)
                .mapToLong(e -> e.getValue().now).sum();
    }

    private boolean counting = true;

    private void count(int change) {
        if (change > 0) madeNow += change;
        else usedNow -= change;
    }

    public PowerPoleBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.POWER_POLE.get(), pos, state);
    }

    protected PowerPoleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        energyCap.fit(state);
    }

    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        energyCap.fit(state);
        saveWires();
    }

    // -------------------------------------------------------------------------
    // Connection management
    // -------------------------------------------------------------------------

    /** Whether it keeps its wires apart, as a breaker does that is off. */
    public boolean isOpen() { return false; }

    /** For power that passes while the chunk is unloaded. */
    protected void saveWires() { if (level instanceof ServerLevel server) PoleWires.set(server, worldPosition, isOpen() ? List.of() : connections, rated(getBlockState())); }

    public boolean isFull() { return connections.size() >= maxWires(); }

    public int maxWires() { return getBlockState().getBlock() instanceof PowerConnectorBlock connector ? connector.maxWires : ((PowerPoleBlock) getBlockState().getBlock()).maxWires; }

    public void addConnection(BlockPos other) {
        connections.add(other);
        connectionsChanged();
    }

    public void removeConnection(BlockPos other) {
        if (connections.remove(other)) connectionsChanged();
    }

    private void connectionsChanged() {
        setChanged();
        saveWires();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        saveWires();
    }

    /** A broken pole drops all its wires, also the ones it shared with other poles. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) PoleWires.remove(server, pos);
        if (connections.isEmpty()) return;
        Block.popResource(level, pos, new ItemStack(ModItems.POWER_WIRE.get(), connections.stream().mapToInt(other -> WireItem.cost(pos, other)).sum()));
        for (BlockPos other : connections) {
            if (level.isLoaded(other) && level.getBlockEntity(other) instanceof PowerPoleBlockEntity pole) pole.removeConnection(pos);
        }
    }

    // -------------------------------------------------------------------------
    // Tick
    // -------------------------------------------------------------------------

    /** When power last went through this line. */
    private long flowedAt = Long.MIN_VALUE / 2;

    /** Whether anything on its line used power in the last three seconds. */
    public boolean carriesPower() { return level.getGameTime() - flowedAt < 60; }

    /** The last tick in which the poles wired together with this one shared their power. */
    private long sharedAt = -1;

    /** Goes up while it passes on all it can and some pole still lacks power. */
    private int overload;

    /** Whether it has been holding its line back for a while. */
    public boolean isOverloaded() { return overload > 40; }

    /** A wire to a pole that isn't in the line yet, from the pole number {@code from}, and what gets through it. */
    private record Way(BlockPos to, int from, long capacity, int found) {}

    /**
     * Poles that are wired together share their power, each passing on at most what its Mk. says in a tick ({@link PowerFlow}).
     * Each is first made to hold about two ticks of what went through it. Power goes first to the poles that machines took it
     * from, by how much they took, and the rest is spread evenly, so poles that generators give to keep room. What no longer fits is lost.
     * Power Storage wired to the line gives what the poles still lack of what the machines took, and takes what they don't need,
     * which makes the generators burn more to fill the room it left. Wires through poles whose chunks aren't loaded
     * still join the line ({@link PoleWires}); those poles hold nothing meanwhile.
     */
    private void share() {
        long now = level.getGameTime();
        if (sharedAt == now || isOpen()) return;
        List<PowerPoleBlockEntity> poles = new ArrayList<>(); // null for those that aren't loaded
        List<Integer> parents = new ArrayList<>();
        List<Long> capacities = new ArrayList<>();
        Map<PowerStorageBlockEntity, BlockPos> storages = new LinkedHashMap<>();
        Map<PowerStorageBlockEntity, Integer> storagePoles = new HashMap<>();
        PowerAugmenterBlockEntity augmenter = null;
        BlockPos augmenterPos = null;
        int augmenterPole = 0;
        // Always goes on through the strongest pole found so far, which gives the strongest way to each.
        // ponytail: walks the whole line every tick; cache it per line if long ones get slow
        PriorityQueue<Way> ways = new PriorityQueue<>(Comparator.comparingLong(Way::capacity).reversed().thenComparingInt(Way::found));
        Set<BlockPos> seen = new HashSet<>();
        int found = 0;
        ways.add(new Way(worldPosition, 0, Long.MAX_VALUE, found++));
        while (!ways.isEmpty()) {
            Way way = ways.remove();
            if (!seen.add(way.to)) continue;
            boolean loaded = level.isLoaded(way.to);
            PowerPoleBlockEntity pole = loaded && level.getBlockEntity(way.to) instanceof PowerPoleBlockEntity p ? p : null;
            int from = poles.size();
            if (pole != null) pole.sharedAt = now;
            poles.add(pole);
            parents.add(way.from);
            capacities.add(capacity(way.to));
            for (BlockPos pos : pole != null ? pole.connections : PoleWires.of((ServerLevel) level, way.to)) {
                if (seen.contains(pos)) continue;
                if (level.isLoaded(pos)) {
                    PowerStorageBlockEntity storage = pole == null ? null : PowerStorageBlockEntity.at(level, pos);
                    if (storage != null && storages.putIfAbsent(storage, pos) == null) storagePoles.put(storage, from);
                    if (augmenter == null && pole != null && level.getBlockEntity(pos) instanceof PowerAugmenterBlockEntity one) {
                        augmenter = one;
                        augmenterPos = pos;
                        augmenterPole = from;
                    }
                    if (!(level.getBlockEntity(pos) instanceof PowerPoleBlockEntity next) || next.sharedAt == now || next.isOpen()) continue;
                }
                ways.add(new Way(pos, from, Math.min(capacities.get(from), capacity(pos)), found++));
            }
        }
        int n = poles.size();
        long[] held = new long[n];
        if (augmenter != null) {
            int bonus = (int) (poles.stream().filter(Objects::nonNull).mapToLong(PowerPoleBlockEntity::generated).sum() * PowerAugmenterBlockEntity.BONUS);
            held[augmenterPole] += bonus;
            poles.get(augmenterPole).count(bonus);
            poles.get(augmenterPole).measure(augmenterPos, bonus);
            augmenter.added(bonus);
        }
        double[] used = new double[n];
        long[] room = new long[n], needed = new long[n];
        double wanted = 0;
        long made = 0, taken = 0, total = 0;
        List<BreakerBlockEntity> breakers = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            PowerPoleBlockEntity pole = poles.get(i);
            if (pole == null) continue;
            used[i] = Math.max(pole.usedNow, pole.usedPower.get()); // the last tick, so a new machine soon gets what it needs
            held[i] += pole.energyCap.getAmountAsInt();
            pole.energyCap.size(used[i] + Math.max(pole.madeNow, pole.madePower.get()));
            room[i] = pole.energyCap.getCapacityAsInt();
            needed[i] = Math.min(room[i], (long) Math.ceil(used[i]) + IDLE);
            wanted += used[i];
            total += held[i];
            made += pole.madeNow;
            taken += pole.usedNow;
            if (pole instanceof BreakerBlockEntity breaker) breakers.add(breaker);
        }
        if (taken > 0) for (PowerPoleBlockEntity pole : poles) if (pole != null) pole.flowedAt = now;

        PowerFlow flow = new PowerFlow(parents, capacities);
        long stored = storages.keySet().stream().mapToLong(storage -> storage.energyCap.getAmountAsInt()).sum();
        if (total + stored < wanted) { // everyone gets the same part of what they need
            double part = (total + stored) / wanted;
            level(flow, held, Arrays.stream(used).mapToLong(need -> (long) (need * part)).toArray());
        }
        level(flow, held, needed);
        if (!storages.isEmpty()) {
            PowerFlow.Moved moved = flow.move(perPole(n, storages.keySet(), storagePoles, storage -> storage.energyCap.getAmountAsInt()), above(needed, held));
            for (var storage : storages.entrySet()) {
                int at = storagePoles.get(storage.getKey());
                if (moved.given()[at] > 0) moved.given()[at] -= poles.get(at).exchange(storage, moved.given()[at]);
            }
            for (int i = 0; i < n; i++) held[i] += moved.got()[i];
        }
        boolean enough = total + stored >= Arrays.stream(needed).sum(), lacking = false;
        for (int i = 0; i < n; i++) lacking |= held[i] < needed[i];
        for (int i = 0; i < n; i++) {
            PowerPoleBlockEntity pole = poles.get(i);
            if (pole == null) continue;
            boolean over = flow.isSpent(i) && (lacking || used[i] >= capacities.get(i));
            pole.overload = Math.clamp(pole.overload + (over ? 1 : -1), 0, 80);
        }
        if (!breakers.isEmpty()) BreakerBlockEntity.watch(breakers, enough ? Boolean.TRUE : made > 0 ? false : null);
        if (!storages.isEmpty()) {
            PowerFlow.Moved moved = flow.move(above(held, needed), perPole(n, storages.keySet(), storagePoles, PowerStorageBlockEntity::takes));
            for (var storage : storages.entrySet()) {
                int at = storagePoles.get(storage.getKey());
                if (moved.got()[at] > 0) moved.got()[at] += poles.get(at).exchange(storage, -moved.got()[at]);
            }
            for (int i = 0; i < n; i++) held[i] -= moved.given()[i];
        }
        long rest = Arrays.stream(held).sum() - Arrays.stream(needed).sum(), free = Arrays.stream(room).sum() - Arrays.stream(needed).sum();
        if (rest > 0) {
            double part = free <= 0 ? 1 : Math.min(1, (double) rest / free);
            long[] even = new long[n];
            for (int i = 0; i < n; i++) even[i] = needed[i] + (long) ((room[i] - needed[i]) * part);
            level(flow, held, even);
        }
        for (int i = 0; i < n; i++) {
            PowerPoleBlockEntity pole = poles.get(i);
            if (pole == null) continue;
            pole.counting = false;
            pole.energyCap.set((int) Math.min(held[i], room[i]));
            pole.counting = true;
        }
    }

    /** What the pole there passes on in a tick. One that hasn't loaded since this is saved is no limit. */
    private long capacity(BlockPos pos) {
        int rated = level.isLoaded(pos) ? rated(level.getBlockState(pos)) : PoleWires.passes((ServerLevel) level, pos);
        return rated == 0 ? Long.MAX_VALUE / 4 : Config.poleCapacity(rated);
    }

    /** Moves power from poles that hold more than {@code to} to those that hold less. */
    private static void level(PowerFlow flow, long[] held, long[] to) {
        PowerFlow.Moved moved = flow.move(above(held, to), above(to, held));
        for (int i = 0; i < held.length; i++) held[i] += moved.got()[i] - moved.given()[i];
    }

    private static long[] above(long[] a, long[] b) {
        long[] more = new long[a.length];
        for (int i = 0; i < a.length; i++) more[i] = Math.max(0, a[i] - b[i]);
        return more;
    }

    private static long[] perPole(int n, Set<PowerStorageBlockEntity> storages, Map<PowerStorageBlockEntity, Integer> poles, ToIntFunction<PowerStorageBlockEntity> amount) {
        long[] sums = new long[n];
        for (PowerStorageBlockEntity storage : storages) sums[poles.get(storage)] += amount.applyAsInt(storage);
        return sums;
    }

    /** Takes up to {@code amount} from a storage wired to this pole, or puts {@code -amount} in, and returns that change. */
    private long exchange(Map.Entry<PowerStorageBlockEntity, BlockPos> storage, long amount) {
        long change = storage.getKey().even(amount);
        measure(storage.getValue(), (int) change);
        return change;
    }

    private @Nullable Overview overview;
    private long overviewAt;

    /** Made at most twice a second, no matter how many players look at it or how often they ask. */
    public void sendOverview(ServerPlayer player, boolean open) {
        long now = level.getGameTime();
        if (overview == null || now - overviewAt >= 10) {
            overview = Overview.of(this);
            overviewAt = now;
        }
        PacketDistributor.sendToPlayer(player, new OverviewPayload(worldPosition, open, overview));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PowerPoleBlockEntity be) {
        be.share();
        be.madePower.add(be.madeNow);
        be.usedPower.add(be.usedNow);
        be.record(level.getGameTime(), be.madeNow, be.usedNow);
        be.madeNow = be.usedNow = 0;
        be.readMeters();

        // 1. Take power from wired generators and give it to wired machines
        for (BlockPos connPos : List.copyOf(be.connections)) {
            if (!level.isLoaded(connPos)) continue;
            EnergyHandler other = level.getCapability(Capabilities.Energy.BLOCK, connPos, null);
            PowerPoleBlockEntity pole = level.getBlockEntity(connPos) instanceof PowerPoleBlockEntity p ? p : null;
            if (other == null || pole != null && !pole.connections.contains(pos)) {
                be.removeConnection(connPos); // whatever was wired here is gone
                if (pole == null) Block.popResource(level, connPos, new ItemStack(ModItems.POWER_WIRE.get(), WireItem.cost(pos, connPos)));
            } else if (pole == null && !be.isOpen()) {
                be.exchange(connPos, other);
            }
        }

        be.serveNeighbours();
        be.pushed = 0;
    }

    /** Generators only give and machines only take, so one of the two ways does nothing. */
    protected void exchange(BlockPos machine, EnergyHandler power) {
        int before = energyCap.getAmountAsInt();
        counting = false; // a battery would give and take the same power every tick
        Transfer.moveEnergy(power, energyCap);
        Transfer.moveEnergy(energyCap, power);
        counting = true;
        count(energyCap.getAmountAsInt() - before);
        measure(machine, energyCap.getAmountAsInt() - before);
    }

    /** Gives power to machines beside the pole. */
    protected void serveNeighbours() {
        for (Direction dir : Direction.values()) {
            BlockPos at = worldPosition.relative(dir);
            if (!level.isLoaded(at) || level.getBlockEntity(at) instanceof PowerPoleBlockEntity) continue; // poles handle themselves
            EnergyHandler power = level.getCapability(Capabilities.Energy.BLOCK, at, dir.getOpposite());
            if (power == null) continue;
            int before = energyCap.getAmountAsInt();
            Transfer.moveEnergy(energyCap, power);
            measure(at, energyCap.getAmountAsInt() - before);
        }
    }

    // -------------------------------------------------------------------------
    // NBT
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        output.putInt("conn_count", connections.size());
        for (int i = 0; i < connections.size(); i++) {
            output.putLong("conn_" + i, connections.get(i).asLong());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        connections.clear();
        int count = input.getIntOr("conn_count", 0);
        for (int i = 0; i < count; i++) {
            long l = input.getLongOr("conn_" + i, Long.MIN_VALUE);
            if (l != Long.MIN_VALUE) connections.add(BlockPos.of(l));
        }
    }

    // -------------------------------------------------------------------------
    // Client sync
    // -------------------------------------------------------------------------

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        loadAdditional(input);
    }
}
