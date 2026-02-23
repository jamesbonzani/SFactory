package com.kingcast25.satisfactorycraft.world;

import net.minecraft.util.StringRepresentable;

public enum Purity implements StringRepresentable {
    IMPURE("impure", 0.5f),
    NORMAL("normal", 1.0f),
    PURE("pure", 2.0f);

    private final String name;
    private final float extractionMultiplier;

    Purity(String name, float extractionMultiplier) {
        this.name = name;
        this.extractionMultiplier = extractionMultiplier;
    }

    /**
     * Multiplier applied to a Miner machine's base extraction rate.
     * IMPURE = 0.5x, NORMAL = 1.0x, PURE = 2.0x
     */
    public float getExtractionMultiplier() {
        return extractionMultiplier;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
