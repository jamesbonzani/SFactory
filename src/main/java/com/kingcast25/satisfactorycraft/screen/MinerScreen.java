package com.kingcast25.satisfactorycraft.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class MinerScreen extends AbstractContainerScreen<MinerMenu> {

    // GUI dimensions
    private static final int GUI_WIDTH  = 176;
    private static final int GUI_HEIGHT = 166;

    // Progress bar (relative to GUI top-left)
    private static final int BAR_X      = 70;
    private static final int BAR_Y      = 63;
    private static final int BAR_WIDTH  = 36;
    private static final int BAR_HEIGHT = 7;

    // Colours (ARGB)
    private static final int COL_BG         = 0xFFC6C6C6;
    private static final int COL_SLOT_INNER = 0xFF8B8B8B;
    private static final int COL_BORDER_DK  = 0xFF555555;
    private static final int COL_BORDER_LT  = 0xFFFFFFFF;
    private static final int COL_BAR_BG     = 0xFF323232;
    private static final int COL_BAR_FILL   = 0xFF00AA00;
    private static final int COL_DIVIDER    = 0xFF808080;

    public MinerScreen(MinerMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth      = GUI_WIDTH;
        this.imageHeight     = GUI_HEIGHT;
        this.inventoryLabelY = GUI_HEIGHT - 94;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mx, int my) {
        // Main panel
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, COL_BG);

        // Miner output slots (4 columns × 2 rows, starting at x=52, y=22/40)
        for (int col = 0; col < 4; col++) {
            drawSlotHole(g, leftPos + 52 + col * 18, topPos + 22);
            drawSlotHole(g, leftPos + 52 + col * 18, topPos + 40);
        }

        // Player inventory (3 rows of 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotHole(g, leftPos + 8 + col * 18, topPos + 84 + row * 18);
            }
        }

        // Hotbar
        for (int col = 0; col < 9; col++) {
            drawSlotHole(g, leftPos + 8 + col * 18, topPos + 142);
        }

        // Divider between machine area and player inventory
        g.fill(leftPos + 7, topPos + 80, leftPos + 169, topPos + 81, COL_DIVIDER);

        // Progress bar
        g.fill(leftPos + BAR_X - 1, topPos + BAR_Y - 1,
               leftPos + BAR_X + BAR_WIDTH + 1, topPos + BAR_Y + BAR_HEIGHT + 1, COL_BORDER_DK);
        g.fill(leftPos + BAR_X, topPos + BAR_Y,
               leftPos + BAR_X + BAR_WIDTH, topPos + BAR_Y + BAR_HEIGHT, COL_BAR_BG);

        int progress    = menu.getProgress();
        int maxProgress = menu.getMaxProgress();
        int filled = (maxProgress > 0) ? (int) ((float) progress / maxProgress * BAR_WIDTH) : 0;
        if (filled > 0) {
            g.fill(leftPos + BAR_X, topPos + BAR_Y,
                   leftPos + BAR_X + filled, topPos + BAR_Y + BAR_HEIGHT, COL_BAR_FILL);
        }
    }

    /** Draws a single 16×16 slot hole with dark top/left and light bottom/right border. */
    private void drawSlotHole(GuiGraphics g, int x, int y) {
        // Top and left border (dark)
        g.fill(x - 1, y - 1, x + 16, y,      COL_BORDER_DK); // top
        g.fill(x - 1, y,     x,      y + 16,  COL_BORDER_DK); // left
        // Bottom and right border (light)
        g.fill(x,     y + 16, x + 17, y + 17, COL_BORDER_LT); // bottom
        g.fill(x + 16, y,    x + 17,  y + 16, COL_BORDER_LT); // right
        // Interior
        g.fill(x, y, x + 16, y + 16, COL_SLOT_INNER);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partialTick) {
        super.render(g, mx, my, partialTick);
        this.renderTooltip(g, mx, my);
    }
}
