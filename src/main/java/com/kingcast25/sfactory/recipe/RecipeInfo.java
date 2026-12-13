package com.kingcast25.sfactory.recipe;

import com.kingcast25.sfactory.block.entity.Clock;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;
import java.util.Optional;

/** What a machine's screen shows about a recipe; the client has no recipes of its own. Ticks are at the machine's tier. */
public record RecipeInfo(List<SizedIngredient> ingredients, Optional<ItemStackTemplate> result, int ticks,
                         Optional<SizedFluidIngredient> fluidIngredient, Optional<FluidStackTemplate> fluidResult, boolean fluidIsMain) {

    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeInfo> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), RecipeInfo::ingredients,
            ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), RecipeInfo::result,
            ByteBufCodecs.VAR_INT, RecipeInfo::ticks,
            ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC), RecipeInfo::fluidIngredient,
            ByteBufCodecs.optional(FluidStackTemplate.STREAM_CODEC), RecipeInfo::fluidResult,
            ByteBufCodecs.BOOL, RecipeInfo::fluidIsMain,
            RecipeInfo::new);

    public static RecipeInfo of(MachineRecipe recipe, int ticks) {
        Optional<ItemStackTemplate> result = Optional.ofNullable(recipe.result());
        return recipe instanceof RefineryRecipe r
                ? new RecipeInfo(recipe.ingredients(), result, ticks, r.fluidIngredient(), r.fluidResult(), r.fluidIsMain())
                : new RecipeInfo(recipe.ingredients(), result, ticks, Optional.empty(), Optional.empty(), false);
    }

    /** The same recipe in a machine that runs at this percentage. */
    public RecipeInfo atSpeed(int percent) {
        return new RecipeInfo(ingredients, result, Clock.ticks(ticks, percent), fluidIngredient, fluidResult, fluidIsMain);
    }

    /** Items per minute for something used or made {@code count} at a time, e.g. "30" or "7.5". */
    public String perMinute(int count) {
        return perMinute(count, ticks);
    }

    public static String perMinute(int count, int ticks) {
        long tenths = Math.round(12000.0 * count / ticks);
        return tenths % 10 == 0 ? String.valueOf(tenths / 10) : tenths / 10 + "." + tenths % 10;
    }

    /** The first item that fits ingredient {@code i}, as many as one craft takes. Empty if the recipe has fewer ingredients. */
    public ItemStack ingredientIcon(int i) {
        if (i >= ingredients.size()) return ItemStack.EMPTY;
        return ingredients.get(i).ingredient().items().findFirst().map(item -> new ItemStack(item, ingredients.get(i).count())).orElse(ItemStack.EMPTY);
    }

    public ItemStack resultStack() { return result.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY); }

    /** What the recipe is for: its item, or the bucket of its fluid. */
    public ItemStack icon() {
        return fluidResult.isPresent() && (fluidIsMain || result.isEmpty()) ? new ItemStack(fluidResult.get().fluid().value().getBucket()) : resultStack();
    }

    public FluidStack fluidIn() {
        return fluidIngredient.flatMap(i -> i.ingredient().fluids().stream().findFirst().map(f -> new FluidStack(f, i.amount()))).orElse(FluidStack.EMPTY);
    }

    public FluidStack fluidOut() { return fluidResult.map(FluidStackTemplate::create).orElse(FluidStack.EMPTY); }
}
