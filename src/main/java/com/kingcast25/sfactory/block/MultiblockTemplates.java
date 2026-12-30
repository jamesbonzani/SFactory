package com.kingcast25.sfactory.block;

import java.util.List;

/**
 * Registry of all defined multiblock templates.
 * Add new templates here as machines are implemented.
 */
public final class MultiblockTemplates {

    /**
     * Smelter — 3 wide, 2 deep, 2 tall, drawn as one model (see generate_machine_models.py).
     * Standing in front of it: ore goes in on the left (I), ingots come out on the right (O),
     * both at belt height. The wire connects on top at the back (P).
     */
    public static final MultiblockTemplate SMELTER = MultiblockTemplate.fromLayers(
            "smelter",
            new String[]{"OCI", "FFF"},  // y=0, front row first
            new String[]{"FFF", "FPF"}   // y=1
    );

    /** Constructor — same footprint and ports as the Smelter. */
    public static final MultiblockTemplate CONSTRUCTOR = MultiblockTemplate.fromLayers(
            "constructor",
            new String[]{"OCI", "FFF"},
            new String[]{"FFF", "FPF"}
    );

    /**
     * Assembler — 3 wide, 3 deep, 2 tall. Two inputs on the left (I at the front, J at the back),
     * output in the middle of the right side. The controller is in the centre because a model
     * can only reach one block away from the block that draws it.
     */
    public static final MultiblockTemplate ASSEMBLER = MultiblockTemplate.fromLayers(
            "assembler",
            new String[]{"FFI", "OCF", "FFJ"},
            new String[]{"FFF", "FFF", "FPF"}
    );

    /** Foundry — as small as the Smelter, but with a second input (J) behind the first. */
    public static final MultiblockTemplate FOUNDRY = MultiblockTemplate.fromLayers(
            "foundry",
            new String[]{"OCI", "FFJ"},
            new String[]{"FFF", "FPF"}
    );

    /** Manufacturer — the Assembler's size with a third input between the other two. */
    public static final MultiblockTemplate MANUFACTURER = MultiblockTemplate.fromLayers(
            "manufacturer",
            new String[]{"FFI", "OCI", "FFJ"},
            new String[]{"FFF", "FFF", "FPF"}
    );

    /**
     * Refinery — everything goes in on the left and comes out on the right: items at the front as in the Smelter,
     * fluids at the back (U in, V out). The controller is in the middle of the second layer, so the model can be three blocks high.
     */
    public static final MultiblockTemplate REFINERY = MultiblockTemplate.fromLayers(
            "refinery",
            new String[]{"OFI", "FFF", "VFU"},
            new String[]{"FFF", "FCF", "FFF"},
            new String[]{"   ", "   ", "FPF"}
    );

    /** Greenhouse — the Refinery's size. Seed (I), bone meal (J) and water (U) go in on the left, the harvest comes out at the front on the right. */
    public static final MultiblockTemplate GREENHOUSE = MultiblockTemplate.fromLayers(
            "greenhouse",
            new String[]{"OFI", "FFJ", "FFU"},
            new String[]{"FFF", "FCF", "FFF"},
            new String[]{"   ", "   ", "FPF"}
    );

    /** Block Cutter — the Constructor's size: blocks go in on the right and come out cut on the left. */
    /** Blender — the Greenhouse's shape: two inputs and water at the front corner, the output at the other. */
    public static final MultiblockTemplate BLENDER = MultiblockTemplate.fromLayers(
            "blender",
            new String[]{"OFI", "FFJ", "FFU"},
            new String[]{"FFF", "FCF", "FFF"},
            new String[]{"   ", "   ", "FPF"}
    );

    public static final MultiblockTemplate BLOCK_CUTTER = MultiblockTemplate.fromLayers(
            "Block Cutter",
            new String[]{"OCI", "FFF"},
            new String[]{"FFF", "FPF"}
    );

    /** Biomass Burner — 2 wide, 2 deep, 2 tall. Fuel goes in on the left, the wire connects on top at the back. */
    public static final MultiblockTemplate BIOMASS_BURNER = MultiblockTemplate.fromLayers(
            "Biomass Burner",
            new String[]{"CI", "FF"},
            new String[]{"FF", "PF"}
    );

    /** Coal Generator — the Assembler's size. Coal goes in on the left at the front, water at the back. */
    public static final MultiblockTemplate COAL_GENERATOR = MultiblockTemplate.fromLayers(
            "Coal Generator",
            new String[]{"FFI", "FCF", "FFU"},
            new String[]{"FFF", "FFF", "FPF"}
    );

    /** Fuel Generator — the Refinery's size, with one fluid port in the middle of the left side. */
    public static final MultiblockTemplate FUEL_GENERATOR = MultiblockTemplate.fromLayers(
            "Fuel Generator",
            new String[]{"FFF", "FFU", "FFF"},
            new String[]{"FFF", "FCF", "FFF"},
            new String[]{"   ", "   ", "FPF"}
    );

    /** Nuclear Power Plant — the Refinery's size. Fuel rods go in at the front on the left, waste comes out on the right; at the back water goes in and steam comes out. */
    public static final MultiblockTemplate NUCLEAR_POWER_PLANT = MultiblockTemplate.fromLayers(
            "Nuclear Power Plant",
            new String[]{"OFI", "FFF", "VFU"},
            new String[]{"FFF", "FCF", "FFF"},
            new String[]{"   ", "   ", "FPF"}
    );

    /** Steam Turbine — the plant's size. Steam goes in at the back on the left, water comes out on the right. */
    public static final MultiblockTemplate STEAM_TURBINE = MultiblockTemplate.fromLayers(
            "Steam Turbine",
            new String[]{"FFF", "FFF", "VFU"},
            new String[]{"FFF", "FCF", "FFF"},
            new String[]{"   ", "   ", "FPF"}
    );

    /** Power Storage — the Biomass Burner's size, with only the wire on top at the back. */
    public static final MultiblockTemplate POWER_STORAGE = MultiblockTemplate.fromLayers(
            "Power Storage",
            new String[]{"CF", "FF"},
            new String[]{"FF", "PF"}
    );

    /** Launch Pad — five by five, with ports at the front and a tower at the back. The rocket stands on it, above the controller. */
    public static final MultiblockTemplate LAUNCH_PAD = MultiblockTemplate.fromLayers("Launch Pad", launchPad());

    private static String[][] launchPad() {
        String[][] layers = new String[12][];
        layers[0] = new String[]{"IFUFO", "FFFFF", "FFCFF", "FFFFF", "FFFFF", " FFF "};
        for (int y = 1; y < layers.length; y++) layers[y] = new String[]{"", "", "", "", "", y == 1 ? " FFF " : "  F  "};
        return layers;
    }

    /** All registered templates — used by Build Gun for cycling. */
    public static final List<MultiblockTemplate> ALL = List.of(SMELTER, CONSTRUCTOR, ASSEMBLER, FOUNDRY, MANUFACTURER, REFINERY, GREENHOUSE, BLOCK_CUTTER, BLENDER,
            BIOMASS_BURNER, COAL_GENERATOR, FUEL_GENERATOR, NUCLEAR_POWER_PLANT, STEAM_TURBINE, POWER_STORAGE, LAUNCH_PAD);

    private MultiblockTemplates() {}
}
