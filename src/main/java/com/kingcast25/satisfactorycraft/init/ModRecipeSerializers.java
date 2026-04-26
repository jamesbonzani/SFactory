package com.kingcast25.satisfactorycraft.init;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.recipe.AssemblerRecipe;
import com.kingcast25.satisfactorycraft.recipe.ConstructorRecipe;
import com.kingcast25.satisfactorycraft.recipe.SmelterRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SatisfactoryCraft.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SmelterRecipe>> SMELTER =
            RECIPE_SERIALIZERS.register("smelter", () -> new RecipeSerializer<>() {
                @Override
                public com.mojang.serialization.MapCodec<SmelterRecipe> codec() {
                    return SmelterRecipe.CODEC;
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, SmelterRecipe> streamCodec() {
                    return SmelterRecipe.STREAM_CODEC;
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ConstructorRecipe>> CONSTRUCTOR =
            RECIPE_SERIALIZERS.register("constructor", () -> new RecipeSerializer<>() {
                @Override
                public com.mojang.serialization.MapCodec<ConstructorRecipe> codec() {
                    return ConstructorRecipe.CODEC;
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, ConstructorRecipe> streamCodec() {
                    return ConstructorRecipe.STREAM_CODEC;
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AssemblerRecipe>> ASSEMBLER =
            RECIPE_SERIALIZERS.register("assembler", () -> new RecipeSerializer<>() {
                @Override
                public com.mojang.serialization.MapCodec<AssemblerRecipe> codec() {
                    return AssemblerRecipe.CODEC;
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, AssemblerRecipe> streamCodec() {
                    return AssemblerRecipe.STREAM_CODEC;
                }
            });
}
