package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.SplitterBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class SplitterBlockEntity extends BlockEntity implements WorldlyContainer {

    public static final int MAX_QUEUE = 4;
    protected static final int OUTPUTS = 3;

    private final List<ItemStack> queue = new ArrayList<>();
    private int nextOutput = 0; // 0 = front (FACING), 1 = clockwise, 2 = counter-clockwise

    public SplitterBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.SPLITTER.get(), pos, state);
    }

    protected SplitterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /**
     * Whether an item may leave on this output. Asked again for every output, as a {@code secondTry},
     * if the item didn't fit on any that it could take at first.
     */
    protected boolean canLeave(int output, ItemStack stack, boolean secondTry) { return !secondTry; }

    protected boolean isFull() { return queue.size() >= MAX_QUEUE; }

    // -------------------------------------------------------------------------
    // Server tick — push front item to next available output (round-robin)
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, SplitterBlockEntity be) {
        if (be.queue.isEmpty()) return;

        Direction facing = state.getValue(SplitterBlock.FACING);
        Direction[] outputs = {
            facing,                       // front (primary output)
            facing.getClockWise(),        // right
            facing.getCounterClockWise()  // left
        };

        ItemStack stack = be.queue.get(0);
        for (int i = 0; i < 2 * OUTPUTS; i++) {
            int outIdx = (be.nextOutput + i) % OUTPUTS;
            if (be.canLeave(outIdx, stack, i >= OUTPUTS) && Transfer.pushItem(level, pos.relative(outputs[outIdx]), outputs[outIdx], stack)) {
                be.queue.remove(0);
                be.nextOutput = (outIdx + 1) % OUTPUTS;
                be.setChanged();
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                return;
            }
        }
    }

    // -------------------------------------------------------------------------
    // NBT persistence
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("nextOutput", nextOutput);
        NonNullList<ItemStack> stacks = NonNullList.withSize(MAX_QUEUE, ItemStack.EMPTY);
        for (int i = 0; i < queue.size(); i++) stacks.set(i, queue.get(i));
        ContainerHelper.saveAllItems(output, stacks);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        nextOutput = input.getIntOr("nextOutput", 0);
        NonNullList<ItemStack> stacks = NonNullList.withSize(MAX_QUEUE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, stacks);
        queue.clear();
        for (ItemStack s : stacks) {
            if (!s.isEmpty()) queue.add(s);
        }
    }

    // -------------------------------------------------------------------------
    // Client sync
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
    // WorldlyContainer — only accept items through the input face (back = FACING.getOpposite())
    // -------------------------------------------------------------------------

    @Override
    public int[] getSlotsForFace(Direction side) {
        Direction facing = getBlockState().getValue(SplitterBlock.FACING);
        if (side == facing.getOpposite()) {
            int[] slots = new int[MAX_QUEUE];
            for (int i = 0; i < MAX_QUEUE; i++) slots[i] = i;
            return slots;
        }
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
        Direction facing = getBlockState().getValue(SplitterBlock.FACING);
        return dir == facing.getOpposite() && slot == queue.size() && queue.size() < MAX_QUEUE;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return false;
    }

    // -------------------------------------------------------------------------
    // Container
    // -------------------------------------------------------------------------

    @Override public int getContainerSize()            { return MAX_QUEUE; }
    @Override public boolean isEmpty()                 { return queue.isEmpty(); }
    @Override public boolean stillValid(Player player) { return true; }
    @Override public void clearContent()               { queue.clear(); }

    @Override
    public ItemStack getItem(int slot) {
        return slot < queue.size() ? queue.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        if (slot >= queue.size()) return ItemStack.EMPTY;
        ItemStack removed = queue.remove(slot);
        setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot >= queue.size()) return ItemStack.EMPTY;
        return queue.remove(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (stack.isEmpty() || queue.size() >= MAX_QUEUE) return;
        queue.add(stack.copyWithCount(1));
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == queue.size() && queue.size() < MAX_QUEUE;
    }
}
