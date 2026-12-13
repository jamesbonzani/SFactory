package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.ArrayList;
import java.util.List;

public class PowerPoleBlockEntity extends BlockEntity {

    public static final int MAX_CONNECTIONS = 8;
    public static final int MAX_RANGE_SQ    = 8 * 8; // 8-block max wire length

    private static final int MAX_ENERGY       = 40_000;
    private static final int MAX_TRANSFER     = 2_000;  // max FE/t between two poles
    private static final int MAX_PUSH_MACHINE = 1_000;  // max FE/t pushed to a machine

    /** Positions of all poles this pole is wired to. */
    public final List<BlockPos> connections = new ArrayList<>();

    private boolean isChunkUnloading = false;

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, MAX_TRANSFER, MAX_TRANSFER) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    public PowerPoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_POLE.get(), pos, state);
    }

    @Override
    public void onChunkUnloaded() {
        isChunkUnloading = true;
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (!isChunkUnloading && level != null && !level.isClientSide()) {
            // Notify all connected poles to drop their reference to this pole
            for (BlockPos connPos : connections) {
                if (!level.isLoaded(connPos)) continue;
                BlockEntity connBE = level.getBlockEntity(connPos);
                if (connBE instanceof PowerPoleBlockEntity connPole) {
                    connPole.removeConnection(worldPosition);
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Connection management
    // -------------------------------------------------------------------------

    public boolean addConnection(BlockPos other) {
        if (connections.size() >= MAX_CONNECTIONS) return false;
        if (connections.contains(other)) return false;
        connections.add(other);
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        return true;
    }

    public void removeConnection(BlockPos other) {
        connections.remove(other);
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public void clearConnections() {
        connections.clear();
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // -------------------------------------------------------------------------
    // Tick
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, PowerPoleBlockEntity be) {
        // 1. Equalize with connected poles; push directly to wired machines
        for (BlockPos connPos : be.connections) {
            if (!level.isLoaded(connPos)) continue;
            BlockEntity connBE = level.getBlockEntity(connPos);
            if (connBE instanceof PowerPoleBlockEntity connPole) {
                // Pole ↔ pole: equalize buffers
                int myFE    = be.energyCap.getAmountAsInt();
                int theirFE = connPole.energyCap.getAmountAsInt();
                if (myFE > theirFE) {
                    int delta = Math.min((myFE - theirFE) / 2, MAX_TRANSFER);
                    try (Transaction tx = Transaction.openRoot()) {
                        if (EnergyHandlerUtil.move(be.energyCap, connPole.energyCap, delta, tx) > 0) tx.commit();
                    }
                }
            } else {
                // Pole → machine: push up to MAX_PUSH_MACHINE FE/t via capability
                if (be.energyCap.getAmountAsInt() <= 0) continue;
                EnergyHandler dest = level.getCapability(Capabilities.Energy.BLOCK, connPos, null);
                if (dest == null) continue;
                try (Transaction tx = Transaction.openRoot()) {
                    if (EnergyHandlerUtil.move(be.energyCap, dest, MAX_PUSH_MACHINE, tx) > 0) tx.commit();
                }
            }
        }

        // 2. Push FE to adjacent non-pole machines
        for (Direction dir : Direction.values()) {
            if (be.energyCap.getAmountAsInt() <= 0) break;
            if (!level.isLoaded(pos.relative(dir))) continue;
            BlockEntity neighbor = level.getBlockEntity(pos.relative(dir));
            if (neighbor instanceof PowerPoleBlockEntity) continue; // poles handle themselves
            EnergyHandler dest = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite());
            if (dest == null) continue;
            try (Transaction tx = Transaction.openRoot()) {
                if (EnergyHandlerUtil.move(be.energyCap, dest, MAX_PUSH_MACHINE, tx) > 0) tx.commit();
            }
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
