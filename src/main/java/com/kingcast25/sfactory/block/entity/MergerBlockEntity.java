package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.PriorityMergerBlock;
import com.kingcast25.sfactory.block.MergerBlock;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class MergerBlockEntity extends BlockEntity implements WorldlyContainer {

    public static final int MAX_QUEUE = 4;
    /** The sides of a Priority Merger only add to a queue shorter than this, so whatever its back brings goes first. */
    private static final int SIDE_QUEUE = 2;

    private final List<ItemStack> queue = new ArrayList<>();

    public MergerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MERGER.get(), pos, state);
    }

    // -------------------------------------------------------------------------
    // Server tick — push front item to the single output (FACING direction)
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, MergerBlockEntity be) {
        if (be.queue.isEmpty()) return;

        Direction facing = state.getValue(MergerBlock.FACING);
        ItemStack stack = be.queue.get(0);

        if (Transfer.pushItem(level, pos.relative(facing), facing, stack)) {
            be.queue.remove(0);
            be.setChanged();
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
    }

    // -------------------------------------------------------------------------
    // NBT persistence
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        NonNullList<ItemStack> stacks = NonNullList.withSize(MAX_QUEUE, ItemStack.EMPTY);
        for (int i = 0; i < queue.size(); i++) stacks.set(i, queue.get(i));
        ContainerHelper.saveAllItems(output, stacks);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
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
    // WorldlyContainer — accept from 3 input faces; reject from the output face (FACING)
    // -------------------------------------------------------------------------

    @Override
    public int[] getSlotsForFace(Direction side) {
        Direction facing = getBlockState().getValue(MergerBlock.FACING);
        if (side == facing.getOpposite() || side == facing.getClockWise() || side == facing.getCounterClockWise()) {
            int[] slots = new int[MAX_QUEUE];
            for (int i = 0; i < MAX_QUEUE; i++) slots[i] = i;
            return slots;
        }
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
        Direction facing = getBlockState().getValue(MergerBlock.FACING);
        if (dir == facing) return false;
        boolean waits = getBlockState().getBlock() instanceof PriorityMergerBlock && dir != facing.getOpposite();
        return slot == queue.size() && queue.size() < (waits ? SIDE_QUEUE : MAX_QUEUE);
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
