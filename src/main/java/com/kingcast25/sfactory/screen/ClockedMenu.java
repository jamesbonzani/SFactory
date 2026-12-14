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

    public static final int SHARD_X = -38, SHARD_Y = 112;

    private @Nullable Clock clock;
    private int shardSlot = -1;
    private int power;

    protected ClockedMenu(MenuType<?> type, int id) { super(type, id); }

    /** Call this after the player's slots were added. Does nothing if the block at {@code pos} has no clock. */
    protected void addClock(Inventory playerInv, BlockPos pos) {
        if (!(playerInv.player.level().getBlockEntity(pos) instanceof Clock.Owner owner)) return;
        Clock clock = this.clock = owner.clock();
        shardSlot = slots.size();
        addSlot(new Slot(clock.shards, 0, SHARD_X, SHARD_Y) {
            @Override public boolean mayPlace(ItemStack stack) { return clock.shards.canPlaceItem(0, stack); }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return clock.speed(); }
            @Override public void set(int speed) { clock.receive(speed); }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return clock.power(); }
            @Override public void set(int value) { power = value; }
        });
    }

    public boolean hasClock() { return clock != null; }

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

    /** Moves Power Shards in and out with a shift-click. False if this click is about something else. */
    protected boolean quickMoveShard(int index) {
        if (clock == null) return false;
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        if (index == shardSlot) moveItemStackTo(stack, shardSlot - Inventory.INVENTORY_SIZE, shardSlot, true);
        else if (index >= shardSlot - Inventory.INVENTORY_SIZE && clock.shards.canPlaceItem(0, stack)) moveItemStackTo(stack, shardSlot, shardSlot + 1, false);
        else return false;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return true;
    }
}
