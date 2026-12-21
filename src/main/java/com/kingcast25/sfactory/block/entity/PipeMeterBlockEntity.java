package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class PipeMeterBlockEntity extends PipeBlockEntity {

    /** Buckets per minute, as the pipe network measured it. */
    private int flow;

    public PipeMeterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PIPE_METER.get(), pos, state);
    }

    public int flow() { return flow; }

    /** Called by the network in every pass. */
    public void measure(int perMinute) {
        if (perMinute == flow) return;
        flow = perMinute;
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("flow", flow);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        flow = input.getIntOr("flow", 0);
    }
}
