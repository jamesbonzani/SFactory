package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.SFactoryClient;
import com.kingcast25.sfactory.block.entity.LauncherBlockEntity;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.item.PlacementRotation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Throws whoever stands on it for a second. Its lamp is on while it could. */
public class LauncherBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** In sixteenths of a block. */
    public static final int HEIGHT = 8;
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, HEIGHT, 16);

    /** The furthest it throws, in blocks. */
    public final int range;
    /** FE for each block of the way. */
    public final int powerPerBlock;
    /** Whether it throws to any place, not only straight ahead and to a Catcher. */
    public final boolean free;

    public LauncherBlock(BlockBehaviour.Properties props, int range, int powerPerBlock, boolean free) {
        super(props);
        this.range = range;
        this.powerPerBlock = powerPerBlock;
        this.free = free;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(Running.LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, Running.LIT); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) { return defaultBlockState().setValue(FACING, PlacementRotation.facing(ctx)); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPE; }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new LauncherBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.LAUNCHER.get(), LauncherBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) SFactoryClient.openLauncher(pos);
        return InteractionResult.SUCCESS;
    }
}
