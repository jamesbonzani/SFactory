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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Rotation;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Carries items straight up or down. Lifts on top of each other with the same direction work as one column, of up to
 * {@link #MAX_HEIGHT} blocks: items come in at the side IN of one end and leave at the side FACING of the other.
 * Each end turns towards the belt that feeds it or takes from it. The column moves as fast as the belt that feeds it ({@link #SPEED}).
 * A column costs its two ends: the blocks between come free, and breaking any block breaks all of it.
 */
public class LiftBlock extends BaseEntityBlock {

    /** Where items leave, at the exit. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** The side items come in from, at the entry. */
    public static final EnumProperty<Direction> IN = EnumProperty.create("in", Direction.class, Direction.Plane.HORIZONTAL);
    /** The Mk. of the belt that feeds the column. */
    public static final IntegerProperty SPEED = IntegerProperty.create("speed", 1, ConveyorBlock.Tier.values().length);
    public static final int MAX_HEIGHT = 16;
    /** Whether items go up. */
    public static final BooleanProperty UP = BooleanProperty.create("up");
    /** Whether this is the highest or lowest block of its column. */
    public static final BooleanProperty TOP = BooleanProperty.create("top"), BOTTOM = BooleanProperty.create("bottom");

    public LiftBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(IN, Direction.SOUTH)
                .setValue(SPEED, ConveyorBlock.Tier.values().length).setValue(UP, true).setValue(TOP, true).setValue(BOTTOM, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, IN, SPEED, UP, TOP, BOTTOM);
    }

    /** Whether belts bring items to this block of the column. */
    public static boolean isEntry(BlockState lift) { return lift.getValue(lift.getValue(UP) ? BOTTOM : TOP); }

    /** Whether items leave the column here. */
    public static boolean isExit(BlockState lift) { return lift.getValue(lift.getValue(UP) ? TOP : BOTTOM); }

    /** Whether this block is the top or bottom of its column, and so costs a lift. */
    public static boolean isEnd(BlockState lift) { return lift.getValue(TOP) || lift.getValue(BOTTOM); }

    /** Whether {@code other}, right above or below {@code lift}, is part of the same column. */
    public static boolean joins(BlockState lift, BlockState other) {
        return other.getBlock() instanceof LiftBlock && other.getValue(UP) == lift.getValue(UP);
    }

    /** The lift with its ends, sides and speed fitted to its column and the belts around it. */
    public static BlockState fitted(LevelReader level, BlockPos pos, BlockState lift) {
        lift = lift.setValue(TOP, !joins(lift, level.getBlockState(pos.above())))
                .setValue(BOTTOM, !joins(lift, level.getBlockState(pos.below())));
        boolean entry = isEntry(lift), exit = isExit(lift);
        if (exit) {
            Direction out = side(level, pos, lift.getValue(FACING), entry ? lift.getValue(IN) : null, false);
            if (out != null) lift = lift.setValue(FACING, out);
        }
        if (entry) {
            Direction in = side(level, pos, lift.getValue(IN), exit ? lift.getValue(FACING) : null, true);
            if (in != null) lift = lift.setValue(IN, in);
            if (lift.getValue(IN) == lift.getValue(FACING) && exit) lift = lift.setValue(IN, lift.getValue(FACING).getOpposite());
            ConveyorBlock.Tier tier = beltTier(level.getBlockState(pos.relative(lift.getValue(IN))));
            if (tier == null && exit) tier = beltTier(level.getBlockState(pos.relative(lift.getValue(FACING))));
            if (tier != null) lift = lift.setValue(SPEED, tier.ordinal() + 1);
        } else {
            BlockState before = level.getBlockState(lift.getValue(UP) ? pos.below() : pos.above());
            if (joins(lift, before)) lift = lift.setValue(SPEED, before.getValue(SPEED));
        }
        return lift;
    }

    private static ConveyorBlock.@Nullable Tier beltTier(BlockState state) {
        return state.getBlock() instanceof ConveyorBlock belt ? belt.tier(state) : null;
    }

    /**
     * The side where something puts items in ({@code in}) or takes them out: {@code current} while it still fits,
     * else the first side that does, never {@code not}. Null if none does.
     */
    private static @Nullable Direction side(LevelReader level, BlockPos pos, Direction current, @Nullable Direction not, boolean in) {
        if (in ? feeds(level, pos, current) : takes(level, pos, current)) return current;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (side != not && (in ? feeds(level, pos, side) : takes(level, pos, side))) return side;
        }
        return null;
    }

    /** Whether the belt, junction, machine port or lift on {@code side} puts items into this block. */
    private static boolean feeds(LevelReader level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos.relative(side));
        if (state.getBlock() instanceof ConveyorBlock) return state.getValue(ConveyorBlock.FACING) == side.getOpposite();
        if (state.getBlock() instanceof LiftBlock) return isExit(state) && state.getValue(FACING) == side.getOpposite();
        if (state.getBlock() instanceof BeltJunctionBlock junction) return junction.isOutput(state.getValue(BeltJunctionBlock.FACING), side.getOpposite());
        return state.getBlock() instanceof MachineFrameBlock && state.getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.OUTPUT;
    }

    /** Whether the belt, junction, machine port or lift on {@code side} would take items from this block. */
    private static boolean takes(LevelReader level, BlockPos pos, Direction side) {
        BlockPos at = pos.relative(side);
        BlockState state = level.getBlockState(at);
        if (state.getBlock() instanceof ConveyorBlock) return ConveyorBlock.couldTakeFrom(level, at, state, side.getOpposite());
        if (state.getBlock() instanceof LiftBlock) return isEntry(state) && state.getValue(IN) == side.getOpposite();
        if (state.getBlock() instanceof BeltJunctionBlock junction) return !junction.isOutput(state.getValue(BeltJunctionBlock.FACING), side.getOpposite());
        return state.getBlock() instanceof MachineFrameBlock && (state.getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.INPUT
                || state.getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.INPUT2);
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
        BlockState lift = defaultBlockState().setValue(FACING, facing).setValue(IN, facing.getOpposite());
        for (BlockPos next : new BlockPos[]{ctx.getClickedPos().below(), ctx.getClickedPos().above()}) {
            BlockState column = ctx.getLevel().getBlockState(next);
            if (column.getBlock() instanceof LiftBlock) {
                lift = lift.setValue(FACING, column.getValue(FACING)).setValue(IN, column.getValue(IN)).setValue(UP, column.getValue(UP));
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

    /** An empty hand makes the whole column run the other way; sneaking, it turns the clicked end. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS; // let the held block be placed
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player.isSecondaryUseActive()) {
            if (!isEnd(state)) return InteractionResult.PASS;
            boolean exit = isExit(state);
            EnumProperty<Direction> turned = exit ? FACING : IN;
            Direction side = state.getValue(turned).getClockWise();
            if (exit && isEntry(state) && side == state.getValue(IN)) side = side.getClockWise();
            level.setBlockAndUpdate(pos, state.setValue(turned, side));
            player.sendOverlayMessage(Component.literal((exit ? "Items leave " : "Items come in ") + side.getName()));
            return InteractionResult.SUCCESS;
        }
        boolean up = !state.getValue(UP);
        BlockPos bottom = end(level, pos, false), top = end(level, pos, true);
        for (BlockPos part : BlockPos.betweenClosed(bottom, top)) {
            // no shape updates until the whole column has turned, or it would fall apart. Entry and exit trade places, so their sides do too
            BlockState old = level.getBlockState(part);
            level.setBlock(part, old.setValue(UP, up).setValue(IN, old.getValue(FACING)).setValue(FACING, old.getValue(IN)),
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        for (BlockPos end : new BlockPos[]{bottom, top}) level.setBlockAndUpdate(end, fitted(level, end, level.getBlockState(end)));
        player.sendOverlayMessage(Component.literal("Lift goes " + (up ? "up" : "down")));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING))).setValue(IN, rotation.rotate(state.getValue(IN)));
    }

    /** Set while a column is being broken, so that its blocks don't break it again. */
    private static boolean breakingColumn;
    /** Whether the player who breaks it gets nothing, as in creative mode. */
    private static boolean noDrops;

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        noDrops = player.preventsBlockDrops();
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** The rest of the column breaks too. Only its two ends drop a lift: the one broken here by its loot table, the other here. */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        boolean drops = !noDrops;
        noDrops = false;
        if (breakingColumn) return;
        List<BlockPos> rest = new ArrayList<>();
        for (Direction way : new Direction[]{Direction.UP, Direction.DOWN}) {
            for (BlockPos part = pos.relative(way); joins(state, level.getBlockState(part)) && rest.size() < 4 * MAX_HEIGHT; part = part.relative(way)) rest.add(part);
        }
        List<BlockPos> ends = rest.stream().filter(part -> isEnd(level.getBlockState(part))).toList();
        breakingColumn = true;
        try {
            for (BlockPos part : rest) if (!ends.contains(part)) level.destroyBlock(part, false);
            for (BlockPos part : ends) level.destroyBlock(part, drops);
        } finally {
            breakingColumn = false;
        }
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
