package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import com.kingcast25.sfactory.item.InlinePipeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/** Connects to other pipes and to everything that holds a fluid, from any mod. Two pipes side by side can also be kept apart. */
public class PipeBlock extends AbstractPipeBlock {

    public static final Map<Direction, BooleanProperty> SIDES = new EnumMap<>(Map.of(
            Direction.NORTH, BlockStateProperties.NORTH, Direction.SOUTH, BlockStateProperties.SOUTH,
            Direction.EAST, BlockStateProperties.EAST, Direction.WEST, BlockStateProperties.WEST,
            Direction.UP, BlockStateProperties.UP, Direction.DOWN, BlockStateProperties.DOWN));

    private static final VoxelShape CORE = Block.box(4, 4, 4, 12, 12, 12);
    private static final Map<Direction, VoxelShape> ARMS = new EnumMap<>(Map.of(
            Direction.NORTH, Block.box(4, 4, 0, 12, 12, 4), Direction.SOUTH, Block.box(4, 4, 12, 12, 12, 16),
            Direction.WEST, Block.box(0, 4, 4, 4, 12, 12), Direction.EAST, Block.box(12, 4, 4, 16, 12, 12),
            Direction.DOWN, Block.box(4, 0, 4, 12, 4, 12), Direction.UP, Block.box(4, 12, 4, 12, 16, 12)));

    public PipeBlock(BlockBehaviour.Properties props, int flow) {
        super(props, flow);
        BlockState state = defaultBlockState();
        for (BooleanProperty side : SIDES.values()) state = state.setValue(side, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        SIDES.values().forEach(builder::add);
    }

    @Override
    public boolean connects(BlockState state, Direction side) { return state.getValue(SIDES.get(side)); }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return joined(defaultBlockState(), ctx.getLevel(), ctx.getClickedPos());
    }

    /** Opens every side that has something to join. */
    public static BlockState joined(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction side : Direction.values()) state = state.setValue(SIDES.get(side), fits(level, pos.relative(side), side));
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side,
                                     BlockPos besidePos, BlockState beside, RandomSource random) {
        // two pipes are joined if both say so; a new pipe opens its sides, and the others follow
        // (asks the level because {@code beside} can be outdated when several pipes are placed at once)
        if (level.getBlockState(besidePos).getBlock() instanceof PipeBlock pipe) {
            return state.setValue(SIDES.get(side), pipe.connects(level.getBlockState(besidePos), side.getOpposite()));
        }
        return state.setValue(SIDES.get(side), fits(level, besidePos, side));
    }

    /** Whether the block at {@code beside}, on our side {@code side}, can be joined to a pipe. */
    public static boolean fits(LevelReader reader, BlockPos beside, Direction side) {
        BlockState state = reader.getBlockState(beside);
        if (state.getBlock() instanceof PipeBlock) return true;
        if (state.getBlock() instanceof AbstractPipeBlock pipe) return pipe.connects(state, side.getOpposite());
        return reader instanceof Level level && level.getCapability(Capabilities.Fluid.BLOCK, beside, side.getOpposite()) != null;
    }

    /** Sneaking and clicking with an empty hand joins two pipes or parts them, on the side that was clicked. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Vec3 at = hit.getLocation().subtract(Vec3.atCenterOf(pos));
        Direction side = Direction.getApproximateNearest(at.x, at.y, at.z);
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty() || !(level.getBlockState(pos.relative(side)).getBlock() instanceof PipeBlock)) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (!level.isClientSide()) level.setBlockAndUpdate(pos, state.cycle(SIDES.get(side)));
        return InteractionResult.SUCCESS;
    }

    /** A pump or valve can be put into an existing pipe. */
    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext ctx) {
        return !ctx.isSecondaryUseActive() && ctx.getItemInHand().getItem() instanceof InlinePipeItem;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        VoxelShape shape = CORE;
        for (Direction side : Direction.values()) if (connects(state, side)) shape = Shapes.or(shape, ARMS.get(side));
        return shape;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new PipeBlockEntity(pos, state); }
}
