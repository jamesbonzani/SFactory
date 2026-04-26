package com.kingcast25.satisfactorycraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

/**
 * Pump block — inline pipe segment that provides 8 blocks of uphill head (credit-based BFS).
 * Connects to adjacent PipeBlocks, PumpBlocks, FluidExtractorBlocks, and CoalGeneratorBlocks.
 */
public class PumpBlock extends Block {

    public static final MapCodec<PumpBlock> CODEC = simpleCodec(PumpBlock::new);

    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty EAST  = BooleanProperty.create("east");
    public static final BooleanProperty WEST  = BooleanProperty.create("west");
    public static final BooleanProperty UP    = BooleanProperty.create("up");
    public static final BooleanProperty DOWN  = BooleanProperty.create("down");

    public PumpBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(defaultBlockState()
                .setValue(NORTH, false).setValue(SOUTH, false)
                .setValue(EAST,  false).setValue(WEST,  false)
                .setValue(UP,    false).setValue(DOWN,  false));
    }

    @Override
    protected MapCodec<PumpBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST, UP, DOWN);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        LevelReader level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        return defaultBlockState()
                .setValue(NORTH, canConnect(level.getBlockState(pos.relative(Direction.NORTH))))
                .setValue(SOUTH, canConnect(level.getBlockState(pos.relative(Direction.SOUTH))))
                .setValue(EAST,  canConnect(level.getBlockState(pos.relative(Direction.EAST))))
                .setValue(WEST,  canConnect(level.getBlockState(pos.relative(Direction.WEST))))
                .setValue(UP,    canConnect(level.getBlockState(pos.relative(Direction.UP))))
                .setValue(DOWN,  canConnect(level.getBlockState(pos.relative(Direction.DOWN))));
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader levelReader, ScheduledTickAccess tickAccess,
                                  BlockPos pos, Direction direction, BlockPos neighborPos,
                                  BlockState neighborState, RandomSource random) {
        return state.setValue(directionProperty(direction), canConnect(neighborState));
    }

    private static BooleanProperty directionProperty(Direction dir) {
        return switch (dir) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST  -> EAST;
            case WEST  -> WEST;
            case UP    -> UP;
            case DOWN  -> DOWN;
        };
    }

    private boolean canConnect(BlockState neighbourState) {
        Block neighbour = neighbourState.getBlock();
        return neighbour instanceof PipeBlock
                || neighbour instanceof PumpBlock
                || neighbour instanceof FluidExtractorBlock
                || neighbour instanceof CoalGeneratorBlock;
    }
}
