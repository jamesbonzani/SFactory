package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity;
import com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity.Problem;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.world.AlienTrade;
import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** The rocket's cargo, and beside it what the aliens want: their contracts, and the trades that are always open. */
public class LaunchPadScreen extends ThemedContainerScreen<LaunchPadMenu> {

    private static final int SIDE_X = WIDTH + 4, SIDE = 166, SIDE_HEIGHT = 196, ROW = 20, CONTRACTS_Y = 18, ALWAYS_Y = 94, SHOWN = 6, STATUS_Y = 158;

    /** The row of the first trade shown. */
    private int scrolled;
    private ThemeButton launch;
    /** What is only there once there is a satellite: each contract and its swap button, then the trades. */
    private final List<ThemeButton> hideable = new ArrayList<>();

    public LaunchPadScreen(LaunchPadMenu menu, Inventory inventory, Component title) { super(menu, inventory, title, 4 + SIDE); }

    @Override
    protected void init() {
        super.init();
        hideable.clear();
        topPos = Math.max(2, (height - SIDE_HEIGHT) / 2);
        int x = leftPos + SIDE_X + 6;
        for (int i = 0; i < DimensionalStorage.CONTRACTS; i++) {
            int index = i;
            trade(x, topPos + CONTRACTS_Y + i * ROW, SIDE - 30, () -> menu.contract(index), true);
            ThemeButton swap = addRenderableWidget(new ThemeButton(x + SIDE - 28, topPos + CONTRACTS_Y + i * ROW, 16, ROW - 2, Component.literal("x"), () -> false,
                    () -> click(LaunchPadMenu.SWAP + index)));
            swap.setTooltip(Tooltip.create(Component.literal("Ask for another contract, once a day")));
            hideable.add(swap);
        }
        for (int i = 0; i < SHOWN; i++) {
            int index = i;
            trade(x + i % 2 * 78, topPos + ALWAYS_Y + i / 2 * ROW, 76, () -> {
                List<AlienTrade> all = menu.always();
                return index + 2 * scrolled < all.size() ? all.get(index + 2 * scrolled) : null;
            }, false);
        }
        launch = addRenderableWidget(new ThemeButton(x, topPos + STATUS_Y + 14, 52, 16, Component.literal("Launch"), () -> false, () -> click(LaunchPadMenu.LAUNCH)));
        addRenderableWidget(new ThemeButton(x + 54, topPos + STATUS_Y + 14, 36, 16, Component.literal("Auto"), menu::auto, () -> click(LaunchPadMenu.AUTO)))
                .setTooltip(Tooltip.create(Component.literal("Leaves by itself once it is full")));
        update();
    }

