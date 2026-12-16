package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.BulkBinBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds {@link #STACKS} stacks of one kind of item, as a number. To belts and hoppers it is a container of two slots:
 * slot 0 is always empty and takes items in, slot 1 gives out up to a stack.
 */
public class BulkBinBlockEntity extends BlockEntity implements Container {

    public static final int STACKS = 128;
    private static final int SYNC_INTERVAL = 10;

    /** One of what it holds, or empty. */
    private ItemStack item = ItemStack.EMPTY;
    private int count;
    private boolean changed;

    public BulkBinBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.BULK_BIN.get(), pos, state); }

    public ItemStack item() { return item; }

    public int count() { return count; }

    public static int capacity(ItemStack of) { return STACKS * of.getMaxStackSize(); }

    /** Nothing that holds items itself, as with shulker boxes. */
    public boolean accepts(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem().canFitInsideContainerItems()
                && (count == 0 || ItemStack.isSameItemSameComponents(item, stack)) && count < capacity(stack);
    }

    /** Puts in what fits of {@code stack} and says how many that was. Doesn't change {@code stack}. */
    public int add(ItemStack stack) {
        if (!accepts(stack)) return 0;
        if (count == 0) item = stack.copyWithCount(1);
        int added = Math.min(stack.getCount(), capacity(item) - count);
        count += added;
        setChanged();
        return added;
    }

    public ItemStack take(int amount) {
        amount = Math.min(amount, count);
        if (amount <= 0) return ItemStack.EMPTY;
        ItemStack taken = item.copyWithCount(amount);
        count -= amount;
        if (count == 0) item = ItemStack.EMPTY;
        setChanged();
        return taken;
    }

    /** Puts one item a tick out of the front, and tells clients what it holds now and then. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, BulkBinBlockEntity bin) {
        Direction front = state.getValue(BulkBinBlock.FACING);
        if (bin.count > 0 && Transfer.pushItem(level, pos.relative(front), front, bin.item)) bin.take(1);
        if (!bin.changed || level.getGameTime() % SYNC_INTERVAL != 0) return;
        bin.changed = false;
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        changed = true;
    }

    // ---------------------------------------------------------------- container

    @Override
    public int getContainerSize() { return 2; }

    @Override
    public boolean isEmpty() { return count == 0; }

    @Override
    public ItemStack getItem(int slot) { return slot == 1 && count > 0 ? item.copyWithCount(Math.min(count, item.getMaxStackSize())) : ItemStack.EMPTY; }

    @Override
    public ItemStack removeItem(int slot, int amount) { return slot == 1 ? take(amount) : ItemStack.EMPTY; }

    @Override
    public ItemStack removeItemNoUpdate(int slot) { return removeItem(slot, getItem(slot).getCount()); }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == 0) {
            add(stack);
        } else if (stack.isEmpty() || ItemStack.isSameItemSameComponents(stack, item)) {
            take(getItem(1).getCount() - stack.getCount()); // what was taken of the slot's stack
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) { return slot == 0 && accepts(stack); }

    @Override
    public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }

    @Override
    public void clearContent() { take(count); }

    // ---------------------------------------------------------------- the item keeps the contents

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        List<ItemStack> stacks = new ArrayList<>();
        for (int left = count; left > 0; left -= item.getMaxStackSize()) stacks.add(item.copyWithCount(Math.min(left, item.getMaxStackSize())));
        if (!stacks.isEmpty()) components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(stacks));
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemCopyStream().forEach(this::add);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("item");
        output.discard("count");
    }

    // ---------------------------------------------------------------- saving and client

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (count > 0) {
            output.store("item", ItemStack.CODEC, item);
            output.putInt("count", count);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        item = input.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        count = item.isEmpty() ? 0 : input.getIntOr("count", 0);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveCustomOnly(registries); }
}
