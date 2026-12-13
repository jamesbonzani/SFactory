package com.kingcast25.satisfactorycraft.screen;

import com.kingcast25.satisfactorycraft.network.SetAssemblerRecipePayload;
import com.kingcast25.satisfactorycraft.screen.multiblock.AbstractMachineScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class AssemblerScreen extends AbstractMachineScreen<AssemblerMenu> {

    private static final int COL_ARROW_FILL = 0xFFCC6600;  // amber
    private static final int COL_RECIPE_BG  = 0xFF9E9E9E;

    // Recipe selector panel (local coords, placed below the slot area)
    private static final int RECIPE_ICON_X = 80;
    private static final int RECIPE_ICON_Y = 57;
    private static final int PREV_BTN_X    = 63;
    private static final int PREV_BTN_Y    = 55;
    private static final int NEXT_BTN_X    = 100;
    private static final int NEXT_BTN_Y    = 55;
    private static final int BTN_W         = 14;
    private static final int BTN_H         = 10;

    public AssemblerScreen(AssemblerMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    @Override
    protected int getArrowFillColor() { return COL_ARROW_FILL; }

    @Override
    protected void renderMachineSlots(GuiGraphicsExtractor g) {
        drawSlotHole(g, leftPos + 35,  topPos + 22);  // ingredient A
        drawSlotHole(g, leftPos + 35,  topPos + 48);  // ingredient B
        drawSlotHole(g, leftPos + 116, topPos + 35);  // output
    }

    @Override
    protected void init() {
        super.init();

        addRenderableWidget(Button.builder(Component.literal("<"),
                b -> ClientPacketDistributor.sendToServer(new SetAssemblerRecipePayload(menu.blockPos, -1)))
                .bounds(leftPos + PREV_BTN_X, topPos + PREV_BTN_Y, BTN_W, BTN_H)
                .build());

        addRenderableWidget(Button.builder(Component.literal(">"),
                b -> ClientPacketDistributor.sendToServer(new SetAssemblerRecipePayload(menu.blockPos, 1)))
                .bounds(leftPos + NEXT_BTN_X, topPos + NEXT_BTN_Y, BTN_W, BTN_H)
                .build());
    }

    @Override
    protected void renderMachineExtras(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        // Recipe selector panel background
        g.fill(leftPos + PREV_BTN_X - 2, topPos + RECIPE_ICON_Y - 2,
               leftPos + NEXT_BTN_X + BTN_W + 2, topPos + RECIPE_ICON_Y + 18, COL_RECIPE_BG);

        if (!menu.recipeResults.isEmpty()) {
            int idx = Math.floorMod(menu.getSelectedRecipeIndex(), menu.recipeResults.size());
            ItemStack result = menu.recipeResults.get(idx);

            g.renderItem(result, leftPos + RECIPE_ICON_X, topPos + RECIPE_ICON_Y);
            g.renderItemDecorations(font, result, leftPos + RECIPE_ICON_X, topPos + RECIPE_ICON_Y);

            String name = result.getHoverName().getString();
            g.drawCenteredString(font, name, leftPos + imageWidth / 2, topPos + 47, 0x404040);

            String counter = (idx + 1) + " / " + menu.recipeResults.size();
            g.drawCenteredString(font, counter, leftPos + imageWidth / 2, topPos + 22, 0x404040);
        }
    }
}
