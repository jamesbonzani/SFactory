package com.kingcast25.sfactory.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/** A wall with a belt through it. It is a belt that never bends or climbs, and goes into a belt that is already there, taking its Mk. (Mk.3 on its own). */
public class BeltWallBlock extends ConveyorBlock {

    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(
            Shapes.join(Shapes.block(), Block.box(3, 4, 0, 13, 14, 16), BooleanOp.ONLY_FIRST));

    public static final IntegerProperty MK = IntegerProperty.create("mk", 1, 5);

    public BeltWallBlock(BlockBehaviour.Properties props) {
        super(props, Tier.MK3);
        registerDefaultState(defaultBlockState().setValue(MK, 3));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MK);
    }

    @Override
    public Tier tier(BlockState state) { return Tier.values()[state.getValue(MK) - 1]; }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState belt = ctx.getLevel().getBlockState(ctx.getClickedPos());
        return belt.getBlock() instanceof ConveyorBlock ? defaultBlockState().setValue(FACING, belt.getValue(FACING)).setValue(IMPORTING, belt.getValue(IMPORTING))
                .setValue(MK, ((ConveyorBlock) belt.getBlock()).tier(belt).ordinal() + 1)
                : super.getStateForPlacement(ctx);
    }

    /** Or walls could not be placed against each other. */
    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext ctx) { return false; }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPES.get(state.getValue(FACING)); }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
}
