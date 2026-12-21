package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.MinerBlockEntity;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class MinerScreen extends ThemedContainerScreen<MinerMenu> {

    public MinerScreen(MinerMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    @Override
    protected int slotColor(Slot slot) { return Theme.OUTPUT; }

    @Override
    protected double rate() { return menu.perMinute(menu.getMaxProgress()) * MinerBlockEntity.STEPS; } // its progress counts steps, not ticks

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        Theme.arrow(g, leftPos + 14, topPos + 33, menu.getProgress(), menu.getMaxProgress());
        if (menu.getMaxProgress() > 0) {
            g.centeredText(font, RecipeInfo.withUnit(rate(), false), leftPos + 87, topPos + 63, Theme.OUTPUT);
        }
        drawPower(g, mouseX, mouseY, menu.getEnergyStored(), menu.getEnergyCapacity());
    }
}
