package com.kingcast25.sfactory.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.kingcast25.sfactory.network.StorageClickPayload;
import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.Nullable;

/** Everything in the Dimensional Storage in a grid. */
public class StorageScreen extends GridScreen<StorageMenu, DimensionalStorage.Entry> {

    private static final float COUNT_SCALE = 0.75f;

    public StorageScreen(StorageMenu menu, Inventory inventory, Component title) { super(menu, inventory, title, StorageMenu.INVENTORY_Y + 82, StorageMenu.ROWS); }

    @Override
    protected List<DimensionalStorage.Entry> all() {
        return DimensionalStorage.client.items().stream().sorted(Comparator.comparing(e -> name(e).getString().toLowerCase(Locale.ROOT))).toList();
    }

    @Override
    protected Component name(DimensionalStorage.Entry entry) { return entry.item().getHoverName(); }

    @Override
    protected void drawCell(GuiGraphicsExtractor g, DimensionalStorage.Entry entry, int x, int y) {
        ItemStack stack = entry.item().toStack(1);
        g.item(stack, x, y);
        g.itemDecorations(font, stack, x, y, "");
        // small, so that three digits stay inside the slot
        String count = "" + entry.count();
        g.pose().pushMatrix();
        g.pose().translate(x + 17 - font.width(count) * COUNT_SCALE, y + 17 - 8 * COUNT_SCALE);
        g.pose().scale(COUNT_SCALE, COUNT_SCALE);
        g.text(font, count, 0, 0, Theme.TEXT);
        g.pose().popMatrix();
    }

    @Override
    protected void drawTooltip(GuiGraphicsExtractor g, DimensionalStorage.Entry entry, int mouseX, int mouseY) {
        g.setTooltipForNextFrame(font, entry.item().toStack(1), mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        super.extractLabels(g, mouseX, mouseY);
        int used = DimensionalStorage.client.items().size(), room = DimensionalStorage.client.kinds(), stacks = DimensionalStorage.client.stacks();
        g.text(font, used + " of " + room + " kinds", GRID_X, StorageMenu.INVENTORY_Y - 18, used >= room ? Theme.BAD : Theme.DIM);
        String each = stacks == 1 ? "1 stack each" : stacks + " stacks each";
        g.text(font, each, WIDTH - GRID_X - font.width(each), StorageMenu.INVENTORY_Y - 18, Theme.DIM);
    }

    @Override
    protected void clickCell(DimensionalStorage.@Nullable Entry entry, MouseButtonEvent event) {
        if (entry == null && menu.getCarried().isEmpty()) return;
        ClientPacketDistributor.sendToServer(new StorageClickPayload(menu.containerId, entry == null ? ItemStack.EMPTY : entry.item().toStack(1),
                event.button() == InputConstants.MOUSE_BUTTON_RIGHT ? StorageClickPayload.Action.ONE : event.hasShiftDown() ? StorageClickPayload.Action.TO_INVENTORY : StorageClickPayload.Action.STACK));
    }
}
