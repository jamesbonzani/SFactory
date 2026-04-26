package com.kingcast25.satisfactorycraft.screen.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Base menu class for multiblock machine GUIs.
 *
 * Provides:
 *  - blockPos and data fields
 *  - Shared player slot layout (3 rows + hotbar)
 *  - quickMoveStack() that respects the machine slot count
 *  - stillValid() always-true (machines are accessed by proximity, not distance check)
 *  - getProgress() / getMaxProgress() reading from data slots 0 and 1
 */
public abstract class AbstractMachineMenu extends AbstractContainerMenu {

    protected static final int PLAYER_INV = 27;
    protected static final int HOTBAR     = 9;

    public final ContainerData data;
    public final BlockPos blockPos;

    protected AbstractMachineMenu(MenuType<?> type, int id, BlockPos blockPos, ContainerData data) {
        super(type, id);
        this.blockPos = blockPos;
        this.data     = data;
    }

    /** Number of machine-specific slots (not counting player inventory). */
    protected abstract int getMachineSlotCount();

    protected void addPlayerSlots(Inventory playerInv) {
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        int machineSlots = getMachineSlotCount();
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack     = slot.getItem();
        ItemStack stackCopy = stack.copy();

        if (index < machineSlots) {
            if (!this.moveItemStackTo(stack, machineSlots, machineSlots + PLAYER_INV + HOTBAR, true))
                return ItemStack.EMPTY;
        } else {
            if (!this.moveItemStackTo(stack, 0, 1, false))
                return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();

        return stackCopy;
    }

    @Override
    public boolean stillValid(Player player) { return true; }

    public int getProgress()    { return data.get(0); }
    public int getMaxProgress() { return data.get(1); }

    /** Energy stored — always the second-to-last ContainerData slot. */
    public int getEnergyStored()   { return data.get(data.getCount() - 2); }
    /** Energy capacity — always the last ContainerData slot. */
    public int getEnergyCapacity() { return data.get(data.getCount() - 1); }
}
