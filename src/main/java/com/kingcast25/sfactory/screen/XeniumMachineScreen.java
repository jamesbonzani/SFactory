package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.XeniumMachineBlockEntity;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class XeniumMachineScreen extends ThemedContainerScreen<XeniumMachineMenu> {

    public XeniumMachineScreen(XeniumMachineMenu menu, Inventory playerInv, Component title) { super(menu, playerInv, title); }

    @Override
    protected int slotColor(Slot slot) {
        return slot.index == XeniumMachineBlockEntity.OUT ? Theme.OUTPUT : slot.index == XeniumMachineBlockEntity.XENIUM ? Theme.XENIUM : Theme.INPUT;
    }

    @Override
    protected double rate() { return menu.perMinute(menu.data.get(1)) * menu.makes(); }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int cost = menu.cost(), per = menu.perXenium();
        // what is left of the last Xenium, below its slot
        gauge(g, 14, 54, 18, 5, Math.min(menu.units(), per), per, Theme.XENIUM, Component.literal(RecipeInfo.rounded((double) menu.units() / per, 100) + " Xenium taken apart"), mouseX, mouseY);
        Theme.arrow(g, leftPos + 73, topPos + 36, menu.data.get(0), Math.max(1, menu.data.get(1)));
        Component doing = cost == 0 ? Component.literal(menu.duplicates ? "Put in one item to copy" : "Changes one item into another")
                : Component.literal(menu.duplicates ? "Copies " : "Makes ").append(menu.making().getName(menu.making().getDefaultInstance()));
        g.centeredText(font, doing, leftPos + WIDTH / 2, topPos + 19, Theme.DIM);
        if (cost > 0) {
            g.centeredText(font, RecipeInfo.withUnit(rate(), false), leftPos + WIDTH / 2, topPos + 55, Theme.OUTPUT);
            g.centeredText(font, RecipeInfo.rounded((double) per * menu.makes() / cost, per * menu.makes() < 10 * cost ? 100 : 1) + " for 1 Xenium", leftPos + WIDTH / 2, topPos + 67, Theme.XENIUM);
        }
        drawPower(g, mouseX, mouseY, menu.data.get(8), menu.data.get(9));
    }
}
