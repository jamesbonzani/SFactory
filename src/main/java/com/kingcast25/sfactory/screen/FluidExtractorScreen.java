package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.FluidExtractorBlock;
import com.kingcast25.sfactory.block.entity.SteamTurbineBlockEntity;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModFluids;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.block.entity.FluidExtractorBlockEntity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class FluidExtractorScreen extends ThemedContainerScreen<FluidExtractorMenu> {

    public FluidExtractorScreen(FluidExtractorMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    @Override
    protected double rate() {
        if (menu.block == ModBlocks.FUEL_GENERATOR.get()) return menu.getInfo() / 10.0 * menu.speed() / Clock.NORMAL;
        if (menu.block == ModBlocks.STEAM_TURBINE.get()) return 1.2 * SteamTurbineBlockEntity.STEAM_PER_TICK * menu.speed() / Clock.NORMAL;
        int percent = menu.block == ModBlocks.OIL_EXTRACTOR.get() ? menu.getInfo() : menu.getInfo() >= FluidExtractorBlockEntity.SOURCES_NEEDED && menu.block instanceof FluidExtractorBlock pump ? pump.fluidPerTick : 0;
        return 1.2 * percent * menu.speed() / Clock.NORMAL;
    }

    @Override
    protected boolean rateIsFluid() { return true; }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int info = menu.getInfo();
        if (menu.block == ModBlocks.OIL_EXTRACTOR.get()) {
            text(g, info > 0 ? "Pumping " + RecipeInfo.withUnit(rate(), true) : "No oil node below", info > 0, "Place it on an oil node");
            drawFluid(g, "Oil", 0xFF6A4C5E, mouseX, mouseY, menu.getFluidStored(), menu.getFluidCapacity());
        } else if (menu.block == ModBlocks.FUEL_GENERATOR.get()) {
            text(g, info > 0 ? "Burns " + RecipeInfo.withUnit(rate(), true) : "No fuel", info > 0, "Needs piped fuel");
            drawFluid(g, "Fuel", Theme.FUEL, mouseX, mouseY, menu.getFluidStored(), menu.getFluidCapacity());
        } else if (menu.block == ModBlocks.STEAM_TURBINE.get()) {
            text(g, "Takes " + RecipeInfo.withUnit(rate(), true), true, "");
            g.centeredText(font, "Water back:", leftPos + WIDTH / 2, topPos + 46, Theme.WATER);
            g.centeredText(font, RecipeInfo.withUnit(rate() * SteamTurbineBlockEntity.WATER_PER_TICK / SteamTurbineBlockEntity.STEAM_PER_TICK, true), leftPos + WIDTH / 2, topPos + 56, Theme.WATER);
            drawFluid(g, "Steam", ModFluids.STEAM_COLOR, mouseX, mouseY, menu.getFluidStored(), menu.getFluidCapacity());
        } else {
            text(g, "Water sources: " + info, info >= FluidExtractorBlockEntity.SOURCES_NEEDED, "Needs 2 beside or below it");
            drawFluid(g, "Water", Theme.WATER, mouseX, mouseY, menu.getFluidStored(), menu.getFluidCapacity());
        }
        drawPower(g, mouseX, mouseY, menu.getEnergyStored(), menu.getEnergyCapacity());
    }

    private void text(GuiGraphicsExtractor g, String line, boolean good, String help) {
        g.centeredText(font, line, leftPos + WIDTH / 2, topPos + 32, good ? Theme.GOOD : Theme.BAD);
        if (!good) g.centeredText(font, help, leftPos + WIDTH / 2, topPos + 44, Theme.DIM);
    }
}
