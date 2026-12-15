package com.kingcast25.sfactory.recipe;

import org.jetbrains.annotations.Nullable;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;

/** What the shared machine logic needs from a recipe. Ingredient i goes in input slot i. */
public interface MachineRecipe extends Recipe<SingleRecipeInput> {
    /** Either {@code "minecraft:iron_ingot"}, meaning one, or {@code {"ingredient": "minecraft:iron_ingot", "count": 3}}. */
    Codec<SizedIngredient> SIZED = Codec.withAlternative(SizedIngredient.NESTED_CODEC, Ingredient.CODEC, i -> new SizedIngredient(i, 1));

    List<SizedIngredient> ingredients();
    /** Null if it only makes a fluid. */
    @Nullable ItemStackTemplate result();
    /** Ticks to craft at basic tier. */
    int duration();

    /** The stack a template makes, also when it is more than a stack of that item: the Blender brews three potions at once. */
    static ItemStack create(ItemStackTemplate template) {
        return new ItemStack(template.item(), template.count(), template.components());
    }
}
