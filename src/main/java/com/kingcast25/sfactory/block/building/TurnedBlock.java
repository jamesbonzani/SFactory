package com.kingcast25.sfactory.block.building;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/** A block that is turned to one of four sides, away from whoever places it: ramps, braces, catwalk stairs, vents. */
public class TurnedBlock extends Block {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    /** These rise to the north, in steps that are low enough to walk up without jumping. A brace rises to the south: its foot is at the pillar it is put on. */
    public static final VoxelShape RAMP = steps(y -> 0), BRACE = Shapes.rotateHorizontal(steps(y -> Math.max(0, y - 4))).get(Direction.SOUTH),
            STAIRS = Shapes.or(Block.box(0, 6, 8, 16, 8, 16), Block.box(0, 14, 0, 16, 16, 8));

    /** What a ramp feels like to walk on: a stair, because many tiny steps slow the player down. */
    private static final VoxelShape RAMP_STEPS = Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 8, 0, 16, 16, 8));

    private final Map<Direction, VoxelShape> shapes, collisions;

    public TurnedBlock(BlockBehaviour.Properties props, VoxelShape north) {
        super(props);
        shapes = Shapes.rotateHorizontal(north);
        collisions = north == RAMP ? Shapes.rotateHorizontal(RAMP_STEPS) : shapes;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    private static VoxelShape steps(IntUnaryOperator bottom) {
        return IntStream.range(0, 8).mapToObj(i -> Block.box(0, bottom.applyAsInt(i * 2), 14 - i * 2, 16, i * 2 + 2, 16 - i * 2)).reduce(Shapes.empty(), Shapes::or);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) { return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection()); }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return shapes.get(state.getValue(FACING)); }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return collisions.get(state.getValue(FACING)); }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
}
