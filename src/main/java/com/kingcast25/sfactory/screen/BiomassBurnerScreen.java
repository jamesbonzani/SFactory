package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class BiomassBurnerScreen extends ThemedContainerScreen<BiomassBurnerMenu> {

    public BiomassBurnerScreen(BiomassBurnerMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    /** Fuel per minute, at its speed. */
    @Override
    protected double rate() { return menu.perMinute(menu.getMaxBurnTime()); }

    @Override
    protected int slotColor(Slot slot) { return Theme.FUEL; }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        gauge(g, 80, 20, 16, 16, menu.getBurnTime(), menu.getMaxBurnTime(), Theme.FUEL,
                Component.literal("Burning: " + menu.getBurnTime() / 20 + " s left"), mouseX, mouseY);
        int burn = menu.getMaxBurnTime();
        g.centeredText(font, burn > 0 ? "Fuel: " + RecipeInfo.withUnit(rate(), false) : "Fuel", leftPos + 88, topPos + 62, Theme.DIM);
        drawPower(g, mouseX, mouseY, menu.getEnergyStored(), menu.getEnergyCapacity());
    }
}
