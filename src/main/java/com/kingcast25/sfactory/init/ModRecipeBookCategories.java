package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.SFactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeBookCategories {

    public static final DeferredRegister<RecipeBookCategory> CATEGORIES =
            DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, SFactory.MODID);

    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> MACHINES =
            CATEGORIES.register("machines", () -> new RecipeBookCategory() {});
}
