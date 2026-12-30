package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.block.entity.NuclearPowerPlantBlockEntity;
import com.kingcast25.sfactory.init.ModFluids;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class NuclearPowerPlantScreen extends ThemedContainerScreen<NuclearPowerPlantMenu> {

    public NuclearPowerPlantScreen(NuclearPowerPlantMenu menu, Inventory playerInv, Component title) { super(menu, playerInv, title); }

    /** Rods per minute, at its speed. */
    @Override
    protected double rate() { return menu.perMinute(menu.data.get(5)); }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new ThemeButton(leftPos + 128, topPos + 4, 42, 13, Component.literal("Power or steam"), menu::makesSteam,
                (g, b, mx, my) -> g.centeredText(font, menu.makesSteam() ? "Steam" : "Power", b.getX() + b.getWidth() / 2, b.getY() + 3, Theme.TEXT),
                () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0)))
                .setTooltip(Tooltip.create(Component.literal("Click to switch between making power and making steam for Steam Turbines")));
    }

    @Override
    protected int slotColor(Slot slot) { return Theme.FUEL; }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int left = menu.data.get(0);
        gauge(g, 80, 36, 16, 16, left, menu.data.get(5), Theme.FUEL,
                Component.literal(left == 0 ? "No fuel rod inside" : "Fuel rod: " + left / 20 + " s left"), mouseX, mouseY);
        g.centeredText(font, "Fuel", leftPos + 64, topPos + 25, Theme.DIM);
        g.centeredText(font, "Waste", leftPos + 112, topPos + 25, Theme.DIM);
        g.centeredText(font, "Waste: " + RecipeInfo.withUnit(rate() * NuclearPowerPlantBlockEntity.WASTE_PER_ROD, false), leftPos + 88, topPos + 58, Theme.DIM);
        g.centeredText(font, RecipeInfo.withUnit(NuclearPowerPlantBlockEntity.WATER_PER_TICK * 1.2 * menu.speed() / Clock.NORMAL, true), leftPos + 88, topPos + 68, Theme.WATER);
        drawWater(g, mouseX, mouseY, menu.data.get(3), menu.data.get(4));
        if (menu.makesSteam()) labelledGauge(g, 152, "Steam", "mB", menu.data.get(7), menu.data.get(4), ModFluids.STEAM_COLOR, mouseX, mouseY);
        else drawPower(g, mouseX, mouseY, menu.data.get(1) * 10, menu.data.get(2) * 10);
    }
}
