package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.DimensionalStorageBlockEntity;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.item.DimensionalBagItem;
import com.kingcast25.sfactory.network.StorageClickPayload;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import com.kingcast25.sfactory.world.DimensionalStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/** A player's Dimensional Storage, opened with a Dimensional Bag or at a storage block. Its items aren't slots, see {@link StorageClickPayload}. */
public class StorageMenu extends AbstractContainerMenu {

    static final int ROWS = 6, INVENTORY_Y = 152;

    /** The block it was opened at, or null for a bag. */
    private final @Nullable BlockPos block;

    /** Client side. */
    public StorageMenu(int id, Inventory inventory) { this(id, inventory, null); }

    public StorageMenu(int id, Inventory inventory, @Nullable BlockPos block) {
        super(ModMenuTypes.STORAGE_MENU.get(), id);
        this.block = block;
        addStandardInventorySlots(inventory, 8, INVENTORY_Y);
    }

    public static void open(Player player, Component title, @Nullable BlockPos block) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new StorageMenu(id, inventory, block), title));
    }

    public void click(ServerPlayer player, ItemResource item, StorageClickPayload.Action action) {
        DimensionalStorage.Store store = DimensionalStorage.of(player);
        ItemStack held = getCarried();
        if (!held.isEmpty()) {
            held.shrink(store.insert(ItemResource.of(held), action == StorageClickPayload.Action.ONE ? 1 : held.getCount()));
            setCarried(held);
            return;
        }
        int wanted = action == StorageClickPayload.Action.ONE ? 1 : item.getMaxStackSize();
        ItemStack taken = item.toStack(store.extract(item, wanted));
        if (taken.isEmpty()) return;
        if (action != StorageClickPayload.Action.TO_INVENTORY) {
            setCarried(taken);
            return;
        }
        ItemStack before = taken.copy();
        moveItemStackTo(taken, 0, slots.size(), true);
        // what doesn't fit goes back where it just was
        int left = taken.getCount();
        if (left > 0 && store.insert(ItemResource.of(before), left) < left) player.getInventory().placeItemBackInInventory(taken, Prediction.SERVER_ONLY);
    }

    /** Shift-click puts a stack into the storage. Only the server knows how much of it fits. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (!(player instanceof ServerPlayer server)) return ItemStack.EMPTY;
        Slot slot = getSlot(index);
        ItemStack stack = slot.getItem();
        int moved = stack.isEmpty() ? 0 : DimensionalStorage.of(server).insert(ItemResource.of(stack), stack.getCount());
        if (moved > 0) slot.remove(moved);
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return block == null ? DimensionalBagItem.isCarriedBy(player)
                : AbstractMachineMenu.isInReach(player, block) && player.level().getBlockEntity(block) instanceof DimensionalStorageBlockEntity;
    }
}
