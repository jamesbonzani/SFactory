package com.kingcast25.satisfactorycraft.screen;

import com.kingcast25.satisfactorycraft.screen.multiblock.AbstractMachineScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class AssemblerScreen extends AbstractMachineScreen<AssemblerMenu> {

    private static final int COL_ARROW_FILL = 0xFFCC6600;  // amber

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
    protected boolean hasRecipePicker() { return true; }
}
