package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class PowerStorageMenu extends AbstractContainerMenu {

    public final ContainerData data;
    public final BlockPos blockPos;

    public PowerStorageMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), new SimpleContainerData(3));
    }

    public PowerStorageMenu(int id, Inventory playerInv, BlockPos pos, ContainerData containerData) {
        super(ModMenuTypes.POWER_STORAGE_MENU.get(), id);
        this.blockPos = pos;
        this.data = containerData;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        addDataSlots(containerData);
    }

    public int stored() { return data.get(0) & 0xFFFF | data.get(1) << 16; }

    /** FE per tick it takes in, negative for what it gives. */
    public int flow() { return (short) data.get(2); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, blockPos); }
}
