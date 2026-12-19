package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.init.ModDataComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/**
 * Holds 9 tools, kept in {@code minecraft:container}. Use it to fill it; from anywhere in the
 * inventory, the tool belt key swaps the held item with one of them ({@link #swap}).
 */
public class ToolBeltItem extends Item {

    public static final int SLOTS = 9;

    public ToolBeltItem(Properties props) { super(props); }

    @Override
    public boolean canFitInsideContainerItems() { return false; }

    /** Only single tools, and nothing that holds items itself. */
    public static boolean fits(ItemStack stack) {
        return stack.getMaxStackSize() == 1 && stack.getItem().canFitInsideContainerItems();
    }

    public static NonNullList<ItemStack> tools(ItemStack belt) {
        NonNullList<ItemStack> tools = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        belt.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(tools);
        return tools;
    }

    private static void setTools(ItemStack belt, NonNullList<ItemStack> tools) {
        belt.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(tools));
    }

    /** The first belt the player carries, or EMPTY. */
    public static ItemStack find(Player player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).getItem() instanceof ToolBeltItem) return inventory.getItem(i);
        }
        return Worn.CURIOS ? com.kingcast25.sfactory.compat.CuriosCompat.find(player, s -> s.getItem() instanceof ToolBeltItem) : ItemStack.EMPTY;
    }

    /** The slot the tool in hand was taken from, which stays empty for it, or -1. */
    public static int out(ItemStack belt) { return belt.getOrDefault(ModDataComponents.TOOL_BELT_OUT.get(), -1); }

    /**
     * Puts the tool of the given slot in the main hand, and what was there into the belt (or the inventory, if it isn't a tool).
     * A tool goes back to the slot it was taken from, so every tool keeps its place.
     */
    public static void swap(Player player, int slot) {
        ItemStack belt = find(player);
        ItemStack held = player.getMainHandItem();
        if (belt.isEmpty() || slot < 0 || slot >= SLOTS || held.getItem() instanceof ToolBeltItem) return;
        NonNullList<ItemStack> tools = tools(belt);
        ItemStack tool = tools.get(slot);
        int home = out(belt);
        if (held.isEmpty() || fits(held)) {
            tools.set(slot, ItemStack.EMPTY);
            tools.set(home >= 0 && home < SLOTS && tools.get(home).isEmpty() ? home : slot, held);
        } else {
            if (tool.isEmpty()) return;
            int free = player.getInventory().getFreeSlot();
            if (free < 0) {
                player.sendOverlayMessage(Component.literal("No room in your inventory for what you are holding"));
                return;
            }
            player.getInventory().setItem(free, held);
            tools.set(slot, ItemStack.EMPTY);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        setTools(belt, tools);
        if (tool.isEmpty()) belt.remove(ModDataComponents.TOOL_BELT_OUT.get());
        else belt.set(ModDataComponents.TOOL_BELT_OUT.get(), slot);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack belt = player.getItemInHand(hand);
        SimpleContainer contents = new SimpleContainer(tools(belt).toArray(ItemStack[]::new)) {
            @Override public boolean stillValid(Player p) { return p.getItemInHand(hand) == belt; }
            @Override public boolean canPlaceItem(int slot, ItemStack stack) { return fits(stack); }
            @Override public void setChanged() {
                super.setChanged();
                setTools(belt, getItems());
            }
        };
        // the belt's own slot is locked while it is open, so it can't be moved into itself or away
        int beltSlot = hand == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> {
            ChestMenu menu = new ChestMenu(MenuType.GENERIC_9x1, id, inventory, contents, 1) {
                @Override
                public void clicked(int slotId, int button, ContainerInput type, Player clicker) {
                    if (type == ContainerInput.SWAP && button == beltSlot) return;
                    if (slotId >= 0 && slotId < slots.size() && slots.get(slotId).getItem() == belt) return;
                    super.clicked(slotId, button, type, clicker);
                }
            };
            for (int i = 0; i < SLOTS; i++) {
                Slot old = menu.slots.get(i);
                Slot slot = new Slot(contents, i, old.x, old.y) {
                    @Override public boolean mayPlace(ItemStack stack) { return fits(stack); }
                };
                slot.index = i;
                menu.slots.set(i, slot);
            }
            return menu;
        }, belt.getHoverName()));
        return InteractionResult.SUCCESS;
    }
}
