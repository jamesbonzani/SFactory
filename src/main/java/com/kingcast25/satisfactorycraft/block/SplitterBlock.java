package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.SplitterBlockEntity;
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
 * Splits 1 input belt into up to 3 output belts.
 * Input:  FACING.getOpposite()  (back)
 * Outputs: FACING (front), FACING.getClockWise() (right), FACING.getCounterClockWise() (left)
 * Items are distributed round-robin across all available outputs.
 */
public class SplitterBlock extends BeltJunctionBlock {

    public SplitterBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    public boolean isOutput(Direction facing, Direction side) { return side != facing.getOpposite(); }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SplitterBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.SPLITTER.get(), SplitterBlockEntity::serverTick);
    }
}
