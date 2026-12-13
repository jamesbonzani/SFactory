package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;

public class ManufacturerMenu extends AbstractMachineMenu {

    /** Slot positions: inputs first, output last. */
    private static final int[][] SLOTS = {{20, 20}, {20, 49}, {54, 35}, {116, 35}};

    /** Client side. */
    public ManufacturerMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        super(ModMenuTypes.MANUFACTURER_MENU.get(), id, playerInv, buf, SLOTS);
    }

    /** Server side. */
    public ManufacturerMenu(int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data) {
        super(ModMenuTypes.MANUFACTURER_MENU.get(), id, playerInv, pos, container, data, SLOTS);
    }
}
