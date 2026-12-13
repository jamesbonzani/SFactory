package com.kingcast25.satisfactorycraft.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CoalGeneratorScreen extends AbstractContainerScreen<CoalGeneratorMenu> {

    private static final int GUI_WIDTH  = 176;
    private static final int GUI_HEIGHT = 166;

    // Colors (ARGB)
    private static final int COL_BG          = 0xFFC6C6C6;
    private static final int COL_SLOT_INNER  = 0xFF8B8B8B;
    private static final int COL_BORDER_DK   = 0xFF555555;
    private static final int COL_BORDER_LT   = 0xFFFFFFFF;
    private static final int COL_DIVIDER     = 0xFF808080;
    private static final int COL_FLAME_BG    = 0xFF1A1100;
    private static final int COL_FLAME_FILL  = 0xFFFF4400;
    private static final int COL_ENERGY_BG   = 0xFF1A0800;
    private static final int COL_ENERGY_FILL = 0xFFFF8800;
    private static final int COL_WATER_BG    = 0xFF00101A;
    private static final int COL_WATER_FILL  = 0xFF0088FF;

    public CoalGeneratorScreen(CoalGeneratorMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.inventoryLabelY = GUI_HEIGHT - 94;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractBackground(g, mx, my, partialTick);
        g.fill(leftPos, topPos, leftPos + GUI_WIDTH, topPos + GUI_HEIGHT, COL_BG);

        // Fuel slot
        drawSlotHole(g, leftPos + 80, topPos + 42);

        // Player inventory slots
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                drawSlotHole(g, leftPos + 8 + col * 18, topPos + 84 + row * 18);
        for (int col = 0; col < 9; col++)
            drawSlotHole(g, leftPos + 8 + col * 18, topPos + 142);

        // Divider between machine area and player inventory
        g.fill(leftPos + 7, topPos + 80, leftPos + 169, topPos + 81, COL_DIVIDER);

        // Flame (burn progress)
        renderFlame(g);

        // Water bar (blue, left side)
        renderWaterBar(g);

        // Energy bar (orange, right side)
        renderEnergyBar(g);
    }

    private void renderFlame(GuiGraphicsExtractor g) {
        int fx = leftPos + 80;
        int fy = topPos  + 20;
        int fw = 14;
        int fh = 18;
        g.fill(fx - 1, fy - 1, fx + fw + 1, fy + fh + 1, COL_BORDER_DK);
        g.fill(fx, fy, fx + fw, fy + fh, COL_FLAME_BG);
        int burnTime    = menu.getBurnTime();
        int maxBurnTime = menu.getMaxBurnTime();
        if (maxBurnTime > 0 && burnTime > 0) {
            int filled = (int) ((float) burnTime / maxBurnTime * fh);
            g.fill(fx, fy + fh - filled, fx + fw, fy + fh, COL_FLAME_FILL);
        }
    }

    private void renderWaterBar(GuiGraphicsExtractor g) {
        int bx = leftPos + 14;
        int by = topPos  + 20;
        int bw = 8;
        int bh = 40;
        g.fill(bx - 1, by - 1, bx + bw + 1, by + bh + 1, COL_BORDER_DK);
        g.fill(bx, by, bx + bw, by + bh, COL_WATER_BG);
        int stored   = menu.getWaterStored();
        int capacity = menu.getWaterCapacity();
        if (capacity > 0 && stored > 0) {
            int filled = (int) ((float) stored / capacity * bh);
            g.fill(bx, by + bh - filled, bx + bw, by + bh, COL_WATER_FILL);
        }
        // Label
        g.centeredText(this.font, "W", bx + bw / 2, by - 10, 0xFF0055AA);
    }

    private void renderEnergyBar(GuiGraphicsExtractor g) {
        int bx = leftPos + 152;
        int by = topPos  + 20;
        int bw = 8;
        int bh = 40;
        g.fill(bx - 1, by - 1, bx + bw + 1, by + bh + 1, COL_BORDER_DK);
        g.fill(bx, by, bx + bw, by + bh, COL_ENERGY_BG);
        int stored   = menu.getEnergyStored();
        int capacity = menu.getEnergyCapacity();
        if (capacity > 0 && stored > 0) {
            int filled = (int) ((float) stored / capacity * bh);
            g.fill(bx, by + bh - filled, bx + bw, by + bh, COL_ENERGY_FILL);
        }
        // Label
        g.centeredText(this.font, "FE", bx + bw / 2, by - 10, 0xFFAA4400);
    }

    private void drawSlotHole(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x - 1, y - 1, x + 16, y,      COL_BORDER_DK);
        g.fill(x - 1, y,     x,      y + 16,  COL_BORDER_DK);
        g.fill(x,     y + 16, x + 17, y + 17, COL_BORDER_LT);
        g.fill(x + 16, y,    x + 17,  y + 16, COL_BORDER_LT);
        g.fill(x, y, x + 16, y + 16, COL_SLOT_INNER);
    }
}
