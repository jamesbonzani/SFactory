package com.kingcast25.satisfactorycraft;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // TODO: Add mod-specific config options here, e.g. ore generation rates,
    // Miner base extraction speed, power network tick rate, etc.

    static final ModConfigSpec SPEC = BUILDER.build();
}
