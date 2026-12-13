package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.AssemblerBlockEntity;
import com.kingcast25.satisfactorycraft.block.MachineTier;
import com.kingcast25.satisfactorycraft.block.multiblock.AbstractMultiblockControllerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class AssemblerBlock extends AbstractMultiblockControllerBlock {

    public AssemblerBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AssemblerBlockEntity(pos, state);
    }

    @Override
    public MultiblockTemplate getTemplate() {
        return MultiblockTemplates.ASSEMBLER;
    }

    @Override
    public MachineTier getMinTier() { return MachineTier.REINFORCED; }

    @Override
    protected Component getFormedMessage() {
        return Component.literal("Assembler Mk.1 formed!");
    }

    @Override
    protected Component getIncompleteMessage() {
        return Component.literal("Structure incomplete — place Machine Frames around the Assembler first.");
    }
}
