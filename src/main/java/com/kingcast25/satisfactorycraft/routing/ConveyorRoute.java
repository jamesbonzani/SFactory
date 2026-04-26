package com.kingcast25.satisfactorycraft.routing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.List;

/**
 * The result of an A* conveyor route: an ordered list of belt positions and their facings.
 * Position 0 is the first belt (at startPos), position length-1 is the last belt (at endPos).
 */
public record ConveyorRoute(List<BlockPos> positions, List<Direction> facings) {

    public int length() {
        return positions.size();
    }
}
