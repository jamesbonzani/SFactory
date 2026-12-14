package com.kingcast25.sfactory.block.building;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/** A door that slides into the wall on its hinge side. It opens by hand and with redstone. */
public class SlidingDoorBlock extends DoorBlock {

    /** Closed, and what stays visible of an open one with its hinge on the left or right, for a door that was placed facing north. */
    private static final Map<Direction, VoxelShape> CLOSED = Shapes.rotateHorizontal(Block.box(0, 0, 13, 16, 16, 16)),
            OPEN_LEFT = Shapes.rotateHorizontal(Block.box(0, 0, 13, 2, 16, 16)), OPEN_RIGHT = Shapes.rotateHorizontal(Block.box(14, 0, 13, 16, 16, 16));

    public SlidingDoorBlock(BlockBehaviour.Properties props) { super(BlockSetType.COPPER, props); }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return (!state.getValue(OPEN) ? CLOSED : state.getValue(HINGE) == DoorHingeSide.LEFT ? OPEN_LEFT : OPEN_RIGHT).get(state.getValue(FACING));
    }
}
