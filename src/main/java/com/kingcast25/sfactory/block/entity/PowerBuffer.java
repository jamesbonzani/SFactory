package com.kingcast25.sfactory.block.entity;

import net.minecraft.util.Mth;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

/** The power a machine keeps for itself. It grows with what the machine uses, so that fast ones can run and slow ones don't hoard. */
public class PowerBuffer extends SimpleEnergyHandler {

    /** {@link #MAX} has to fit in the short that menus send. */
    private static final int MIN = 2_000, MAX = 30_000;

    private final Runnable onChange;

    public PowerBuffer(Runnable onChange) {
        super(MIN, MAX, 0);
        this.onChange = onChange;
    }

    /** Makes room for a second of work. */
    public void fit(int powerPerTick) { capacity = Mth.clamp(powerPerTick * 20, MIN, MAX); }

    @Override
    protected void onEnergyChanged(int previousAmount) { onChange.run(); }
}
