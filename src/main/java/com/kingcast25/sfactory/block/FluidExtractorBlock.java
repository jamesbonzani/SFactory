package com.kingcast25.sfactory.block;

import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.block.entity.FluidExtractorBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Water Extractor: takes water from the water around it, see {@link FluidExtractorBlockEntity}.
 * Opens a GUI showing water/FE/source info.
 */
public class FluidExtractorBlock extends BaseEntityBlock {

    /** Millibuckets and FE per tick, at normal speed. */
    public final int fluidPerTick, powerPerTick;

    public FluidExtractorBlock(BlockBehaviour.Properties props, int fluidPerTick, int powerPerTick) {
        super(props);
        this.fluidPerTick = fluidPerTick;
        this.powerPerTick = powerPerTick;
        registerDefaultState(defaultBlockState().setValue(Running.LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(Running.LIT); }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
        return level.getBlockEntity(pos) instanceof FluidExtractorBlockEntity extractor ? ResourceHandlerUtil.getRedstoneSignalFromResourceHandler(extractor.fluidCap) : 0;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidExtractorBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return RunningEffects.ticker(state);
        return createTickerHelper(type, ModBlockEntities.FLUID_EXTRACTOR.get(),
                FluidExtractorBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof FluidExtractorBlockEntity ext) {
                player.openMenu(ext, buf -> buf.writeBlockPos(pos));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
