package com.kingcast25.sfactory.screen;

import net.minecraft.core.Vec3i;
import com.kingcast25.sfactory.item.BuildingStock;
import com.kingcast25.sfactory.item.Blueprint;
import com.kingcast25.sfactory.item.BlueprintItem;
import com.kingcast25.sfactory.network.BlueprintPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.List;
import java.util.Map;

/** The menu of a Blueprint: its name, the parts it takes, and buttons to save, copy or clear it. */
public class BlueprintScreen extends PanelScreen {

    private static final int WIDTH = 276, HEIGHT = 222, PAD = 8, PARTS_Y = 66, COLUMNS = 4, ROWS = 6, ROW_H = 20;

    private final ItemStack stack;
    private final boolean saved;
    private final Blueprint blueprint;
    private final int leftOut;
    private final List<Map.Entry<Item, Integer>> parts;
    private EditBox name;

    @Override
    protected boolean isWriting() { return name.isFocused(); }
    private int left, top;

    /** {@code leftOut} is how many blocks in the marked area can't be saved. */
    public BlueprintScreen(ItemStack stack, Blueprint blueprint, int leftOut) {
        super(Component.translatable("item.sfactory.blueprint"));
        this.stack = stack;
        this.saved = BlueprintItem.saved(stack) != null;
        this.blueprint = blueprint;
        this.leftOut = leftOut;
        this.parts = List.copyOf(blueprint.parts().entrySet());
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        String text = name != null ? name.getValue() : stack.has(DataComponents.CUSTOM_NAME) ? stack.getHoverName().getString() : "";
        name = addRenderableWidget(new EditBox(font, left + PAD, top + 22, WIDTH - 2 * PAD, 18, Component.literal("Name")));
        name.setMaxLength(50);
        name.setHint(Component.literal("Name").withColor(Theme.DIM));
        name.setValue(text);
        setInitialFocus(name);

        BlueprintItem.Action[] actions = saved ? new BlueprintItem.Action[]{BlueprintItem.Action.RENAME, BlueprintItem.Action.COPY, BlueprintItem.Action.TEXT, BlueprintItem.Action.CLEAR}
                : new BlueprintItem.Action[]{BlueprintItem.Action.SAVE, BlueprintItem.Action.PASTE, BlueprintItem.Action.CLEAR};
        int w = (WIDTH - 2 * PAD) / actions.length;
        for (int i = 0; i < actions.length; i++) {
            BlueprintItem.Action action = actions[i];
            String label = switch (action) {
                case SAVE -> "Save";
                case RENAME -> "Rename";
                case COPY -> "Copy";
                case TEXT -> "Copy text";
                case PASTE -> "Paste text";
                case CLEAR -> saved ? "Erase" : "Start over";
                case MIRROR, CHOOSE, STORE, TAKE -> throw new IllegalArgumentException(); // have no button here
            };
            ThemeButton button = addRenderableWidget(new ThemeButton(left + PAD + i * w, top + HEIGHT - PAD - 20, w - 2, 20,
                    Component.literal(label), () -> false, () -> {
                if (action == BlueprintItem.Action.TEXT) {
                    minecraft.keyboardHandler.setClipboard(blueprint.toText(name.getValue().strip()));
                    minecraft.player.sendOverlayMessage(Component.literal("Copied as text"));
                } else {
                    ClientPacketDistributor.sendToServer(new BlueprintPayload(action, action == BlueprintItem.Action.PASTE ? minecraft.keyboardHandler.getClipboard() : name.getValue()));
                }
                onClose();
            }));
            if (action == BlueprintItem.Action.COPY) button.setTooltip(Tooltip.create(Component.literal("Takes a blank Blueprint")));
            if (action == BlueprintItem.Action.TEXT) button.setTooltip(Tooltip.create(Component.literal("To share, or to paste into a blank Blueprint")));
            if (action == BlueprintItem.Action.PASTE) button.setTooltip(Tooltip.create(Component.literal("Makes this the blueprint that was copied as text")));
            button.active = action != BlueprintItem.Action.SAVE || !parts.isEmpty();
        }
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
        String size = blueprint.size().equals(Vec3i.ZERO) ? "" : BlueprintItem.describe(blueprint.size());
        g.text(font, size, left + WIDTH - PAD - font.width(size), top + PAD, Theme.DIM);
        if (leftOut > 0) g.text(font, leftOut + (leftOut == 1 ? " block" : " blocks") + " cannot be saved, marked in red", left + PAD, top + 48, Theme.BAD);
        else g.text(font, parts.isEmpty() ? BlueprintItem.marked(stack, minecraft.level) == null ? "Click the corners of what you want to save"
                : "There is nothing here that can be saved" : "Takes these parts", left + PAD, top + 48, Theme.TEXT);

        drawParts(g, font, parts, left + PAD, top + PARTS_Y, COLUMNS, ROWS, WIDTH - 2 * PAD, mx, my);
    }

    /** How many of each part there are and how many it takes. */
    static void drawParts(GuiGraphicsExtractor g, Font font, List<Map.Entry<Item, Integer>> parts, int left, int top, int columns, int rows, int width, int mx, int my) {
        Player player = Minecraft.getInstance().player;
        boolean free = player.isCreative(), more = parts.size() > columns * rows;
        int shown = more ? columns * rows - 1 : parts.size(), w = width / columns;
        for (int i = 0; i < shown; i++) {
            ItemStack item = new ItemStack(parts.get(i).getKey());
            int need = parts.get(i).getValue(), have = BuildingStock.count(player, item.getItem());
            int x = left + i % columns * w, y = top + i / columns * ROW_H;
            g.item(item, x, y);
            g.text(font, free ? "" + need : have + "/" + need, x + 18, y + 4, free || have >= need ? Theme.GOOD : Theme.BAD);
            if (mx >= x && mx < x + w && my >= y && my < y + ROW_H) g.setTooltipForNextFrame(item.getHoverName(), mx, my);
        }
        if (more) g.text(font, "+" + (parts.size() - shown) + " more", left + (columns - 1) * w, top + (rows - 1) * ROW_H + 4, Theme.DIM);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
