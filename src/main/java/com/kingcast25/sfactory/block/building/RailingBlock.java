package com.kingcast25.sfactory.block.building;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;

/** Rails on the edges of a block, up to four. A railing goes on the edge nearest to the click, so that a catwalk keeps its width. */
public class RailingBlock extends Block {

    /** Only the horizontal ones are used. */
    public static final Map<Direction, BooleanProperty> SIDES = PipeBlock.PROPERTY_BY_DIRECTION;

    private final Function<BlockState, VoxelShape> outlines = shapes(16), collisions = shapes(24);

    public RailingBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(PipeBlock.NORTH, true).setValue(PipeBlock.EAST, false)
                .setValue(PipeBlock.SOUTH, false).setValue(PipeBlock.WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        for (Direction side : Direction.Plane.HORIZONTAL) builder.add(SIDES.get(side));
    }

    private Function<BlockState, VoxelShape> shapes(int height) {
        Map<Direction, VoxelShape> rails = Shapes.rotateHorizontal(Block.box(0, 0, 0, 16, height, 2));
        return getShapeForEachState(state -> Direction.Plane.HORIZONTAL.stream().filter(side -> state.getValue(SIDES.get(side))).map(rails::get)
                .reduce(Shapes.empty(), Shapes::or));
    }

    private static BooleanProperty edge(BlockPlaceContext ctx) {
        Vec3 at = ctx.getClickLocation().subtract(Vec3.atCenterOf(ctx.getClickedPos()));
        return SIDES.get(Direction.Plane.HORIZONTAL.stream()
                .max(Comparator.comparingDouble(side -> at.x * side.getStepX() + at.z * side.getStepZ())).orElseThrow());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState there = ctx.getLevel().getBlockState(ctx.getClickedPos());
        return (there.is(this) ? there : defaultBlockState().setValue(PipeBlock.NORTH, false)).setValue(edge(ctx), true);
    }

    /** Another railing fits in as long as that edge is free. */
    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext ctx) {
        return !ctx.isSecondaryUseActive() && ctx.getItemInHand().is(asItem()) && !state.getValue(edge(ctx));
    }

    /** How many railings it took. */
    public static int count(BlockState state) {
        return (int) Direction.Plane.HORIZONTAL.stream().filter(side -> state.getValue(SIDES.get(side))).count();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return outlines.apply(state); }

    /** As high as a fence, so that nobody jumps over it. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return collisions.apply(state); }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState turned = state;
        for (Direction side : Direction.Plane.HORIZONTAL) turned = turned.setValue(SIDES.get(rotation.rotate(side)), state.getValue(SIDES.get(side)));
        return turned;
    }
}
