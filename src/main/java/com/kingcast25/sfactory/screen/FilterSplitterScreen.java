package com.kingcast25.sfactory.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class FilterSplitterScreen extends ThemedContainerScreen<FilterSplitterMenu> {

    private static final String[] SIDES = {"Ahead", "Right", "Left"};

    public FilterSplitterScreen(FilterSplitterMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    @Override
    protected int slotColor(Slot slot) { return slot.hasItem() ? Theme.OUTPUT : Theme.EDGE; }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        for (int i = 0; i < FilterSplitterMenu.FILTERS; i++) {
            Slot slot = menu.getSlot(i);
            int x = leftPos + slot.x + 8;
            g.centeredText(font, SIDES[i], x, topPos + 20, Theme.TEXT);
            if (!slot.hasItem()) g.centeredText(font, "the rest", x, topPos + 52, Theme.DIM);
        }
        g.centeredText(font, "Click a side with an item", leftPos + WIDTH / 2, topPos + 67, Theme.DIM);
    }
}
