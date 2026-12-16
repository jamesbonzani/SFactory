package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.DronePortBlockEntity;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class DronePortScreen extends ThemedContainerScreen<DronePortMenu> {

    private static final String[] PHASES = {"At home", "Flying out", "At the other", "Flying back"};

    public DronePortScreen(DronePortMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, "To send", 8, 6, Theme.TEXT);
        g.text(font, "Received", WIDTH - 8 - font.width("Received"), 6, Theme.TEXT);
    }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int phase = menu.phase(), problem = menu.problem();
        boolean out = phase == DronePortBlockEntity.OUT || phase == DronePortBlockEntity.BACK;
        Theme.arrow(g, leftPos + 74, topPos + 40, phase == DronePortBlockEntity.HOME ? 0 : phase == DronePortBlockEntity.AWAY ? 100
                : phase == DronePortBlockEntity.OUT ? menu.progress() : 100 - menu.progress(), 100);
        boolean idle = problem == DronePortBlockEntity.IDLE;
        String status = idle ? "Idle" : problem != 0 ? "Waiting" : out ? menu.progress() + "%" : phase == DronePortBlockEntity.HOME ? "Ready" : "Unloading";
        g.centeredText(font, status, leftPos + 88, topPos + 58, idle ? Theme.DIM : problem != 0 ? Theme.BAD : Theme.TEXT);
        if (isHovering(64, 36, 48, 34, mouseX, mouseY)) {
            String linked = menu.partner.isEmpty() ? "Not linked" : "Linked to " + menu.partner;
            String detail = PHASES[phase] + (problem != 0 ? ": " + DronePortBlockEntity.PROBLEMS.get(problem) : "");
            g.setComponentTooltipForNextFrame(font, List.of(Component.literal(linked), Component.literal(detail)), mouseX, mouseY);
        }
    }
}
