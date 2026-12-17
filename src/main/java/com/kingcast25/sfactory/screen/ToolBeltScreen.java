package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.SFactoryClient;
import com.kingcast25.sfactory.item.ToolBeltItem;
import com.kingcast25.sfactory.network.ToolBeltPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * The Tool Belt's ring: point at a tool and let go of the key (or click) to take it in hand. Letting go without pointing at one
 * keeps it open, to click one; pressing the key again closes it.
 */
public class ToolBeltScreen extends Screen {

    private static final int RADIUS = 56, BOX = 24, DEAD_ZONE = 16;

    private final NonNullList<ItemStack> tools;
    private int hovered = -1;
    /** While the press that opened it lasts; the key repeats then. */
    private boolean held = true;
    /** Where the tool in hand goes back to, or -1. */
    private final int out;

    public ToolBeltScreen(ItemStack belt, ItemStack inHand) {
        super(belt.getHoverName());
        tools = ToolBeltItem.tools(belt);
        int out = ToolBeltItem.out(belt);
        this.out = out >= 0 && tools.get(out).isEmpty() && ToolBeltItem.fits(inHand) ? out : -1;
        if (this.out >= 0) tools.set(out, inHand); // the held tool shows where it goes back to
    }

    private static double angle(int slot) {
        return 2 * Math.PI * slot / ToolBeltItem.SLOTS - Math.PI / 2; // the first at the top, then clockwise
    }

    private int slotAt(int mx, int my) {
        double dx = mx - width / 2.0, dy = my - height / 2.0;
        if (dx * dx + dy * dy < DEAD_ZONE * DEAD_ZONE) return -1;
        double step = 2 * Math.PI / ToolBeltItem.SLOTS;
        double a = Math.atan2(dy, dx) + Math.PI / 2 + step / 2;
        return (int) Math.floor(((a % (2 * Math.PI)) + 2 * Math.PI) % (2 * Math.PI) / step);
    }

    private void choose() {
        if (hovered >= 0) ClientPacketDistributor.sendToServer(new ToolBeltPayload(hovered));
        onClose();
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (SFactoryClient.TOOL_BELT_KEY.matches(event)) {
            if (hovered >= 0) choose();
            held = false;
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (SFactoryClient.TOOL_BELT_KEY.matches(event)) {
            if (!held) choose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        choose();
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractRenderState(g, mx, my, partialTick);
        hovered = slotAt(mx, my);
        int cx = width / 2, cy = height / 2;
        for (int i = 0; i < ToolBeltItem.SLOTS; i++) {
            int x = cx + (int) Math.round(Math.cos(angle(i)) * RADIUS) - BOX / 2;
            int y = cy + (int) Math.round(Math.sin(angle(i)) * RADIUS) - BOX / 2;
            if (i == hovered) g.fill(x - 1, y - 1, x + BOX + 1, y + BOX + 1, Theme.ACCENT);
            Theme.panel(g, x, y, BOX, BOX);
            g.item(tools.get(i), x + 4, y + 4);
        }
        Component label = hovered < 0 ? Component.literal("Keep what you hold")
                : tools.get(hovered).isEmpty() || hovered == out ? Component.literal("Put away what you hold")
                : tools.get(hovered).getHoverName();
        g.centeredText(font, label, cx, cy - 4, Theme.TEXT);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
