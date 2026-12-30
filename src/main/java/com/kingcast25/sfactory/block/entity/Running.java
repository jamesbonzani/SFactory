package com.kingcast25.sfactory.block.entity;

import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Shows in the block state whether a building works, for its model, its light and {@link com.kingcast25.sfactory.block.RunningEffects}. */
public final class Running {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Ticks. A shorter wait for the next item is not shown. */
    private static final int PAUSE = 30;

    /** Why a building stands still. */
    public enum Stop {
        INGREDIENTS("Waiting for ingredients", true), FUEL("No fuel", true), WATER("Not enough water", true), FLUID("Not enough fluid", true),
        NO_POWER("Not enough power"), NO_ROOM("No room for what it makes"), NOT_NEEDED("Nothing needs more power"), NOTHING_TO_DO("Nothing to do"),
        NO_NODE("No resource node below it"), NO_SOURCES("Not enough water around it"), NO_SUN("No sunlight"),
        TOO_MANY("Too many Factory Beacons"), UNKNOWN_PART("Deliver one of it first"), CREDITS("Not enough credits"),
        XENIUM("Needs Xenium", true), OVERLOADED("Passes on all it can: use a higher Mk."), REDSTONE("Stopped by redstone");

        public final String text;
        /** Whether it would go on if it got more of what it uses. */
        public final boolean hungry;

        Stop(String text) { this(text, false); }

        Stop(String text, boolean hungry) {
            this.text = text;
            this.hungry = hungry;
        }

        /** Standing still because there is nothing to do, or because it was told to, is fine. */
        public boolean isBad() { return this != NOT_NEEDED && this != NOTHING_TO_DO && this != REDSTONE; }
    }

    /** Busy for this part of the time is as good as always. */
    private static final double ALWAYS = 0.98;

    private int idle;
    private final Average percent = new Average();
    private @Nullable Stop lastStop;

    /** Call this every tick on the server. {@code stop} is null while it works. */
    public void tick(Level level, BlockPos pos, BlockState state, @Nullable Stop stop) {
        tick(level, pos, state, stop == null, stop == null ? 100 : 0, stop);
    }

    /** For buildings that can look busy without getting everything done. */
    public void tick(Level level, BlockPos pos, BlockState state, boolean working, int percent, @Nullable Stop stop) {
        count(percent, stop);
        idle = working ? 0 : idle + 1;
        boolean lit = state.getValue(LIT);
        if (working ? !lit : lit && idle >= PAUSE) level.setBlock(pos, state.setValue(LIT, working), Block.UPDATE_CLIENTS);
    }

    /** Instead of {@link #tick}, for buildings that always look the same. */
    public void count(int percent, @Nullable Stop stop) {
        this.percent.add(percent);
        if (stop != null) lastStop = stop;
    }

    /** How much of the last minute it worked, from 0 to 1. */
    public double busy() { return percent.get() / 100; }

    /** What kept it from working lately, or null if nothing did. */
    public @Nullable Stop stop() { return busy() >= ALWAYS ? null : lastStop; }
}
