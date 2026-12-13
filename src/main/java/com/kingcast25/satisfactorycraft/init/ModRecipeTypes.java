package com.kingcast25.satisfactorycraft.init;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.recipe.AssemblerRecipe;
import com.kingcast25.satisfactorycraft.recipe.ConstructorRecipe;
import com.kingcast25.satisfactorycraft.recipe.MinerRecipe;
import com.kingcast25.satisfactorycraft.recipe.SmelterRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, SatisfactoryCraft.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<SmelterRecipe>> SMELTER =
            RECIPE_TYPES.register("smelter", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<MinerRecipe>> MINER =
            RECIPE_TYPES.register("miner", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<ConstructorRecipe>> CONSTRUCTOR =
            RECIPE_TYPES.register("constructor", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<AssemblerRecipe>> ASSEMBLER =
            RECIPE_TYPES.register("assembler", RecipeType::simple);
}
