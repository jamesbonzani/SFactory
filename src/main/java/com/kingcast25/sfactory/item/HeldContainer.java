package com.kingcast25.sfactory.item;

import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;
import java.util.function.Predicate;

/** The game's chest menu for an item in hand that holds others: the Tool Belt and the Rebar Case. */
final class HeldContainer {

    /** Opens {@code items}, which only takes what {@code fits}, and gives them to {@code save} after every change. */
    static void open(Player player, InteractionHand hand, MenuType<ChestMenu> type, int rows, NonNullList<ItemStack> items,
                     Predicate<ItemStack> fits, Consumer<NonNullList<ItemStack>> save) {
        ItemStack holder = player.getItemInHand(hand);
        SimpleContainer contents = new SimpleContainer(items.toArray(ItemStack[]::new)) {
            @Override public boolean stillValid(Player p) { return p.getItemInHand(hand) == holder; }
            @Override public boolean canPlaceItem(int slot, ItemStack stack) { return fits.test(stack); }
            @Override public void setChanged() {
                super.setChanged();
                save.accept(getItems());
            }
        };
        // the item's own slot is locked while it is open, so it can't be moved into itself or away
        int own = hand == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> {
            ChestMenu menu = new ChestMenu(type, id, inventory, contents, rows) {
                @Override
                public void clicked(int slotId, int button, ContainerInput input, Player clicker) {
                    if (input == ContainerInput.SWAP && button == own) return;
                    if (slotId >= 0 && slotId < slots.size() && slots.get(slotId).getItem() == holder) return;
                    super.clicked(slotId, button, input, clicker);
                }
            };
            for (int i = 0; i < contents.getContainerSize(); i++) {
                Slot old = menu.slots.get(i);
                Slot slot = new Slot(contents, i, old.x, old.y) {
                    @Override public boolean mayPlace(ItemStack stack) { return fits.test(stack); }
                };
                slot.index = i;
                menu.slots.set(i, slot);
            }
            return menu;
        }, holder.getHoverName()));
    }

    private HeldContainer() {}
}
