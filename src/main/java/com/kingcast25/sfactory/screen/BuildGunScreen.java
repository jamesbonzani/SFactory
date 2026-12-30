package com.kingcast25.sfactory.screen;

import net.minecraft.client.gui.components.Tooltip;
import com.kingcast25.sfactory.SFactoryClient;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.MultiblockTemplates;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.item.BuildGunItem;
import com.kingcast25.sfactory.item.BuildingStock;
import com.kingcast25.sfactory.network.SelectMachinePayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The Build Gun's menu: pick a tier, then click a machine to start placing it. */
public class BuildGunScreen extends PanelScreen {

    /** The game never makes a window lower than 240, so all rows have to fit into that. */
    private static final int WIDTH = 288, HEIGHT = 238, PAD = 8;
    private static final int TIER_Y = 20, ROW_Y = 42, ROW_H = 24, COLUMN_W = (WIDTH - 2 * PAD) / 2;

    private final ItemStack gun;
    private final int template;
    private int tier;
    private boolean wholeLines;
    private final List<ThemeButton> machineButtons = new ArrayList<>();
    private int left, top, linesY;

    public BuildGunScreen(ItemStack gun) {
        super(Component.translatable("item.sfactory.build_gun"));
        this.gun = gun;
        this.template = BuildGunItem.getTemplateIndex(gun);
        this.tier = BuildGunItem.getTierIndex(gun);
        this.wholeLines = BuildGunItem.takesWholeLines(gun);
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;

        MachineTier[] tiers = MachineTier.values();
        long most = Arrays.stream(tiers).mapToLong(t -> MultiblockTemplates.ALL.stream().filter(m -> BuildGunItem.machineBlock(m).canUse(t)).count()).max().orElse(0);
        linesY = top + ROW_Y + ROW_H * (int) ((most + 1) / 2) + 2;
        int w = (WIDTH - 2 * PAD) / tiers.length;
        for (MachineTier t : tiers) {
            ThemeButton button = addRenderableWidget(new ThemeButton(left + PAD + w * t.ordinal(), top + TIER_Y, w - 2, 20,
                    Component.literal(t.displayName()), () -> tier == t.ordinal(), () -> {
                tier = t.ordinal();
                updateButtons();
                if (canBuild(template)) ClientPacketDistributor.sendToServer(new SelectMachinePayload(template, tier, wholeLines));
            }));
            if (!SFactoryClient.isUnlocked(t)) {
                button.active = false;
                button.setTooltip(Tooltip.create(Component.literal(t.hint)));
            }
        }

        machineButtons.clear();
        for (int i = 0; i < MultiblockTemplates.ALL.size(); i++) {
            int idx = i;
            MultiblockTemplate machine = MultiblockTemplates.ALL.get(i);
            machineButtons.add(addRenderableWidget(new ThemeButton(
                    left + PAD, top + ROW_Y, COLUMN_W - 2, ROW_H - 1,
                    Component.literal(BuildGunItem.displayName(machine)), () -> idx == template,
                    (g, row, mx, my) -> paintMachine(g, row, machine), () -> {
                ClientPacketDistributor.sendToServer(new SelectMachinePayload(idx, tier, wholeLines));
                onClose();
            })));
        }
        updateButtons();

        for (boolean lines : new boolean[]{true, false}) {
            addRenderableWidget(new ThemeButton(left + WIDTH - PAD - (lines ? 164 : 82), linesY, 80, 18,
                    Component.literal(lines ? "Whole line" : "One belt"), () -> wholeLines == lines, () -> {
                wholeLines = lines;
                ClientPacketDistributor.sendToServer(new SelectMachinePayload(template, tier, wholeLines));
            }));
        }
    }

    /** Lists the machines that the tier can build, in two columns. */
    private void updateButtons() {
        int shown = 0;
        for (int i = 0; i < machineButtons.size(); i++) {
            machineButtons.get(i).visible = canBuild(i);
            if (!canBuild(i)) continue;
            machineButtons.get(i).setPosition(left + PAD + COLUMN_W * (shown % 2), top + ROW_Y + ROW_H * (shown / 2));
            shown++;
        }
    }

    /** Whether the tier that is shown is good enough for this machine. */
    private boolean canBuild(int machine) {
        return BuildGunItem.machineBlock(MultiblockTemplates.ALL.get(machine)).canUse(MachineTier.fromIndex(tier));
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

        g.text(font, "Dismantling takes", left + PAD, linesY + 5, Theme.TEXT);

        ItemStack product = BuildGunItem.getRecipeResult(gun);
        if (!product.isEmpty()) {
            g.item(product, left + PAD, top + HEIGHT - 31);
            g.text(font, "Copied recipe: " + product.getHoverName().getString(), left + PAD + 20, top + HEIGHT - 27, Theme.TEXT);
        }
        g.text(font, BuildGunItem.keyHint("key.pickItem", BuildGunItem.COPY_HINT), left + PAD, top + HEIGHT - 12, Theme.DIM);
    }

    private void paintMachine(GuiGraphicsExtractor g, ThemeButton row, MultiblockTemplate machine) {
        ItemStack icon = new ItemStack(BuildGunItem.machineBlock(machine));
        int x = row.getX() + 26, y = row.getY();
        g.item(icon, row.getX() + 5, y + 3);
        g.text(font, BuildGunItem.displayName(machine), x, y + 3, Theme.TEXT);
        cost(g, icon, 1, "", x, y + 13);
        cost(g, new ItemStack(ModItems.frameItemForTier(MachineTier.fromIndex(tier))), machine.entries().size() - 1, " frames", x + 28, y + 13);
    }

    /** "have/need" of an item; just the amount in creative, where building is free. */
    private void cost(GuiGraphicsExtractor g, ItemStack item, int need, String unit, int x, int y) {
        boolean free = minecraft.player.isCreative();
        int have = BuildingStock.count(minecraft.player, item.getItem());
        g.text(font, (free ? "" + need : Math.min(have, 99) + "/" + need) + unit, x, y,
                free || have >= need ? Theme.GOOD : Theme.BAD);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (SFactoryClient.BUILD_MENU_KEY.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
