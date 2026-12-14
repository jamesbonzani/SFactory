package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.PackagerBlockEntity;
import com.kingcast25.sfactory.client.renderer.FluidRendering;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.fluids.FluidStack;

public class PackagerScreen extends ThemedContainerScreen<PackagerMenu> {

    public PackagerScreen(PackagerMenu menu, Inventory playerInv, Component title) { super(menu, playerInv, title); }

    @Override
    protected int slotColor(Slot slot) { return slot.index == PackagerBlockEntity.OUT ? Theme.OUTPUT : Theme.INPUT; }

    @Override
    protected double rate() { return menu.perMinute(menu.data.get(1)); }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        FluidStack fluid = menu.fluid();
        drawFluid(g, "Tank", fluid.isEmpty() ? Theme.WELL : FluidRendering.fluidColor(fluid), mouseX, mouseY, fluid.getAmount(), PackagerBlockEntity.TANK);
        Theme.arrow(g, leftPos + 73, topPos + 36, menu.data.get(0), menu.data.get(1));
        Component doing = menu.slots.getFirst().hasItem() || !fluid.isEmpty()
                ? Component.literal(menu.emptying() ? "Emptying" : "Filling").append(fluid.isEmpty() ? "" : ": ").append(fluid.isEmpty() ? Component.empty() : fluid.getHoverName())
                : Component.literal("Takes canisters and buckets");
        g.centeredText(font, doing, leftPos + WIDTH / 2, topPos + 19, Theme.DIM);
        g.centeredText(font, RecipeInfo.rounded(rate(), 10) + "/min", leftPos + WIDTH / 2, topPos + 55, Theme.OUTPUT);
        drawPower(g, mouseX, mouseY, menu.data.get(5), menu.data.get(6));
    }
}
