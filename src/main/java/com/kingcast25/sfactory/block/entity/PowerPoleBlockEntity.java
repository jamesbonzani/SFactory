package com.kingcast25.sfactory.block.entity;

import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import com.kingcast25.sfactory.network.OverviewPayload;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.kingcast25.sfactory.block.PowerConnectorBlock;
import com.kingcast25.sfactory.block.PowerPoleBlock;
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
import net.minecraft.server.level.ServerLevel;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PowerPoleBlockEntity extends BlockEntity {

    public static final int RANGE = 8, MAX_RANGE_SQ = RANGE * RANGE; // 8-block max wire length
    /** Between Transmission Towers, and from one to a Transformer. */
    public static final int TOWER_RANGE = 32;

    /** What blocks that aren't {@link PowerPoleBlock}s hold: Transformers, Power Interfaces and Power Links. */
    private static final int OTHER_CAPACITY = 20_000;
    /** What a pole holds when nothing goes through it. */
    public static final int IDLE = 100;

    /** Everything this pole is wired to. A wired pole lists this one too. */
    public final List<BlockPos> connections = new ArrayList<>();

    public final Buffer energyCap = new Buffer();

    /**
     * Passes on at most what the pole's Mk. says in a tick, which changes when it is upgraded in place.
     * It holds only about two ticks of what goes through it ({@link #share}), so a line is no battery.
     */
    public class Buffer extends SimpleEnergyHandler {
        Buffer() { super(OTHER_CAPACITY, OTHER_CAPACITY, OTHER_CAPACITY); }

        private void fit(BlockState state) {
            capacity = maxInsert = maxExtract = Config.poleCapacity(state.getBlock() instanceof PowerPoleBlock pole ? pole.capacity : state.getBlock() instanceof PowerConnectorBlock connector ? connector.capacity : OTHER_CAPACITY);
            energy = Math.min(energy, capacity);
        }

        /** Room for twice {@code flow}, FE per tick, and a little more so an idle line can start. */
        private void size(double flow) { capacity = (int) Math.min(maxInsert, IDLE + 2 * Math.ceil(flow)); }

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
    }

    // -------------------------------------------------------------------------
    // Connection management
    // -------------------------------------------------------------------------

    /** Whether it keeps its wires apart, as a breaker does that is off. */
    public boolean isOpen() { return false; }

    /** For power that passes while the chunk is unloaded. */
    protected void saveWires() { if (level instanceof ServerLevel server) PoleWires.set(server, worldPosition, isOpen() ? List.of() : connections); }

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

    /** The last tick in which the poles wired together with this one shared their power. */
    private long sharedAt = -1;

    /**
     * Poles that are wired together share their power, so a long line carries as much as a short one. Each is first made
     * to hold about two ticks of what went through it. Power goes first to the poles that machines took it from, by how much
     * they took, and the rest is spread evenly, so poles that generators give to keep room. What no longer fits is lost.
     * Power Storage wired to the line first evens it out: it gives what the poles lack of what the machines took, and takes
     * the rest, which makes the generators burn more to fill the room it left. Wires through poles whose chunks aren't loaded
     * still join the line ({@link PoleWires}); those poles hold nothing meanwhile.
     */
    private void share() {
        long now = level.getGameTime(), total = 0, room = 0;
        if (sharedAt == now || isOpen()) return;
        sharedAt = now;
        List<PowerPoleBlockEntity> poles = new ArrayList<>(List.of(this));
        Map<PowerStorageBlockEntity, BlockPos> storages = new LinkedHashMap<>();
        Map<PowerStorageBlockEntity, PowerPoleBlockEntity> storagePoles = new HashMap<>();
        // ponytail: walks the unloaded part of a line every tick; cache it per line if long unloaded lines get slow
        Deque<BlockPos> far = new ArrayDeque<>();
        Set<BlockPos> farSeen = new HashSet<>();
        for (int i = 0; i < poles.size() || !far.isEmpty(); ) {
            PowerPoleBlockEntity from = i < poles.size() ? poles.get(i++) : null;
            if (from != null) total += from.energyCap.getAmountAsInt();
            for (BlockPos pos : from != null ? from.connections : PoleWires.of((ServerLevel) level, far.pop())) {
                if (!level.isLoaded(pos)) {
                    if (farSeen.add(pos)) far.add(pos);
                    continue;
                }
                PowerStorageBlockEntity storage = from == null ? null : PowerStorageBlockEntity.at(level, pos);
                if (storage != null && storages.putIfAbsent(storage, pos) == null) storagePoles.put(storage, from);
                if (!(level.getBlockEntity(pos) instanceof PowerPoleBlockEntity pole) || pole.sharedAt == now || pole.isOpen()) continue;
                pole.sharedAt = now;
                poles.add(pole);
            }
        }
        int n = poles.size();
        double[] used = new double[n];
        double wanted = 0;
        long made = 0;
        List<BreakerBlockEntity> breakers = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            PowerPoleBlockEntity pole = poles.get(i);
            used[i] = Math.max(pole.usedNow, pole.usedPower.get()); // the last tick, so a new machine soon gets what it needs
            pole.energyCap.size(used[i] + Math.max(pole.madeNow, pole.madePower.get()));
            room += pole.energyCap.getCapacityAsInt();
            wanted += used[i];
            made += pole.madeNow;
            if (pole instanceof BreakerBlockEntity breaker) breakers.add(breaker);
        }
        long target = Math.min(room, (long) Math.ceil(wanted) + (long) IDLE * n);
        for (var storage : storages.entrySet()) {
            long change = storage.getKey().even(target - total);
            total += change;
            storagePoles.get(storage.getKey()).measure(storage.getValue(), (int) change);
        }
        if (!breakers.isEmpty()) BreakerBlockEntity.watch(breakers, total >= target ? Boolean.TRUE : made > 0 ? false : null);
        long left = Math.min(total, room);
        long[] given = new long[n];
        for (int i = 0; wanted > 0 && i < n; i++) {
            given[i] = Math.min(poles.get(i).energyCap.getCapacityAsInt(), (long) (Math.min(total, room) * used[i] / wanted));
            left -= given[i];
        }
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingLong(i -> poles.get(i).energyCap.getCapacityAsInt() - given[i]));
        for (int k = 0; k < n; k++) {
            int i = order[k];
            long more = Math.min(poles.get(i).energyCap.getCapacityAsInt() - given[i], left / (n - k));
            given[i] += more;
            left -= more;
        }
        for (int i = 0; i < n; i++) {
            PowerPoleBlockEntity pole = poles.get(i);
            pole.counting = false;
            pole.energyCap.set((int) given[i]);
            pole.counting = true;
        }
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
