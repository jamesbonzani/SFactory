package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.recipe.BlenderRecipe;
import com.kingcast25.sfactory.recipe.RefineryRecipe;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.recipe.AssemblerRecipe;
import com.kingcast25.sfactory.recipe.FoundryRecipe;
import com.kingcast25.sfactory.recipe.ManufacturerRecipe;
import com.kingcast25.sfactory.recipe.ConstructorRecipe;
import com.kingcast25.sfactory.recipe.InfuserRecipe;
import com.kingcast25.sfactory.recipe.MinerRecipe;
import com.kingcast25.sfactory.recipe.SmelterRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, SFactory.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<SmelterRecipe>> SMELTER =
            RECIPE_TYPES.register("smelter", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<MinerRecipe>> MINER =
            RECIPE_TYPES.register("miner", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<InfuserRecipe>> INFUSER =
            RECIPE_TYPES.register("infuser", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<ConstructorRecipe>> CONSTRUCTOR =
            RECIPE_TYPES.register("constructor", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<AssemblerRecipe>> ASSEMBLER =
            RECIPE_TYPES.register("assembler", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<FoundryRecipe>> FOUNDRY =
            RECIPE_TYPES.register("foundry", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<ManufacturerRecipe>> MANUFACTURER =
            RECIPE_TYPES.register("manufacturer", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<RefineryRecipe>> REFINERY =
            RECIPE_TYPES.register("refinery", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<RefineryRecipe>> GREENHOUSE =
            RECIPE_TYPES.register("greenhouse", RecipeType::simple);

    public static final DeferredHolder<RecipeType<?>, RecipeType<BlenderRecipe>> BLENDER =
            RECIPE_TYPES.register("blender", RecipeType::simple);
}
