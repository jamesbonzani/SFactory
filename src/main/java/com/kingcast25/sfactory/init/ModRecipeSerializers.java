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
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SFactory.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SmelterRecipe>> SMELTER =
            RECIPE_SERIALIZERS.register("smelter",
                    () -> new RecipeSerializer<>(SmelterRecipe.CODEC, SmelterRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MinerRecipe>> MINER =
            RECIPE_SERIALIZERS.register("miner",
                    () -> new RecipeSerializer<>(MinerRecipe.CODEC, MinerRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<InfuserRecipe>> INFUSER =
            RECIPE_SERIALIZERS.register("infuser",
                    () -> new RecipeSerializer<>(InfuserRecipe.CODEC, InfuserRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ConstructorRecipe>> CONSTRUCTOR =
            RECIPE_SERIALIZERS.register("constructor",
                    () -> new RecipeSerializer<>(ConstructorRecipe.CODEC, ConstructorRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AssemblerRecipe>> ASSEMBLER =
            RECIPE_SERIALIZERS.register("assembler",
                    () -> new RecipeSerializer<>(AssemblerRecipe.CODEC, AssemblerRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FoundryRecipe>> FOUNDRY =
            RECIPE_SERIALIZERS.register("foundry",
                    () -> new RecipeSerializer<>(FoundryRecipe.CODEC, FoundryRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ManufacturerRecipe>> MANUFACTURER =
            RECIPE_SERIALIZERS.register("manufacturer",
                    () -> new RecipeSerializer<>(ManufacturerRecipe.CODEC, ManufacturerRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RefineryRecipe>> REFINERY =
            RECIPE_SERIALIZERS.register("refinery",
                    () -> new RecipeSerializer<>(RefineryRecipe.CODEC, RefineryRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RefineryRecipe>> GREENHOUSE =
            RECIPE_SERIALIZERS.register("greenhouse",
                    () -> new RecipeSerializer<>(RefineryRecipe.GREENHOUSE_CODEC, RefineryRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BlenderRecipe>> BLENDER =
            RECIPE_SERIALIZERS.register("blender",
                    () -> new RecipeSerializer<>(BlenderRecipe.CODEC, BlenderRecipe.STREAM_CODEC));
}
