package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.recipe.VanillaRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import java.util.ArrayList;
import java.util.List;
import com.kingcast25.sfactory.screen.SmelterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SmelterBlockEntity extends AbstractMultiblockControllerBE {

    private static final int INPUTS         = 1;
    private static final int POWER_PER_TICK = 20;

    public SmelterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SMELTER.get(), pos, state, ModRecipeTypes.SMELTER.get(), INPUTS, POWER_PER_TICK);
    }

    /** Its own recipes, then everything a furnace smelts; where both take the same item, its own one wins. */
    @Override
    protected List<? extends RecipeHolder<? extends MachineRecipe>> recipes() {
        if (!(level instanceof ServerLevel server)) return List.of();
        List<RecipeHolder<? extends MachineRecipe>> all = new ArrayList<>(super.recipes());
        all.addAll(VanillaRecipe.all(server, RecipeType.SMELTING));
        return all;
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

    // ponytail: remembers the recipe by item only, so an ingredient that tests components could be missed
    private @Nullable Item lastItem;
    private @Nullable MachineRecipe lastRecipe;
    private @Nullable RecipeMap lastFor;

    private @Nullable MachineRecipe recipeFor(ItemStack stack) {
        RecipeMap now = level instanceof ServerLevel server ? server.recipeAccess().recipeMap() : null;
        if (now != null && now == lastFor && stack.getItem() == lastItem) return lastRecipe;
        lastFor = now;
        lastItem = stack.getItem();
        lastRecipe = null;
        for (var holder : recipes()) {
            if (holder.value().ingredients().getFirst().ingredient().test(stack)) return lastRecipe = holder.value();
        }
        return null;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new SmelterMenu(id, playerInv, worldPosition, inventory, containerData);
    }
}
