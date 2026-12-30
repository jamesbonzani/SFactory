package com.kingcast25.sfactory.recipe;

import com.kingcast25.sfactory.init.ModRecipeBookCategories;
import com.kingcast25.sfactory.init.ModRecipeSerializers;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * What a Xenium Infuser turns items into. {@code xenium} is in thousandths of a Xenium, {@code duration} in ticks.
 * Not a {@link MachineRecipe}, because the Market would price what comes out by it.
 */
public record InfuserRecipe(SizedIngredient ingredient, ItemStackTemplate result, int xenium, int duration) implements Recipe<SingleRecipeInput> {

    public static final MapCodec<InfuserRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            MachineRecipe.SIZED.fieldOf("ingredient").forGetter(InfuserRecipe::ingredient),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(InfuserRecipe::result),
            ExtraCodecs.POSITIVE_INT.fieldOf("xenium").forGetter(InfuserRecipe::xenium),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 200).forGetter(InfuserRecipe::duration)
    ).apply(inst, InfuserRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, InfuserRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC, InfuserRecipe::ingredient,
            ItemStackTemplate.STREAM_CODEC, InfuserRecipe::result,
            ByteBufCodecs.VAR_INT, InfuserRecipe::xenium,
            ByteBufCodecs.VAR_INT, InfuserRecipe::duration,
            InfuserRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) { return ingredient.test(input.item()); }

    @Override
    public ItemStack assemble(SingleRecipeInput input) { return result.create(); }

    @Override
    public boolean isSpecial() { return true; } // nothing to show in the recipe book

    @Override
    public boolean showNotification() { return false; }

    @Override
    public String group() { return ""; }

    @Override
    public RecipeSerializer<InfuserRecipe> getSerializer() { return ModRecipeSerializers.INFUSER.get(); }

    @Override
    public RecipeType<InfuserRecipe> getType() { return ModRecipeTypes.INFUSER.get(); }

    @Override
    public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }

    @Override
    public RecipeBookCategory recipeBookCategory() { return ModRecipeBookCategories.MACHINES.get(); }
}
