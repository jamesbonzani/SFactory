package com.kingcast25.sfactory.recipe;

import com.kingcast25.sfactory.init.ModRecipeBookCategories;
import com.kingcast25.sfactory.init.ModRecipeSerializers;
import com.kingcast25.sfactory.init.ModRecipeTypes;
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

public record FoundryRecipe(SizedIngredient ingredient1, SizedIngredient ingredient2, ItemStackTemplate result, int duration)
        implements MachineRecipe {

    public static final MapCodec<FoundryRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            SIZED.fieldOf("ingredient1").forGetter(FoundryRecipe::ingredient1),
            SIZED.fieldOf("ingredient2").forGetter(FoundryRecipe::ingredient2),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(FoundryRecipe::result),
            Codec.INT.optionalFieldOf("duration", 400).forGetter(FoundryRecipe::duration)
    ).apply(inst, FoundryRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FoundryRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    SizedIngredient.STREAM_CODEC, FoundryRecipe::ingredient1,
                    SizedIngredient.STREAM_CODEC, FoundryRecipe::ingredient2,
                    ItemStackTemplate.STREAM_CODEC, FoundryRecipe::result,
                    ByteBufCodecs.INT, FoundryRecipe::duration,
                    FoundryRecipe::new);

    @Override
    public List<SizedIngredient> ingredients() { return List.of(ingredient1, ingredient2); }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient1.test(input.item());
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
        return ModRecipeSerializers.FOUNDRY.get();
    }

    @Override
    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return ModRecipeTypes.FOUNDRY.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.createFromOptionals(List.of(Optional.of(ingredient1.ingredient()), Optional.of(ingredient2.ingredient())));
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return ModRecipeBookCategories.MACHINES.get();
    }
}
