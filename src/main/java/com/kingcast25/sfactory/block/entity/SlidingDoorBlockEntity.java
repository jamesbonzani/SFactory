package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.building.SlidingDoorBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only remembers, on the client, when its door started to slide. Doors placed before it existed get one when they first move. */
public class SlidingDoorBlockEntity extends BlockEntity {

    /** Game time the slide started, or Long.MIN_VALUE if it isn't known. */
    public long since = Long.MIN_VALUE;

    public SlidingDoorBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.SLIDING_DOOR.get(), pos, state); }

    @Override
    public void setBlockState(BlockState state) {
        if (level != null && state.getValue(SlidingDoorBlock.MOVING) && !getBlockState().getValue(SlidingDoorBlock.MOVING)) since = level.getGameTime();
        super.setBlockState(state);
    }
}
