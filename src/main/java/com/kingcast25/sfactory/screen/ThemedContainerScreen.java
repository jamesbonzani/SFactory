package com.kingcast25.sfactory.screen;

import net.minecraft.client.renderer.Rect2i;
import java.util.List;
import com.kingcast25.sfactory.block.entity.Clock;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Base of every screen with slots: draws the panel, the title and all the menu's slots. */
public abstract class ThemedContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {

    protected static final int WIDTH = 176, HEIGHT = 166;
    private static final int CLOCK_X = -56, CLOCK_WIDTH = 52, CLOCK_HEIGHT = 110;
    private static final int GAUGE_Y = 20, GAUGE_W = 8, GAUGE_H = 42;

    protected ThemedContainerScreen(M menu, Inventory playerInv, Component title) {
        this(menu, playerInv, title, 0);
    }

    /** {@code sideWidth} is room kept to the right of the main panel. */
    protected ThemedContainerScreen(M menu, Inventory playerInv, Component title, int sideWidth) {
        super(menu, playerInv, title, WIDTH + sideWidth, HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        if (!(menu instanceof ClockedMenu clocked && clocked.hasClock())) return;
        leftPos -= CLOCK_X / 2; // so that everything together is in the middle
        for (int sign : new int[]{-1, 1}) {
            ThemeButton button = addRenderableWidget(new ThemeButton(leftPos + CLOCK_X + (sign < 0 ? 5 : 27), topPos + 32, 20, 16,
                    Component.literal(sign < 0 ? "-" : "+"), () -> false, () -> {
                int speed = Math.clamp(clocked.speed() + sign * (minecraft.hasShiftDown() ? 1 : 10), 1, clocked.maxSpeed());
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, speed);
            }));
            button.setTooltip(Tooltip.create(Component.literal("10%, or 1% with Shift")));
        }
    }

    /** What is drawn outside the panel, so that JEI stays clear of it. */
    public List<Rect2i> besidePanel() {
        return menu instanceof ClockedMenu clocked && clocked.hasClock() ? List.of(new Rect2i(leftPos + CLOCK_X, topPos, CLOCK_WIDTH, CLOCK_HEIGHT)) : List.of();
    }

    /** The speed of a machine, the power that takes, and its Power Shards. */
    private void drawClock(GuiGraphicsExtractor g, ClockedMenu clocked, int mouseX, int mouseY) {
        int x = leftPos + CLOCK_X, middle = x + CLOCK_WIDTH / 2, speed = clocked.speed();
        Theme.panel(g, x, topPos, CLOCK_WIDTH, CLOCK_HEIGHT);
        g.centeredText(font, "Speed", middle, topPos + titleLabelY, Theme.DIM);
        g.centeredText(font, speed + "%", middle, topPos + 19, speed > 100 ? Theme.ACCENT : Theme.TEXT);
        g.centeredText(font, "Power", middle, topPos + 54, Theme.DIM);
        g.centeredText(font, Math.round(100 * Clock.powerFactor(speed)) + "%", middle, topPos + 66, Theme.POWER);
        if (isHovering(ClockedMenu.SHARD_X, ClockedMenu.SHARD_Y, 16, 16, mouseX, mouseY) && clocked.maxSpeed() == 100) {
            g.setTooltipForNextFrame(Component.literal("Each Power Shard allows 50% more speed"), mouseX, mouseY);
        }
    }

    /** Draws what is specific to this machine, on top of the panel and slots. */
    protected abstract void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY);

    /** Outline colour of a machine slot. */
    protected int slotColor(Slot slot) { return Theme.EDGE; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        Theme.panel(g, leftPos, topPos, WIDTH, HEIGHT);
        g.fill(leftPos + 7, topPos + 79, leftPos + WIDTH - 7, topPos + 80, Theme.EDGE);
        if (menu instanceof ClockedMenu clocked && clocked.hasClock()) drawClock(g, clocked, mouseX, mouseY);
        for (Slot slot : menu.slots) {
            Theme.slot(g, leftPos + slot.x, topPos + slot.y, slot.container instanceof Inventory ? Theme.EDGE : slot.x < 0 ? Theme.POWER : slotColor(slot));
        }
        drawMachine(g, mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, title, titleLabelX, titleLabelY, Theme.TEXT);
    }

    protected void drawPower(GuiGraphicsExtractor g, int mouseX, int mouseY, int stored, int capacity) {
        labelledGauge(g, 152, "Power", "FE", stored, capacity, Theme.POWER, mouseX, mouseY);
    }

    protected void drawWater(GuiGraphicsExtractor g, int mouseX, int mouseY, int stored, int capacity) {
        drawFluid(g, "Water", Theme.WATER, mouseX, mouseY, stored, capacity);
    }

    protected void drawFluid(GuiGraphicsExtractor g, String label, int color, int mouseX, int mouseY, int stored, int capacity) {
        labelledGauge(g, 16, label, "mB", stored, capacity, color, mouseX, mouseY);
    }

    private void labelledGauge(GuiGraphicsExtractor g, int x, String label, String unit, int value, int max, int color,
                               int mouseX, int mouseY) {
        gauge(g, x, GAUGE_Y, GAUGE_W, GAUGE_H, value, max, color,
                Component.literal(label + ": " + value + " / " + max + " " + unit), mouseX, mouseY);
        g.centeredText(font, label, leftPos + x + GAUGE_W / 2, topPos + GAUGE_Y + GAUGE_H + 5, Theme.DIM);
    }

    /** A gauge with the exact amount as its tooltip. Position is relative to the panel. */
    protected void gauge(GuiGraphicsExtractor g, int x, int y, int w, int h, int value, int max, int color,
                         Component tooltip, int mouseX, int mouseY) {
        Theme.gauge(g, leftPos + x, topPos + y, w, h, value, max, color);
        if (isHovering(x, y, w, h, mouseX, mouseY)) g.setTooltipForNextFrame(tooltip, mouseX, mouseY);
    }
}
