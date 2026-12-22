package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.DisplayBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A screen on a wall that lists every meter its Data Cables reach. It faces the wall. Displays side by side on one wall
 * make one screen of up to 3 by 3, drawn by its top left display.
 */
public class DisplayBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Block.box(0, 0, 0, 16, 16, 2));

    public DisplayBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

    /** Against the wall that was clicked, or else the way the player looks. */
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction clicked = ctx.getClickedFace();
        return defaultBlockState().setValue(FACING, clicked.getAxis().isHorizontal() ? clicked.getOpposite() : ctx.getHorizontalDirection());
    }

    /** The most displays a screen has across or down. */
    public static final int MOST = 3;

    private static boolean same(BlockGetter level, BlockPos pos, Direction facing) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof DisplayBlock && state.getValue(FACING) == facing;
    }

    /** The top left display of the screen that the display at {@code pos} belongs to. */
    public static BlockPos origin(BlockGetter level, BlockPos pos) {
        Direction facing = level.getBlockState(pos).getValue(FACING), left = facing.getCounterClockWise();
        BlockPos origin = pos;
        for (int i = 1; i < MOST && same(level, origin.relative(left), facing); i++) origin = origin.relative(left);
        for (int i = 1; i < MOST && same(level, origin.above(), facing); i++) origin = origin.above();
        return origin;
    }

    /** Every display of the screen whose top left display is at {@code origin}, row by row; the first row says how wide it is. */
    public static List<List<BlockPos>> screen(BlockGetter level, BlockPos origin) {
        Direction facing = level.getBlockState(origin).getValue(FACING), right = facing.getClockWise();
        int wide = 1;
        while (wide < MOST && same(level, origin.relative(right, wide), facing)) wide++;
        List<List<BlockPos>> rows = new ArrayList<>();
        for (int down = 0; down < MOST; down++) {
            List<BlockPos> row = new ArrayList<>();
            for (int i = 0; i < wide; i++) row.add(origin.below(down).relative(right, i));
            if (!row.stream().allMatch(pos -> same(level, pos, facing))) break;
            rows.add(row);
        }
        return rows;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPES.get(state.getValue(FACING)); }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new DisplayBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.DISPLAY.get(), DisplayBlockEntity::serverTick);
    }
}
