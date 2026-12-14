package com.kingcast25.sfactory.block.entity;

import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import com.kingcast25.sfactory.network.OverviewPayload;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModItems;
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

import java.util.ArrayList;
import java.util.List;

public class PowerPoleBlockEntity extends BlockEntity {

    public static final int MAX_RANGE_SQ    = 8 * 8; // 8-block max wire length

    private static final int MAX_ENERGY = 40_000;

    /** Everything this pole is wired to. A wired pole lists this one too. */
    public final List<BlockPos> connections = new ArrayList<>();

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, MAX_ENERGY, MAX_ENERGY) {
        @Override protected void onEnergyChanged(int previousAmount) {
            setChanged();
            if (counting) count(getAmountAsInt() - previousAmount);
        }
    };

    /** What came into the line and left it at this pole, for {@link com.kingcast25.sfactory.world.Overview}. Not what poles give each other. */
    public final Average madePower = new Average(), usedPower = new Average();
    private int madeNow, usedNow;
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
    }

    // -------------------------------------------------------------------------
    // Connection management
    // -------------------------------------------------------------------------

    public boolean isFull() { return connections.size() >= maxWires(); }

    public int maxWires() { return ((PowerPoleBlock) getBlockState().getBlock()).maxWires; }

    public void addConnection(BlockPos other) {
        connections.add(other);
        connectionsChanged();
    }

    public void removeConnection(BlockPos other) {
        if (connections.remove(other)) connectionsChanged();
    }

    private void connectionsChanged() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** A broken pole drops all its wires, also the ones it shared with other poles. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (connections.isEmpty()) return;
        Block.popResource(level, pos, new ItemStack(ModItems.POWER_WIRE.get(), connections.size()));
        for (BlockPos other : connections) {
            if (level.isLoaded(other) && level.getBlockEntity(other) instanceof PowerPoleBlockEntity pole) pole.removeConnection(pos);
        }
    }

    // -------------------------------------------------------------------------
    // Tick
    // -------------------------------------------------------------------------

    /** The last tick in which the poles wired together with this one shared their power. */
    private long sharedAt = -1;

    /** All poles that are wired together have the same power, so a long line carries as much as a short one. */
    private void share() {
        long now = level.getGameTime(), total = 0;
        if (sharedAt == now) return;
        sharedAt = now;
        List<PowerPoleBlockEntity> poles = new ArrayList<>(List.of(this));
        for (int i = 0; i < poles.size(); i++) {
            total += poles.get(i).energyCap.getAmountAsInt();
            for (BlockPos pos : poles.get(i).connections) {
                if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof PowerPoleBlockEntity pole) || pole.sharedAt == now) continue;
                pole.sharedAt = now;
                poles.add(pole);
            }
        }
        for (int i = 0; i < poles.size(); i++) {
            PowerPoleBlockEntity pole = poles.get(i);
            pole.counting = false;
            pole.energyCap.set((int) (total / poles.size()) + (i < total % poles.size() ? 1 : 0));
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
        be.madeNow = be.usedNow = 0;

        // 1. Take power from wired generators and give it to wired machines
        for (BlockPos connPos : List.copyOf(be.connections)) {
            if (!level.isLoaded(connPos)) continue;
            EnergyHandler other = level.getCapability(Capabilities.Energy.BLOCK, connPos, null);
            PowerPoleBlockEntity pole = level.getBlockEntity(connPos) instanceof PowerPoleBlockEntity p ? p : null;
            if (other == null || pole != null && !pole.connections.contains(pos)) {
                be.removeConnection(connPos); // whatever was wired here is gone
                if (pole == null) Block.popResource(level, connPos, new ItemStack(ModItems.POWER_WIRE.get()));
            } else if (pole == null) {
                // generators only give and machines only take, so one of these does nothing
                int before = be.energyCap.getAmountAsInt();
                be.counting = false; // a battery would give and take the same power every tick
                Transfer.moveEnergy(other, be.energyCap);
                Transfer.moveEnergy(be.energyCap, other);
                be.counting = true;
                be.count(be.energyCap.getAmountAsInt() - before);
            }
        }

        // 2. Push FE to adjacent non-pole machines
        for (Direction dir : Direction.values()) {
            if (be.energyCap.getAmountAsInt() <= 0) break;
            if (!level.isLoaded(pos.relative(dir))) continue;
            BlockEntity neighbor = level.getBlockEntity(pos.relative(dir));
            if (neighbor instanceof PowerPoleBlockEntity) continue; // poles handle themselves
            Transfer.moveEnergy(be.energyCap,
                    level.getCapability(Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite()));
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
