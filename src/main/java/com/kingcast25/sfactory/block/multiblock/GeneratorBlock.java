package com.kingcast25.sfactory.block.multiblock;

import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A generator, built from one tier of frames only. Glows while it burns. */
public class GeneratorBlock extends AbstractMultiblockControllerBlock {


    private final MultiblockTemplate template;
    private final MachineTier tier;
    private final BlockEntityType.BlockEntitySupplier<?> blockEntity;

    public GeneratorBlock(Properties props, MultiblockTemplate template, MachineTier tier, BlockEntityType.BlockEntitySupplier<?> blockEntity) {
        super(props);
        this.template = template;
        this.tier = tier;
        this.blockEntity = blockEntity;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return blockEntity.create(pos, state); }

    @Override
    public MultiblockTemplate getTemplate() { return template; }

    @Override
    public MachineTier getMinTier() { return tier; }

    @Override
    public boolean hasOneTier() { return true; }
}
