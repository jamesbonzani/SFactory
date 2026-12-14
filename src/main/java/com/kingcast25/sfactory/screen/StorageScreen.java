package com.kingcast25.sfactory.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.kingcast25.sfactory.network.StorageClickPayload;
import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.Nullable;

/** Everything in the Dimensional Storage in a grid, with a search. Scrolls when there is more than fits. */
public class StorageScreen extends AbstractContainerScreen<StorageMenu> {

    private static final int WIDTH = 176, HEIGHT = StorageMenu.INVENTORY_Y + 82, COLUMNS = 9, CELL = 18, GRID_X = 8, GRID_Y = 22;
    private static final float COUNT_SCALE = 0.75f;

    private EditBox search;
    private int scroll;

    public StorageScreen(StorageMenu menu, Inventory inventory, Component title) { super(menu, inventory, title, WIDTH, HEIGHT); }

    @Override
    protected void init() {
        super.init();
        String text = search == null ? "" : search.getValue();
        search = addRenderableWidget(new EditBox(font, leftPos + WIDTH - 8 - 66, topPos + 7, 64, 10, Component.literal("Search")));
        search.setBordered(false);
        search.setHint(Component.literal("Search").withColor(Theme.DIM));
        search.setValue(text);
        search.setResponder(typed -> scroll = 0);
    }

    private List<DimensionalStorage.Entry> shown() {
        String wanted = search.getValue().toLowerCase(Locale.ROOT).strip();
        return DimensionalStorage.client.items().stream().filter(e -> name(e).contains(wanted)).sorted(Comparator.comparing(StorageScreen::name)).toList();
    }

    private static String name(DimensionalStorage.Entry entry) { return entry.item().getHoverName().getString().toLowerCase(Locale.ROOT); }

    private int maxScroll() { return Math.max(0, (shown().size() + COLUMNS - 1) / COLUMNS - StorageMenu.ROWS); }

    private boolean isOverGrid(double x, double y) { return isHovering(GRID_X, GRID_Y, COLUMNS * CELL, StorageMenu.ROWS * CELL, x, y); }

    private @Nullable DimensionalStorage.Entry at(double x, double y) {
        if (!isOverGrid(x, y)) return null;
        int index = (int) (x - leftPos - GRID_X) / CELL + ((int) (y - topPos - GRID_Y) / CELL + scroll) * COLUMNS;
        List<DimensionalStorage.Entry> items = shown();
        return index < items.size() ? items.get(index) : null;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        Theme.panel(g, leftPos, topPos, WIDTH, HEIGHT);
        g.fill(leftPos + WIDTH - 77, topPos + 4, leftPos + WIDTH - 7, topPos + 18, search.isFocused() ? Theme.ACCENT : Theme.EDGE);
        g.fill(leftPos + WIDTH - 76, topPos + 5, leftPos + WIDTH - 8, topPos + 17, Theme.WELL);
        for (Slot slot : menu.slots) Theme.slot(g, leftPos + slot.x, topPos + slot.y, Theme.EDGE);
        scroll = Math.clamp(scroll, 0, maxScroll());
        List<DimensionalStorage.Entry> items = shown();
        for (int i = 0; i < COLUMNS * StorageMenu.ROWS; i++) {
            int x = leftPos + GRID_X + i % COLUMNS * CELL, y = topPos + GRID_Y + i / COLUMNS * CELL, index = i + scroll * COLUMNS;
            Theme.slot(g, x, y, Theme.EDGE);
            if (index >= items.size()) continue;
            DimensionalStorage.Entry entry = items.get(index);
            ItemStack stack = entry.item().toStack(1);
            g.item(stack, x, y);
            g.itemDecorations(font, stack, x, y, "");
            // small, so that three digits stay inside the slot
            String count = "" + entry.count();
            g.pose().pushMatrix();
            g.pose().translate(x + 17 - font.width(count) * COUNT_SCALE, y + 17 - 8 * COUNT_SCALE);
            g.pose().scale(COUNT_SCALE, COUNT_SCALE);
            g.text(font, count, 0, 0, Theme.TEXT);
            g.pose().popMatrix();
        }
        if (maxScroll() > 0) {
            int height = StorageMenu.ROWS * CELL, bar = Math.max(8, height * StorageMenu.ROWS / (StorageMenu.ROWS + maxScroll()));
            int y = topPos + GRID_Y + (height - bar) * scroll / maxScroll();
            g.fill(leftPos + WIDTH - 5, y, leftPos + WIDTH - 3, y + bar, Theme.ACCENT);
        }
        DimensionalStorage.Entry hovered = at(mouseX, mouseY);
        if (hovered != null && menu.getCarried().isEmpty()) g.setTooltipForNextFrame(font, hovered.item().toStack(1), mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, title, GRID_X, 7, Theme.TEXT);
        int used = DimensionalStorage.client.items().size(), room = DimensionalStorage.client.kinds();
        String text = room == 0 && used == 0 ? "Place a Dimensional Storage to use this" : used + " of " + room + " kinds of items";
        g.text(font, text, GRID_X, StorageMenu.INVENTORY_Y - 18, used >= room ? Theme.BAD : Theme.DIM);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (search.isFocused() && !search.isMouseOver(event.x(), event.y())) setFocused(null);
        if (!isOverGrid(event.x(), event.y())) return super.mouseClicked(event, doubleClick);
        DimensionalStorage.Entry entry = at(event.x(), event.y());
        if (entry == null && menu.getCarried().isEmpty()) return true;
        ClientPacketDistributor.sendToServer(new StorageClickPayload(menu.containerId, entry == null ? ItemStack.EMPTY : entry.item().toStack(1),
                event.button() == InputConstants.MOUSE_BUTTON_RIGHT ? StorageClickPayload.Action.ONE : event.hasShiftDown() ? StorageClickPayload.Action.TO_INVENTORY : StorageClickPayload.Action.STACK));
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