    private void click(int button) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button); }

    private void trade(int x, int y, int width, Supplier<@Nullable AlienTrade> shown, boolean named) {
        hideable.add(addRenderableWidget(new ThemeButton(x, y, width, ROW - 2, Component.literal("Trade"), () -> shown.get() != null && shown.get() == menu.picked(), (g, button, mx, my) -> {
            AlienTrade trade = shown.get();
            if (trade == null) {
                if (named) g.text(font, "No contract yet", button.getX() + 5, y + 5, Theme.DIM);
                return;
            }
            if (named) {
                for (int i = 0; i < Math.min(2, trade.gives().size()); i++) goods(g, trade.gives().get(i), button.getX() + 1 + i * 18, y + 1);
                g.text(font, font.plainSubstrByWidth(trade.name(), width - 42), button.getX() + 40, y + 5, Theme.TEXT);
            } else {
                goods(g, trade.wants().getFirst(), button.getX() + 4, y + 1);
                g.fill(button.getX() + 28, y + 8, button.getX() + 42, y + 10, Theme.ACCENT);
                goods(g, trade.gives().getFirst(), button.getX() + 50, y + 1);
            }
            if (button.isHovered()) g.setComponentTooltipForNextFrame(font, describe(trade), mx, my);
        }, () -> {
            AlienTrade trade = shown.get();
            if (trade != null) click(trade == menu.picked() ? LaunchPadMenu.NO_ORDER : LaunchPadMenu.ORDER + menu.trades.getId(trade));
        })));
    }

    private void goods(GuiGraphicsExtractor g, AlienTrade.Goods goods, int x, int y) {
        ItemStack stack = goods.stack();
        g.item(stack, x, y);
        g.itemDecorations(font, stack, x, y, goods.count() == 1 ? null : String.valueOf(goods.count()));
    }

    private List<Component> describe(AlienTrade trade) {
        List<Component> lines = new ArrayList<>(List.of(Component.literal(trade.name())));
        boolean picked = trade == menu.picked();
        for (AlienTrade.Goods goods : trade.wants()) {
            String amount = picked ? number(goods.loaded(menu.cargo)) + " / " + number(goods.count() * trade.most()) : number(goods.count());
            lines.add(Component.literal("Wants: " + amount + " ").append(goods.stack().getHoverName()).withColor(Theme.INPUT));
        }
        for (AlienTrade.Goods goods : trade.gives()) lines.add(Component.literal("Gives: " + number(goods.count()) + " ").append(goods.stack().getHoverName()).withColor(Theme.OUTPUT));
        if (!trade.contract()) lines.add(Component.literal("Up to " + trade.most() + " times in one flight").withColor(Theme.DIM));
        lines.add(Component.literal(picked ? "Click to stop loading for it" : "Click to load for it").withColor(Theme.DIM));
        return lines;
    }

    private static String number(int n) { return String.format("%,d", n); }

    private void update() {
        for (ThemeButton button : hideable) button.visible = menu.hasSatellite();
        for (int i = 0; i < DimensionalStorage.CONTRACTS; i++) hideable.get(2 * i + 1).active = menu.canSwap() && menu.contract(i) != null;
        List<AlienTrade> always = menu.always();
        for (int i = 0; i < SHOWN; i++) hideable.get(2 * DimensionalStorage.CONTRACTS + i).visible &= i + 2 * scrolled < always.size();
        launch.active = menu.problem() == Problem.NONE;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        update();
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double up) {
        if (x < leftPos + SIDE_X || y < topPos + ALWAYS_Y || y > topPos + STATUS_Y) return super.mouseScrolled(x, y, sideways, up);
        scrolled = Math.clamp(scrolled - (int) Math.signum(up), 0, Math.max(0, (menu.always().size() + 1) / 2 - SHOWN / 2));
        update();
        return true;
    }

    /** The side panel is lower than the main one, and nothing in it drops what is held. */
    @Override
    protected boolean hasClickedOutside(double x, double y, int left, int top) { return x < left || y < top || x >= left + imageWidth || y >= top + SIDE_HEIGHT; }

    @Override
    protected int slotColor(Slot slot) { return slot.index == AlienTrade.CARGO ? Theme.OUTPUT : Theme.INPUT; }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int x = leftPos + SIDE_X, y = topPos;
        Theme.panel(g, x, y, SIDE, SIDE_HEIGHT);
        if (menu.hasSatellite()) {
            g.text(font, "Contracts", x + 6, y + 6, Theme.DIM);
            g.text(font, "Always open", x + 6, y + ALWAYS_Y - 11, Theme.DIM);
        } else {
            g.item(new ItemStack(ModItems.SATELLITE.get()), x + SIDE / 2 - 8, y + 30);
            int line = y + 56;
            for (var text : font.split(Component.literal("Somebody out there is listening. Launch a Satellite first, and see who answers."), SIDE - 20)) {
                g.text(font, text, x + 10, line, Theme.TEXT);
                line += 11;
            }
        }
        Problem problem = menu.problem();
        String status = problem == Problem.FLYING ? String.format("Back in %d:%02d", menu.left() / 60, menu.left() % 60) : problem.text;
        g.text(font, font.plainSubstrByWidth(status, SIDE - 10), x + 6, y + STATUS_Y + 1, problem == Problem.NONE ? Theme.GOOD : problem == Problem.FLYING ? Theme.TEXT : Theme.BAD);
        gauge(g, SIDE_X + 104, STATUS_Y + 14, 8, 18, menu.fuel(), LaunchPadBlockEntity.FUEL, Theme.FUEL,
                Component.literal("Turbofuel: " + number(menu.fuel()) + " / " + number(LaunchPadBlockEntity.FUEL) + " mB"), mouseX, mouseY);
        Theme.slot(g, leftPos + LaunchPadMenu.OUT_X, topPos + LaunchPadMenu.OUT_Y, Theme.OUTPUT);
    }
}
