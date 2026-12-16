package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.StorageContainerBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** As much as a double chest. The game's own container code keeps the contents on the item ({@code minecraft:container}). */
public class StorageContainerBlockEntity extends BaseContainerBlockEntity {

    public static final int SLOTS = 54;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    public StorageContainerBlockEntity(BlockPos pos, BlockState state) { this(ModBlockEntities.STORAGE_CONTAINER.get(), pos, state); }

    protected StorageContainerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }

    /** Puts one item a tick out of the front, if a belt or container there takes it. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, StorageContainerBlockEntity container) {
        Direction front = state.getValue(StorageContainerBlock.FACING);
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = container.items.get(slot);
            if (stack.isEmpty()) continue;
            if (Transfer.pushItem(level, pos.relative(front), front, stack)) container.removeItem(slot, 1);
            return;
        }
    }

    /** Nothing that holds items itself, as with shulker boxes. */
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) { return stack.getItem().canFitInsideContainerItems(); }

    @Override
    public int getContainerSize() { return SLOTS; }

    @Override
    protected NonNullList<ItemStack> getItems() { return items; }

    @Override
    protected void setItems(NonNullList<ItemStack> items) { this.items = items; }

    @Override
    protected Component getDefaultName() { return Component.translatable("block.sfactory.storage_container"); }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        ChestMenu menu = ChestMenu.sixRows(id, inventory, this);
        for (int i = 0; i < SLOTS; i++) { // the chest's slots take anything
            Slot old = menu.slots.get(i);
            Slot slot = new Slot(this, i, old.x, old.y) {
                @Override public boolean mayPlace(ItemStack stack) { return canPlaceItem(getContainerSlot(), stack); }
            };
            slot.index = i;
            menu.slots.set(i, slot);
        }
        return menu;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
    }
}
