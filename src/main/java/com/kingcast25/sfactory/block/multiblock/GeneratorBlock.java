package com.kingcast25.sfactory.block.multiblock;

import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A generator, built from one tier of frames only. Glows while it burns. */
public class GeneratorBlock extends AbstractMultiblockControllerBlock {

    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    private final MultiblockTemplate template;
    private final MachineTier tier;
    private final BlockEntityType.BlockEntitySupplier<?> blockEntity;

    public GeneratorBlock(Properties props, MultiblockTemplate template, MachineTier tier, BlockEntityType.BlockEntitySupplier<?> blockEntity) {
        super(props);
        this.template = template;
        this.tier = tier;
        this.blockEntity = blockEntity;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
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
