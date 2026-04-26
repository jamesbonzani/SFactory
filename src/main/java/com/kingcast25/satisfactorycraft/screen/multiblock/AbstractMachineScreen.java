package com.kingcast25.satisfactorycraft.screen.multiblock;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Base screen class for multiblock machine GUIs.
 *
 * Provides:
 *  - Standard 176x166 GUI size and inventoryLabelY
 *  - Shared color constants
 *  - drawSlotHole() helper
 *  - renderBg() handling: background, machine slots, player slots, divider, progress arrow
 *  - render() calling renderTooltip()
 *
 * Subclasses provide:
 *  - getArrowFillColor() — the fill color for the progress arrow
 *  - renderMachineSlots(g) — draw slot holes at machine-specific positions
 *  - renderMachineExtras(g, partial, mx, my) — optional extra rendering (recipe selector, etc.)
 */
public abstract class AbstractMachineScreen<M extends AbstractMachineMenu> extends AbstractContainerScreen<M> {

    protected static final int GUI_WIDTH  = 176;
    protected static final int GUI_HEIGHT = 166;

    protected static final int ARROW_X      = 77;
    protected static final int ARROW_Y      = 36;
    protected static final int ARROW_WIDTH  = 19;
    protected static final int ARROW_HEIGHT = 10;

    protected static final int ENERGY_BAR_X = 152;
    protected static final int ENERGY_BAR_Y = 20;
    protected static final int ENERGY_BAR_W = 8;
    protected static final int ENERGY_BAR_H = 40;
    protected static final int COL_ENERGY_BG   = 0xFF1A1100;
    protected static final int COL_ENERGY_FILL = 0xFFFF8800;

    // Shared color constants (ARGB)
    protected static final int COL_BG         = 0xFFC6C6C6;
    protected static final int COL_SLOT_INNER = 0xFF8B8B8B;
    protected static final int COL_BORDER_DK  = 0xFF555555;
    protected static final int COL_BORDER_LT  = 0xFFFFFFFF;
    protected static final int COL_ARROW_BG   = 0xFF323232;
    protected static final int COL_DIVIDER    = 0xFF808080;

    protected AbstractMachineScreen(M menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth      = GUI_WIDTH;
        this.imageHeight     = GUI_HEIGHT;
        this.inventoryLabelY = GUI_HEIGHT - 94;
    }

    /** The fill color for the progress arrow (e.g. 0xFF00AA00 for green, 0xFF0055CC for blue). */
    protected abstract int getArrowFillColor();

    /**
     * Draw the machine-specific slot holes (called from renderBg).
     * Default: input slot at (56,35) and output slot at (116,35).
     * Override for machines with different slot layouts.
     */
    protected void renderMachineSlots(GuiGraphics g) {
        drawSlotHole(g, leftPos + 56, topPos + 35);
        drawSlotHole(g, leftPos + 116, topPos + 35);
    }

    /**
     * Override to add machine-specific rendering after the standard elements
     * (e.g. recipe selector panel for the Constructor).
     */
    protected void renderMachineExtras(GuiGraphics g, float partialTick, int mx, int my) {}

    // -------------------------------------------------------------------------
    // Rendering
    // -------------------------------------------------------------------------

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mx, int my) {
        // Background panel
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, COL_BG);

        // Machine slots
        renderMachineSlots(g);

        // Player inventory (3 rows of 9)
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                drawSlotHole(g, leftPos + 8 + col * 18, topPos + 84 + row * 18);

        // Hotbar
        for (int col = 0; col < 9; col++)
            drawSlotHole(g, leftPos + 8 + col * 18, topPos + 142);

        // Divider between machine area and player inventory
        g.fill(leftPos + 7, topPos + 80, leftPos + 169, topPos + 81, COL_DIVIDER);

        // Progress arrow
        renderProgressArrow(g);

        // Energy bar
        renderEnergyBar(g);

        // Machine-specific extras
        renderMachineExtras(g, partialTick, mx, my);
    }

    protected void renderProgressArrow(GuiGraphics g) {
        g.fill(leftPos + ARROW_X - 1, topPos + ARROW_Y - 1,
               leftPos + ARROW_X + ARROW_WIDTH + 1, topPos + ARROW_Y + ARROW_HEIGHT + 1, COL_BORDER_DK);
        g.fill(leftPos + ARROW_X, topPos + ARROW_Y,
               leftPos + ARROW_X + ARROW_WIDTH, topPos + ARROW_Y + ARROW_HEIGHT, COL_ARROW_BG);

        int progress    = menu.getProgress();
        int maxProgress = menu.getMaxProgress();
        int filled = (maxProgress > 0) ? (int) ((float) progress / maxProgress * ARROW_WIDTH) : 0;
        if (filled > 0) {
            g.fill(leftPos + ARROW_X, topPos + ARROW_Y,
                   leftPos + ARROW_X + filled, topPos + ARROW_Y + ARROW_HEIGHT, getArrowFillColor());
        }
    }

    protected void renderEnergyBar(GuiGraphics g) {
        int bx = leftPos + ENERGY_BAR_X;
        int by = topPos  + ENERGY_BAR_Y;
        // Border + background
        g.fill(bx - 1, by - 1, bx + ENERGY_BAR_W + 1, by + ENERGY_BAR_H + 1, COL_BORDER_DK);
        g.fill(bx, by, bx + ENERGY_BAR_W, by + ENERGY_BAR_H, COL_ENERGY_BG);
        // Fill (bottom-up)
        int stored   = menu.getEnergyStored();
        int capacity = menu.getEnergyCapacity();
        if (capacity > 0 && stored > 0) {
            int filled = (int) ((float) stored / capacity * ENERGY_BAR_H);
            g.fill(bx, by + ENERGY_BAR_H - filled, bx + ENERGY_BAR_W, by + ENERGY_BAR_H, COL_ENERGY_FILL);
        }
        // Numeric label right-aligned to the bar, drawn below it
        String label = stored + " / " + capacity;
        g.drawString(font, label, bx + ENERGY_BAR_W + 1 - font.width(label),
                by + ENERGY_BAR_H + 4, COL_ENERGY_FILL, false);
    }

    protected void drawSlotHole(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 16, y,      COL_BORDER_DK);
        g.fill(x - 1, y,     x,      y + 16,  COL_BORDER_DK);
        g.fill(x,     y + 16, x + 17, y + 17, COL_BORDER_LT);
        g.fill(x + 16, y,    x + 17,  y + 16, COL_BORDER_LT);
        g.fill(x, y, x + 16, y + 16, COL_SLOT_INNER);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partialTick) {
        super.render(g, mx, my, partialTick);
        this.renderTooltip(g, mx, my);
    }
}
