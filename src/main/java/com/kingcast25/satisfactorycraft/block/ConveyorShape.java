package com.kingcast25.satisfactorycraft.block;

import net.minecraft.util.StringRepresentable;

public enum ConveyorShape implements StringRepresentable {

    STRAIGHT("straight"),
    CORNER_LEFT("corner_left"),   // items enter from facing.counterClockWise(), exit to facing
    CORNER_RIGHT("corner_right"), // items enter from facing.clockWise(), exit to facing
    ASCENDING("ascending"),       // pushFront → pos.relative(facing).above()
    DESCENDING("descending");     // pushFront → pos.relative(facing).below()

    private final String name;

    ConveyorShape(String name) { this.name = name; }

    @Override
    public String getSerializedName() { return name; }
}
