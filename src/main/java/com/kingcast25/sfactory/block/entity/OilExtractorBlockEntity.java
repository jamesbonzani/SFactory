package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.ResourceNodeBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

/** Pumps 120 buckets of crude oil per minute from a normal node below it, half of that from an impure one and twice from a pure one. */
public class OilExtractorBlockEntity extends FluidExtractorBlockEntity {

    public OilExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OIL_EXTRACTOR.get(), pos, state);
    }

    @Override
    protected Fluid fluid() { return ModFluids.CRUDE_OIL.get(); }

    @Override
    protected Running.Stop noSource() { return Running.Stop.NO_NODE; }

    @Override
    protected int powerPerTick() { return 200; }

    /** Percent of the normal speed. */
    @Override
    protected int lookAround() {
        BlockState below = level.getBlockState(worldPosition.below());
        return below.is(ModBlocks.OIL_RESOURCE_NODE.get()) ? (int) (((ResourceNodeBlock) below.getBlock()).getExtractionMultiplier(below) * 100) : 0;
    }

    @Override
    protected int perTick() { return FLUID_PER_TICK * found / 100; }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }
}
