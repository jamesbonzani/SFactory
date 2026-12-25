package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.block.entity.NuclearPowerPlantBlockEntity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class NuclearPowerPlantScreen extends ThemedContainerScreen<NuclearPowerPlantMenu> {

    public NuclearPowerPlantScreen(NuclearPowerPlantMenu menu, Inventory playerInv, Component title) { super(menu, playerInv, title); }

    /** Rods per minute, at its speed. */
    @Override
    protected double rate() { return menu.perMinute(NuclearPowerPlantBlockEntity.ROD_TICKS); }

    @Override
    protected int slotColor(Slot slot) { return Theme.FUEL; }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int left = menu.data.get(0);
        gauge(g, 80, 36, 16, 16, left, NuclearPowerPlantBlockEntity.ROD_TICKS, Theme.FUEL,
                Component.literal(left == 0 ? "No fuel rod inside" : "Fuel rod: " + left / 20 + " s left"), mouseX, mouseY);
        g.centeredText(font, "Fuel", leftPos + 64, topPos + 25, Theme.DIM);
        g.centeredText(font, "Waste", leftPos + 112, topPos + 25, Theme.DIM);
        g.centeredText(font, "Waste: " + RecipeInfo.withUnit(rate() * NuclearPowerPlantBlockEntity.WASTE_PER_ROD, false), leftPos + 88, topPos + 58, Theme.DIM);
        g.centeredText(font, RecipeInfo.withUnit(NuclearPowerPlantBlockEntity.WATER_PER_TICK * 1.2 * menu.speed() / Clock.NORMAL, true), leftPos + 88, topPos + 68, Theme.WATER);
        drawWater(g, mouseX, mouseY, menu.data.get(3), menu.data.get(4));
        drawPower(g, mouseX, mouseY, menu.data.get(1) * 10, menu.data.get(2) * 10);
    }
}
