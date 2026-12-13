package com.kingcast25.sfactory.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

/** What belts and lifts share: items moving along one block, and handing them to the next. */
public abstract class BeltBlockEntity extends BlockEntity implements WorldlyContainer {

    public static final int MAX_ITEMS = 2;
    public static final float MIN_SPACING = 1.0f / MAX_ITEMS;
    private static final int PUSH_RETRY_TICKS = 2;

    public static class BeltItem {
        public final ItemStack stack;
        public float progress;
        public float prevProgress;

        public BeltItem(ItemStack stack, float progress) {
            this.stack = stack.copy();
            this.progress = progress;
            this.prevProgress = progress;
        }
    }

    // index 0 = furthest along (closest to output), index size-1 = just entered
    public final List<BeltItem> items = new ArrayList<>();

    private int pushCooldown = 0;      // ticks to wait before retrying a blocked push

    protected BeltBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The face through which items are inserted, or null if they only come from another lift. */
    public abstract @Nullable Direction getInputFace();

    /** The belt or lift this one hands its items to, or null. */
    protected abstract @Nullable BeltBlockEntity next();

    // -------------------------------------------------------------------------
    // Moving items
    // -------------------------------------------------------------------------

    protected final void advance(float speed) {
        for (int i = 0; i < items.size(); i++) {
            BeltItem item = items.get(i);
            item.prevProgress = item.progress;
            float limit = (i == 0) ? 1.0f : items.get(i - 1).progress - MIN_SPACING;
            item.progress = Math.min(item.progress + speed, Math.max(item.progress, limit));
        }
    }

    /** Hands on the first item once it has reached the end. Returns whether it left. */
    protected final boolean handOff(BooleanSupplier push) {
        if (items.isEmpty() || items.getFirst().progress < 1.0f) return false;
        if (pushCooldown > 0) {
            pushCooldown--;
            return false;
        }
        if (push.getAsBoolean()) {
            items.removeFirst();
            return true;
        }
        // Output is blocked; back off to avoid hammering every tick.
        pushCooldown = PUSH_RETRY_TICKS;
        return false;
    }

    protected final void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public boolean canAcceptItem() {
        return items.size() < MAX_ITEMS &&
               (items.isEmpty() || items.getLast().progress >= MIN_SPACING);
    }

    // -------------------------------------------------------------------------
    // Lines
    // -------------------------------------------------------------------------

    protected final @Nullable BeltBlockEntity beltAt(BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof BeltBlockEntity belt ? belt : null;
    }

    /** Every belt and lift that passes items to or from this one, nearest first. Ends at anything else. */
    public List<BlockPos> line() {
        Set<BlockPos> seen = new HashSet<>(List.of(worldPosition));
        List<BeltBlockEntity> found = new ArrayList<>(List.of(this));
        for (int i = 0; i < found.size(); i++) {
            BeltBlockEntity belt = found.get(i);
            BeltBlockEntity next = belt.next();
            if (next != null && seen.add(next.worldPosition)) found.add(next);
            for (BlockPos near : BlockPos.betweenClosed(belt.worldPosition.offset(-1, -1, -1), belt.worldPosition.offset(1, 1, 1))) {
                BeltBlockEntity other = beltAt(near);
                if (other != null && other.next() == belt && seen.add(other.worldPosition)) found.add(other);
            }
        }
        return found.stream().map(BlockEntity::getBlockPos).toList();
    }

    // -------------------------------------------------------------------------
    // NBT (disk persistence) and client sync
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        NonNullList<ItemStack> stacks = NonNullList.withSize(MAX_ITEMS, ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) stacks.set(i, items.get(i).stack);
        ContainerHelper.saveAllItems(output, stacks);
        for (int i = 0; i < items.size(); i++) output.putFloat("p" + i, items.get(i).progress);
        output.putInt("pushCooldown", pushCooldown);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        NonNullList<ItemStack> stacks = NonNullList.withSize(MAX_ITEMS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, stacks);
        items.clear();
        for (int i = 0; i < MAX_ITEMS; i++) {
            if (!stacks.get(i).isEmpty()) {
                float p = input.getFloatOr("p" + i, 0f);
                items.add(new BeltItem(stacks.get(i), p));
            }
        }
        pushCooldown = input.getIntOr("pushCooldown", 0);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        loadAdditional(input);
    }

    // -------------------------------------------------------------------------
    // Container — only the input face is exposed
    // -------------------------------------------------------------------------

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side != getInputFace()) return new int[0];
        int[] slots = new int[MAX_ITEMS];
        for (int i = 0; i < MAX_ITEMS; i++) slots[i] = i;
        return slots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return dir == getInputFace() && slot == items.size() && canAcceptItem();
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return false; // belts push out themselves
    }

    @Override public int getContainerSize()  { return MAX_ITEMS; }
    @Override public boolean isEmpty()        { return items.isEmpty(); }
    @Override public boolean stillValid(Player player) { return true; }
    @Override public void clearContent()      { items.clear(); }

    @Override
    public ItemStack getItem(int slot) {
        return slot < items.size() ? items.get(slot).stack : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        if (slot >= items.size()) return ItemStack.EMPTY;
        ItemStack removed = items.remove(slot).stack;
        setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot >= items.size()) return ItemStack.EMPTY;
        return items.remove(slot).stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (stack.isEmpty() || !canAcceptItem()) return;
        items.add(new BeltItem(stack, 0.0f));
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == items.size() && canAcceptItem();
    }
}
