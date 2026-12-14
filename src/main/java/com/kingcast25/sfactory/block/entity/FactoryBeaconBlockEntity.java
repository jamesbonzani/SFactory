package com.kingcast25.sfactory.block.entity;

import net.minecraft.network.chat.Component;
import java.util.List;
import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.init.ModBlockEntities;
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

/** The game saves which chunks it holds, so after a restart it is loaded again, and then goes on by itself. */
public class FactoryBeaconBlockEntity extends BlockEntity implements Monitored {

    public static final TicketController TICKETS = new TicketController(Identifier.fromNamespaceAndPath(SFactory.MODID, "factory_beacon"));
    /** In chunks, to each side. */
    public static final int RADIUS = 2;
    /** Ticks it goes on without power. Once its chunks are unloaded, only a visit can start it again. */
    private static final int GRACE = 200;
    private static final int POWER = 100;

    /** Beacons that work. Those are always loaded, so nothing else has to remember them. */
    private static final Set<FactoryBeaconBlockEntity> WORKING = Collections.newSetFromMap(new WeakHashMap<>());

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);
    private @Nullable UUID owner;
    /** Ticks until it stops, unless it gets power. */
    private int left;
    /** Null until the first tick, because the saved chunks may be out of date. */
    private @Nullable Boolean holding;

    public FactoryBeaconBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.FACTORY_BEACON.get(), pos, state); }

    private final Running running = new Running();

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return Config.powerUse(POWER); }

    @Override
    public List<Overview.Flow> flows() { return List.of(); }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FactoryBeaconBlockEntity be) {
        int power = Config.powerUse(POWER);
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
        if (Objects.equals(be.holding, works)) return;
        be.hold((ServerLevel) level, works);
        level.setBlock(pos, state.setValue(Running.LIT, works), Block.UPDATE_CLIENTS);
    }

    private void hold(ServerLevel level, boolean on) {
        holding = on;
        if (on) WORKING.add(this);
        else WORKING.remove(this);
        int x = worldPosition.getX() >> 4, z = worldPosition.getZ() >> 4;
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) TICKETS.forceChunk(level, worldPosition, x + dx, z + dz, on, false);
        }
    }

    /** How many other beacons of the same player work. */
    private int others() {
        return (int) WORKING.stream().filter(b -> b != this && Objects.equals(b.owner, owner) && b.level.getServer() == level.getServer()).count();
    }

    /** Why it doesn't work, or null. */
    public @Nullable String problem() {
        if (others() >= Config.BEACONS.get()) return "Only " + Config.BEACONS.get() + " Factory Beacons per player work at the same time";
        return energyCap.getAmountAsInt() < Config.powerUse(POWER) ? "Needs power to keep chunks loaded" : null;
    }

    public String describe() {
        int size = 2 * RADIUS + 1;
        String problem = problem();
        return problem != null ? problem : "Keeps " + size + " by " + size + " chunks running. Beacon " + (others() + 1) + " of " + Config.BEACONS.get();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) hold(server, false);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        WORKING.remove(this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        output.putInt("left", left);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        left = input.getIntOr("left", 0);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
    }
}
