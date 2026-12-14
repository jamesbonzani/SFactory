package com.kingcast25.sfactory.block.entity;

import java.util.Arrays;

/** The average of something over the last minute, or over the time since it was loaded. */
public class Average {

    private static final int SECOND = 20;

    private final int[] seconds = new int[60];
    private long sum, ticks;

    /** Call this once every tick. */
    public void add(int amount) {
        int now = (int) (ticks / SECOND % seconds.length);
        if (ticks % SECOND == 0) {
            sum -= seconds[now];
            seconds[now] = 0;
        }
        seconds[now] += amount;
        sum += amount;
        ticks++;
    }

    /** Per tick, in the second with the highest amount. */
    public double peak() { return (double) Arrays.stream(seconds).max().orElse(0) / SECOND; }

    /** Per tick, in the second with the lowest amount. */
    public double low() { return (double) Arrays.stream(seconds).min().orElse(0) / SECOND; }

    /** Per tick. */
    public double get() {
        if (ticks == 0) return 0;
        long counted = Math.min(ticks, (seconds.length - 1) * SECOND + (ticks - 1) % SECOND + 1);
        return (double) sum / counted;
    }
}
