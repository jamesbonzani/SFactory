package com.kingcast25.sfactory;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue PUMPS_NEEDED = BUILDER
            .comment("Whether fluid only rises 10 blocks above its source, so that pipes need pumps to go higher")
            .define("pumpsNeeded", true);

    public static final ModConfigSpec.BooleanValue BYPRODUCTS_BLOCK = BUILDER
            .comment("Whether a Refinery stops when there is no room for its byproduct. If not, what does not fit is lost")
            .define("byproductsBlock", true);

    public static final ModConfigSpec.DoubleValue PIPE_FLOW = BUILDER
            .comment("How much flows through pipes, pumps and valves, compared to normal")
            .defineInRange("pipeFlow", 1.0, 0.1, 10);

    private static final ModConfigSpec.DoubleValue PIPE_LIFT = BUILDER
            .comment("How high fluid rises by itself and with pumps, compared to normal")
            .defineInRange("pipeLift", 1.0, 0.1, 10);

    private static final ModConfigSpec.DoubleValue POWER_USE = BUILDER
            .comment("How much power machines, miners, extractors and pumps use, compared to Satisfactory")
            .defineInRange("powerUse", 2.0, 0, 5);

    private static final ModConfigSpec.DoubleValue POWER_MADE = BUILDER
            .comment("How much power generators and solar panels make, compared to normal")
            .defineInRange("powerMade", 1.0, 0.1, 10);

    private static final ModConfigSpec.DoubleValue POLE_CAPACITY = BUILDER
            .comment("How much power poles, towers and Transformers pass on in a tick, compared to normal")
            .defineInRange("poleCapacity", 1.0, 0.1, 100);

    public static final ModConfigSpec.BooleanValue POLE_LIMITS = BUILDER
            .comment("Whether power poles, towers and Transformers pass on only so much power, depending on their Mk. If not, every line carries any amount")
            .define("poleLimits", true);
    /** Far more than anything makes, and small enough to add some up. */
    private static final int NO_LIMIT = 500_000_000;

    public static final ModConfigSpec.IntValue CONSTRUCTION_TOOL_BLOCKS = BUILDER
            .comment("How many blocks the Construction Tool places at most with one click")
            .defineInRange("constructionToolBlocks", 64, 1, 128);

    public static final ModConfigSpec.IntValue CONSTRUCTION_TOOL_LINE = BUILDER
            .comment("How long a line of the Construction Tool's Zoop and Vertical modes can be")
            .defineInRange("constructionToolLine", 16, 1, 64);

    public static final ModConfigSpec.IntValue BLUEPRINT_SIZE = BUILDER
            .comment("How many blocks a blueprint can be wide, high and deep")
            .defineInRange("blueprintSize", 16, 1, 64);

    public static final ModConfigSpec.IntValue BLUEPRINT_SIZE_ALUMINUM = BUILDER
            .comment("The same, for players who unlocked the Aluminum tier")
            .defineInRange("blueprintSizeAluminum", 32, 1, 64);

    public static final ModConfigSpec.IntValue BEACONS = BUILDER
            .comment("How many Factory Beacons of one player work at the same time. Each keeps the chunks along its power line loaded")
            .defineInRange("beacons", 4, 0, 1000);
    public static final ModConfigSpec.IntValue BEACON_CHUNKS = BUILDER
            .comment("How many chunks along its power line a Factory Beacon keeps loaded at most. A Mk.2 keeps three times as many")
            .defineInRange("beaconChunks", 64, 1, 1000);
    public static final ModConfigSpec.DoubleValue MARKET_PRICE = BUILDER
            .comment("How many times more the Market asks for a part than it pays for it. Below 2, making things of bought parts and selling them can pay off")
            .defineInRange("marketPrice", 3.0, 1, 100);
    public static final ModConfigSpec.IntValue MARKET_SPEED = BUILDER
            .comment("How many parts per minute a Market hands out")
            .defineInRange("marketSpeed", 15, 1, 1200);

    public static int lift(int blocks) { return Math.max(1, (int) (blocks * PIPE_LIFT.get())); }

    public static int powerUse(double fe) { return (int) Math.ceil(fe * POWER_USE.get()); }

    public static int powerMade(int fe) { return (int) Math.ceil(fe * POWER_MADE.get()); }

    public static int poleCapacity(int fe) { return POLE_LIMITS.get() ? (int) Math.ceil(fe * POLE_CAPACITY.get()) : NO_LIMIT; }

    static final ModConfigSpec SPEC = BUILDER.build();

    // Only for this player

    private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue MACHINE_VOLUME = CLIENT_BUILDER
            .comment("How loud running machines are, compared to normal")
            .defineInRange("machineVolume", 1.0, 0, 1);

    public static final ModConfigSpec.BooleanValue RATES_PER_SECOND = CLIENT_BUILDER
            .comment("Show rates as other mods do, items per second and fluids in mB per tick, instead of per minute as in Satisfactory")
            .define("ratesPerSecond", false);

    public static final ModConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();
}
