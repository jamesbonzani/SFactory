package com.kingcast25.sfactory.block.entity;

import org.jetbrains.annotations.Nullable;
import net.minecraft.core.Direction;
import com.kingcast25.sfactory.block.PipeBlock;
import com.kingcast25.sfactory.fluid.PipeInlet;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.AbstractPipeBlock;
import com.kingcast25.sfactory.fluid.PipeNetworks;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Reports its pipe to {@link PipeNetworks}, and remembers which fluid to show in its windows. */
public class PipeBlockEntity extends BlockEntity {

    private Fluid shown = Fluids.EMPTY;

    public PipeBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.PIPE.get(), pos, state);
    }

    protected PipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Buckets per minute. */
    public int flowPerMinute() { return (int) (((AbstractPipeBlock) getBlockState().getBlock()).flow * Config.PIPE_FLOW.get()); }

    /** Where other mods can push fluid in. Pipes also have this on closed sides, because they open once something is there to join. */
    public @Nullable PipeInlet inlet(@Nullable Direction side) {
        boolean open = side != null && (getBlockState().getBlock() instanceof PipeBlock || ((AbstractPipeBlock) getBlockState().getBlock()).connects(getBlockState(), side));
        return open ? new PipeInlet(this, side) : null;
    }

    /** How far above itself it lets fluid rise, or 0 if it doesn't help. */
    public int lift() { return 0; }

    /** Called in every pass in which fluid went through. */
    public void onFlow() {}

    public Fluid shown() { return shown; }

    public void show(Fluid fluid) {
        if (fluid == shown) return;
        shown = fluid;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    // ---------------------------------------------------------------- network

    @Override
    public void onLoad() {
        super.onLoad();
        PipeNetworks.changed(this);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        if (level == null) return;
        PipeNetworks.changed(this);
        invalidateCapabilities();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        PipeNetworks.removed(this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        PipeNetworks.removed(this);
    }

    // ---------------------------------------------------------------- saving and client

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("shown", BuiltInRegistries.FLUID.byNameCodec(), shown);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        shown = input.read("shown", BuiltInRegistries.FLUID.byNameCodec()).orElse(Fluids.EMPTY);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveCustomOnly(registries); }

    /** The fluid's colour is part of the chunk's mesh, so that has to be made again. */
    @Override
    public void onDataPacket(Connection connection, ValueInput input) {
        Fluid before = shown;
        super.onDataPacket(connection, input);
        if (shown != before) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_IMMEDIATE);
    }
}
