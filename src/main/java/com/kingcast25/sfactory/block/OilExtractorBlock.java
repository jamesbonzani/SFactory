package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.FluidExtractorBlockEntity;
import com.kingcast25.sfactory.block.entity.OilExtractorBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Goes on top of an oil node. */
public class OilExtractorBlock extends FluidExtractorBlock {

    public OilExtractorBlock(BlockBehaviour.Properties props) { super(props, FluidExtractorBlockEntity.FLUID_PER_TICK, 200); }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new OilExtractorBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? RunningEffects.ticker(state) : createTickerHelper(type, ModBlockEntities.OIL_EXTRACTOR.get(), FluidExtractorBlockEntity::serverTick);
    }
}
