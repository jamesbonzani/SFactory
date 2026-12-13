package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.init.ModItems;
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

    public static final int MAX_CONNECTIONS = 8;
    public static final int MAX_RANGE_SQ    = 8 * 8; // 8-block max wire length

    private static final int MAX_ENERGY       = 40_000;
    private static final int MAX_TRANSFER     = 2_000;  // max FE/t between two poles
    private static final int MAX_PUSH_MACHINE = 1_000;  // max FE/t to or from a machine or generator

    /** Everything this pole is wired to. A wired pole lists this one too. */
    public final List<BlockPos> connections = new ArrayList<>();

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, MAX_TRANSFER, MAX_TRANSFER) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    public PowerPoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_POLE.get(), pos, state);
    }

    // -------------------------------------------------------------------------
    // Connection management
    // -------------------------------------------------------------------------

    public boolean isFull() { return connections.size() >= MAX_CONNECTIONS; }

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

    public static void serverTick(Level level, BlockPos pos, BlockState state, PowerPoleBlockEntity be) {
        // 1. Equalize with wired poles; take power from wired generators and give it to wired machines
        for (BlockPos connPos : List.copyOf(be.connections)) {
            if (!level.isLoaded(connPos)) continue;
            EnergyHandler other = level.getCapability(Capabilities.Energy.BLOCK, connPos, null);
            PowerPoleBlockEntity pole = level.getBlockEntity(connPos) instanceof PowerPoleBlockEntity p ? p : null;
            if (other == null || pole != null && !pole.connections.contains(pos)) {
                be.removeConnection(connPos); // whatever was wired here is gone
                if (pole == null) Block.popResource(level, connPos, new ItemStack(ModItems.POWER_WIRE.get()));
            } else if (pole != null) {
                int surplus = be.energyCap.getAmountAsInt() - other.getAmountAsInt();
                if (surplus > 1) Transfer.moveEnergy(be.energyCap, other, Math.min(surplus / 2, MAX_TRANSFER));
            } else {
                // generators only give and machines only take, so one of these does nothing
                Transfer.moveEnergy(other, be.energyCap, MAX_PUSH_MACHINE);
                Transfer.moveEnergy(be.energyCap, other, MAX_PUSH_MACHINE);
            }
        }

        // 2. Push FE to adjacent non-pole machines
        for (Direction dir : Direction.values()) {
            if (be.energyCap.getAmountAsInt() <= 0) break;
            if (!level.isLoaded(pos.relative(dir))) continue;
            BlockEntity neighbor = level.getBlockEntity(pos.relative(dir));
            if (neighbor instanceof PowerPoleBlockEntity) continue; // poles handle themselves
            Transfer.moveEnergy(be.energyCap,
                    level.getCapability(Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite()), MAX_PUSH_MACHINE);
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
