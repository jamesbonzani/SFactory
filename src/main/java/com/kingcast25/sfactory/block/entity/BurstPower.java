package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** The power of a block that only uses some while it has work, like a link that has something to send. */
public class BurstPower extends PowerBuffer {

    /** It goes on using power for this long, so that a belt with gaps counts as steady work. In ticks. */
    private static final int LASTS = 20;

    private final int cost;
    private int left;

    /** {@code cost} is FE per tick. */
    public BurstPower(int cost, Runnable onChange) {
        super(onChange);
        this.cost = cost;
    }

    /** Call every tick. */
    public void tick(Level level, BlockPos pos) {
        fit(Config.powerUse(cost));
        Transfer.pullEnergy(level, pos, this);
        if (left <= 0) return;
        left--;
        set(Math.max(0, getAmountAsInt() - Config.powerUse(cost)));
    }

    public boolean ready() { return getAmountAsInt() >= Config.powerUse(cost); }

    public void work() { left = LASTS; }
}
