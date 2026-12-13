package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.FilterSplitterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A splitter with an item chosen for each side. A side without one takes everything that isn't chosen
 * for another side, and also what no longer fits on its own side once items back up.
 */
public class FilterSplitterBlockEntity extends SplitterBlockEntity implements MenuProvider {

    /** One per output, in the order of the outputs: front, right, left. Only pictures, no real items. */
    public final SimpleContainer filters = new SimpleContainer(OUTPUTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            FilterSplitterBlockEntity.this.setChanged();
        }
    };

    public FilterSplitterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FILTER_SPLITTER.get(), pos, state);
    }

    @Override
    protected boolean canLeave(int output, ItemStack stack, boolean secondTry) {
        ItemStack filter = filters.getItem(output);
        if (!filter.isEmpty()) return filter.is(stack.getItem());
        // overflow waits until the queue is full, so that a short jam on the right belt doesn't mix the items
        return !filters.hasAnyMatching(f -> f.is(stack.getItem())) || secondTry && isFull();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output.child("filters"), filters.getItems());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        filters.getItems().clear();
        ContainerHelper.loadAllItems(input.childOrEmpty("filters"), filters.getItems());
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new FilterSplitterMenu(id, playerInv, filters, worldPosition);
    }
}
