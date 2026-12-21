package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * A power pole that hangs on a wall or ceiling, or, if it goes {@link #through}, takes the place of a wall block with a socket on both sides.
 * It faces the block it hangs on.
 */
public class PowerConnectorBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateAll(Block.box(4, 4, 0, 12, 12, 7));

    public final int maxWires, capacity;
    public final boolean through;

    public PowerConnectorBlock(BlockBehaviour.Properties props, int maxWires, int capacity, boolean through) {
        super(props);
        this.maxWires = maxWires;
        this.capacity = capacity;
        this.through = through;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    /** Where wires end: the tip of the socket, or for one that goes through, the socket on the side of {@code other}. */
    public static Vec3 anchor(BlockState state, BlockPos pos, Vec3 other) {
        Direction facing = state.getValue(FACING);
        Vec3 centre = Vec3.atCenterOf(pos);
        if (!((PowerConnectorBlock) state.getBlock()).through) return centre.relative(facing, 1 / 16.0);
        boolean front = other.subtract(centre).dot(Vec3.atLowerCornerOf(facing.getUnitVec3i())) > 0;
        return centre.relative(front ? facing : facing.getOpposite(), 7.5 / 16);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) { return defaultBlockState().setValue(FACING, ctx.getClickedFace().getOpposite()); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return through ? Shapes.block() : SHAPES.get(state.getValue(FACING));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new PowerPoleBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.POWER_POLE.get(), PowerPoleBlockEntity::serverTick);
    }

    /** Like a power pole. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof PowerPoleBlockEntity pole) pole.sendOverview(server, true);
        return InteractionResult.SUCCESS;
    }
}
