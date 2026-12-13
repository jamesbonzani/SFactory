package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;

public class RefineryMenu extends AbstractMachineMenu {

    /** Slot positions: input, output. The tanks are beside them. */
    private static final int[][] SLOTS = {{40, 33}, {98, 33}};

    /** Client side. */
    public RefineryMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        super(ModMenuTypes.REFINERY_MENU.get(), id, playerInv, buf, SLOTS);
    }

    /** Server side. */
    public RefineryMenu(int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data) {
        super(ModMenuTypes.REFINERY_MENU.get(), id, playerInv, pos, container, data, SLOTS);
    }
}
