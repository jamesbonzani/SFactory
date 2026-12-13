package com.kingcast25.satisfactorycraft.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class CoalGeneratorScreen extends ThemedContainerScreen<CoalGeneratorMenu> {

    public CoalGeneratorScreen(CoalGeneratorMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    @Override
    protected int slotColor(Slot slot) { return Theme.FUEL; }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        gauge(g, 80, 20, 16, 16, menu.getBurnTime(), menu.getMaxBurnTime(), Theme.FUEL,
                Component.literal("Burning: " + menu.getBurnTime() / 20 + " s left"), mouseX, mouseY);
        g.centeredText(font, "Fuel", leftPos + 88, topPos + 62, Theme.DIM);
        drawWater(g, mouseX, mouseY, menu.getWaterStored(), menu.getWaterCapacity());
        drawPower(g, mouseX, mouseY, menu.getEnergyStored(), menu.getEnergyCapacity());
    }
}
