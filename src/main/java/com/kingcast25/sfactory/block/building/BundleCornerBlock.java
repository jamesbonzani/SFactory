package com.kingcast25.sfactory.block.building;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Where a pipe or cable bundle bends: a housing with the bundle going out of two sides, FACING and, by TURN, the bottom, the top or
 * the side clockwise of FACING. Sneaking and clicking it with an empty hand turns it through all twelve bends.
 */
public class BundleCornerBlock extends Block {

    public enum Turn implements StringRepresentable {
        DOWN, UP, SIDE;
        @Override public String getSerializedName() { return name().toLowerCase(); }
    }

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Turn> TURN = EnumProperty.create("turn", Turn.class);
    private static final VoxelShape SHAPE = Block.box(1, 1, 1, 15, 15, 15);

    public BundleCornerBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(TURN, Turn.DOWN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, TURN); }

    /** On top of a bundle it bends down into it, under one up into it; on a side it leads back into the block it is put on. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction face = ctx.getClickedFace();
        if (face.getAxis().isHorizontal()) return defaultBlockState().setValue(FACING, face.getOpposite()).setValue(TURN, Turn.SIDE);
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection()).setValue(TURN, face == Direction.UP ? Turn.DOWN : Turn.UP);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        Direction facing = state.getValue(FACING).getClockWise();
        Turn turn = state.getValue(TURN);
        if (facing == Direction.NORTH) turn = Turn.values()[(turn.ordinal() + 1) % Turn.values().length];
        level.setBlockAndUpdate(pos, state.setValue(FACING, facing).setValue(TURN, turn));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPE; }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
}
