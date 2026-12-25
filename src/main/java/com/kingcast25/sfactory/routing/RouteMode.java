package com.kingcast25.sfactory.routing;

/** What a planned belt should look like. The costs are in belts: a turn that costs 2 is worth a detour of two belts. */
public enum RouteMode {
    DEFAULT("Default", 2, 1),
    /** As few turns as possible, even if the belt floats. */
    STRAIGHT("Straight", 10, 0),
    /** Stays away from the default route, which usually means turning at the opposite corner. */
    OTHER_CORNER("Other corner", 4, 1),
    /** No route: a line along the ground from the first click to where the player looks, which may be in the air. */
    ZOOP("Zoop", 2, 1),
    /** The same, but up or down. */
    VERTICAL("Vertical", 2, 1);

    public final String displayName;
    final int turnCost, floatingCost;

    RouteMode(String displayName, int turnCost, int floatingCost) {
        this.displayName = displayName;
        this.turnCost = turnCost;
        this.floatingCost = floatingCost;
    }

    /** Whether the second click only sets how long a line is. */
    public boolean isLine() { return this == ZOOP || this == VERTICAL; }

    public static RouteMode fromIndex(int index) {
        return values()[Math.floorMod(index, values().length)];
    }
}
