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

    private static final int MIN = 10, MAX_SHARDS = 2, PER_SHARD = 50;

    public final SimpleContainer shards = new SimpleContainer(1) {
        @Override public int getMaxStackSize() { return MAX_SHARDS; }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) { return stack.is(ModItems.POWER_SHARD.get()); }
        @Override public void setChanged() {
            super.setChanged();
            set(percent);
        }
    };
    private final Runnable onChange;
    private int percent = 100;

    public Clock(Runnable onChange) { this.onChange = onChange; }

    public int percent() { return percent; }

    public int max() { return 100 + PER_SHARD * Math.min(MAX_SHARDS, shards.getItem(0).getCount()); }

    public void set(int wanted) {
        percent = Mth.clamp(wanted, MIN, max());
        onChange.run();
    }

    /** What the menu of a client got from the server, which may be before it hears about the shards. */
    public void receive(int percent) { this.percent = percent; }

    /** How long something takes that normally takes this many ticks. */
    public int ticks(int normal) { return ticks(normal, percent); }

    public static int ticks(int normal, int percent) { return Math.max(1, normal * 100 / percent); }

    /** As in Satisfactory, twice as fast takes 2.5 times the power. */
    public static double powerFactor(int percent) { return Math.pow(percent / 100.0, 1.321928); }

    /** FE per tick, for something that normally takes {@code fe}. */
    public int power(double fe) { return Config.powerUse(fe * powerFactor(percent)); }

    public void drop(Level level, BlockPos pos) { Containers.dropContents(level, pos, shards); }

    public void save(ValueOutput output) {
        output.putInt("clock", percent);
        output.putInt("shards", shards.getItem(0).getCount());
    }

    public void load(ValueInput input) {
        int count = input.getIntOr("shards", 0);
        shards.getItems().set(0, count == 0 ? ItemStack.EMPTY : new ItemStack(ModItems.POWER_SHARD.get(), count));
        percent = Mth.clamp(input.getIntOr("clock", 100), MIN, max());
    }
}
