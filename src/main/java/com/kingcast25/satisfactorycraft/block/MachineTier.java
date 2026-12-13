package com.kingcast25.satisfactorycraft.block;

import net.minecraft.util.StringRepresentable;

public enum MachineTier implements StringRepresentable {
    BASIC(1f, 1f),
    REINFORCED(1.5f, 1.75f),
    STEEL(3f, 3f),
    ALUMINUM(5f, 4f);

    private final float speed;
    private final float power;

    MachineTier(float speed, float power) { this.speed = speed; this.power = power; }

    public float speed() { return speed; }
    public float power() { return power; }
    /** e.g. "Steel" */
    public String displayName() { return name().charAt(0) + serialName().substring(1); }

    @Override
    public String getSerializedName() { return serialName(); }

    public String serialName() { return name().toLowerCase(); }

    public static MachineTier fromIndex(int i) {
        MachineTier[] v = values();
        return v[Math.max(0, Math.min(i, v.length - 1))];
    }

    public static MachineTier fromName(String name) {
        for (MachineTier t : values()) if (t.serialName().equals(name)) return t;
        return BASIC;
    }
}
