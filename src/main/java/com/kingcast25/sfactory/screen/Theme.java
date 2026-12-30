package com.kingcast25.sfactory.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The look shared by all the mod's screens. Blue is input, orange is output, yellow is power, as on the machines. */
public final class Theme {

    public static final int PANEL = 0xF0202328, EDGE = 0xFF50555E, ACCENT = 0xFFF08224;
    public static final int TEXT = 0xFFFFFFFF, DIM = 0xFFA0A4AB, GOOD = 0xFF78F096, BAD = 0xFFFF6A5A;
    public static final int INPUT = 0xFF34C4E0, OUTPUT = 0xFFF08224, POWER = 0xFFFFCE28, ALTERNATE = 0xFFD88CFF, XENIUM = 0xFF38F0C8;
    public static final int WATER = 0xFF3C8CFF, FUEL = 0xFFFF5A28;
    public static final int BUTTON = 0xFF343840, BUTTON_HOVER = 0xFF464C57, WELL = 0xFF121417, VEIL = 0xB0121417;

    public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, PANEL);
        g.outline(x, y, w, h, EDGE);
    }

    /** x and y are the item's corner, as in {@link net.minecraft.world.inventory.Slot}. */
    public static void slot(GuiGraphicsExtractor g, int x, int y, int edge) {
        g.fill(x, y, x + 16, y + 16, WELL);
        g.outline(x - 1, y - 1, 18, 18, edge);
    }

    /** A gauge that fills from the bottom. */
    public static void gauge(GuiGraphicsExtractor g, int x, int y, int w, int h, int value, int max, int color) {
        g.fill(x, y, x + w, y + h, WELL);
        g.fill(x, y + h - filled(h, value, max), x + w, y + h, color);
        g.outline(x - 1, y - 1, w + 2, h + 2, EDGE);
    }

    /** An arrow that fills from the left. */
    public static void arrow(GuiGraphicsExtractor g, int x, int y, int value, int max) {
        int w = 28, filled = filled(w, value, max);
        for (int i = 0; i < w; i++) {
            int half = i < w - 7 ? 2 : w - 1 - i;
            g.fill(x + i, y + 6 - half, x + i + 1, y + 7 + half, i < filled ? ACCENT : EDGE);
        }
    }

    private static int filled(int size, int value, int max) {
        return max <= 0 ? 0 : (int) Math.min(size, (long) size * value / max);
    }

    private Theme() {}
}
