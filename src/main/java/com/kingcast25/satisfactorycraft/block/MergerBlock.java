package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.MergerBlockEntity;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Merges up to 3 input belts into 1 output belt.
 * Inputs:  FACING.getOpposite() (back), FACING.getClockWise() (right), FACING.getCounterClockWise() (left)
 * Output:  FACING (front)
 * Items from all inputs are queued FIFO and pushed out the single output.
 */
public class MergerBlock extends BeltJunctionBlock {

    public MergerBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    public boolean isOutput(Direction facing, Direction side) { return side == facing; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MergerBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.MERGER.get(), MergerBlockEntity::serverTick);
    }
}
