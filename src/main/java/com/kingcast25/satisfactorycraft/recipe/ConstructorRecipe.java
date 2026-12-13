package com.kingcast25.satisfactorycraft.recipe;

import com.kingcast25.satisfactorycraft.init.ModRecipeBookCategories;
import com.kingcast25.satisfactorycraft.init.ModRecipeSerializers;
import com.kingcast25.satisfactorycraft.init.ModRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;
import java.util.Optional;

public record ConstructorRecipe(SizedIngredient ingredient, ItemStackTemplate result, int duration)
        implements MachineRecipe {

    public static final MapCodec<ConstructorRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            SIZED.fieldOf("ingredient").forGetter(ConstructorRecipe::ingredient),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(ConstructorRecipe::result),
            Codec.INT.optionalFieldOf("duration", 200).forGetter(ConstructorRecipe::duration)
    ).apply(inst, ConstructorRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConstructorRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    SizedIngredient.STREAM_CODEC, ConstructorRecipe::ingredient,
                    ItemStackTemplate.STREAM_CODEC, ConstructorRecipe::result,
                    ByteBufCodecs.INT, ConstructorRecipe::duration,
                    ConstructorRecipe::new);

    @Override
    public List<SizedIngredient> ingredients() { return List.of(ingredient); }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return result.create();
    }

    @Override
    public boolean showNotification() { return false; }

    @Override
    public String group() { return ""; }

    @Override
    public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() {
        return ModRecipeSerializers.CONSTRUCTOR.get();
    }

    @Override
    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return ModRecipeTypes.CONSTRUCTOR.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.createFromOptionals(List.of(Optional.of(ingredient.ingredient())));
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return ModRecipeBookCategories.MACHINES.get();
    }
}
