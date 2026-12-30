package com.kingcast25.sfactory.block.entity;

import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Queue;
import com.kingcast25.sfactory.world.PoleWires;
import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.FactoryBeaconBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModBlocks;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import org.jetbrains.annotations.Nullable;

/**
 * Keeps the chunks of its power line loaded: those with a pole, or something wired to one. Blocks also run in the chunks around those.
 * The game saves which chunks it holds, so after a restart it is loaded again, and then goes on by itself.
 */
public class FactoryBeaconBlockEntity extends BlockEntity implements Monitored {

    public static final TicketController TICKETS = new TicketController(Identifier.fromNamespaceAndPath(SFactory.MODID, "factory_beacon"));
    /** Ticks it goes on without power. Once its chunks are unloaded, only a visit can start it again. */
    private static final int GRACE = 200;
    /** For each chunk. */
    public static final int POWER = 4;
    /** Ticks between two looks at where the line goes. */
    private static final int LOOK = 40;

    /** Beacons that work. Those are always loaded, so nothing else has to remember them. */
    private static final Set<FactoryBeaconBlockEntity> WORKING = Collections.newSetFromMap(new WeakHashMap<>());

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);
    private @Nullable UUID owner;
    /** Ticks until it stops, unless it gets power. */
    private int left;
    /** Null until the first tick. */
    private @Nullable Boolean holding;
    /** The chunks it holds, which can still be some of a line that has changed. */
    private final Set<Long> held = new HashSet<>();
    /** The chunks of its line that no other beacon holds, the nearest first. Can be more than it may hold. */
    private List<Long> line = List.of();

    public FactoryBeaconBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.FACTORY_BEACON.get(), pos, state); }

    private final Running running = new Running();

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return Config.powerUse(POWER * Math.max(1, held.size())); }

    /** How many chunks it holds at most. */
    private int most() { return ((FactoryBeaconBlock) getBlockState().getBlock()).most(); }

    @Override
    public List<Overview.Flow> flows() { return List.of(); }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FactoryBeaconBlockEntity be) {
        int power = be.mostPower();
        be.energyCap.fit(power);
        Transfer.pullEnergy(level, pos, be.energyCap);
        boolean allowed = be.others() < Config.BEACONS.get();
        if (allowed && be.energyCap.getAmountAsInt() >= power) {
            be.energyCap.set(be.energyCap.getAmountAsInt() - power);
            be.left = GRACE;
        } else if (be.left > 0) {
            be.left--;
        }
        boolean works = allowed && be.left > 0;
        be.running.count(works ? 100 : 0, works ? null : allowed ? Running.Stop.NO_POWER : Running.Stop.TOO_MANY);
        if (works) be.follow((ServerLevel) level);
        if (Objects.equals(be.holding, works)) return;
        be.holding = works;
        if (works) WORKING.add(be);
        else be.release((ServerLevel) level);
        level.setBlock(pos, state.setValue(Running.LIT, works), Block.UPDATE_CLIENTS);
    }

    /** Holds what its line has now, one more chunk each tick, because loading many at once would stop the game for a moment. */
    private void follow(ServerLevel level) {
        boolean first = !Boolean.TRUE.equals(holding);
        if (first || level.getGameTime() % LOOK == 0) {
            line = line(level);
            Set<Long> wanted = new HashSet<>(line.subList(0, Math.min(line.size(), most())));
            for (long chunk : List.copyOf(held)) if (!wanted.contains(chunk)) force(level, chunk, false);
            if (first) for (long chunk : List.copyOf(held)) force(level, chunk, true); // the game may have saved other ones
        }
        line.stream().limit(most()).filter(chunk -> !held.contains(chunk)).findFirst().ifPresent(chunk -> force(level, chunk, true));
    }

    private void force(ServerLevel level, long chunk, boolean on) {
        if (on) held.add(chunk);
        else held.remove(chunk);
        TICKETS.forceChunk(level, worldPosition, ChunkPos.getX(chunk), ChunkPos.getZ(chunk), on, false);
        setChanged();
    }

    private void release(ServerLevel level) {
        WORKING.remove(this);
        for (long chunk : List.copyOf(held)) force(level, chunk, false);
    }

    /** Follows the wires, also through chunks that aren't loaded. Its own chunk always comes first, so it never depends on another beacon. */
    private List<Long> line(ServerLevel level) {
        Set<Long> others = new HashSet<>();
        for (FactoryBeaconBlockEntity beacon : WORKING) if (beacon != this && beacon.level == level) others.addAll(beacon.held);
        Set<Long> chunks = new LinkedHashSet<>(List.of(ChunkPos.pack(worldPosition)));
        Queue<BlockPos> next = new ArrayDeque<>(PoleWires.wiredTo(level, worldPosition));
        for (Direction dir : Direction.values()) next.add(worldPosition.relative(dir)); // poles also power what is beside them
        Set<BlockPos> seen = new HashSet<>(Set.of(worldPosition));
        while (!next.isEmpty()) {
            BlockPos pos = next.remove();
            if (!seen.add(pos)) continue;
            List<BlockPos> wires = PoleWires.of(level, pos);
            if (wires.isEmpty() && pos.closerThan(worldPosition, 1.1)) continue;
            long chunk = ChunkPos.pack(pos);
            if (!others.contains(chunk)) chunks.add(chunk);
            next.addAll(wires);
        }
        return new ArrayList<>(chunks);
    }

    /** How many other beacons of the same player work. */
    private int others() {
        return (int) WORKING.stream().filter(b -> b != this && Objects.equals(b.owner, owner) && b.level.getServer() == level.getServer()).count();
    }

    /** Why it doesn't work, or null. */
    public @Nullable String problem() {
        if (others() >= Config.BEACONS.get()) return "Only " + Config.BEACONS.get() + " Factory Beacons per player work at the same time";
        return energyCap.getAmountAsInt() < mostPower() ? "Needs power to keep chunks loaded" : null;
    }

    public String describe() {
        String problem = problem();
        return problem != null ? problem : "Keeps " + held.size() + (line.size() > most() ? " of " + line.size() : "") + " chunks along its power line running. Beacon " + (others() + 1) + " of " + Config.BEACONS.get();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) release(server);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        WORKING.remove(this);
    }

    private static final Codec<List<Long>> CHUNKS = Codec.LONG.listOf();

    /** What one saved by 1.0.0 may hold, so that it lets go of it: 5 by 5 chunks, or 9 by 9 for a Mk.2. */
    private List<Long> square() {
        int radius = getBlockState().is(ModBlocks.FACTORY_BEACON_MK2.get()) ? 4 : 2;
        return ChunkPos.rangeClosed(ChunkPos.containing(worldPosition), radius).map(ChunkPos::pack).toList();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        output.putInt("left", left);
        output.store("held", CHUNKS, List.copyOf(held));
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        left = input.getIntOr("left", 0);
        held.clear();
        held.addAll(input.read("held", CHUNKS).orElseGet(this::square));
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
    }
}
