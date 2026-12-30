package com.kingcast25.sfactory.world;

import com.kingcast25.sfactory.block.DisplayBlock;
import com.kingcast25.sfactory.block.PowerConnectorBlock;
import com.kingcast25.sfactory.block.PowerInterfaceBlock;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.ResearchBenchBlock;
import com.kingcast25.sfactory.item.WireItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** How a wire hangs between its two ends, for drawing it and for riding along it. */
public record Wire(Vec3 a, Vec3 b, double sag) {

    private static final double SAG_FACTOR = 0.15;
    /** So that long wires stay off the ground. */
    private static final double MOST_SAG = 1.5;

    /** The wire between two blocks. */
    public static Wire between(Level level, BlockPos a, BlockPos b) {
        return of(anchor(level, a, Vec3.atCenterOf(b)), anchor(level, b, Vec3.atCenterOf(a)), WireItem.isTowerLine(level, a, b));
    }

    /** A wire between towers, as it is long, sags less for its length. */
    public static Wire of(Vec3 a, Vec3 b, boolean high) {
        return new Wire(a, b, Math.min(MOST_SAG, b.subtract(a).horizontalDistance() * (high ? SAG_FACTOR / 2.5 : SAG_FACTOR)));
    }

    public double length() { return a.distanceTo(b); }

    /** From {@code a} at 0 to {@code b} at 1. */
    public Vec3 at(double t) { return a.lerp(b, t).subtract(0, sag * Math.sin(Math.PI * t), 0); }

    /** Where a wire to {@code other} touches a block: the top of a pole, a connector's socket, or the top centre of anything else. */
    public static Vec3 anchor(Level level, BlockPos pos, Vec3 other) {
        if (level.getBlockState(pos).getBlock() instanceof PowerConnectorBlock) return PowerConnectorBlock.anchor(level.getBlockState(pos), pos, other);
        if (level.getBlockState(pos).getBlock() instanceof DisplayBlock) { // the top of the screen
            return Vec3.atLowerCornerWithOffset(pos, 0.5, 1, 0.5).relative(level.getBlockState(pos).getValue(DisplayBlock.FACING), 7.0 / 16);
        }
        if (level.getBlockState(pos).getBlock() instanceof PowerPoleBlock pole) return Vec3.atLowerCornerWithOffset(pos, 0.5, pole.towerRange > 0 ? 3.5 : 3, 0.5);
        if (level.getBlockState(pos).getBlock() instanceof PowerInterfaceBlock) {
            return Vec3.atCenterOf(pos).relative(level.getBlockState(pos).getValue(PowerInterfaceBlock.FACING), -3.5 / 16);
        }
        if (level.getBlockState(pos).getBlock() instanceof ResearchBenchBlock) { // the socket behind its screen
            return Vec3.atLowerCornerWithOffset(pos, 0.5, 14.5 / 16, 0.5).relative(level.getBlockState(pos).getValue(ResearchBenchBlock.FACING), -6.0 / 16);
        }
        VoxelShape shape = level.getBlockState(pos).getShape(level, pos);
        return Vec3.atLowerCornerWithOffset(pos, 0.5, shape.isEmpty() ? 1 : shape.max(Direction.Axis.Y), 0.5);
    }
}
