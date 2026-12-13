package com.kingcast25.sfactory.screen;

import net.minecraft.world.level.block.Block;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import com.kingcast25.sfactory.init.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class FluidExtractorMenu extends AbstractContainerMenu {

    private static final int PLAYER_INV = 27;
    private static final int HOTBAR     = 9;

    public final ContainerData data;
    public final BlockPos blockPos;
    /** The Oil Extractor and the Fuel Generator use this menu too. */
    public final Block block;

    // Client constructor (network)
    public FluidExtractorMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), new SimpleContainerData(5));
    }

    // Server constructor
    public FluidExtractorMenu(int id, Inventory playerInv, BlockPos pos, ContainerData containerData) {
        super(ModMenuTypes.FLUID_EXTRACTOR_MENU.get(), id);
        this.blockPos = pos;
        this.block    = playerInv.player.level().getBlockState(pos).getBlock();
        this.data     = containerData;

        // Player inventory
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));

        addDataSlots(containerData);
    }

    public int getFluidStored()    { return data.get(0); }
    public int getFluidCapacity()  { return data.get(1); }
    public int getEnergyStored()   { return data.get(2); }
    public int getEnergyCapacity() { return data.get(3); }
    /** Water sources found, percent of the normal speed, or tenths of a bucket burned per minute. */
    public int getInfo()           { return data.get(4); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY; // no item slots in this menu
    }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, blockPos); }
}
