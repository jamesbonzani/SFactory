package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.FluidBufferBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

public class FluidBufferBlockEntity extends BlockEntity {

    private static final int SYNC_INTERVAL = 10;

    public final FluidStacksResourceHandler tank;
    private boolean changed;

    public FluidBufferBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_BUFFER.get(), pos, state);
        tank = new FluidStacksResourceHandler(1, ((FluidBufferBlock) state.getBlock()).capacity * 1000) {
            @Override
            protected void onContentsChanged(int index, FluidStack previous) {
                changed = true;
                setChanged();
            }
        };
    }

    public FluidStack contents() { return tank.getResource(0).toStack(tank.getAmountAsInt(0)); }

    /** From 0 to 1. */
    public float level() { return (float) tank.getAmountAsInt(0) / tank.getCapacityAsInt(0, tank.getResource(0)); }

    /** Clients only need to know the level now and then. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, FluidBufferBlockEntity buffer) {
        if (!buffer.changed || level.getGameTime() % SYNC_INTERVAL != 0) return;
        buffer.changed = false;
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
    }

    // ---------------------------------------------------------------- the item keeps the contents

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!contents().isEmpty()) components.set(ModDataComponents.FLUID.get(), SimpleFluidContent.copyOf(contents()));
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        FluidStack stored = components.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).copy();
        tank.set(0, FluidResource.of(stored), stored.getAmount());
    }

    // ---------------------------------------------------------------- saving and client

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        tank.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        tank.deserialize(input);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveCustomOnly(registries); }
}
