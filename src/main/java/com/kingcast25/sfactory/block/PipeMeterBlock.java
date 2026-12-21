package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.PipeMeterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Shows on its sides how much goes through it. Like a valve, it lets fluid go one way only. */
public class PipeMeterBlock extends InlinePipeBlock {

    public PipeMeterBlock(BlockBehaviour.Properties props, int flow) { super(props, flow); }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new PipeMeterBlockEntity(pos, state); }
}
