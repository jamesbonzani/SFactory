package com.kingcast25.sfactory.block.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** What a formed machine's model fills, so you can stand on its low parts and walk where it has none. */
public final class MachineShapes {

    /** Per machine: a shape for each facing and cell, also mirrored, made when first asked for. */
    private static final Map<String, VoxelShape[]> CACHE = new ConcurrentHashMap<>();

    /** The shape at {@code pos} of the machine whose controller is at {@code controller}, or a full block if that is unknown. */
    public static VoxelShape at(BlockGetter level, BlockPos controller, BlockPos pos) {
        BlockState state = level.getBlockState(controller);
        if (!(state.getBlock() instanceof AbstractMultiblockControllerBlock block)) return Shapes.block();
        long[] cells = MachineVoxels.CELLS.get(block.getTemplate().name());
        if (cells == null) return Shapes.block();
        Direction facing = state.getValue(AbstractMultiblockControllerBlock.FACING), right = facing.getClockWise(), back = facing.getOpposite();
        int dx = pos.getX() - controller.getX(), dy = pos.getY() - controller.getY(), dz = pos.getZ() - controller.getZ();
        // where the block is in the model, which faces north
        int x = dx * right.getStepX() + dz * right.getStepZ(), z = dx * back.getStepX() + dz * back.getStepZ();
        boolean mirrored = state.getValue(AbstractMultiblockControllerBlock.MIRRORED);
        if (mirrored) x = -x;
        if (Math.abs(x) > 1 || Math.abs(dy) > 1 || Math.abs(z) > 1) return Shapes.block();
        long bits = cells[(x + 1) * 9 + (dy + 1) * 3 + z + 1];
        VoxelShape[] shapes = CACHE.computeIfAbsent(block.getTemplate().name(), k -> new VoxelShape[8 * 27]);
        int i = (facing.get2DDataValue() + (mirrored ? 4 : 0)) * 27 + (x + 1) * 9 + (dy + 1) * 3 + z + 1;
        if (shapes[i] == null) shapes[i] = Shapes.rotateHorizontal(shape(bits, mirrored)).get(facing);
        return shapes[i];
    }

    private static VoxelShape shape(long bits, boolean mirrored) {
        VoxelShape shape = Shapes.empty();
        for (int i = 0; i < 64; i++) {
            int x = (mirrored ? 3 - i % 4 : i % 4) * 4;
            if ((bits >>> i & 1) != 0) shape = Shapes.or(shape, Block.box(x, i / 4 % 4 * 4, i / 16 * 4, x + 4, i / 4 % 4 * 4 + 4, i / 16 * 4 + 4));
        }
        return shape.optimize();
    }
}
