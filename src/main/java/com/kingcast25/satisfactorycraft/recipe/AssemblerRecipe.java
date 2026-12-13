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

public record AssemblerRecipe(SizedIngredient ingredient1, SizedIngredient ingredient2, ItemStackTemplate result, int duration)
        implements MachineRecipe {

    public static final MapCodec<AssemblerRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            SIZED.fieldOf("ingredient1").forGetter(AssemblerRecipe::ingredient1),
            SIZED.fieldOf("ingredient2").forGetter(AssemblerRecipe::ingredient2),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(AssemblerRecipe::result),
            Codec.INT.optionalFieldOf("duration", 400).forGetter(AssemblerRecipe::duration)
    ).apply(inst, AssemblerRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, AssemblerRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    SizedIngredient.STREAM_CODEC, AssemblerRecipe::ingredient1,
                    SizedIngredient.STREAM_CODEC, AssemblerRecipe::ingredient2,
                    ItemStackTemplate.STREAM_CODEC, AssemblerRecipe::result,
                    ByteBufCodecs.INT, AssemblerRecipe::duration,
                    AssemblerRecipe::new);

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
        return ModRecipeSerializers.ASSEMBLER.get();
    }

    @Override
    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return ModRecipeTypes.ASSEMBLER.get();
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
