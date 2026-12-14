package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/** The first slot holds what comes in here at the back, the others what came from the other end and leaves at the front. */
public class BeltLinkBlockEntity extends LinkBlockEntity<BeltLinkBlockEntity> implements WorldlyContainer {

    private static final int[] INPUT = {0}, NONE = {};

    private final NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);

    public BeltLinkBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.BELT_LINK.get(), pos, state); }

    @Override
    protected boolean hasSome() { return !items.getFirst().isEmpty(); }

    @Override
    protected boolean send(BeltLinkBlockEntity other) {
        for (int slot = 1; slot < other.items.size(); slot++) {
            if (!other.items.get(slot).isEmpty()) continue;
            other.items.set(slot, items.set(0, ItemStack.EMPTY));
            return true;
        }
        return false;
    }

    @Override
    protected void give() {
        Direction front = getBlockState().getValue(LinkBlock.FACING);
        if (!Transfer.pushItem(level, worldPosition.relative(front), front, items.get(1))) return;
        for (int slot = 1; slot < items.size(); slot++) items.set(slot, slot + 1 < items.size() ? items.get(slot + 1) : ItemStack.EMPTY);
        setChanged();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        Containers.dropContents(level, pos, items);
    }

    @Override public int[] getSlotsForFace(Direction side) { return side == getBlockState().getValue(LinkBlock.FACING).getOpposite() ? INPUT : NONE; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) { return canPlaceItem(slot, stack); }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return false; }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return slot == 0 && items.getFirst().isEmpty(); }
    @Override public int getMaxStackSize() { return 1; }
    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int count) { return ContainerHelper.removeItem(items, slot, count); }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public boolean stillValid(Player player) { return true; }
    @Override public void clearContent() { items.clear(); }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
    }
}
