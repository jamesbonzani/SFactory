package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.ConveyorBlockEntity;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ConveyorBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction>      FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<ConveyorShape>  SHAPE  = EnumProperty.create("shape", ConveyorShape.class);

    private static final VoxelShape SHAPE_FLAT  = box(0, 0, 0, 16,  4, 16);
    private static final VoxelShape SHAPE_SLOPE = box(0, 0, 0, 16, 16, 16);

    public enum Tier {
        MK1(1.0f / 20),  // 60 items/min
        MK2(1.0f / 10);  // 120 items/min
        public final float speed;
        Tier(float speed) { this.speed = speed; }
    }

    public static final MapCodec<ConveyorBlock> MK1_CODEC = simpleCodec(p -> new ConveyorBlock(p, Tier.MK1));
    public static final MapCodec<ConveyorBlock> MK2_CODEC = simpleCodec(p -> new ConveyorBlock(p, Tier.MK2));

    public final Tier tier;

    public ConveyorBlock(BlockBehaviour.Properties props, Tier tier) {
        super(props);
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SHAPE, ConveyorShape.STRAIGHT));
    }

    @Override
    protected MapCodec<ConveyorBlock> codec() {
        return tier == Tier.MK1 ? MK1_CODEC : MK2_CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHAPE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        ConveyorShape shape = determineShape(ctx.getLevel(), ctx.getClickedPos(), facing);
        return this.defaultBlockState().setValue(FACING, facing).setValue(SHAPE, shape);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos,
                                Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (level.isClientSide()) return;
        Direction facing = state.getValue(FACING);
        ConveyorShape newShape = determineShape(level, pos, facing);
        if (newShape != state.getValue(SHAPE)) {
            level.setBlockAndUpdate(pos, state.setValue(SHAPE, newShape));
        }
    }

    // -------------------------------------------------------------------------
    // Shape auto-detection
    // -------------------------------------------------------------------------

    private static ConveyorShape determineShape(LevelReader level, BlockPos pos, Direction facing) {
        // --- Corner detection (priority over slope) ---
        BlockState left = level.getBlockState(pos.relative(facing.getCounterClockWise()));
        if (left.getBlock() instanceof ConveyorBlock && left.getValue(FACING) == facing.getClockWise()) {
            return ConveyorShape.CORNER_LEFT;
        }
        BlockState right = level.getBlockState(pos.relative(facing.getClockWise()));
        if (right.getBlock() instanceof ConveyorBlock && right.getValue(FACING) == facing.getCounterClockWise()) {
            return ConveyorShape.CORNER_RIGHT;
        }

        // --- Slope detection (only when the direct-front slot is free) ---
        BlockState frontSame = level.getBlockState(pos.relative(facing));
        if (!(frontSame.getBlock() instanceof ConveyorBlock)) {
            BlockState frontUp = level.getBlockState(pos.relative(facing).above());
            if (frontUp.getBlock() instanceof ConveyorBlock && frontUp.getValue(FACING) == facing) {
                return ConveyorShape.ASCENDING;
            }
            BlockState frontDown = level.getBlockState(pos.relative(facing).below());
            if (frontDown.getBlock() instanceof ConveyorBlock && frontDown.getValue(FACING) == facing) {
                return ConveyorShape.DESCENDING;
            }
        }

        return ConveyorShape.STRAIGHT;
    }

    // -------------------------------------------------------------------------
    // Collision shape
    // -------------------------------------------------------------------------

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        ConveyorShape shape = state.getValue(SHAPE);
        return (shape == ConveyorShape.ASCENDING || shape == ConveyorShape.DESCENDING)
                ? SHAPE_SLOPE : SHAPE_FLAT;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // -------------------------------------------------------------------------
    // Block entity
    // -------------------------------------------------------------------------

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ConveyorBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return createTickerHelper(type, ModBlockEntities.CONVEYOR.get(), ConveyorBlockEntity::clientTick);
        }
        return createTickerHelper(type, ModBlockEntities.CONVEYOR.get(), ConveyorBlockEntity::serverTick);
    }
}
