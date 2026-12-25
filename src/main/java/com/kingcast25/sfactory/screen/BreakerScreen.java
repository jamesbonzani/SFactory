package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.BreakerBlock.Position;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The switch of a breaker, its priority, and whether it resets by itself. */
public class BreakerScreen extends AbstractContainerScreen<BreakerMenu> {

    private static final int WIDTH = 190, HEIGHT = 106;

    public BreakerScreen(BreakerMenu menu, Inventory playerInv, Component title) { super(menu, playerInv, title, WIDTH, HEIGHT); }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new ThemeButton(leftPos + 8, topPos + 36, WIDTH - 16, 18, Component.literal("Switch"), () -> false,
                (g, b, mx, my) -> centre(g, b, menu.position() == Position.ON ? "Switch off" : menu.position() == Position.OFF ? "Switch on" : "Reset"), () -> press(BreakerMenu.SWITCH)));
        Tooltip priority = Tooltip.create(Component.literal("When power runs short, breakers with a low priority trip first. 9 stays on the longest."));
        addRenderableWidget(new ThemeButton(leftPos + 8, topPos + 58, 28, 18, Component.literal("-1"), () -> false, () -> press(BreakerMenu.LOWER))).setTooltip(priority);
        addRenderableWidget(new ThemeButton(leftPos + WIDTH - 36, topPos + 58, 28, 18, Component.literal("+1"), () -> false, () -> press(BreakerMenu.RAISE))).setTooltip(priority);
        addRenderableWidget(new ThemeButton(leftPos + 8, topPos + 80, WIDTH - 16, 18, Component.literal("Reset by itself"), menu::resets,
                (g, b, mx, my) -> centre(g, b, menu.resets() ? "Resets by itself" : "Stays off until reset"), () -> press(BreakerMenu.RESETS)))
                .setTooltip(Tooltip.create(Component.literal("By itself, it switches on again once the generators can make enough for what is behind it. A high priority goes first.")));
    }

    private void press(int button) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button); }

    private void centre(GuiGraphicsExtractor g, net.minecraft.client.gui.components.AbstractWidget b, String text) {
        g.centeredText(font, text, b.getX() + b.getWidth() / 2, b.getY() + 5, Theme.TEXT);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        Theme.panel(g, leftPos, topPos, WIDTH, HEIGHT);
        String text = menu.isHeld() ? "Held off by redstone" : switch (menu.position()) {
            case ON -> "On";
            case OFF -> "Switched off";
            case TRIPPED -> "Tripped: not enough power";
        };
        g.centeredText(font, text, leftPos + WIDTH / 2, topPos + 22, menu.position() == Position.ON ? Theme.GOOD : Theme.BAD);
        g.centeredText(font, "Priority " + menu.priority(), leftPos + WIDTH / 2, topPos + 63, Theme.TEXT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) { g.text(font, title, titleLabelX, titleLabelY, Theme.TEXT); }
}
