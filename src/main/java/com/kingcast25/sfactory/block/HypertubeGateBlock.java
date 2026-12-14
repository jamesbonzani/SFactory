package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.HypertubeGateBlockEntity;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** A frame two blocks high. Whoever steps into it is shot out of the front of the gate it is linked to. */
public class HypertubeGateBlock extends LinkBlock {

    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    /** Ticks. It starts over while the player is in a gate, so that they have to step out of it first. */
    public static final int COOLDOWN = 10;

    private static final VoxelShape POSTS = Shapes.or(box(0, 0, 4, 2, 16, 12), box(14, 0, 4, 16, 16, 12));
    private static final Map<Direction, VoxelShape> LOWER = Shapes.rotateHorizontal(POSTS),
            UPPER = Shapes.rotateHorizontal(Shapes.or(POSTS, box(0, 14, 4, 16, 16, 12))), OUTLINE = Shapes.rotateHorizontal(box(0, 0, 4, 16, 16, 12));

    public HypertubeGateBlock(BlockBehaviour.Properties props) {
        super(props, HypertubeGateBlockEntity::new);
        registerDefaultState(defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, HALF); }

    private static boolean isUpper(BlockState state) { return state.getValue(HALF) == DoubleBlockHalf.UPPER; }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return OUTLINE.get(state.getValue(FACING)); }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return (isUpper(state) ? UPPER : LOWER).get(state.getValue(FACING));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos above = ctx.getClickedPos().above();
        return ctx.getLevel().isInsideBuildHeight(above.getY()) && ctx.getLevel().getBlockState(above).canBeReplaced(ctx) ? super.getStateForPlacement(ctx) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        if (isUpper(state)) return;
        level.setBlockAndUpdate(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER));
        super.setPlacedBy(level, pos, state, by, stack);
    }

    /** One half goes with the other. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighbor, RandomSource random) {
        if (direction == state.getValue(HALF).getDirectionToOther() && !(neighbor.is(this) && neighbor.getValue(HALF) != state.getValue(HALF))) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return isUpper(state) ? null : super.newBlockEntity(pos, state); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return super.useWithoutItem(state, level, isUpper(state) ? pos.below() : pos, player, hit);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean isPrecise) {
        if (isUpper(state) || !(entity instanceof ServerPlayer player) || player.isSpectator()) return;
        Direction.Axis through = state.getValue(FACING).getAxis();
        if (Math.abs(player.position().get(through) - Vec3.atCenterOf(pos).get(through)) > 0.3) return; // only past the middle
        if (!player.isOnPortalCooldown() && level.getBlockEntity(pos) instanceof HypertubeGateBlockEntity gate) gate.send(player);
        player.setPortalCooldown(COOLDOWN);
    }
}
