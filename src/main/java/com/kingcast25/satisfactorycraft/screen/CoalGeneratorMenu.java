package com.kingcast25.satisfactorycraft.screen;

import com.kingcast25.satisfactorycraft.screen.multiblock.AbstractMachineMenu;
import com.kingcast25.satisfactorycraft.init.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CoalGeneratorMenu extends AbstractContainerMenu {

    private static final int PLAYER_INV = 27;
    private static final int HOTBAR     = 9;

    public final ContainerData data;
    public final BlockPos blockPos;

    // Client constructor (network)
    public CoalGeneratorMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), new SimpleContainer(1), new SimpleContainerData(6));
    }

    // Server constructor
    public CoalGeneratorMenu(int id, Inventory playerInv, BlockPos pos,
                              Container container, ContainerData containerData) {
        super(ModMenuTypes.COAL_GENERATOR_MENU.get(), id);
        this.blockPos = pos;
        this.data     = containerData;

        // Fuel slot
        addSlot(new Slot(container, 0, 80, 42));

        // Player inventory
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));

        addDataSlots(containerData);
    }

    public int getBurnTime()       { return data.get(0); }
    public int getMaxBurnTime()    { return data.get(1); }
    public int getEnergyStored()   { return data.get(2); }
    public int getEnergyCapacity() { return data.get(3); }
    public int getWaterStored()    { return data.get(4); }
    public int getWaterCapacity()  { return data.get(5); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack     = slot.getItem();
        ItemStack stackCopy = stack.copy();
        if (index < 1) {
            if (!this.moveItemStackTo(stack, 1, 1 + PLAYER_INV + HOTBAR, true))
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
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, blockPos); }
}
