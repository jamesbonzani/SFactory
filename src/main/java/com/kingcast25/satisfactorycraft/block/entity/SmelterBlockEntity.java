package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.init.ModRecipeTypes;
import com.kingcast25.satisfactorycraft.recipe.MachineRecipe;
import com.kingcast25.satisfactorycraft.screen.SmelterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SmelterBlockEntity extends AbstractMultiblockControllerBE {

    private static final int INPUTS         = 1;
    private static final int POWER_PER_TICK = 10;

    public SmelterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SMELTER.get(), pos, state, ModRecipeTypes.SMELTER.get(), INPUTS, POWER_PER_TICK);
    }

    /** The Smelter has no recipe picker: it smelts whatever is in the input slot. */
    @Override
    public @Nullable MachineRecipe currentRecipe() {
        return recipeFor(inventory.getItem(0));
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        return level == null || level.isClientSide() || recipeFor(stack) != null;
    }

    private @Nullable MachineRecipe recipeFor(ItemStack stack) {
        for (var holder : recipes()) {
            if (holder.value().ingredients().getFirst().ingredient().test(stack)) return holder.value();
        }
        return null;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new SmelterMenu(id, playerInv, worldPosition, inventory, containerData);
    }
}
