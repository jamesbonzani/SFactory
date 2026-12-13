package com.kingcast25.sfactory.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Base of every screen with slots: draws the panel, the title and all the menu's slots. */
public abstract class ThemedContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {

    protected static final int WIDTH = 176, HEIGHT = 166;
    private static final int GAUGE_Y = 20, GAUGE_W = 8, GAUGE_H = 42;

    protected ThemedContainerScreen(M menu, Inventory playerInv, Component title) {
        this(menu, playerInv, title, 0);
    }

    /** {@code sideWidth} is room kept to the right of the main panel. */
    protected ThemedContainerScreen(M menu, Inventory playerInv, Component title, int sideWidth) {
        super(menu, playerInv, title, WIDTH + sideWidth, HEIGHT);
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
        for (Slot slot : menu.slots) {
            Theme.slot(g, leftPos + slot.x, topPos + slot.y, slot.container instanceof Inventory ? Theme.EDGE : slotColor(slot));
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
