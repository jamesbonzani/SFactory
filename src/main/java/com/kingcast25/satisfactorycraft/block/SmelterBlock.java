package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.SmelterBlockEntity;
import com.kingcast25.satisfactorycraft.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SmelterBlock extends AbstractMultiblockControllerBlock {

    public static final MapCodec<SmelterBlock> CODEC = simpleCodec(SmelterBlock::new);

    public SmelterBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    protected MapCodec<SmelterBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmelterBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.SMELTER.get(), SmelterBlockEntity::serverTick);
    }

    @Override
    public MultiblockTemplate getTemplate() {
        return MultiblockTemplates.SMELTER;
    }

    @Override
    protected Component getFormedMessage() {
        return Component.literal("Smelter Mk.1 formed!");
    }

    @Override
    protected Component getIncompleteMessage() {
        return Component.literal("Structure incomplete — place Machine Frames around the Smelter first.");
    }
}
