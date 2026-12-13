package com.kingcast25.sfactory.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A pump or valve. Fluid goes through it in one direction only; sneaking and clicking it with an empty hand turns it around. */
public abstract class InlinePipeBlock extends AbstractPipeBlock {

    /** The way the fluid goes. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

    private static final VoxelShape SHAPE = Block.box(2, 2, 2, 14, 14, 14);

    protected InlinePipeBlock(BlockBehaviour.Properties props, int flow) {
        super(props, flow);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

    @Override
    public boolean connects(BlockState state, Direction side) { return side.getAxis() == state.getValue(FACING).getAxis(); }

    @Override
    public boolean takes(BlockState state, Direction moving) { return moving == state.getValue(FACING); }

    @Override
    public boolean lets(BlockState state, Direction side) { return side == state.getValue(FACING); }

    /** In an existing pipe it goes along that pipe; otherwise away from the block that was clicked. Either way, as the player looks. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState replaced = ctx.getLevel().getBlockState(ctx.getClickedPos());
        if (replaced.getBlock() instanceof PipeBlock pipe) {
            for (Direction look : ctx.getNearestLookingDirections()) {
                if (pipe.connects(replaced, look) || pipe.connects(replaced, look.getOpposite())) return defaultBlockState().setValue(FACING, look);
            }
        }
        return defaultBlockState().setValue(FACING, ctx.getClickedFace());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) return super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide()) level.setBlockAndUpdate(pos, state.setValue(FACING, state.getValue(FACING).getOpposite()));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPE; }
}
