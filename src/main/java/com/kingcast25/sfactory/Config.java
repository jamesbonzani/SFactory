package com.kingcast25.sfactory;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue PUMPS_NEEDED = BUILDER
            .comment("Whether fluid only rises 10 blocks above its source, so that pipes need pumps to go higher")
            .define("pumpsNeeded", true);

    public static final ModConfigSpec.BooleanValue BYPRODUCTS_BLOCK = BUILDER
            .comment("Whether a Refinery stops when there is no room for its byproduct. If not, what doesn't fit is lost")
            .define("byproductsBlock", true);

    static final ModConfigSpec SPEC = BUILDER.build();
}
