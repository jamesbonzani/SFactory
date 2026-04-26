package com.kingcast25.satisfactorycraft.block;

import java.util.List;

/**
 * Registry of all defined multiblock templates.
 * Add new templates here as machines are implemented.
 */
public final class MultiblockTemplates {

    /**
     * Smelter Mk.1 — 3×3×3 multiblock.
     * Controller at front-bottom-center (y=0, z=0, x=center).
     * z=0 is the front face; machine body extends behind (z>0).
     * Bottom layer: "FCF" = [frame, controller, frame] at the front row.
     */
    /**
     * Smelter Mk.1 — 3×3×3 multiblock.
     * Controller at front-bottom-center (y=0, z=0, x=center).
     * I = input port  (left side,  mid height, mid depth) — insert raw ore here.
     * O = output port (right side, mid height, mid depth) — extract ingots here.
     * Facing the front, left is the player's left when looking at the machine.
     */
    public static final MultiblockTemplate SMELTER = MultiblockTemplate.fromLayers(
            "smelter",
            new String[]{"FCF", "FFF", "FFF"},  // y=0 bottom
            new String[]{"FFF", "IFO", "FPF"},  // y=1 middle: I=input, O=output, P=power-in
            new String[]{"FFF", "FFF", "FFF"}   // y=2 top
    );

    /**
     * Constructor Mk.1 — distinct 3-layer pattern.
     * Layer 0 (y=0): full 3×3 base of frames.
     * Layer 1 (y=1): 3×3 body — controller at front-center, I port left, O port right (mid-depth).
     * Layer 2 (y=2): cross/plus shape (center + 4 cardinal neighbours).
     *
     * Block count: 9 + 9 + 5 = 23 (1 controller + 22 machine frames including I/O ports).
     */
    public static final MultiblockTemplate CONSTRUCTOR = MultiblockTemplate.fromLayers(
            "constructor",
            new String[]{"FFF", "FFF", "FFF"},    // y=0 base
            new String[]{"FCF", "IFO", "FPF"},    // y=1 body: C=controller, I=input, O=output, P=power-in
            new String[]{" F ", "FFF", " F "}     // y=2 cross
    );

    /**
     * Assembler Mk.1 — 3×6×3 multiblock (3 wide, 6 deep, 3 tall).
     * The controller sits on the narrow 3×3 front face (z=0, x=1 center, y=1 mid).
     * The machine body extends 6 blocks deep (z=0..5).
     * Left side (x=0): two input ports I (z=2) and J (z=4) at mid-height.
     * Right side (x=2): output port O at mid-depth (z=3) and mid-height.
     *
     * Oriented with FACING pointing out of the 3×3 controller face:
     *   - Controller face is what the player right-clicks to form/open GUI.
     *   - Feed ingredient A into the left-side port at z=2.
     *   - Feed ingredient B into the left-side port at z=4.
     *   - Collect output from the right-side port at z=3.
     */
    public static final MultiblockTemplate ASSEMBLER = MultiblockTemplate.fromLayers(
            "assembler",
            new String[]{"FFF", "FFF", "FFF", "FFF", "FFF", "FFF"},  // y=0 base
            new String[]{"FCF", "FFF", "IFF", "FFO", "JFF", "FPF"},  // y=1 body: C/I/J/O/P ports
            new String[]{"FFF", "FFF", "FFF", "FFF", "FFF", "FFF"}   // y=2 top
    );

    /** All registered templates — used by Build Gun for cycling. */
    public static final List<MultiblockTemplate> ALL = List.of(SMELTER, CONSTRUCTOR, ASSEMBLER);

    private MultiblockTemplates() {}
}
