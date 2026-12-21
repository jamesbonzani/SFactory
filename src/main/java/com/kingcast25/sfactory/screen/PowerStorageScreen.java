package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.PowerStorageBlockEntity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class PowerStorageScreen extends ThemedContainerScreen<PowerStorageMenu> {

    public PowerStorageScreen(PowerStorageMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int stored = menu.stored(), flow = menu.flow(), max = PowerStorageBlockEntity.CAPACITY;
        drawPower(g, mouseX, mouseY, stored, max);
        g.centeredText(font, MarketScreen.shortNumber(stored) + " / " + MarketScreen.shortNumber(max) + " FE", leftPos + 76, topPos + 32, Theme.TEXT);
        // two lines, because one is wider than the screen
        String line = flow > 0 ? "Charging " + flow + " FE/t" : flow < 0 ? "Giving " + -flow + " FE/t" : "Idle";
        int colour = flow < 0 ? Theme.POWER : flow > 0 ? Theme.GOOD : Theme.DIM;
        g.centeredText(font, line, leftPos + 76, topPos + 44, colour);
        if (flow != 0) g.centeredText(font, flow > 0 ? "Full in " + time((max - stored) / flow) : "Empty in " + time(stored / -flow), leftPos + 76, topPos + 55, colour);
    }

    private static String time(int ticks) {
        int minutes = ticks / 1200;
        return minutes >= 60 ? minutes / 60 + " h " + minutes % 60 + " min" : minutes > 0 ? minutes + " min" : ticks / 20 + " s";
    }
}
