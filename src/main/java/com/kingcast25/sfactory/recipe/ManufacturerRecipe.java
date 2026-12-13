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

public record ManufacturerRecipe(SizedIngredient ingredient1, SizedIngredient ingredient2, SizedIngredient ingredient3, ItemStackTemplate result, int duration)
        implements MachineRecipe {

    public static final MapCodec<ManufacturerRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            SIZED.fieldOf("ingredient1").forGetter(ManufacturerRecipe::ingredient1),
            SIZED.fieldOf("ingredient2").forGetter(ManufacturerRecipe::ingredient2),
            SIZED.fieldOf("ingredient3").forGetter(ManufacturerRecipe::ingredient3),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(ManufacturerRecipe::result),
            Codec.INT.optionalFieldOf("duration", 400).forGetter(ManufacturerRecipe::duration)
    ).apply(inst, ManufacturerRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ManufacturerRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    SizedIngredient.STREAM_CODEC, ManufacturerRecipe::ingredient1,
                    SizedIngredient.STREAM_CODEC, ManufacturerRecipe::ingredient2,
                    SizedIngredient.STREAM_CODEC, ManufacturerRecipe::ingredient3,
                    ItemStackTemplate.STREAM_CODEC, ManufacturerRecipe::result,
                    ByteBufCodecs.INT, ManufacturerRecipe::duration,
                    ManufacturerRecipe::new);

    @Override
    public List<SizedIngredient> ingredients() { return List.of(ingredient1, ingredient2, ingredient3); }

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
        return ModRecipeSerializers.MANUFACTURER.get();
    }

    @Override
    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return ModRecipeTypes.MANUFACTURER.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.createFromOptionals(ingredients().stream().map(i -> Optional.of(i.ingredient())).toList());
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return ModRecipeBookCategories.MACHINES.get();
    }
}
