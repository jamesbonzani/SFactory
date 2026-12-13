package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.LiftBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.item.PlacementRotation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Carries items straight up or down. Lifts on top of each other with the same direction work as one column:
 * items come in from a belt at the back of one end, and leave at the front of the other, towards FACING.
 * One lift keeps up with every belt, so there are no tiers.
 */
public class LiftBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Whether items go up. */
    public static final BooleanProperty UP = BooleanProperty.create("up");
    /** Whether this is the highest or lowest block of its column. */
    public static final BooleanProperty TOP = BooleanProperty.create("top"), BOTTOM = BooleanProperty.create("bottom");

    public LiftBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(UP, true).setValue(TOP, true).setValue(BOTTOM, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, UP, TOP, BOTTOM);
    }

    /** Whether belts bring items to this block of the column. */
    public static boolean isEntry(BlockState lift) { return lift.getValue(lift.getValue(UP) ? BOTTOM : TOP); }

    /** Whether items leave the column here. */
    public static boolean isExit(BlockState lift) { return lift.getValue(lift.getValue(UP) ? TOP : BOTTOM); }

    /** Whether {@code other}, right above or below {@code lift}, is part of the same column. */
    private static boolean joins(BlockState lift, BlockState other) {
        return other.getBlock() instanceof LiftBlock && other.getValue(FACING) == lift.getValue(FACING) && other.getValue(UP) == lift.getValue(UP);
    }

    public static BlockState fitted(LevelReader level, BlockPos pos, BlockState lift) {
        return lift.setValue(TOP, !joins(lift, level.getBlockState(pos.above())))
                .setValue(BOTTOM, !joins(lift, level.getBlockState(pos.below())));
    }

    /** The highest or lowest block of the column that {@code pos} is part of. */
    public static BlockPos end(LevelReader level, BlockPos pos, boolean top) {
        BlockState lift = level.getBlockState(pos);
        while (joins(lift, level.getBlockState(top ? pos.above() : pos.below()))) pos = top ? pos.above() : pos.below();
        return pos;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = PlacementRotation.facing(ctx);
        if (ctx.getPlayer() == null || PlacementRotation.chosen(ctx.getPlayer()) == null) {
            // line up with a splitter or merger beside it, the one that was clicked first
            Direction flow = BeltJunctionBlock.flowAt(ctx.getLevel(), ctx.getClickedPos(), ctx.getClickedFace().getOpposite());
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (flow == null) flow = BeltJunctionBlock.flowAt(ctx.getLevel(), ctx.getClickedPos(), side);
            }
            if (flow != null) facing = flow;
        }
        BlockState lift = defaultBlockState().setValue(FACING, facing);
        for (BlockPos next : new BlockPos[]{ctx.getClickedPos().below(), ctx.getClickedPos().above()}) {
            BlockState column = ctx.getLevel().getBlockState(next);
            if (column.getBlock() instanceof LiftBlock) {
                lift = lift.setValue(FACING, column.getValue(FACING)).setValue(UP, column.getValue(UP));
                break;
            }
        }
        return fitted(ctx.getLevel(), ctx.getClickedPos(), lift);
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                  BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return fitted(level, pos, super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random));
    }

    /** An empty hand makes the whole column run the other way. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS; // let the held block be placed
        if (!level.isClientSide()) {
            boolean up = !state.getValue(UP);
            BlockPos bottom = end(level, pos, false), top = end(level, pos, true);
            for (BlockPos part : BlockPos.betweenClosed(bottom, top)) {
                // no shape updates until the whole column has turned, or it would fall apart
                level.setBlock(part, level.getBlockState(part).setValue(UP, up), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            for (BlockPos end : new BlockPos[]{bottom, top}) level.setBlockAndUpdate(end, fitted(level, end, level.getBlockState(end)));
            player.sendOverlayMessage(Component.literal("Lift goes " + (up ? "up" : "down")));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new LiftBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.CONVEYOR_LIFT.get(), LiftBlockEntity::tick);
    }
}
