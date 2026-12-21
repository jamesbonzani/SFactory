package com.kingcast25.sfactory.screen;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

/** A grid of things that aren't slots, with a search. Scrolls when there are more than fit. */
public abstract class GridScreen<M extends AbstractContainerMenu, T> extends AbstractContainerScreen<M> {

    protected static final int WIDTH = 176, COLUMNS = 9, CELL = 18, GRID_X = 8, GRID_Y = 22;

    private final int rows;
    private EditBox search;
    private int scroll;

    protected GridScreen(M menu, Inventory inventory, Component title, int height, int rows) {
        super(menu, inventory, title, WIDTH, height);
        this.rows = rows;
    }

    /** Everything there is, in the order to show it. */
    protected abstract List<T> all();

    protected abstract Component name(T thing);

    protected abstract void drawCell(GuiGraphicsExtractor g, T thing, int x, int y);

    protected abstract void drawTooltip(GuiGraphicsExtractor g, T thing, int mouseX, int mouseY);

    /** {@code thing} is null for an empty cell. */
    protected abstract void clickCell(@Nullable T thing, MouseButtonEvent event);

    /** Outline colour of a slot. */
    protected int slotColor(Slot slot) { return Theme.EDGE; }

    /** As wide as the title leaves room for, at most 70. */
    private int searchWidth() { return Math.clamp(WIDTH - GRID_X - font.width(title) - 8 - 8, 30, 70); }

    @Override
    protected void init() {
        super.init();
        String text = search == null ? "" : search.getValue();
        search = addRenderableWidget(new EditBox(font, leftPos + WIDTH - 8 - searchWidth() + 2, topPos + 7, searchWidth() - 4, 10, Component.literal("Search")));
        search.setBordered(false);
        search.setHint(Component.literal("Search").withColor(Theme.DIM));
        search.setValue(text);
        search.setResponder(typed -> scroll = 0);
    }

    private List<T> shown() {
        String wanted = search.getValue().toLowerCase(Locale.ROOT).strip();
        return all().stream().filter(t -> name(t).getString().toLowerCase(Locale.ROOT).contains(wanted)).toList();
    }

    private int maxScroll() { return Math.max(0, (shown().size() + COLUMNS - 1) / COLUMNS - rows); }

    private boolean isOverGrid(double x, double y) { return isHovering(GRID_X, GRID_Y, COLUMNS * CELL, rows * CELL, x, y); }

    private @Nullable T at(double x, double y) {
        if (!isOverGrid(x, y)) return null;
        int index = (int) (x - leftPos - GRID_X) / CELL + ((int) (y - topPos - GRID_Y) / CELL + scroll) * COLUMNS;
        List<T> things = shown();
        return index < things.size() ? things.get(index) : null;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        Theme.panel(g, leftPos, topPos, WIDTH, imageHeight);
        g.fill(leftPos + WIDTH - 8 - searchWidth() - 1, topPos + 4, leftPos + WIDTH - 7, topPos + 18, search.isFocused() ? Theme.ACCENT : Theme.EDGE);
        g.fill(leftPos + WIDTH - 8 - searchWidth(), topPos + 5, leftPos + WIDTH - 8, topPos + 17, Theme.WELL);
        for (Slot slot : menu.slots) Theme.slot(g, leftPos + slot.x, topPos + slot.y, slotColor(slot));

        scroll = Math.clamp(scroll, 0, maxScroll());
        List<T> things = shown();
        for (int i = 0; i < COLUMNS * rows; i++) {
            int x = leftPos + GRID_X + i % COLUMNS * CELL, y = topPos + GRID_Y + i / COLUMNS * CELL, index = i + scroll * COLUMNS;
            Theme.slot(g, x, y, Theme.EDGE);
            if (index < things.size()) drawCell(g, things.get(index), x, y);
        }
        if (maxScroll() > 0) {
            int height = rows * CELL, bar = Math.max(8, height * rows / (rows + maxScroll()));
            int y = topPos + GRID_Y + (height - bar) * scroll / maxScroll();
            g.fill(leftPos + WIDTH - 5, y, leftPos + WIDTH - 3, y + bar, Theme.ACCENT);
        }
        T hovered = at(mouseX, mouseY);
        if (hovered != null && menu.getCarried().isEmpty()) drawTooltip(g, hovered, mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) { g.text(font, title, GRID_X, 7, Theme.TEXT); }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (search.isFocused() && !search.isMouseOver(event.x(), event.y())) setFocused(null);
        if (!isOverGrid(event.x(), event.y())) return super.mouseClicked(event, doubleClick);
        clickCell(at(event.x(), event.y()), event);
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (!isOverGrid(x, y)) return super.mouseScrolled(x, y, scrollX, scrollY);
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!search.isFocused() || event.isEscape()) return super.keyPressed(event);
        search.keyPressed(event);
        return true; // the inventory key must not close the screen
    }
}
