package com.kingcast25.sfactory.block;

import net.minecraft.resources.Identifier;
import com.kingcast25.sfactory.SFactory;
import net.minecraft.util.StringRepresentable;

/** Faster tiers need more power for each item. */
public enum MachineTier implements StringRepresentable {
    BASIC(1f, 1f, "", ""),
    REINFORCED(1.5f, 1.75f, "reinforced_iron_plate", "Make a Reinforced Iron Plate to unlock this tier"),
    STEEL(3f, 4f, "steel_beam", "Make a Steel Beam to unlock this tier"),
    // ponytail: there is no such advancement until aluminum can be made, so this tier stays locked outside creative
    ALUMINUM(5f, 7.5f, "aluminum_casing", "Needs aluminum, which can't be made yet");

    private final float speed;
    private final float power;
    private final String advancement;
    /** How to unlock it. */
    public final String hint;

    MachineTier(float speed, float power, String advancement, String hint) {
        this.speed = speed;
        this.power = power;
        this.advancement = advancement;
        this.hint = hint;
    }

    /** The advancement that lets a player build with this tier, the same one that unlocks the recipe of its frames. */
    public Identifier advancement() { return Identifier.fromNamespaceAndPath(SFactory.MODID, advancement); }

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
