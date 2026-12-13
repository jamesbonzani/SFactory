package com.kingcast25.satisfactorycraft.screen;

import com.kingcast25.satisfactorycraft.init.ModMenuTypes;
import com.kingcast25.satisfactorycraft.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;

public class AssemblerMenu extends AbstractMachineMenu {

    /** Slot positions: inputs first, output last. */
    private static final int[][] SLOTS = {{44, 20}, {44, 49}, {116, 35}};

    /** Client side. */
    public AssemblerMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        super(ModMenuTypes.ASSEMBLER_MENU.get(), id, playerInv, buf, SLOTS);
    }

    /** Server side. */
    public AssemblerMenu(int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data) {
        super(ModMenuTypes.ASSEMBLER_MENU.get(), id, playerInv, pos, container, data, SLOTS);
    }
}
