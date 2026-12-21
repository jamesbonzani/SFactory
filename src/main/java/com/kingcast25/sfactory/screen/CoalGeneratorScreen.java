package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.block.entity.CoalGeneratorBlockEntity;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class CoalGeneratorScreen extends ThemedContainerScreen<CoalGeneratorMenu> {

    public CoalGeneratorScreen(CoalGeneratorMenu menu, Inventory playerInv, Component title) {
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
        g.centeredText(font, burn > 0 ? "Fuel: " + RecipeInfo.withUnit(rate(), false) : "Fuel", leftPos + 88, topPos + 61, Theme.DIM);
        // in the colour of the water gauge, because "Water: " would make it too wide to fit between the gauges' labels
        g.centeredText(font, RecipeInfo.withUnit(CoalGeneratorBlockEntity.WATER_PER_2_TICKS * 0.6 * menu.speed() / Clock.NORMAL, true), leftPos + 88, topPos + 70, Theme.WATER);
        drawWater(g, mouseX, mouseY, menu.getWaterStored(), menu.getWaterCapacity());
        drawPower(g, mouseX, mouseY, menu.getEnergyStored(), menu.getEnergyCapacity());
    }
}
