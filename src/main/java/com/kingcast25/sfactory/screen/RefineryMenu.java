package com.kingcast25.sfactory.screen;

import net.minecraft.world.inventory.MenuType;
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

    protected RefineryMenu(MenuType<?> type, int id, Inventory playerInv, RegistryFriendlyByteBuf buf, int[][] slots) {
        super(type, id, playerInv, buf, slots);
    }

    protected RefineryMenu(MenuType<?> type, int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data, int[][] slots) {
        super(type, id, playerInv, pos, container, data, slots);
    }
}
