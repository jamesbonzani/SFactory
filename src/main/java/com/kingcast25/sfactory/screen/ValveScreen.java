package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** How much a valve lets through, with buttons to change it. */
public class ValveScreen extends AbstractContainerScreen<ValveMenu> {

    private static final int WIDTH = 190, HEIGHT = 70, BUTTON = 28;

    public ValveScreen(ValveMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title, WIDTH, HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < ValveMenu.STEPS.length; i++) {
            int button = i, step = ValveMenu.STEPS[i];
            addRenderableWidget(new ThemeButton(leftPos + 8 + i * (BUTTON + 1), topPos + 44, BUTTON, 18,
                    Component.literal((step > 0 ? "+" : "") + step), () -> false,
                    () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button)));
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        Theme.panel(g, leftPos, topPos, WIDTH, HEIGHT);
        g.centeredText(font, menu.limit() == ValveMenu.CLOSED ? "Closed by redstone" : menu.limit() == 0 ? "Closed" : "At most " + RecipeInfo.withUnit(menu.limit(), true), leftPos + WIDTH / 2, topPos + 26,
                menu.limit() <= 0 ? Theme.BAD : Theme.TEXT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, title, titleLabelX, titleLabelY, Theme.TEXT);
    }
}
