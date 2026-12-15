package com.kingcast25.sfactory.recipe;

import com.kingcast25.sfactory.init.ModRecipeBookCategories;
import com.kingcast25.sfactory.init.ModRecipeSerializers;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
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
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/** Takes a fluid, an item or both, and gives a fluid, an item or both. With both, the fluid is the byproduct unless {@code fluidIsMain}.
 *  A Greenhouse recipe ({@code grows}) is written the same way; its item is the seed, which stays in the machine. */
public record RefineryRecipe(Optional<SizedIngredient> ingredient, Optional<SizedFluidIngredient> fluidIngredient,
                             Optional<ItemStackTemplate> itemResult, Optional<FluidStackTemplate> fluidResult,
                             boolean fluidIsMain, int duration, boolean grows) implements MachineRecipe {

    public static final MapCodec<RefineryRecipe> CODEC = RecordCodecBuilder.<RefineryRecipe>mapCodec(inst -> inst.group(
            SIZED.optionalFieldOf("ingredient").forGetter(RefineryRecipe::ingredient),
            SizedFluidIngredient.CODEC.optionalFieldOf("fluid_ingredient").forGetter(RefineryRecipe::fluidIngredient),
            ItemStackTemplate.CODEC.optionalFieldOf("result").forGetter(RefineryRecipe::itemResult),
            FluidStackTemplate.CODEC.optionalFieldOf("fluid_result").forGetter(RefineryRecipe::fluidResult),
            Codec.BOOL.optionalFieldOf("fluid_is_main", false).forGetter(RefineryRecipe::fluidIsMain),
            Codec.INT.optionalFieldOf("duration", 360).forGetter(RefineryRecipe::duration)
    ).apply(inst, (ingredient, fluid, item, fluidResult, fluidIsMain, duration) -> new RefineryRecipe(ingredient, fluid, item, fluidResult, fluidIsMain, duration, false))).validate(r -> (r.ingredient.isEmpty() && r.fluidIngredient.isEmpty()) || (r.itemResult.isEmpty() && r.fluidResult.isEmpty())
            ? DataResult.error(() -> "A refinery recipe needs something to take and something to make") : DataResult.success(r));

    public static final StreamCodec<RegistryFriendlyByteBuf, RefineryRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC), RefineryRecipe::ingredient,
            ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC), RefineryRecipe::fluidIngredient,
            ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), RefineryRecipe::itemResult,
            ByteBufCodecs.optional(FluidStackTemplate.STREAM_CODEC), RefineryRecipe::fluidResult,
            ByteBufCodecs.BOOL, RefineryRecipe::fluidIsMain,
            ByteBufCodecs.INT, RefineryRecipe::duration,
            ByteBufCodecs.BOOL, RefineryRecipe::grows,
            RefineryRecipe::new);

    public static final MapCodec<RefineryRecipe> GREENHOUSE_CODEC = CODEC.xmap(
            r -> new RefineryRecipe(r.ingredient, r.fluidIngredient, r.itemResult, r.fluidResult, r.fluidIsMain, r.duration, true), r -> r);

    @Override
    public List<SizedIngredient> ingredients() { return ingredient.stream().toList(); }

    @Override
    public @Nullable ItemStackTemplate result() { return itemResult.orElse(null); }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) { return ingredient.isEmpty() || ingredient.get().test(input.item()); }

    @Override
    public ItemStack assemble(SingleRecipeInput input) { return itemResult.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY); }

    @Override
    public boolean showNotification() { return false; }

    @Override
    public String group() { return ""; }

    @Override
    public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() { return grows ? ModRecipeSerializers.GREENHOUSE.get() : ModRecipeSerializers.REFINERY.get(); }

    @Override
    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() { return grows ? ModRecipeTypes.GREENHOUSE.get() : ModRecipeTypes.REFINERY.get(); }

    @Override
    public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }

    @Override
    public RecipeBookCategory recipeBookCategory() { return ModRecipeBookCategories.MACHINES.get(); }
}
