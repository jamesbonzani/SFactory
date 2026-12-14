package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.MarketBlockEntity;
import com.kingcast25.sfactory.world.Market;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** What the Market takes and sells. What can't be bought yet is dark. */
public class MarketScreen extends GridScreen<MarketMenu, Market.Offer> {

    private static final int ROWS = 5, GAUGE_X = 160, ARROW_X = MarketMenu.OUT_X - 33;

    public MarketScreen(MarketMenu menu, Inventory inventory, Component title) { super(menu, inventory, title, MarketMenu.INVENTORY_Y + 82, ROWS); }

    @Override
    protected List<Market.Offer> all() { return menu.offers; }

    @Override
    protected Component name(Market.Offer offer) { return new ItemStack(offer.item()).getHoverName(); }

    private boolean canBuy(Market.Offer offer) { return menu.canBuy(menu.offers.indexOf(offer)); }

    @Override
    protected void drawCell(GuiGraphicsExtractor g, Market.Offer offer, int x, int y) {
        if (offer == menu.buying()) Theme.slot(g, x, y, Theme.ACCENT);
        g.item(new ItemStack(offer.item()), x, y);
        if (!canBuy(offer)) g.fill(x, y, x + 16, y + 16, Theme.VEIL);
    }

    @Override
    protected void drawTooltip(GuiGraphicsExtractor g, Market.Offer offer, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>(List.of(name(offer)));
        if (offer.forSale()) lines.add(Component.literal("Costs " + number(offer.price()) + " credits").withColor(Theme.OUTPUT));
        lines.add(Component.literal("Pays " + number(offer.value()) + " credits").withColor(Theme.INPUT));
        String hint = !offer.forSale() ? "Not for sale" : !canBuy(offer) ? "Deliver one before you can buy it"
                : offer == menu.buying() ? "Click to stop buying" : "Click to buy";
        lines.add(Component.literal(hint).withColor(Theme.DIM));
        g.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
    }

    @Override
    protected void clickCell(Market.@Nullable Offer offer, MouseButtonEvent event) {
        if (offer == null || !canBuy(offer)) return;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, offer == menu.buying() ? 0 : menu.offers.indexOf(offer) + 1);
    }

    private static String number(int n) { return String.format("%,d", n); }

    /** 12.3k or 4.5M for large numbers, rounded down so that it never shows more than there is. */
    private static String shortNumber(int n) {
        return n < 10_000 ? number(n) : n < 1_000_000 ? String.format("%.1fk", n / 100 / 10.0) : String.format("%,.1fM", n / 100_000 / 10.0);
    }

    @Override
    protected int slotColor(Slot slot) {
        return slot.index == MarketBlockEntity.IN ? Theme.INPUT : slot.index == MarketBlockEntity.OUT ? Theme.OUTPUT : Theme.EDGE;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        Theme.arrow(g, leftPos + ARROW_X, topPos + MarketMenu.SLOT_Y + 2, menu.progress(), menu.ticks());
        Theme.gauge(g, leftPos + GAUGE_X, topPos + MarketMenu.SLOT_Y, 8, 16, menu.energy(), menu.capacity(), Theme.POWER);
        if (isHovering(GAUGE_X, MarketMenu.SLOT_Y, 8, 16, mouseX, mouseY)) {
            g.setTooltipForNextFrame(Component.literal("Power: " + menu.energy() + " / " + menu.capacity() + " FE"), mouseX, mouseY);
        }
        if (menu.credits() >= 10_000 && isHovering(29, MarketMenu.SLOT_Y, ARROW_X - 33, 17, mouseX, mouseY)) {
            g.setTooltipForNextFrame(Component.literal(number(menu.credits()) + " credits"), mouseX, mouseY);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        super.extractLabels(g, mouseX, mouseY);
        g.text(font, shortNumber(menu.credits()), 29, MarketMenu.SLOT_Y, Theme.TEXT);
        g.text(font, "credits", 29, MarketMenu.SLOT_Y + 9, Theme.DIM);
        Market.Offer buying = menu.buying();
        boolean stuck = menu.problem() != MarketBlockEntity.Problem.NONE;
        Component text = stuck ? Component.literal(menu.problem().text)
                : buying == null ? Component.literal("Pick a part to buy") : Component.literal("Buying ").append(name(buying));
        g.text(font, text, GRID_X, MarketMenu.INVENTORY_Y - 13, stuck ? Theme.BAD : Theme.DIM);
    }
}
