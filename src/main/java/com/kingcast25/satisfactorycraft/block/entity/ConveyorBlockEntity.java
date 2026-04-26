package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.block.ConveyorBlock;
import com.kingcast25.satisfactorycraft.block.ConveyorShape;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class ConveyorBlockEntity extends BlockEntity implements WorldlyContainer {

    public static final int MAX_ITEMS = 4;
    public static final float MIN_SPACING = 1.0f / MAX_ITEMS; // 0.25
    private static final int IMPORT_COOLDOWN = 8; // ticks between import attempts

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

    private int importCooldown = 0;
    private int pushCooldown = 0;      // ticks to wait before retrying a blocked push
    private static final int PUSH_RETRY_TICKS = 2;
    private boolean isChunkUnloading = false;

    public ConveyorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONVEYOR.get(), pos, state);
    }

    @Override
    public void onChunkUnloaded() {
        isChunkUnloading = true;
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (!isChunkUnloading && level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            // Skip if the block at this position is still a ConveyorBlock (shape change, not true removal)
            if (!level.getBlockState(worldPosition).is(state.getBlock())) {
                notifyDiagonalBelts(level, worldPosition, state);
            }
        }
    }

    private static void notifyDiagonalBelts(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(ConveyorBlock.FACING);
        BlockPos behindAbove = pos.relative(facing.getOpposite()).above();
        BlockPos behindBelow = pos.relative(facing.getOpposite()).below();
        BlockPos forwardBelow = pos.relative(facing).below();
        for (BlockPos diag : new BlockPos[]{behindAbove, behindBelow, forwardBelow}) {
            BlockState diagState = level.getBlockState(diag);
            if (diagState.getBlock() instanceof ConveyorBlock) {
                ConveyorShape newShape = ConveyorBlock.determineShape(level, diag, diagState.getValue(ConveyorBlock.FACING));
                if (newShape != diagState.getValue(ConveyorBlock.SHAPE)) {
                    level.setBlockAndUpdate(diag, diagState.setValue(ConveyorBlock.SHAPE, newShape));
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Ticks
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        boolean importing = state.getValue(ConveyorBlock.IMPORTING);

        // Fast path: nothing to do for empty non-importing belts.
        if (be.items.isEmpty() && !importing) return;

        float speed = ((ConveyorBlock) state.getBlock()).tier.speed;
        boolean changed = false;

        for (int i = 0; i < be.items.size(); i++) {
            BeltItem item = be.items.get(i);
            item.prevProgress = item.progress;
            float limit = (i == 0) ? 1.0f : be.items.get(i - 1).progress - MIN_SPACING;
            item.progress = Math.min(item.progress + speed, Math.max(item.progress, limit));
        }

        if (!be.items.isEmpty() && be.items.get(0).progress >= 1.0f) {
            if (be.pushCooldown > 0) {
                be.pushCooldown--;
            } else if (pushFront(level, pos, state, be)) {
                be.items.remove(0);
                be.pushCooldown = 0;
                changed = true;
            } else {
                // Output is blocked; back off to avoid hammering every tick.
                be.pushCooldown = PUSH_RETRY_TICKS;
            }
        }

        // Import mode: pull items from the container behind this belt.
        if (importing) {
            if (be.importCooldown > 0) {
                be.importCooldown--;
            } else if (be.canAcceptItem()) {
                if (pullFromBehind(level, pos, state, be)) {
                    be.importCooldown = IMPORT_COOLDOWN;
                    changed = true;
                }
            }
        }

        if (changed) {
            be.setChanged();
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        if (be.items.isEmpty()) return;
        float speed = ((ConveyorBlock) state.getBlock()).tier.speed;
        for (int i = 0; i < be.items.size(); i++) {
            BeltItem item = be.items.get(i);
            item.prevProgress = item.progress;
            float limit = (i == 0) ? 1.0f : be.items.get(i - 1).progress - MIN_SPACING;
            item.progress = Math.min(item.progress + speed, Math.max(item.progress, limit));
        }
    }

    /** Returns the block position that items are pushed OUT to, accounting for slopes. */
    private static BlockPos getOutputPos(BlockPos pos, BlockState state) {
        Direction facing = state.getValue(ConveyorBlock.FACING);
        ConveyorShape shape = state.getValue(ConveyorBlock.SHAPE);
        return switch (shape) {
            case ASCENDING -> pos.relative(facing).above();
            default        -> pos.relative(facing);
        };
    }

    private static boolean pushFront(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        Direction facing = state.getValue(ConveyorBlock.FACING);

        // Primary output position (accounts for slope shapes).
        if (doPush(level, facing, be, level.getBlockEntity(getOutputPos(pos, state)))) return true;

        // For flat belts, also try one block below the front so items can hand off
        // to a DESCENDING belt whose entry is one Y level lower.
        ConveyorShape shape = state.getValue(ConveyorBlock.SHAPE);
        if (shape == ConveyorShape.STRAIGHT
                || shape == ConveyorShape.CORNER_LEFT
                || shape == ConveyorShape.CORNER_RIGHT) {
            BlockEntity belowFrontBE = level.getBlockEntity(pos.relative(facing).below());
            if (belowFrontBE instanceof ConveyorBlockEntity tc) {
                BlockState ts = tc.getBlockState();
                if (ts.getValue(ConveyorBlock.SHAPE) == ConveyorShape.DESCENDING
                        && ts.getValue(ConveyorBlock.FACING) == facing) {
                    return doPush(level, facing, be, belowFrontBE);
                }
            }
        }

        return false;
    }

    private static boolean pullFromBehind(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        Direction facing = state.getValue(ConveyorBlock.FACING);
        BlockPos behindPos = pos.relative(facing.getOpposite());
        BlockEntity behindBE = level.getBlockEntity(behindPos);
        if (behindBE == null || behindBE instanceof ConveyorBlockEntity) return false;

        // Direction from the container toward the belt is the belt's facing direction
        Direction pullFace = facing;

        if (behindBE instanceof WorldlyContainer worldly) {
            for (int slot : worldly.getSlotsForFace(pullFace)) {
                ItemStack stack = worldly.getItem(slot);
                if (stack.isEmpty()) continue;
                if (!worldly.canTakeItemThroughFace(slot, stack, pullFace)) continue;
                ItemStack taken = worldly.removeItem(slot, 1);
                if (!taken.isEmpty()) {
                    worldly.setChanged();
                    be.insertSorted(taken, 0.0f);
                    return true;
                }
            }
            return false;
        }

        if (behindBE instanceof Container container) {
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                if (stack.isEmpty()) continue;
                ItemStack taken = container.removeItem(slot, 1);
                if (!taken.isEmpty()) {
                    container.setChanged();
                    be.insertSorted(taken, 0.0f);
                    return true;
                }
            }
            return false;
        }

        return false;
    }

    private static boolean doPush(Level level, Direction facing, ConveyorBlockEntity be, BlockEntity targetBE) {
        if (targetBE == null) return false;

        ItemStack stack = be.items.get(0).stack;

        // Conveyor-to-conveyor: bypass the Container API entirely to avoid silent failures.
        // Only allow entry through the target belt's designated input face (no side-feeding).
        if (targetBE instanceof ConveyorBlockEntity targetConveyor) {
            if (!facing.getOpposite().equals(targetConveyor.getInputFace())) return false;
            if (!targetConveyor.canInsertAt(0.0f)) return false;
            targetConveyor.insertSorted(stack, 0.0f);
            targetConveyor.setChanged();
            level.sendBlockUpdated(targetConveyor.worldPosition, targetConveyor.getBlockState(),
                    targetConveyor.getBlockState(), Block.UPDATE_CLIENTS);
            return true;
        }

        // WorldlyContainer — respect per-face insertion rules (splitter, merger, machine frames, etc.)
        if (targetBE instanceof WorldlyContainer worldly) {
            Direction inFace = facing.getOpposite();
            for (int j : worldly.getSlotsForFace(inFace)) {
                if (!worldly.canPlaceItemThroughFace(j, stack, inFace)) continue;
                ItemStack dest = worldly.getItem(j);
                if (dest.isEmpty()) {
                    worldly.setItem(j, stack.copyWithCount(1));
                    worldly.setChanged();
                    return true;
                }
                if (ItemStack.isSameItemSameComponents(dest, stack) && dest.getCount() < dest.getMaxStackSize()) {
                    worldly.setItem(j, dest.copyWithCount(dest.getCount() + 1));
                    worldly.setChanged();
                    return true;
                }
            }
            return false;
        }

        // Generic container fallback (hoppers, chests, etc.)
        if (!(targetBE instanceof Container target)) return false;
        for (int j = 0; j < target.getContainerSize(); j++) {
            if (!target.canPlaceItem(j, stack)) continue;
            ItemStack dest = target.getItem(j);
            if (dest.isEmpty()) {
                target.setItem(j, stack.copyWithCount(1));
                target.setChanged();
                return true;
            }
            if (ItemStack.isSameItemSameComponents(dest, stack) && dest.getCount() < dest.getMaxStackSize()) {
                target.setItem(j, dest.copyWithCount(dest.getCount() + 1));
                target.setChanged();
                return true;
            }
        }
        return false;
    }

    // Returns true if an item can be inserted at the given progress without violating MIN_SPACING
    public boolean canInsertAt(float progress) {
        if (items.size() >= MAX_ITEMS) return false;
        for (BeltItem item : items) {
            if (Math.abs(item.progress - progress) < MIN_SPACING) return false;
        }
        return true;
    }

    // Inserts a new item in the correct sorted position (items kept highest→lowest progress)
    private void insertSorted(ItemStack stack, float progress) {
        int insertAt = items.size();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).progress < progress) {
                insertAt = i;
                break;
            }
        }
        items.add(insertAt, new BeltItem(stack.copy(), progress));
    }

    // -------------------------------------------------------------------------
    // Insertion check
    // -------------------------------------------------------------------------

    public boolean canAcceptItem() {
        return items.size() < MAX_ITEMS &&
               (items.isEmpty() || items.get(items.size() - 1).progress >= MIN_SPACING);
    }

    // -------------------------------------------------------------------------
    // NBT (disk persistence)
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        NonNullList<ItemStack> stacks = NonNullList.withSize(MAX_ITEMS, ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) stacks.set(i, items.get(i).stack);
        ContainerHelper.saveAllItems(output, stacks);
        for (int i = 0; i < items.size(); i++) output.putFloat("p" + i, items.get(i).progress);
        output.putInt("importCooldown", importCooldown);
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
        importCooldown = input.getIntOr("importCooldown", 0);
        pushCooldown   = input.getIntOr("pushCooldown", 0);
    }

    // -------------------------------------------------------------------------
    // Client sync — getUpdateTag/handleUpdateTag for network packets
    // (default getUpdateTag in 1.21.11 does NOT call saveAdditional, so we write manually)
    // -------------------------------------------------------------------------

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
    // WorldlyContainer — only expose input face (back of belt)
    // -------------------------------------------------------------------------

    /** The face through which items are inserted (depends on shape). */
    public Direction getInputFace() {
        BlockState state = getBlockState();
        Direction facing = state.getValue(ConveyorBlock.FACING);
        ConveyorShape shape = state.getValue(ConveyorBlock.SHAPE);
        return switch (shape) {
            case CORNER_LEFT  -> facing.getCounterClockWise();
            case CORNER_RIGHT -> facing.getClockWise();
            default           -> facing.getOpposite();
        };
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == getInputFace()) {
            int[] slots = new int[MAX_ITEMS];
            for (int i = 0; i < MAX_ITEMS; i++) slots[i] = i;
            return slots;
        }
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return dir == getInputFace() && slot == items.size() && canAcceptItem();
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return false; // belts push out themselves
    }

    // -------------------------------------------------------------------------
    // Container
    // -------------------------------------------------------------------------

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
        items.remove(slot);
        setChanged();
        return ItemStack.EMPTY;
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
