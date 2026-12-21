package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** How fast a machine runs. Going slower is free, going faster takes Power Shards; power rises faster than speed. */
public class Clock {

    /** A block entity with a clock. */
    public interface Owner {
        Clock clock();
    }

    /** Normal speed. Speeds are in hundredths of a percent, so that a typed rate comes out right. */
    public static final int NORMAL = 100_00;
    private static final int MIN = 10_00, MAX_SHARDS = 2, PER_SHARD = 50_00;

    public final SimpleContainer shards = new SimpleContainer(1) {
        @Override public int getMaxStackSize() { return MAX_SHARDS; }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) { return stack.is(ModItems.POWER_SHARD.get()); }
        @Override public void setChanged() {
            super.setChanged();
            set(speed);
        }
    };
    private final Runnable onChange;
    private int power;
    private int speed = NORMAL;
    /** Work left over from earlier ticks, in parts of {@link #NORMAL}. */
    private int rest;

    public Clock(Runnable onChange) { this.onChange = onChange; }

    public int speed() { return speed; }

    public int max() { return NORMAL + PER_SHARD * Math.min(MAX_SHARDS, shards.getItem(0).getCount()); }

    public void set(int wanted) {
        speed = Mth.clamp(wanted, MIN, max());
        onChange.run();
    }

    /** What the menu of a client got from the server, which may be before it hears about the shards. */
    public void receive(int speed) { this.speed = speed; }

    /** How much gets done in this tick, if it is normally this much. Exact over time: what doesn't make a whole one is kept. */
    public int work(int normal) {
        rest += normal * speed;
        int done = rest / NORMAL;
        rest %= NORMAL;
        return done;
    }

    /** As in Satisfactory, twice as fast takes 2.5 times the power. */
    public static double powerFactor(int speed) { return Math.pow((double) speed / NORMAL, 1.321928); }

    /** FE per tick, for something that normally takes {@code fe}. */
    public int power(double fe) { return power = Config.powerUse(fe * powerFactor(speed)); }

    /** Sets what {@link #power()} gives, for a generator, which makes power instead. */
    public void show(int fe) { power = fe; }

    /** FE per tick, as it was last asked for. */
    public int power() { return power; }

    public void drop(Level level, BlockPos pos) { Containers.dropContents(level, pos, shards); }

    public void save(ValueOutput output) {
        output.putInt("speed", speed);
        output.putInt("shards", shards.getItem(0).getCount());
    }

    public void load(ValueInput input) {
        int count = input.getIntOr("shards", 0);
        shards.getItems().set(0, count == 0 ? ItemStack.EMPTY : new ItemStack(ModItems.POWER_SHARD.get(), count));
        speed = Mth.clamp(input.getIntOr("speed", NORMAL), MIN, max());
    }
}
