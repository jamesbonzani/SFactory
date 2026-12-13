package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.RefineryBlockEntity;
import com.kingcast25.sfactory.client.renderer.FluidRendering;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

/** A crafting machine with a tank on each side. */
public class RefineryScreen extends MachineScreen<RefineryMenu> {

    public RefineryScreen(RefineryMenu menu, Inventory playerInv, Component title) { super(menu, playerInv, title); }

    @Override
    protected int arrowX() { return 66; } // makes room for the second tank

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        super.drawMachine(g, mouseX, mouseY);
        RecipeInfo recipe = menu.currentRecipe();
        if (recipe == null) return;
        tank(g, 16, recipe, recipe.fluidIn(), menu.getFluid(false), Theme.INPUT, mouseX, mouseY);
        tank(g, 124, recipe, recipe.fluidOut(), menu.getFluid(true), Theme.OUTPUT, mouseX, mouseY);
    }

    private void tank(GuiGraphicsExtractor g, int x, RecipeInfo recipe, FluidStack perCraft, int stored, int color, int mouseX, int mouseY) {
        if (perCraft.isEmpty()) return;
        String rate = RecipeInfo.perMinute(perCraft.getAmount(), recipe.ticks() * 1000);
        gauge(g, x, 20, 8, 42, stored, RefineryBlockEntity.TANK, FluidRendering.fluidColor(perCraft),
                Component.empty().append(perCraft.getHoverName()).append(": " + stored / 1000f + " / " + RefineryBlockEntity.TANK / 1000
                        + " buckets, " + rate + "/min"), mouseX, mouseY);
        g.centeredText(font, rate, leftPos + x + 4, topPos + 67, color);
    }
}
