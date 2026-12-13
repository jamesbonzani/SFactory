package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Clicking a filter copies the held item into it; the item itself stays with the player. */
public class FilterSplitterMenu extends AbstractContainerMenu {

    public static final int FILTERS = 3;
    /** In the order of the outputs (front, right, left), laid out left to right as the items see it. */
    private static final int[] FILTER_X = {80, 130, 30};

    private final Container filters;
    private final BlockPos pos;

    /** Client side. */
    public FilterSplitterMenu(int id, Inventory playerInv) {
        this(id, playerInv, new SimpleContainer(FILTERS), BlockPos.ZERO);
    }

    /** Server side. */
    public FilterSplitterMenu(int id, Inventory playerInv, Container filters, BlockPos pos) {
        super(ModMenuTypes.FILTER_SPLITTER_MENU.get(), id);
        this.filters = filters;
        this.pos = pos;
        for (int i = 0; i < FILTERS; i++) {
            addSlot(new Slot(filters, i, FILTER_X[i], 32) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
                @Override public boolean mayPickup(Player player) { return false; }
            });
        }
        addStandardInventorySlots(playerInv, 8, 84);
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        if (slot < 0 || slot >= FILTERS) super.clicked(slot, button, input, player);
        else if (input == ContainerInput.PICKUP || input == ContainerInput.QUICK_MOVE) filters.setItem(slot, getCarried().copyWithCount(1));
    }

    /** Shift-clicking an item puts it in the first free filter. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack = slots.get(index).getItem();
        if (index < FILTERS || stack.isEmpty() || filters.hasAnyMatching(f -> f.is(stack.getItem()))) return ItemStack.EMPTY;
        for (int i = 0; i < FILTERS; i++) {
            if (!filters.getItem(i).isEmpty()) continue;
            filters.setItem(i, stack.copyWithCount(1));
            break;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, pos); }
}
