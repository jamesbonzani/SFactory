package com.kingcast25.sfactory.screen;

import net.minecraft.client.renderer.Rect2i;
import java.util.List;
import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import org.jetbrains.annotations.Nullable;

/** Base of every screen with slots: draws the panel, the title and all the menu's slots. */
public abstract class ThemedContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {

    protected static final int WIDTH = 176, HEIGHT = 166;
    private static final int CLOCK_X = -56, CLOCK_WIDTH = 52, CLOCK_HEIGHT = 134, RATE_Y = 65;
    private static final int GAUGE_Y = 20, GAUGE_W = 8, GAUGE_H = 42;

    protected ThemedContainerScreen(M menu, Inventory playerInv, Component title) {
        this(menu, playerInv, title, 0);
    }

    /** {@code sideWidth} is room kept to the right of the main panel. */
    protected ThemedContainerScreen(M menu, Inventory playerInv, Component title, int sideWidth) {
        super(menu, playerInv, title, WIDTH + sideWidth, HEIGHT);
    }

    /** Where the player types how much the machine should make. */
    private @Nullable EditBox rateBox;

    @Override
    protected void init() {
        super.init();
        if (!(menu instanceof ClockedMenu clocked && clocked.hasClock())) return;
        leftPos -= CLOCK_X / 2; // so that everything together is in the middle
        for (int sign : new int[]{-1, 1}) {
            ThemeButton button = addRenderableWidget(new ThemeButton(leftPos + CLOCK_X + (sign < 0 ? 5 : 27), topPos + 32, 20, 16,
                    Component.literal(sign < 0 ? "-" : "+"), () -> false, () -> {
                // to the next whole step, so that the speed of a typed rate gets round again
                int step = minecraft.hasShiftDown() ? 1_00 : 10_00;
                setSpeed((sign > 0 ? clocked.speed() / step + 1 : (clocked.speed() - 1) / step) * step);
            }));
            button.setTooltip(Tooltip.create(Component.literal("10%, or 1% with Shift")));
        }
        rateBox = addRenderableWidget(new EditBox(font, leftPos + CLOCK_X + 8, topPos + RATE_Y + 3, CLOCK_WIDTH - 16, 10, Component.literal("Made per minute")) {
            @Override public void setFocused(boolean focused) {
                boolean done = isFocused() && !focused;
                super.setFocused(focused);
                if (done) applyRate(getValue());
                // all of it selected, so that typing replaces it
                if (focused) { moveCursorToEnd(false); setHighlightPos(0); }
            }
        });
        rateBox.setBordered(false);
        rateBox.setMaxLength(6);
        rateBox.setTooltip(Tooltip.create(Component.literal("Type how many to make. Faster than normal needs Power Shards")));
    }

    /** What the machine makes per minute at its speed now, in items or buckets. 0 if it has nothing to make. */
    protected double rate() { return 0; }

    /** Whether {@link #rate()} is in buckets. */
    protected boolean rateIsFluid() { return false; }

    private void setSpeed(int speed) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, Math.max(1, speed)); }

    private void applyRate(String typed) {
        try {
            double wanted = Double.parseDouble(typed.replace(',', '.'));
            if (rate() > 0 && menu instanceof ClockedMenu clocked) setSpeed((int) Math.round(Math.min(clocked.maxSpeed(), clocked.speed() * wanted / RecipeInfo.shown(rate(), rateIsFluid()))));
        } catch (NumberFormatException e) {
            // not a number: the box goes back to what it was
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (rateBox == null || !rateBox.isFocused() || event.isEscape()) return super.keyPressed(event);
        if (event.isConfirmation()) setFocused(null);
        else rateBox.keyPressed(event);
        return true; // the inventory key must not close the screen
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (rateBox != null && rateBox.isFocused() && !rateBox.isMouseOver(event.x(), event.y())) setFocused(null);
        return super.mouseClicked(event, doubleClick);
    }

    /** What is drawn outside the panel, so that JEI stays clear of it. */
    public List<Rect2i> besidePanel() {
        return menu instanceof ClockedMenu clocked && clocked.hasClock() ? List.of(new Rect2i(leftPos + CLOCK_X, topPos, CLOCK_WIDTH, clockHeight(clocked))) : List.of();
    }

    private static int clockHeight(ClockedMenu clocked) { return clocked.mostAmplifiers() > 0 ? CLOCK_HEIGHT + 20 : CLOCK_HEIGHT; }

    /** The speed of a machine, the power that takes, its Power Shards and its amplifiers. */
    private void drawClock(GuiGraphicsExtractor g, ClockedMenu clocked, int mouseX, int mouseY) {
        int x = leftPos + CLOCK_X, middle = x + CLOCK_WIDTH / 2, speed = clocked.speed();
        Theme.panel(g, x, topPos, CLOCK_WIDTH, clockHeight(clocked));
        g.centeredText(font, "Speed", middle, topPos + titleLabelY, Theme.DIM);
        g.centeredText(font, RecipeInfo.rounded(speed / 100.0, 100) + "%", middle, topPos + 19, speed > Clock.NORMAL ? Theme.ACCENT : Theme.TEXT);
        g.centeredText(font, !RecipeInfo.perSecond() ? "Per min" : rateIsFluid() ? "mB/t" : "Per sec", middle, topPos + 54, Theme.DIM);
        g.fill(x + 5, topPos + RATE_Y, x + CLOCK_WIDTH - 5, topPos + RATE_Y + 14, rateBox.isFocused() ? Theme.ACCENT : Theme.EDGE);
        g.fill(x + 6, topPos + RATE_Y + 1, x + CLOCK_WIDTH - 6, topPos + RATE_Y + 13, Theme.WELL);
        double rate = rate();
        rateBox.active = rate > 0;
        if (!rateBox.isFocused()) {
            String text = rate > 0 ? RecipeInfo.number(rate, rateIsFluid()) : "";
            if (!text.equals(rateBox.getValue())) rateBox.setValue(text);
        }
        g.centeredText(font, "FE/t", middle, topPos + 84, Theme.DIM);
        g.centeredText(font, String.valueOf(clocked.power()), middle, topPos + 96, Theme.POWER);
        if (isHovering(ClockedMenu.SHARD_X, ClockedMenu.SHARD_Y, 16, 16, mouseX, mouseY) && clocked.maxSpeed() == Clock.NORMAL) {
            g.setTooltipForNextFrame(Component.literal("Each Power Shard allows 50% more speed"), mouseX, mouseY);
        }
        if (clocked.amplifiers() < clocked.mostAmplifiers() && isHovering(ClockedMenu.SHARD_X, ClockedMenu.AMPLIFIER_Y, 16, 16, mouseX, mouseY)) {
            g.setTooltipForNextFrame(Component.literal("Umbrite Amplifiers: " + clocked.amplifiers() + " of " + clocked.mostAmplifiers() + ". Each makes it " + 100 / clocked.mostAmplifiers() + "% more, for more power"), mouseX, mouseY);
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
            Theme.slot(g, leftPos + slot.x, topPos + slot.y, slot.container instanceof Inventory ? Theme.EDGE : slot.x < 0 ? slot.y == ClockedMenu.AMPLIFIER_Y ? Theme.ALTERNATE : Theme.POWER : slotColor(slot));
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

    protected void labelledGauge(GuiGraphicsExtractor g, int x, String label, String unit, int value, int max, int color,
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
