package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.screen.GreenhouseMenu;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** A Refinery whose item stays: the seed it grows from. Water goes into its tank; bone meal in the second slot doubles a harvest. */
public class GreenhouseBlockEntity extends RefineryBlockEntity {

    public static final int SEED = 0, FERTILIZER = 1;
    private static final int POWER_PER_TICK = 20;

    public GreenhouseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GREENHOUSE.get(), pos, state, ModRecipeTypes.GREENHOUSE.get(), 2, POWER_PER_TICK);
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        if (slot == FERTILIZER) return stack.is(Items.BONE_MEAL);
        return inventory.getItem(SEED).isEmpty() && super.acceptsInput(slot, stack); // one seed is enough
    }

    @Override
    protected void craft(MachineRecipe recipe) {
        ItemStack seed = inventory.getItem(SEED).copy();
        super.craft(recipe);
        inventory.setItem(SEED, seed);
        if (inventory.getItem(FERTILIZER).isEmpty() || recipe.result() == null || !itemFits(recipe)) return;
        inventory.removeItem(FERTILIZER, 1);
        ItemStack more = recipe.result().create();
        inventory.setItem(outputSlot(), more.copyWithCount(inventory.getItem(outputSlot()).getCount() + more.getCount()));
    }

    /** Without the seed, which isn't used up. */
    @Override
    public List<Overview.Flow> flows() {
        return super.flows().stream().filter(flow -> flow.perMinute() > 0 || flow.thing().isFluid()).toList();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new GreenhouseMenu(id, playerInv, worldPosition, inventory, containerData);
    }
}
