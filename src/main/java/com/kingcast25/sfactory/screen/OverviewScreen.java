package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.SFactoryClient;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.network.OverviewPayload;
import com.kingcast25.sfactory.network.OverviewRequestPayload;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.List;

/** Shows the {@link Overview} of a power line. Clicking a row of buildings marks them in the world. */
public class OverviewScreen extends Screen {

    private static final int WIDTH = 320, HEIGHT = 226, PAD = 8, POWER_Y = 24, COLUMN = 102, TAB_Y = 66, LIST_Y = 99, ROW = 24, ROWS = 5;
    /** Where names start, and the right edges of the number columns. */
    private static final int NAME_X = 31, MADE_X = 196, USED_X = 244, REST_X = WIDTH - PAD - 9;

    private static final int POWER = 0, ITEMS = 1, MACHINES = 2;
    /** Stays as it was for the next time. */
    private static int tab = POWER;

    public final BlockPos pole;
    private Overview overview;
    private int left, top, scroll, ticks;

    public OverviewScreen(OverviewPayload payload) {
        super(Component.literal("Factory Overview"));
        pole = payload.pole();
        overview = payload.overview();
    }

    public void update(Overview news) { overview = news; }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        String[] names = {"Power", "Items", "Machines"};
        for (int i = 0; i < names.length; i++) {
            int shown = i;
            addRenderableWidget(new ThemeButton(left + PAD + i * 74, top + TAB_Y, 72, 18, Component.literal(names[i]), () -> tab == shown, () -> {
                tab = shown;
                scroll = 0;
            }));
        }
    }

    @Override
    public void tick() {
        if (!minecraft.player.isWithinBlockInteractionRange(pole, OverviewRequestPayload.REACH)
                || !(minecraft.level.getBlockEntity(pole) instanceof PowerPoleBlockEntity)) onClose();
        else if (++ticks % 20 == 0) ClientPacketDistributor.sendToServer(new OverviewRequestPayload(pole));
    }

    private int rows() { return tab == MACHINES ? overview.groups().size() : tab == ITEMS ? overview.rates().size() : 0; }

    private int maxScroll() { return Math.max(0, rows() - ROWS); }

    /** The row under the mouse, or -1. */
    private int rowAt(double x, double y) {
        if (x < left + PAD || x >= left + WIDTH - PAD || y < top + LIST_Y || y >= top + LIST_Y + ROWS * ROW) return -1;
        int row = (int) (y - top - LIST_Y) / ROW + scroll;
        return row < rows() ? row : -1;
    }

    // ---------------------------------------------------------------- drawing

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractBackground(g, mx, my, partialTick);
        Theme.panel(g, left, top, WIDTH, HEIGHT);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractRenderState(g, mx, my, partialTick);
        Overview.Power power = overview.power();
        g.text(font, title, left + PAD, top + PAD, Theme.TEXT);
        right(g, power.poles() + (power.poles() == 1 ? " pole, " : " poles, ") + power.wires() + " of " + power.maxWires() + " wires on this one", WIDTH - PAD, PAD, Theme.DIM);

        bar(g, 0, "Made", power.made(), " FE/t", power.mostMade(), " at most", Theme.GOOD);
        bar(g, 1, "Used", power.used(), " FE/t", power.mostUsed(), " if all run", power.mostUsed() > power.mostMade() ? Theme.BAD : Theme.POWER);
        bar(g, 2, "Stored", power.stored(), " FE", power.capacity(), " at most", Theme.POWER);
        int column = Math.floorDiv(mx - left - PAD, COLUMN);
        if (my >= top + POWER_Y && my < top + TAB_Y - 6 && column >= 0 && column < 3) {
            g.setTooltipForNextFrame(Component.literal(column == 0 ? "What comes into this line, also from Power Links and other mods"
                    : column == 1 ? "What leaves this line. For other mods, \"if all run\" is the most they used lately" : "In all poles of this line"), mx, my);
        }

        scroll = Math.clamp(scroll, 0, maxScroll());
        if (tab == POWER) {
            graph(g);
            return;
        }
        boolean machines = tab == MACHINES;
        if (rows() == 0) {
            g.text(font, machines ? "No machines are wired to this line" : "Nothing on this line makes or uses items", left + PAD, top + LIST_Y + 8, Theme.DIM);
            return;
        }
        if (machines) {
            right(g, "Click a row to see where", REST_X, LIST_Y - 10, Theme.DIM);
        } else {
            right(g, "Made", MADE_X, LIST_Y - 10, Theme.DIM);
            right(g, "Used", USED_X, LIST_Y - 10, Theme.DIM);
            right(g, RecipeInfo.perSecond() ? "per second" : "per minute", REST_X, LIST_Y - 10, Theme.DIM);
        }
        int pointed = rowAt(mx, my);
        for (int row = scroll; row < Math.min(scroll + ROWS, rows()); row++) {
            int y = LIST_Y + (row - scroll) * ROW;
            g.fill(left + PAD, top + y, left + WIDTH - PAD - 5, top + y + ROW - 2, machines && pointed == row ? Theme.BUTTON_HOVER : Theme.BUTTON);
            if (machines) group(g, overview.groups().get(row), y);
            else rate(g, overview.rates().get(row), y);
        }
        if (maxScroll() > 0) {
            int height = ROWS * ROW - 2, bar = Math.max(8, height * ROWS / rows()), y = top + LIST_Y + (height - bar) * scroll / maxScroll();
            g.fill(left + WIDTH - PAD - 2, y, left + WIDTH - PAD, y + bar, Theme.ACCENT);
        }
    }

    private void bar(GuiGraphicsExtractor g, int column, String name, long value, String unit, long max, String meaning, int color) {
        int x = PAD + column * COLUMN, w = COLUMN - 10, filled = max <= 0 ? 0 : (int) (w * Math.min(value, max) / max);
        g.text(font, name, left + x, top + POWER_Y, Theme.DIM);
        right(g, MarketScreen.shortNumber(value) + unit, x + w, POWER_Y, Theme.TEXT);
        g.fill(left + x, top + POWER_Y + 11, left + x + w, top + POWER_Y + 16, Theme.WELL);
        g.fill(left + x, top + POWER_Y + 11, left + x + filled, top + POWER_Y + 16, color);
        right(g, MarketScreen.shortNumber(max) + meaning, x + w, POWER_Y + 20, Theme.DIM);
    }

    /** Power made and used in the last 10 minutes, as columns of what was used under a line of what was made. */
    private void graph(GuiGraphicsExtractor g) {
        List<Integer> made = overview.madeHistory(), used = overview.usedHistory();
        int x0 = left + PAD, x1 = left + WIDTH - PAD, y1 = top + LIST_Y + ROWS * ROW - 14, height = ROWS * ROW - 14;
        int most = Math.max(1, Math.max(made.stream().mapToInt(i -> i).max().orElse(0), used.stream().mapToInt(i -> i).max().orElse(0)));
        g.text(font, "Made", x0, top + LIST_Y - 10, Theme.GOOD);
        g.text(font, "Used", x0 + font.width("Made") + 8, top + LIST_Y - 10, Theme.POWER);
        right(g, "FE/t, every 10 seconds", REST_X, LIST_Y - 10, Theme.DIM);
        g.fill(x0, y1 - height, x1, y1, Theme.WELL);
        int columns = made.size(), w = (x1 - x0) / Math.max(1, columns);
        for (int i = 0; i < columns; i++) {
            int x = x1 - (columns - i) * w;
            int usedTop = y1 - used.get(i) * height / most, madeTop = y1 - made.get(i) * height / most;
            g.fill(x, usedTop, x + w, y1, Theme.POWER);
            if (made.get(i) > 0) g.fill(x, Math.min(madeTop, y1 - 2), x + w, Math.min(madeTop, y1 - 2) + 2, Theme.GOOD);
        }
        g.text(font, MarketScreen.shortNumber(most), x0 + 2, y1 - height + 2, Theme.TEXT);
        g.text(font, "10 min ago", x0, y1 + 3, Theme.DIM);
        right(g, "now", WIDTH - PAD, ROWS * ROW + LIST_Y - 11, Theme.DIM);
    }

    private void rate(GuiGraphicsExtractor g, Overview.Rate rate, int y) {
        boolean fluid = rate.thing().isFluid();
        double unit = fluid ? 1000 : 1;
        g.item(rate.thing().icon(), left + PAD + 3, top + y + 3);
        name(g, rate.thing().name().getString(), y + (fluid ? 2 : 7), MADE_X - 36 - NAME_X);
        if (fluid) g.text(font, RecipeInfo.perSecond() ? "in mB per tick" : "in buckets", left + NAME_X, top + y + 12, Theme.DIM);
        right(g, amount(rate.made() / unit, fluid), MADE_X, y + 7, rate.made() > 0 ? Theme.TEXT : Theme.DIM);
        right(g, amount(rate.used() / unit, fluid), USED_X, y + 7, rate.used() > 0 ? Theme.TEXT : Theme.DIM);
        boolean missing = rate.missing() > 0;
        if (!missing && rate.left() <= 0) return;
        right(g, amount((missing ? rate.missing() : rate.left()) / unit, fluid), REST_X, y + 2, missing ? Theme.BAD : Theme.GOOD);
        right(g, missing ? "missing" : "left over", REST_X, y + 12, missing ? Theme.BAD : Theme.DIM);
    }

    private void group(GuiGraphicsExtractor g, Overview.Group group, int y) {
        g.item(group.icon(), left + PAD + 3, top + y + 3);
        name(g, group.positions().size() + "x " + group.name().getString(), y + 2, 205);
        if (group.power().isPresent()) {
            int power = group.power().get();
            g.text(font, power > 0 ? "Makes power" : power < 0 ? "Uses power" : "Makes and uses no power", left + NAME_X, top + y + 12, power > 0 ? Theme.GOOD : Theme.DIM);
            if (power != 0) right(g, MarketScreen.shortNumber(Math.abs(power)) + " FE/t", REST_X, y + 7, Theme.TEXT);
            return;
        }
        g.text(font, group.stop().map(stop -> stop.text).orElse("Always busy"), left + NAME_X, top + y + 12,
                group.isBad() ? Theme.BAD : group.stop().isPresent() ? Theme.DIM : Theme.GOOD);
        group.product().ifPresent(product -> g.item(product.icon(), left + WIDTH - 72, top + y + 3));
        right(g, Math.round(group.busy() * 100) + "%", REST_X, y + 7, Theme.TEXT);
    }

    private void name(GuiGraphicsExtractor g, String name, int y, int room) {
        String shown = font.width(name) <= room ? name : font.plainSubstrByWidth(name, room - font.width("...")) + "...";
        g.text(font, shown, left + NAME_X, top + y, Theme.TEXT);
    }

    private void right(GuiGraphicsExtractor g, String text, int x, int y, int color) { g.text(font, text, left + x - font.width(text), top + y, color); }

    private static String amount(double perMinute, boolean fluid) { return RecipeInfo.number(perMinute, fluid); }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int row = rowAt(event.x(), event.y());
        if (tab != MACHINES || row < 0) return super.mouseClicked(event, doubleClick);
        Overview.Group group = overview.groups().get(row);
        onClose();
        SFactoryClient.mark(group.name(), group.positions());
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!minecraft.options.keyInventory.matches(event)) return super.keyPressed(event);
        onClose();
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
