package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.ManufacturerBlockEntity;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ManufacturerBlock extends AbstractMultiblockControllerBlock {

    public ManufacturerBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ManufacturerBlockEntity(pos, state);
    }

    @Override
    public MultiblockTemplate getTemplate() {
        return MultiblockTemplates.MANUFACTURER;
    }

    @Override
    public MachineTier getMinTier() { return MachineTier.STEEL; }
}
