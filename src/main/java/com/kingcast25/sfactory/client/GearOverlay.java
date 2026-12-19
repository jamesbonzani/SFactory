package com.kingcast25.sfactory.client;

import com.kingcast25.sfactory.item.BladeRunnersItem;
import com.kingcast25.sfactory.item.HoverPackItem;
import com.kingcast25.sfactory.item.Worn;
import com.kingcast25.sfactory.item.JetpackItem;
import com.kingcast25.sfactory.item.PoweredArmorItem;
import com.kingcast25.sfactory.screen.Theme;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Fuel and power of what the player wears, to the right of the hotbar. */
public final class GearOverlay {

    /** Next to the hotbar, above the place of the attack indicator. */
    private static final int FROM_MIDDLE = 97, FROM_BOTTOM = 40, ROW = 20, BAR = 42;

    public static void draw(GuiGraphicsExtractor g, DeltaTracker delta) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) return;
        int y = g.guiHeight() - FROM_BOTTOM;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.CHEST}) {
            ItemStack worn = Worn.get(player, slot, slot == EquipmentSlot.FEET ? BladeRunnersItem.class : JetpackItem.class);
            if (worn.isEmpty() && slot == EquipmentSlot.CHEST) worn = Worn.get(player, slot, HoverPackItem.class);
            if (worn.getItem() instanceof JetpackItem) {
                int fuel = JetpackItem.fuel(worn);
                row(g, worn, y, fuel, JetpackItem.FULL, Theme.OUTPUT, fuel == 0 ? "No fuel" : fuel / 20 + " s");
            } else if (worn.getItem() instanceof PoweredArmorItem) {
                int energy = PoweredArmorItem.energy(worn);
                boolean noPole = worn.getItem() instanceof HoverPackItem && !HoverPackItem.nearPole(player);
                row(g, worn, y, energy, PoweredArmorItem.CAPACITY, noPole ? Theme.DIM : Theme.POWER,
                        energy == 0 ? "No power" : noPole ? "No pole" : (int) Math.ceil(100.0 * energy / PoweredArmorItem.CAPACITY) + "%");
            } else {
                continue;
            }
            y -= ROW;
        }
    }

    private static void row(GuiGraphicsExtractor g, ItemStack worn, int y, int value, int max, int color, String text) {
        int x = g.guiWidth() / 2 + FROM_MIDDLE, bar = x + 19;
        g.item(worn, x, y);
        // red when a tenth is left
        g.text(Minecraft.getInstance().font, text, bar, y, value * 10 <= max ? Theme.BAD : Theme.TEXT);
        g.fill(bar - 1, y + 10, bar + BAR + 1, y + 16, Theme.PANEL);
        g.fill(bar, y + 11, bar + (int) ((long) BAR * value / max), y + 15, value * 10 <= max ? Theme.BAD : color);
    }

    private GearOverlay() {}
}
