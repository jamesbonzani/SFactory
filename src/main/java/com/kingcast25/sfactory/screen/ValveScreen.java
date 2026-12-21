package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** How much a valve lets through, with buttons to change it. */
public class ValveScreen extends AbstractContainerScreen<ValveMenu> {

    private static final int WIDTH = 190, HEIGHT = 92, BUTTON = 28;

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
        ThemeButton mode = addRenderableWidget(new ThemeButton(leftPos + 8, topPos + 66, WIDTH - 16, 18, Component.literal("Redstone"), () -> false,
                (g, b, mx, my) -> g.centeredText(font, menu.signal() == ValveMenu.CLOSED ? "Redstone closes it" : "Redstone sets how far it opens",
                        b.getX() + b.getWidth() / 2, b.getY() + 5, Theme.TEXT),
                () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ValveMenu.MODE_BUTTON)));
        mode.setTooltip(Tooltip.create(Component.literal("Click to switch. When redstone sets it, a signal of 15 lets through the limit, 0 nothing, and 7 about half.")));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        Theme.panel(g, leftPos, topPos, WIDTH, HEIGHT);
        int signal = menu.signal(), now = signal == ValveMenu.CLOSED ? menu.limit() : menu.limit() * signal / 15;
        String text = menu.limit() == ValveMenu.CLOSED ? "Closed by redstone" : now == 0 ? "Closed" : "At most " + RecipeInfo.withUnit(now, true);
        g.centeredText(font, text, leftPos + WIDTH / 2, topPos + 22, now <= 0 ? Theme.BAD : Theme.TEXT);
        if (signal != ValveMenu.CLOSED) g.centeredText(font, "Signal " + signal + " of 15, limit " + menu.limit(), leftPos + WIDTH / 2, topPos + 32, Theme.DIM);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, title, titleLabelX, titleLabelY, Theme.TEXT);
    }
}
