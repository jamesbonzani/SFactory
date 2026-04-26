package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.ConstructorBlockEntity;
import com.kingcast25.satisfactorycraft.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.screen.ConstructorMenu;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ConstructorBlock extends AbstractMultiblockControllerBlock {

    public static final MapCodec<ConstructorBlock> CODEC = simpleCodec(ConstructorBlock::new);

    public ConstructorBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    protected MapCodec<ConstructorBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ConstructorBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.CONSTRUCTOR.get(), ConstructorBlockEntity::serverTick);
    }

    @Override
    public MultiblockTemplate getTemplate() {
        return MultiblockTemplates.CONSTRUCTOR;
    }

    @Override
    protected Component getFormedMessage() {
        return Component.literal("Constructor Mk.1 formed!");
    }

    @Override
    protected Component getIncompleteMessage() {
        return Component.literal("Structure incomplete — place Machine Frames around the Constructor first.");
    }

    @Override
    protected void writeMenuOpenData(FriendlyByteBuf buf, Level level) {
        ConstructorMenu.writeRecipeResults(buf, level);
    }
}
