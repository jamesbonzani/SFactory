package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.DronePortBlockEntity;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class DronePortScreen extends ThemedContainerScreen<DronePortMenu> {

    /** Drop and pick up, drop only, pick up only. */
    private static final String[] ACTION_ICONS = {"\u2195", "\u2193", "\u2191"};
    private static final String[] PHASES = {"At home", "Flying out", "At the other", "Flying back"};

    private static final int GAP = DronePortMenu.ROUTE_X - WIDTH, SIDE = 128;

    public DronePortScreen(DronePortMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title, GAP + SIDE);
    }

    @Override
    protected void init() {
        super.init();
        int x = leftPos + DronePortMenu.ROUTE_X;
        for (int i = 0; i < DronePortBlockEntity.STOPS; i++) {
            int stop = i;
            int y = topPos + DronePortMenu.ROUTE_Y - 1 + i * DronePortMenu.ROW;
            ThemeButton action = addRenderableWidget(new ThemeButton(x + 26, y, 18, 18, Component.literal("Action " + (i + 1)), () -> false,
                    (g, b, mx, my) -> g.centeredText(font, ACTION_ICONS[menu.action(stop)], b.getX() + 9, b.getY() + 5, Theme.TEXT),
                    () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, DronePortMenu.ACTION_BUTTON + stop)));
            action.setTooltip(Tooltip.create(Component.literal("Click to change what the drone does here: drop and pick up, drop only, or pick up only")));
            ThemeButton button = addRenderableWidget(new ThemeButton(x + 46, y, SIDE - 51, 18,
                    Component.literal("Stop " + (i + 1)), () -> false, (g, b, mx, my) -> {
                String at = menu.label(stop);
                g.text(font, at == null ? "No stop" : font.plainSubstrByWidth(at, b.getWidth() - 10), b.getX() + 5, b.getY() + 5, at == null ? Theme.DIM : Theme.TEXT);
            }, () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, stop)));
            button.setTooltip(Tooltip.create(Component.literal(menu.ports.isEmpty() ? "Place more Drone Ports to fly to"
                    : "Click to pick the next of your Drone Ports. The drone flies to the stops in order, then home. Name a port with a Name Tag or an anvil.")));
        }
        ThemeButton wait = addRenderableWidget(new ThemeButton(x + 5, topPos + DronePortMenu.ROUTE_Y - 1 + DronePortBlockEntity.STOPS * DronePortMenu.ROW, SIDE - 10, 18,
                Component.literal("Wait"), () -> false, (g, b, mx, my) -> g.centeredText(font, menu.waitSeconds() == 0 ? "Leaves at once"
                : menu.waitSeconds() == DronePortBlockEntity.FULL ? "Waits for a full load" : "Waits " + menu.waitSeconds() + " s at home", b.getX() + b.getWidth() / 2, b.getY() + 5, Theme.TEXT),
                () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, DronePortMenu.WAIT_BUTTON)));
        wait.setTooltip(Tooltip.create(Component.literal("How long the drone waits between trips, to carry more at once. A full load is 9 full stacks to send. A redstone signal keeps it at home.")));
    }

    @Override
    public List<Rect2i> besidePanel() { return List.of(new Rect2i(leftPos + DronePortMenu.ROUTE_X, topPos, SIDE, HEIGHT)); }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, "To send", 8, 6, Theme.TEXT);
        g.text(font, "Received", WIDTH - 8 - font.width("Received"), 6, Theme.TEXT);
        g.text(font, "Route", DronePortMenu.ROUTE_X + 6, 6, Theme.TEXT);
        if (menu.stop(0) == null && menu.stop(1) == null && menu.stop(2) == null && menu.stop(3) == null) {
            g.textWithWordWrap(font, Component.literal("Without stops the drone flies to the linked port."), DronePortMenu.ROUTE_X + 6, 130, SIDE - 12, Theme.DIM);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.x >= DronePortMenu.ROUTE_X && !hoveredSlot.hasItem()) {
            g.setComponentTooltipForNextFrame(font, List.of(Component.literal("Click an item here to drop only that at this stop."),
                    Component.literal("Empty drops everything.")), mouseX, mouseY);
            return;
        }
        super.extractTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        Theme.panel(g, leftPos + DronePortMenu.ROUTE_X, topPos, SIDE, HEIGHT);
        for (Slot slot : menu.slots) if (slot.x >= DronePortMenu.ROUTE_X) Theme.slot(g, leftPos + slot.x, topPos + slot.y, Theme.INPUT);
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
