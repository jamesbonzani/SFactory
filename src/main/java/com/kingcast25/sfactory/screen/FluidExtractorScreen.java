package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.FluidExtractorBlockEntity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class FluidExtractorScreen extends ThemedContainerScreen<FluidExtractorMenu> {

    public FluidExtractorScreen(FluidExtractorMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        boolean enough = menu.getSourceCount() >= FluidExtractorBlockEntity.SOURCES_NEEDED;
        g.centeredText(font, "Water sources: " + menu.getSourceCount(), leftPos + WIDTH / 2, topPos + 32, enough ? Theme.GOOD : Theme.BAD);
        if (!enough) g.centeredText(font, "Needs 2 beside or below it", leftPos + WIDTH / 2, topPos + 44, Theme.DIM);
        drawWater(g, mouseX, mouseY, menu.getWaterStored(), menu.getWaterCapacity());
        drawPower(g, mouseX, mouseY, menu.getEnergyStored(), menu.getEnergyCapacity());
    }
}
