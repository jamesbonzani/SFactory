package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.ConveyorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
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

    protected static final int PUSH_RETRY_TICKS = 2;
    /** Steps like 1/15 don't add up to exactly 1; without this an item would lose a tick. */
    protected static final float ROUNDING = 1.0e-4f;
    /** The most items any tier holds; a lift's tier can change while it carries some. */
    private static final int MOST = ConveyorBlock.Tier.MK5.itemsPerBlock;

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

    /** Of the strips along its sides; null is that of its Mk. Drawn by the block model, see {@code SFactoryClient.BELT_TINTS}. */
    private @Nullable DyeColor colour;

    private int pushCooldown = 0;      // ticks to wait before retrying a blocked push

    protected BeltBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public @Nullable DyeColor colour() { return colour; }

    public void setColour(@Nullable DyeColor colour) {
        this.colour = colour;
        sync();
    }

    /** The face through which items are inserted, or null if they only come from another lift. */
    public abstract @Nullable Direction getInputFace();

    /** How fast this moves, and how many items fit on it. */
    public abstract ConveyorBlock.Tier tier();

    /** The belt or lift this one hands its items to, or null. */
    protected abstract @Nullable BeltBlockEntity next();

    // -------------------------------------------------------------------------
    // Moving items
    // -------------------------------------------------------------------------

    /** How far item {@code i} has to stay behind the one before it, which has already moved this tick. */
    protected float gap(int i) { return tier().spacing(); }

    protected final void advance() {
        for (int i = 0; i < items.size(); i++) {
            BeltItem item = items.get(i);
            item.prevProgress = item.progress;
            float limit = (i == 0) ? 1.0f : items.get(i - 1).progress - gap(i);
            item.progress = Math.min(item.progress + tier().speed, Math.max(item.progress, limit));
        }
    }

    /** Instead of {@link #advance}, so that the items are drawn standing still. */
    protected final void stand() {
        for (BeltItem item : items) item.prevProgress = item.progress;
    }

    /** Hands on the first item once it has reached the end, waiting {@code retryTicks} after a failure. Returns whether it left. */
    protected final boolean handOff(BooleanSupplier push, int retryTicks) {
        if (items.isEmpty() || items.getFirst().progress < 1.0f - ROUNDING) return false;
        if (pushCooldown > 0) {
            pushCooldown--;
            return false;
        }
        if (push.getAsBoolean()) {
            items.removeFirst();
            return true;
        }
        // Output is blocked; back off to avoid hammering every tick.
        pushCooldown = retryTicks;
        return false;
    }

    protected final void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public boolean canAcceptItem() {
        return items.size() < tier().itemsPerBlock &&
               (items.isEmpty() || items.getLast().progress >= tier().spacing() - ROUNDING);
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
        NonNullList<ItemStack> stacks = NonNullList.withSize(MOST, ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) stacks.set(i, items.get(i).stack);
        ContainerHelper.saveAllItems(output, stacks);
        for (int i = 0; i < items.size(); i++) output.putFloat("p" + i, items.get(i).progress);
        output.putInt("pushCooldown", pushCooldown);
        output.storeNullable("color", DyeColor.CODEC, colour);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        NonNullList<ItemStack> stacks = NonNullList.withSize(MOST, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, stacks);
        items.clear();
        for (int i = 0; i < MOST; i++) {
            if (!stacks.get(i).isEmpty()) {
                float p = input.getFloatOr("p" + i, 0f);
                items.add(new BeltItem(stacks.get(i), p));
            }
        }
        pushCooldown = input.getIntOr("pushCooldown", 0);
        DyeColor before = colour;
        colour = input.read("color", DyeColor.CODEC).orElse(null);
        if (colour != before && level != null && level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); // draws the block again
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
        int[] slots = new int[tier().itemsPerBlock];
        for (int i = 0; i < tier().itemsPerBlock; i++) slots[i] = i;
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

    @Override public int getContainerSize()  { return tier().itemsPerBlock; }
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
