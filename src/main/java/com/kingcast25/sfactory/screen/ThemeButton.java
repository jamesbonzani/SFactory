package com.kingcast25.sfactory.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

/** A flat button with its own contents, outlined in orange while it is the selected one. */
public class ThemeButton extends Button {

    @FunctionalInterface
    public interface Painter {
        void paint(GuiGraphicsExtractor g, ThemeButton button, int mouseX, int mouseY);
    }

    private final BooleanSupplier selected;
    private final Painter painter;

    /** {@code name} is what the narrator reads. */
    public ThemeButton(int x, int y, int w, int h, Component name, BooleanSupplier selected, Painter painter, Runnable onPress) {
        super(x, y, w, h, name, b -> onPress.run(), DEFAULT_NARRATION);
        this.selected = selected;
        this.painter = painter;
    }

    /** A button that just shows its name. */
    public ThemeButton(int x, int y, int w, int h, Component name, BooleanSupplier selected, Runnable onPress) {
        this(x, y, w, h, name, selected, (g, b, mx, my) -> g.centeredText(Minecraft.getInstance().font, name,
                b.getX() + b.getWidth() / 2, b.getY() + (b.getHeight() - 8) / 2, b.active ? Theme.TEXT : Theme.DIM), onPress);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int fill = !active ? Theme.WELL : isHoveredOrFocused() ? Theme.BUTTON_HOVER : Theme.BUTTON;
        g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), fill);
        g.outline(getX(), getY(), getWidth(), getHeight(), selected.getAsBoolean() ? Theme.ACCENT : Theme.EDGE);
        painter.paint(g, this, mouseX, mouseY);
    }
}
