package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.FoundryBlockEntity;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class FoundryBlock extends AbstractMultiblockControllerBlock {

    public FoundryBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoundryBlockEntity(pos, state);
    }

    @Override
    public MultiblockTemplate getTemplate() {
        return MultiblockTemplates.FOUNDRY;
    }

    @Override
    public MachineTier getMinTier() { return MachineTier.REINFORCED; }
}
