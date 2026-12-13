package com.kingcast25.sfactory.block;

import java.util.List;

/**
 * Registry of all defined multiblock templates.
 * Add new templates here as machines are implemented.
 */
public final class MultiblockTemplates {

    /**
     * Smelter Mk.1 — 3 wide, 2 deep, 2 tall, drawn as one model (see generate_machine_models.py).
     * Standing in front of it: ore goes in on the left (I), ingots come out on the right (O),
     * both at belt height. The wire connects on top at the back (P).
     */
    public static final MultiblockTemplate SMELTER = MultiblockTemplate.fromLayers(
            "smelter",
            new String[]{"OCI", "FFF"},  // y=0, front row first
            new String[]{"FFF", "FPF"}   // y=1
    );

    /** Constructor Mk.1 — same footprint and ports as the Smelter. */
    public static final MultiblockTemplate CONSTRUCTOR = MultiblockTemplate.fromLayers(
            "constructor",
            new String[]{"OCI", "FFF"},
            new String[]{"FFF", "FPF"}
    );

    /**
     * Assembler Mk.1 — 3 wide, 3 deep, 2 tall. Two inputs on the left (I at the front, J at the back),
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
     * Refinery — items go through the front row as in the Smelter, fluids through the back row: in on the left (U),
     * out on the right (V). The controller is in the middle of the second layer, so the model can be three blocks high.
     */
    public static final MultiblockTemplate REFINERY = MultiblockTemplate.fromLayers(
            "refinery",
            new String[]{"OFI", "FFF", "VFU"},
            new String[]{"FFF", "FCF", "FFF"},
            new String[]{"   ", "   ", "FPF"}
    );

    /** All registered templates — used by Build Gun for cycling. */
    public static final List<MultiblockTemplate> ALL = List.of(SMELTER, CONSTRUCTOR, ASSEMBLER, FOUNDRY, MANUFACTURER, REFINERY);

    private MultiblockTemplates() {}
}
