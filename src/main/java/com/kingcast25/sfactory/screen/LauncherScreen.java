package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.LauncherBlockEntity;
import com.kingcast25.sfactory.network.LauncherPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Sets how hard a Launcher throws, and for a Mk.2 also to which coordinates. */
public class LauncherScreen extends PanelScreen {

    private static final int WIDTH = 200, PAD = 8, KNOB = 6;

    public final LauncherBlockEntity launcher;
    private final int height;
    private Slider slider;
    private EditBox x, z;
    /** Set while the numbers follow the slider, so that they don't move it back. */
    private boolean following;
    private int left, top;

    public LauncherScreen(LauncherBlockEntity launcher) {
        super(launcher.getBlockState().getBlock().getName());
        this.launcher = launcher;
        height = launcher.block().free ? 112 : 102;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (super.height - height) / 2;
        slider = addRenderableWidget(new Slider(left + PAD, top + 24, WIDTH - 2 * PAD));
        addRenderableWidget(new ThemeButton(left + WIDTH - PAD - 100, top + 5, 100, 14, Component.literal("Needs a Catcher"), launcher::needsCatcher,
                (g, b, mx, my) -> g.centeredText(font, launcher.needsCatcher() ? "Needs a Catcher" : "Lands anywhere", b.getX() + b.getWidth() / 2, b.getY() + 3, Theme.TEXT),
                () -> {
                    launcher.setNeedsCatcher(!launcher.needsCatcher());
                    send(launcher.aimed().getX() - launcher.getBlockPos().getX(), launcher.aimed().getZ() - launcher.getBlockPos().getZ());
                })).setTooltip(Tooltip.create(Component.literal("Whether it only throws if a Catcher is there. Without one you come down at full speed, so bring something to land with: a jetpack, water, a bed")));
        if (!launcher.block().free) return;
        x = number(left + PAD + 14);
        z = number(left + WIDTH / 2 + 14);
        follow(launcher.aimed().getX(), launcher.aimed().getZ());
    }

    private EditBox number(int at) {
        EditBox box = addRenderableWidget(new EditBox(font, at, top + 50, WIDTH / 2 - PAD - 18, 16, Component.literal("Coordinate")));
        box.setMaxLength(9);
        box.setResponder(text -> typed());
        return box;
    }

    private void follow(int toX, int toZ) {
        following = true;
        x.setValue(String.valueOf(toX));
        z.setValue(String.valueOf(toZ));
        following = false;
    }

    private void typed() {
        if (following) return;
        try {
            int dx = Integer.parseInt(x.getValue().trim()) - launcher.getBlockPos().getX(), dz = Integer.parseInt(z.getValue().trim()) - launcher.getBlockPos().getZ();
            slider.show(Math.hypot(dx, dz) / launcher.block().range);
            send(dx, dz);
        } catch (NumberFormatException unfinished) {
            // the player is still typing
        }
    }

    /** The client aims too, so the preview doesn't wait for the server. */
    private void send(int dx, int dz) {
        launcher.aim(dx, dz);
        ClientPacketDistributor.sendToServer(new LauncherPayload(launcher.getBlockPos(), dx, dz, launcher.needsCatcher()));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractBackground(g, mx, my, partialTick);
        Theme.panel(g, left, top, WIDTH, height);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractRenderState(g, mx, my, partialTick);
        g.text(font, title, left + PAD, top + PAD, Theme.TEXT);
        if (launcher.block().free) {
            g.text(font, "X", left + PAD, top + 54, Theme.DIM);
            g.text(font, "Z", left + WIDTH / 2, top + 54, Theme.DIM);
        } else g.text(font, "Aims at X " + launcher.aimed().getX() + ", Z " + launcher.aimed().getZ(), left + PAD, top + 50, Theme.DIM);
        int y = top + height - 36;
        g.text(font, launcher.distance() + " blocks, " + String.format("%,d", launcher.cost()) + " FE", left + PAD, y, Theme.TEXT);
        String problem = launcher.problem();
        g.text(font, problem != null ? shorter(problem) : launcher.caught() ? "Ready, aims at a Catcher" : "Ready, aims at open ground", left + PAD, y + 14, problem != null ? Theme.BAD : Theme.GOOD);
    }

    /** The full sentence is too long for the panel. */
    private static String shorter(String problem) { return problem.startsWith("Needs a Catcher") ? "No Catcher there" : problem; }

    @Override
    public void tick() {
        if (launcher.isRemoved()) onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private class Slider extends AbstractSliderButton {

        Slider(int x, int y, int width) {
            super(x, y, width, 18, Component.empty(), 0);
            show((double) launcher.distance() / launcher.block().range);
        }

        private void show(double part) {
            value = Math.clamp((part - LauncherBlockEntity.LEAST) / (1 - LauncherBlockEntity.LEAST), 0, 1);
            updateMessage();
        }

        private double part() { return LauncherBlockEntity.LEAST + value * (1 - LauncherBlockEntity.LEAST); }

        @Override
        protected void updateMessage() { setMessage(Component.literal("Power: " + Math.round(100 * part()) + "%")); }

        /** Goes on in the same direction, only further or less far. */
        @Override
        protected void applyValue() {
            int dx = launcher.aimed().getX() - launcher.getBlockPos().getX(), dz = launcher.aimed().getZ() - launcher.getBlockPos().getZ();
            double scale = part() * launcher.block().range / Math.max(1, Math.hypot(dx, dz));
            send((int) Math.round(dx * scale), (int) Math.round(dz * scale));
            if (x != null) follow(launcher.aimed().getX(), launcher.aimed().getZ());
        }

        @Override
        public void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
            g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), Theme.WELL);
            int knob = getX() + (int) (value * (getWidth() - KNOB));
            g.fill(getX(), getY(), knob, getY() + getHeight(), Theme.BUTTON);
            g.outline(getX(), getY(), getWidth(), getHeight(), Theme.EDGE);
            g.fill(knob, getY(), knob + KNOB, getY() + getHeight(), Theme.ACCENT);
            g.centeredText(font, getMessage(), getX() + getWidth() / 2, getY() + 5, Theme.TEXT);
        }
    }
}
