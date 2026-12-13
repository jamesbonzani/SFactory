package com.kingcast25.satisfactorycraft.screen;

import com.kingcast25.satisfactorycraft.SatisfactoryCraftClient;
import com.kingcast25.satisfactorycraft.block.MachineTier;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplate;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplates;
import com.kingcast25.satisfactorycraft.init.ModItems;
import com.kingcast25.satisfactorycraft.item.BuildGunItem;
import com.kingcast25.satisfactorycraft.network.SelectMachinePayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** The Build Gun's menu: pick a tier, then click a machine to start placing it. */
public class BuildGunScreen extends Screen {

    private static final int WIDTH = 276, HEIGHT = 166, PAD = 8;
    private static final int TIER_Y = 22, ROW_Y = 48, ROW_H = 28;

    private static final int COL_PANEL = 0xF0202328, COL_EDGE = 0xFF50555E, COL_SELECTED = 0xFFF08224;
    private static final int COL_TEXT = 0xFFFFFFFF, COL_DIM = 0xFFA0A4AB, COL_ENOUGH = 0xFF78F096, COL_MISSING = 0xFFFF6A5A;

    private final ItemStack gun;
    private final int template;
    private int tier;
    private final List<Button> machineButtons = new ArrayList<>();
    private int left, top;

    public BuildGunScreen(ItemStack gun) {
        super(Component.translatable("item.satisfactorycraft.build_gun"));
        this.gun = gun;
        this.template = BuildGunItem.getTemplateIndex(gun);
        this.tier = BuildGunItem.getTierIndex(gun);
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;

        MachineTier[] tiers = MachineTier.values();
        int w = (WIDTH - 2 * PAD) / tiers.length;
        for (MachineTier t : tiers) {
            addRenderableWidget(Button.builder(Component.literal(t.displayName()), b -> {
                tier = t.ordinal();
                updateButtons();
                ClientPacketDistributor.sendToServer(new SelectMachinePayload(template, tier));
            }).bounds(left + PAD + w * t.ordinal(), top + TIER_Y, w - 2, 20).build());
        }

        machineButtons.clear();
        for (int i = 0; i < MultiblockTemplates.ALL.size(); i++) {
            int idx = i;
            machineButtons.add(addRenderableWidget(Button.builder(Component.empty(), b -> {
                ClientPacketDistributor.sendToServer(new SelectMachinePayload(idx, tier));
                onClose();
            }).bounds(left + PAD, top + ROW_Y + i * ROW_H, WIDTH - 2 * PAD - 2, ROW_H - 2).build()));
        }
        updateButtons();
    }

    private void updateButtons() {
        for (int i = 0; i < machineButtons.size(); i++) {
            machineButtons.get(i).active = tier >= BuildGunItem.machineBlock(MultiblockTemplates.ALL.get(i)).getMinTier().ordinal();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractBackground(g, mx, my, partialTick);
        g.fill(left, top, left + WIDTH, top + HEIGHT, COL_PANEL);
        g.outline(left, top, WIDTH, HEIGHT, COL_EDGE);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partialTick) {
        super.extractRenderState(g, mx, my, partialTick);
        g.text(font, title, left + PAD, top + PAD, COL_TEXT);

        int w = (WIDTH - 2 * PAD) / MachineTier.values().length;
        g.outline(left + PAD + w * tier, top + TIER_Y, w - 2, 20, COL_SELECTED);

        Item frame = ModItems.frameItemForTier(MachineTier.fromIndex(tier));
        for (int i = 0; i < machineButtons.size(); i++) {
            MultiblockTemplate machine = MultiblockTemplates.ALL.get(i);
            Button row = machineButtons.get(i);
            ItemStack icon = new ItemStack(BuildGunItem.machineBlock(machine));
            int y = row.getY() + 5, right = row.getX() + row.getWidth() - 4;

            g.item(icon, row.getX() + 5, y);
            g.text(font, BuildGunItem.displayName(machine), row.getX() + 26, y + 4, row.active ? COL_TEXT : COL_DIM);
            if (row.active) {
                cost(g, new ItemStack(frame), machine.entries().size() - 1, right - 54, y);
                cost(g, icon, 1, right - 100, y);
            } else {
                String needs = "Needs " + BuildGunItem.machineBlock(machine).getMinTier().displayName();
                g.text(font, needs, right - font.width(needs), y + 4, COL_DIM);
            }
            if (i == template) g.outline(row.getX(), row.getY(), row.getWidth(), row.getHeight(), COL_SELECTED);
        }

        ItemStack product = BuildGunItem.getRecipeResult(gun);
        if (!product.isEmpty()) {
            g.item(product, left + PAD, top + HEIGHT - 34);
            g.text(font, "Copied recipe: " + product.getHoverName().getString(), left + PAD + 20, top + HEIGHT - 30, COL_TEXT);
        }
        g.text(font, "Middle-click a machine to copy it", left + PAD, top + HEIGHT - 14, COL_DIM);
    }

    /** An item with "have/need" beside it; just the amount in creative, where building is free. */
    private void cost(GuiGraphicsExtractor g, ItemStack item, int need, int x, int y) {
        g.item(item, x, y);
        boolean free = minecraft.player.isCreative();
        int have = minecraft.player.getInventory().countItem(item.getItem());
        g.text(font, free ? "" + need : Math.min(have, 99) + "/" + need, x + 18, y + 4,
                free || have >= need ? COL_ENOUGH : COL_MISSING);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (SatisfactoryCraftClient.BUILD_MENU_KEY.matches(event)) {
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
