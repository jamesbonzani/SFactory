package com.kingcast25.sfactory.screen;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Lists only what the item in the input slot can be cut into, like the Stonecutter, or the picked recipe while it is empty. */
public class BlockCutterScreen extends MachineScreen<BlockCutterMenu> {

    private Item shownFor;

    public BlockCutterScreen(BlockCutterMenu menu, Inventory playerInv, Component title) { super(menu, playerInv, title); }

    @Override
    protected boolean shows(int index) {
        ItemStack input = menu.getSlot(0).getItem();
        return super.shows(index) && (input.isEmpty() ? index == menu.getSelectedRecipeIndex() && menu.getSelectedRecipeIndex() < menu.recipes.size()
                : menu.recipes.get(index).ingredients().getFirst().ingredient().test(input));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        Item now = menu.getSlot(0).getItem().getItem();
        if (now != shownFor) {
            shownFor = now;
            rebuildWidgets();
        }
    }
}
