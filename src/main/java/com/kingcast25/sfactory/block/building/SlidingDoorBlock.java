package com.kingcast25.sfactory.block.building;

import com.kingcast25.sfactory.block.entity.SlidingDoorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/**
 * A door that slides into the wall on its hinge side. It opens by hand and with redstone.
 * For {@link #SLIDE} ticks after it opens or closes it is {@link #MOVING}: its model is empty and SlidingDoorRenderer draws it sliding.
 */
public class SlidingDoorBlock extends DoorBlock implements EntityBlock {

    public static final BooleanProperty MOVING = BooleanProperty.create("moving");
    public static final int SLIDE = 6;
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    /** Closed, and what stays visible of an open one with its hinge on the left or right, for a door that was placed facing north. */
    private static final Map<Direction, VoxelShape> CLOSED = Shapes.rotateHorizontal(Block.box(0, 0, 13, 16, 16, 16)),
            OPEN_LEFT = Shapes.rotateHorizontal(Block.box(0, 0, 13, 2, 16, 16)), OPEN_RIGHT = Shapes.rotateHorizontal(Block.box(14, 0, 13, 16, 16, 16));

    public SlidingDoorBlock(BlockBehaviour.Properties props) {
        super(BlockSetType.COPPER, props);
        registerDefaultState(defaultBlockState().setValue(MOVING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MOVING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return (!state.getValue(OPEN) ? CLOSED : state.getValue(HINGE) == DoorHingeSide.LEFT ? OPEN_LEFT : OPEN_RIGHT).get(state.getValue(FACING));
    }

    /** However it opened or closed, both halves start moving. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean movedByPiston) {
        super.onPlace(state, level, pos, old, movedByPiston);
        if (!old.is(this) || old.getValue(OPEN) == state.getValue(OPEN) || state.getValue(MOVING)) return;
        setMoving(level, pos, state, true);
        level.scheduleTick(pos, this, SLIDE);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(MOVING)) setMoving(level, pos, state, false);
    }

    private void setMoving(Level level, BlockPos pos, BlockState state, boolean moving) {
        level.setBlock(pos, state.setValue(MOVING, moving), QUIET);
        BlockPos other = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
        BlockState half = level.getBlockState(other);
        if (half.is(this)) level.setBlock(other, state.setValue(HALF, half.getValue(HALF)).setValue(MOVING, moving), QUIET);
    }

    /** A door copies the other half's state; each half keeps its own MOVING, which {@link #setMoving} sets on both. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        BlockState updated = super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbour, random);
        return updated.is(this) ? updated.setValue(MOVING, state.getValue(MOVING)) : updated;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new SlidingDoorBlockEntity(pos, state); }
}
