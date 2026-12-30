package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.Clock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** Menu of a machine whose speed can be set, in a small panel to the left that {@link ThemedContainerScreen} draws. */
public abstract class ClockedMenu extends AbstractContainerMenu {

    public static final int SHARD_X = -38, SHARD_Y = 112, AMPLIFIER_Y = 132;

    private @Nullable Clock clock;
    private int shardSlot = -1;
    private int power;

    protected ClockedMenu(MenuType<?> type, int id) { super(type, id); }

    /** Call this after the player's slots were added. Does nothing if the block at {@code pos} has no clock. */
    protected void addClock(Inventory playerInv, BlockPos pos) {
        if (!(playerInv.player.level().getBlockEntity(pos) instanceof Clock.Owner owner)) return;
        Clock clock = this.clock = owner.clock();
        shardSlot = slots.size();
        for (int i = 0; i < clock.shards.getContainerSize(); i++) {
            addSlot(new Slot(clock.shards, i, SHARD_X, i == 0 ? SHARD_Y : AMPLIFIER_Y) {
                @Override public boolean mayPlace(ItemStack stack) { return clock.shards.canPlaceItem(getContainerSlot(), stack); }
                @Override public int getMaxStackSize(ItemStack stack) { return clock.shards.getMaxStackSize(stack); }
            });
        }
        addDataSlot(new DataSlot() {
            @Override public int get() { return clock.speed(); }
            @Override public void set(int speed) { clock.receive(speed); }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return clock.power() & 0xFFFF; }
            @Override public void set(int value) { power = power & ~0xFFFF | value & 0xFFFF; }
        });
        addDataSlot(new DataSlot() { // a Steam Turbine makes more than fits into 16 bits
            @Override public int get() { return clock.power() >>> 16; }
            @Override public void set(int value) { power = value << 16 | power & 0xFFFF; }
        });
    }

    public boolean hasClock() { return clock != null; }

    public int mostAmplifiers() { return clock == null ? 0 : clock.mostAmplifiers(); }

    public int amplifiers() { return clock == null ? 0 : clock.amplifiers(); }

    public double boost() { return clock == null ? 1 : clock.boost(); }

    /** See {@link Clock#NORMAL}. */
    public int speed() { return clock == null ? Clock.NORMAL : clock.speed(); }

    /** How often per minute something happens that normally takes this many ticks. */
    public double perMinute(int ticks) { return ticks <= 0 ? 0 : 1200.0 / ticks * speed() / Clock.NORMAL; }

    /** FE per tick while it works. Client only. */
    public int power() { return power; }

    public int maxSpeed() { return clock == null ? Clock.NORMAL : clock.max(); }

    /** The button's number is the new speed. */
    @Override
    public boolean clickMenuButton(Player player, int speed) {
        if (clock == null) return false;
        clock.set(speed);
        return true;
    }

    /** Moves Power Shards and amplifiers in and out with a shift-click. False if this click is about something else. */
    protected boolean quickMoveShard(int index) {
        if (clock == null) return false;
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        int player = shardSlot - Inventory.INVENTORY_SIZE, to = clock.shards.canPlaceItem(0, stack) ? 0 : mostAmplifiers() > 0 && clock.shards.canPlaceItem(1, stack) ? 1 : -1;
        if (index >= shardSlot) moveItemStackTo(stack, player, shardSlot, true);
        else if (index >= player && to >= 0) moveItemStackTo(stack, shardSlot + to, shardSlot + to + 1, false);
        else return false;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return true;
    }
}
