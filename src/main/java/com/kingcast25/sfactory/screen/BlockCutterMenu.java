package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;

/** Like the Stonecutter, it takes anything from the player; the screen then lists what it can be cut into. Belts only bring what the picked recipe takes. */
public class BlockCutterMenu extends AbstractMachineMenu {

    private static final int[][] SLOTS = {{56, 35}, {116, 35}};

    /** Client side. */
    public BlockCutterMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        super(ModMenuTypes.BLOCK_CUTTER_MENU.get(), id, playerInv, buf, SLOTS);
    }

    /** Server side. */
    public BlockCutterMenu(int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data) {
        super(ModMenuTypes.BLOCK_CUTTER_MENU.get(), id, playerInv, pos, container, data, SLOTS);
    }

    @Override
    protected boolean mayPlace(Container container, int slot, ItemStack stack) { return true; }
}
