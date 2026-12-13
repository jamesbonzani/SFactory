package com.kingcast25.satisfactorycraft.init;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.recipe.AssemblerRecipe;
import com.kingcast25.satisfactorycraft.recipe.ConstructorRecipe;
import com.kingcast25.satisfactorycraft.recipe.MinerRecipe;
import com.kingcast25.satisfactorycraft.recipe.SmelterRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SatisfactoryCraft.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SmelterRecipe>> SMELTER =
            RECIPE_SERIALIZERS.register("smelter",
                    () -> new RecipeSerializer<>(SmelterRecipe.CODEC, SmelterRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MinerRecipe>> MINER =
            RECIPE_SERIALIZERS.register("miner",
                    () -> new RecipeSerializer<>(MinerRecipe.CODEC, MinerRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ConstructorRecipe>> CONSTRUCTOR =
            RECIPE_SERIALIZERS.register("constructor",
                    () -> new RecipeSerializer<>(ConstructorRecipe.CODEC, ConstructorRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AssemblerRecipe>> ASSEMBLER =
            RECIPE_SERIALIZERS.register("assembler",
                    () -> new RecipeSerializer<>(AssemblerRecipe.CODEC, AssemblerRecipe.STREAM_CODEC));
}
