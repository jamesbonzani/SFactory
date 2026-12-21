package com.kingcast25.sfactory.routing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.List;

/**
 * The result of an A* conveyor route: an ordered list of belt positions and their facings.
 * Position 0 is the first belt (at startPos), position length-1 is the last belt (at endPos).
 */
public record ConveyorRoute(List<BlockPos> positions, List<Direction> facings, List<Integer> lifts) {

    public int length() {
        return positions.size();
    }

    /** {@code lifts} says for each position whether it is a belt (0) or a lift going up (1) or down (-1). */
    public int liftCount() {
        return (int) lifts.stream().filter(lift -> lift != 0).count();
    }

    /** The lifts it takes: two for every column, its ends. */
    public int liftItems() {
        int items = 0;
        for (int i = 0; i < lifts.size(); i++) if (lifts.get(i) != 0 && (i == 0 || lifts.get(i - 1) == 0)) items += 2;
        return items;
    }

    public int beltCount() {
        return length() - liftCount();
    }
}
