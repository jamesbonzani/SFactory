package com.kingcast25.sfactory.block.building;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A grate at the top of its block, level with the foundations around it. */
public class CatwalkBlock extends Block {

    private static final VoxelShape PLATE = Block.box(0, 14, 0, 16, 16, 16);

    public CatwalkBlock(BlockBehaviour.Properties props) { super(props); }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return PLATE; }
}
