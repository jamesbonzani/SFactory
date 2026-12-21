package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.BeltMeterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/** A belt under a gate that shows on its sides how many items passed in the last minute. Placed like a belt wall, but a Mk.1 belt on its own. */
public class BeltMeterBlock extends BeltWallBlock {

    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(Block.box(4, 0, 0, 12, 5, 16),
            Block.box(0, 0, 4, 3, 14, 12), Block.box(13, 0, 4, 16, 14, 12), Block.box(3, 12, 4, 13, 14, 12)));

    public BeltMeterBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(MK, 1));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new BeltMeterBlockEntity(pos, state); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPES.get(state.getValue(FACING)); }
}
