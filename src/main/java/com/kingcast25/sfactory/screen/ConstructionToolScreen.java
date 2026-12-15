package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.item.ConstructionToolItem;
import com.kingcast25.sfactory.network.ToolLengthPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Sets how long the Construction Tool's lines are: Auto ends them where the player looks. */
public class ConstructionToolScreen extends Screen {

    private static final int WIDTH = 170, HEIGHT = 74, PAD = 8;

    private int length, left, top;

    public ConstructionToolScreen(ItemStack tool) {
        super(Component.translatable("item.sfactory.construction_tool"));
        length = ConstructionToolItem.length(tool);
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        int y = top + HEIGHT - PAD - 20, w = (WIDTH - 2 * PAD) / 3;
        addRenderableWidget(new ThemeButton(left + PAD, y, w - 2, 20, Component.literal("-"), () -> false, () -> set(length - 1)));
        addRenderableWidget(new ThemeButton(left + PAD + w, y, w - 2, 20, Component.literal("Auto"), () -> length == 0, () -> set(0)));
        addRenderableWidget(new ThemeButton(left + PAD + 2 * w, y, w - 2, 20, Component.literal("+"), () -> false, () -> set(length + 1)));
    }

    private void set(int length) {
        this.length = Math.clamp(length, 0, Config.CONSTRUCTION_TOOL_LINE.get());
        ClientPacketDistributor.sendToServer(new ToolLengthPayload(this.length));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractBackground(g, mx, my, partialTick);
        Theme.panel(g, left, top, WIDTH, HEIGHT);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractRenderState(g, mx, my, partialTick);
        g.text(font, title, left + PAD, top + PAD, Theme.TEXT);
        g.text(font, "Line length: " + (length == 0 ? "Auto" : length + (length == 1 ? " block" : " blocks")), left + PAD, top + 22, Theme.TEXT);
        g.text(font, "Zoop and Vertical, up to " + Config.CONSTRUCTION_TOOL_LINE.get(), left + PAD, top + 34, Theme.DIM);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
