package com.kingcast25.satisfactorycraft.recipe;

import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;

import java.util.List;

/** What the shared machine logic needs from a recipe. Ingredient i goes in input slot i, one item each. */
public interface MachineRecipe extends Recipe<SingleRecipeInput> {
    List<Ingredient> ingredients();
    ItemStackTemplate result();
    /** Ticks to craft at basic tier. */
    int duration();
}
