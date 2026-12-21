package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.item.PlacementRotation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * What the Splitter and Merger share. When placed, it turns to fit the belts around it.
 * Clicking it with an empty hand rotates it.
 */
public abstract class BeltJunctionBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    protected BeltJunctionBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** Whether items leave on this side when facing {@code facing}; they enter on all other sides. */
    public abstract boolean isOutput(Direction facing, Direction side);

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction chosen = ctx.getPlayer() != null ? PlacementRotation.chosen(ctx.getPlayer()) : null;
        if (chosen != null) return defaultBlockState().setValue(FACING, chosen);
        BlockState replaced = ctx.getLevel().getBlockState(ctx.getClickedPos());
        Direction preferred = replaced.getBlock() instanceof ConveyorBlock
                ? replaced.getValue(ConveyorBlock.FACING) : ctx.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, fitToBelts(ctx.getLevel(), ctx.getClickedPos(), preferred));
    }

    /** Which way items go through {@code pos} if its neighbour on {@code side} is a splitter or merger, otherwise null. */
    public static @Nullable Direction flowAt(LevelReader level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos.relative(side));
        if (!side.getAxis().isHorizontal() || !(state.getBlock() instanceof BeltJunctionBlock junction)) return null;
        return junction.isOutput(state.getValue(FACING), side.getOpposite()) ? side.getOpposite() : side;
    }

    /** The direction that suits most neighbouring belts and lifts; {@code preferred} if several do equally well. */
    private Direction fitToBelts(LevelReader level, BlockPos pos, Direction preferred) {
        Direction best = preferred;
        int bestScore = Integer.MIN_VALUE;
        for (Direction facing : new Direction[]{preferred, preferred.getOpposite(),
                preferred.getClockWise(), preferred.getCounterClockWise()}) {
            int score = 0;
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockState belt = level.getBlockState(pos.relative(side));
                if (belt.getBlock() instanceof MachineFrameBlock) { // a machine's belt port: out of it into this, or the other way
                    MachineFrameBlock.PortType port = belt.getValue(MachineFrameBlock.PORT_TYPE);
                    boolean in = port == MachineFrameBlock.PortType.INPUT || port == MachineFrameBlock.PortType.INPUT2;
                    if (in || port == MachineFrameBlock.PortType.OUTPUT) score += in == isOutput(facing, side) ? 1 : -1;
                    continue;
                }
                if (belt.getBlock() instanceof LiftBlock) {
                    boolean away = LiftBlock.isEntry(belt) && belt.getValue(LiftBlock.IN) == side.getOpposite();
                    boolean towards = LiftBlock.isExit(belt) && belt.getValue(LiftBlock.FACING) == side.getOpposite();
                    if (away != towards) score += away == isOutput(facing, side) ? 1 : -1;
                    continue;
                }
                if (!(belt.getBlock() instanceof ConveyorBlock)) continue;
                Direction flow = belt.getValue(BlockStateProperties.HORIZONTAL_FACING);
                if (flow.getAxis() != side.getAxis()) continue; // only passing by
                score += (flow == side) == isOutput(facing, side) ? 1 : -1;
            }
            if (score > bestScore) {
                bestScore = score;
                best = facing;
            }
        }
        return best;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) level.setBlockAndUpdate(pos, state.setValue(FACING, state.getValue(FACING).getClockWise()));
        return InteractionResult.SUCCESS;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
}
