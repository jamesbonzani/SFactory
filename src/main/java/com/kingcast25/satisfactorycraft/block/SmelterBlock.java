package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.SmelterBlockEntity;
import com.kingcast25.satisfactorycraft.block.multiblock.AbstractMultiblockControllerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SmelterBlock extends AbstractMultiblockControllerBlock {

    public SmelterBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmelterBlockEntity(pos, state);
    }

    @Override
    public MultiblockTemplate getTemplate() {
        return MultiblockTemplates.SMELTER;
    }

    @Override
    protected boolean hasFullModel() { return true; }

    @Override
    protected Component getFormedMessage() {
        return Component.literal("Smelter Mk.1 formed!");
    }

    @Override
    protected Component getIncompleteMessage() {
        return Component.literal("Structure incomplete — place Machine Frames around the Smelter first.");
    }
}
