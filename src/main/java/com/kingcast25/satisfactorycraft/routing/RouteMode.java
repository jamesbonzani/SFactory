package com.kingcast25.satisfactorycraft.routing;

/** What a planned belt should look like. The costs are in belts: a turn that costs 2 is worth a detour of two belts. */
public enum RouteMode {
    DEFAULT("Default", 2, 1),
    /** As few turns as possible, even if the belt floats. */
    STRAIGHT("Straight", 10, 0),
    /** Stays away from the default route, which usually means turning at the opposite corner. */
    OTHER_CORNER("Other corner", 4, 1);

    public final String displayName;
    final int turnCost, floatingCost;

    RouteMode(String displayName, int turnCost, int floatingCost) {
        this.displayName = displayName;
        this.turnCost = turnCost;
        this.floatingCost = floatingCost;
    }

    public static RouteMode fromIndex(int index) {
        return values()[Math.floorMod(index, values().length)];
    }
}
