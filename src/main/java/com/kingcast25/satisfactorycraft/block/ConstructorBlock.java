package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.ConstructorBlockEntity;
import com.kingcast25.satisfactorycraft.block.multiblock.AbstractMultiblockControllerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ConstructorBlock extends AbstractMultiblockControllerBlock {

    public ConstructorBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ConstructorBlockEntity(pos, state);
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
}
