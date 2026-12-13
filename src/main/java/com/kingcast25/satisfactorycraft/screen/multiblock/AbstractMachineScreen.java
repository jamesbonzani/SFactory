package com.kingcast25.satisfactorycraft.screen.multiblock;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.components.Button;
import com.kingcast25.satisfactorycraft.network.CycleRecipePayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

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

    // Recipe picker, below the progress arrow
    private static final int COL_RECIPE_BG = 0xFF9E9E9E;
    private static final int RECIPE_ICON_X = 80;
    private static final int RECIPE_ICON_Y = 57;
    private static final int RECIPE_BTN_Y  = 55;
    private static final int PREV_BTN_X    = 63;
    private static final int NEXT_BTN_X    = 100;
    private static final int BTN_W         = 14;
    private static final int BTN_H         = 10;

    protected AbstractMachineScreen(M menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.inventoryLabelY = GUI_HEIGHT - 94;
    }

    /** The fill color for the progress arrow (e.g. 0xFF00AA00 for green, 0xFF0055CC for blue). */
    protected abstract int getArrowFillColor();

    /**
     * Draw the machine-specific slot holes (called from extractBackground).
     * Default: input slot at (56,35) and output slot at (116,35).
     * Override for machines with different slot layouts.
     */
    protected void renderMachineSlots(GuiGraphicsExtractor g) {
        drawSlotHole(g, leftPos + 56, topPos + 35);
        drawSlotHole(g, leftPos + 116, topPos + 35);
    }

    /** Whether the player chooses the recipe (the Smelter picks its own). */
    protected boolean hasRecipePicker() { return false; }

    @Override
    protected void init() {
        super.init();
        if (hasRecipePicker()) {
            addCycleButton("<", PREV_BTN_X, -1);
            addCycleButton(">", NEXT_BTN_X, 1);
        }
    }

    private void addCycleButton(String label, int x, int delta) {
        addRenderableWidget(Button.builder(Component.literal(label),
                b -> ClientPacketDistributor.sendToServer(new CycleRecipePayload(delta)))
                .bounds(leftPos + x, topPos + RECIPE_BTN_Y, BTN_W, BTN_H)
                .build());
    }

    private void renderRecipePicker(GuiGraphicsExtractor g) {
        g.fill(leftPos + PREV_BTN_X - 2, topPos + RECIPE_ICON_Y - 2,
               leftPos + NEXT_BTN_X + BTN_W + 2, topPos + RECIPE_ICON_Y + 18, COL_RECIPE_BG);
        if (menu.recipeResults.isEmpty()) return;
        int idx = Math.floorMod(menu.getSelectedRecipeIndex(), menu.recipeResults.size());
        ItemStack result = menu.recipeResults.get(idx);
        g.item(result, leftPos + RECIPE_ICON_X, topPos + RECIPE_ICON_Y);
        g.itemDecorations(font, result, leftPos + RECIPE_ICON_X, topPos + RECIPE_ICON_Y);
        g.centeredText(font, result.getHoverName().getString(), leftPos + imageWidth / 2, topPos + 47, 0xFF404040);
        g.centeredText(font, (idx + 1) + " / " + menu.recipeResults.size(), leftPos + imageWidth / 2, topPos + 22, 0xFF404040);
    }

    // -------------------------------------------------------------------------
    // Rendering
    // -------------------------------------------------------------------------

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractBackground(g, mx, my, partialTick);
        // Background panel
        g.fill(leftPos, topPos, leftPos + GUI_WIDTH, topPos + GUI_HEIGHT, COL_BG);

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

        if (hasRecipePicker()) renderRecipePicker(g);
    }

    protected void renderProgressArrow(GuiGraphicsExtractor g) {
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

    protected void renderEnergyBar(GuiGraphicsExtractor g) {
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
        g.text(font, label, bx + ENERGY_BAR_W + 1 - font.width(label),
                by + ENERGY_BAR_H + 4, COL_ENERGY_FILL, false);
    }

    protected void drawSlotHole(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x - 1, y - 1, x + 16, y,      COL_BORDER_DK);
        g.fill(x - 1, y,     x,      y + 16,  COL_BORDER_DK);
        g.fill(x,     y + 16, x + 17, y + 17, COL_BORDER_LT);
        g.fill(x + 16, y,    x + 17,  y + 16, COL_BORDER_LT);
        g.fill(x, y, x + 16, y + 16, COL_SLOT_INNER);
    }
}
