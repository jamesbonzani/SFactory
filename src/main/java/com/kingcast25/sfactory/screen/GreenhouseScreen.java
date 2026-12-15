package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.GreenhouseBlockEntity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The Refinery's screen, with a faded bone meal where it goes. */
public class GreenhouseScreen extends RefineryScreen {

    private static final ItemStack BONE_MEAL = new ItemStack(Items.BONE_MEAL);

    public GreenhouseScreen(RefineryMenu menu, Inventory playerInv, Component title) { super(menu, playerInv, title); }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        super.drawMachine(g, mouseX, mouseY);
        Slot slot = menu.getSlot(GreenhouseBlockEntity.FERTILIZER);
        if (!slot.hasItem()) ghost(g, BONE_MEAL, leftPos + slot.x, topPos + slot.y);
        if (isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY) && !slot.hasItem()) {
            g.setTooltipForNextFrame(Component.literal("Bone meal here doubles a harvest, one per harvest"), mouseX, mouseY);
        }
    }
}
