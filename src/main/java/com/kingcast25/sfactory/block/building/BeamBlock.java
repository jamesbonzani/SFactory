package com.kingcast25.sfactory.block.building;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/** A pillar or beam that is thinner than a block, along any axis. */
public class BeamBlock extends RotatedPillarBlock {

    private final Map<Direction.Axis, VoxelShape> shapes;

    public BeamBlock(BlockBehaviour.Properties props, int width) {
        super(props);
        shapes = Shapes.rotateAllAxis(Block.boxZ(width, 0, 16));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return shapes.get(state.getValue(AXIS)); }
}
