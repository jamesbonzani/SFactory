package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.item.Blueprint;
import com.kingcast25.sfactory.item.BlueprintCacheItem;
import com.kingcast25.sfactory.item.BlueprintItem;
import com.kingcast25.sfactory.network.BlueprintPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The menu of a Blueprint Cache: its Blueprints by name on the left, and what the chosen one takes on the right. */
public class BlueprintCacheScreen extends PanelScreen {

    private static final int WIDTH = 296, HEIGHT = 222, PAD = 8, LIST_Y = 22, LIST_W = 124, ROW_H = 18, ROWS = 9, PARTS_X = LIST_W + 2 * PAD + 4;

    private final List<ThemeButton> rows = new ArrayList<>();
    private ThemeButton take, text;
    private ItemStack cache = ItemStack.EMPTY;
    private List<ItemStack> contents = List.of();
    private List<Map.Entry<Item, Integer>> parts = List.of();
    private int left, top, scroll;

    public BlueprintCacheScreen() { super(Component.translatable("item.sfactory.blueprint_cache")); }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        rows.clear();
        for (int i = 0; i < ROWS; i++) {
            int row = i;
            rows.add(addRenderableWidget(new ThemeButton(left + PAD, top + LIST_Y + i * ROW_H, LIST_W, ROW_H - 2, Component.literal("Blueprint " + (i + 1)),
                    () -> row + scroll == BlueprintCacheItem.chosen(cache),
                    (g, b, mx, my) -> {
                        if (row + scroll < contents.size()) g.text(font, font.plainSubstrByWidth(contents.get(row + scroll).getHoverName().getString(), LIST_W - 8), b.getX() + 4, b.getY() + 4, Theme.TEXT);
                    },
                    () -> send(BlueprintItem.Action.CHOOSE, row + scroll))));
        }
        int y = top + HEIGHT - PAD - 20, w = (WIDTH - 2 * PAD) / 3;
        ThemeButton store = addRenderableWidget(new ThemeButton(left + PAD, y, w - 2, 20, Component.literal("Store all"), () -> false, () -> send(BlueprintItem.Action.STORE, 0)));
        store.setTooltip(Tooltip.create(Component.literal("Puts in every saved Blueprint you carry")));
        take = addRenderableWidget(new ThemeButton(left + PAD + w, y, w - 2, 20, Component.literal("Take out"), () -> false,
                () -> send(BlueprintItem.Action.TAKE, BlueprintCacheItem.chosen(cache))));
        text = addRenderableWidget(new ThemeButton(left + PAD + 2 * w, y, w - 2, 20, Component.literal("Copy text"), () -> false, () -> {
            minecraft.keyboardHandler.setClipboard(BlueprintItem.saved(cache).toText(BlueprintItem.sheet(cache).getHoverName().getString()));
            minecraft.player.sendOverlayMessage(Component.literal("Copied as text"));
        }));
        update();
    }

    private static void send(BlueprintItem.Action action, int which) { ClientPacketDistributor.sendToServer(new BlueprintPayload(action, "" + which)); }

    /** The server changes the cache in hand after each click. */
    @Override
    public void tick() {
        if (BlueprintItem.heldBy(minecraft.player) != cache) update();
    }

    private void update() {
        cache = BlueprintItem.heldBy(minecraft.player);
        if (!(cache.getItem() instanceof BlueprintCacheItem)) {
            onClose();
            return;
        }
        contents = BlueprintCacheItem.contents(cache);
        Blueprint chosen = BlueprintItem.saved(cache);
        parts = chosen == null ? List.of() : List.copyOf(chosen.parts().entrySet());
        take.active = text.active = chosen != null;
        scroll(0);
    }

    private void scroll(int by) {
        scroll = Math.clamp(scroll + by, 0, Math.max(0, contents.size() - ROWS));
        for (int i = 0; i < ROWS; i++) rows.get(i).visible = i + scroll < contents.size();
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll(-(int) Math.signum(scrollY));
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractBackground(g, mx, my, partialTick);
        Theme.panel(g, left, top, WIDTH, HEIGHT);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractRenderState(g, mx, my, partialTick);
        g.text(font, title, left + PAD, top + PAD, Theme.TEXT);
        String count = contents.size() + "/" + BlueprintCacheItem.SLOTS;
        g.text(font, count, left + WIDTH - PAD - font.width(count), top + PAD, Theme.DIM);
        if (contents.size() > ROWS) {
            int height = ROWS * ROW_H - 2, bar = height * ROWS / contents.size(), y = top + LIST_Y + (height - bar) * scroll / (contents.size() - ROWS);
            g.fill(left + PAD + LIST_W + 3, y, left + PAD + LIST_W + 5, y + bar, Theme.ACCENT);
        }
        Blueprint chosen = BlueprintItem.saved(cache);
        if (chosen == null) {
            g.textWithWordWrap(font, Component.literal("Empty. Carry your saved Blueprints and press Store all"), left + PAD, top + LIST_Y + 4, WIDTH - 2 * PAD, Theme.DIM);
            return;
        }
        g.text(font, BlueprintItem.describe(chosen.size()) + ", takes", left + PARTS_X, top + LIST_Y + 4, Theme.DIM);
        BlueprintScreen.drawParts(g, font, parts, left + PARTS_X, top + LIST_Y + 18, 2, 7, WIDTH - PARTS_X - PAD, mx, my);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
