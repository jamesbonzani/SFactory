package com.kingcast25.sfactory.recipe;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.SFactory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/** What a machine's screen shows about a recipe; the client has no recipes of its own. Ticks are at the machine's tier. Only alternate recipes have a name.
 *  With {@code grows}, the item ingredient is a seed that stays in the machine. Amplifiers make {@code boost} times as much; the server never sends that. */
public record RecipeInfo(List<SizedIngredient> ingredients, Optional<ItemStackTemplate> result, double ticks,
                         Optional<SizedFluidIngredient> fluidIngredient, Optional<FluidStackTemplate> fluidResult, boolean fluidIsMain,
                         Optional<Component> name, boolean grows, double boost) {

    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeInfo> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), RecipeInfo::ingredients,
            ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), RecipeInfo::result,
            ByteBufCodecs.DOUBLE, RecipeInfo::ticks,
            ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC), RecipeInfo::fluidIngredient,
            ByteBufCodecs.optional(FluidStackTemplate.STREAM_CODEC), RecipeInfo::fluidResult,
            ByteBufCodecs.BOOL, RecipeInfo::fluidIsMain,
            ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), RecipeInfo::name,
            ByteBufCodecs.BOOL, RecipeInfo::grows,
            RecipeInfo::new);

    public RecipeInfo(List<SizedIngredient> ingredients, Optional<ItemStackTemplate> result, double ticks, Optional<SizedFluidIngredient> fluidIngredient,
                      Optional<FluidStackTemplate> fluidResult, boolean fluidIsMain, Optional<Component> name, boolean grows) {
        this(ingredients, result, ticks, fluidIngredient, fluidResult, fluidIsMain, name, grows, 1);
    }

    /** Item tags that say which tier of the recipe list something is in; within a tier, the order of the tag counts. */
    private static final List<TagKey<Item>> TIERS = IntStream.rangeClosed(1, 5)
            .mapToObj(i -> TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SFactory.MODID, "recipe_tier/" + i))).toList();

    /** From 1, or one more than the last tier if it is in none. */
    public int tier() {
        ItemStack icon = icon();
        for (int i = 0; i < TIERS.size(); i++) if (icon.is(TIERS.get(i))) return i + 1;
        return TIERS.size() + 1;
    }

    public String tierName() { return tier() > TIERS.size() ? "Other" : "Tier " + tier(); }

    /** For sorting: tier first, then the place in its tag. */
    public int order() {
        int tier = tier(), place = 0;
        if (tier > TIERS.size()) return tier * 1000;
        for (var item : BuiltInRegistries.ITEM.getTagOrEmpty(TIERS.get(tier - 1))) {
            if (icon().is(item)) break;
            place++;
        }
        return tier * 1000 + place;
    }

    public static RecipeInfo of(MachineRecipe recipe, double ticks) {
        Optional<ItemStackTemplate> result = Optional.ofNullable(recipe.result());
        if (recipe instanceof BlenderRecipe b) return new RecipeInfo(recipe.ingredients(), result, ticks, b.fluidIngredient(), Optional.empty(), false, Optional.empty(), false);
        return recipe instanceof RefineryRecipe r
                ? new RecipeInfo(recipe.ingredients(), result, ticks, r.fluidIngredient(), r.fluidResult(), r.fluidIsMain(), Optional.empty(), r.grows())
                : new RecipeInfo(recipe.ingredients(), result, ticks, Optional.empty(), Optional.empty(), false, Optional.empty(), false);
    }

    /** With its name, if it is an alternate recipe. */
    public RecipeInfo named(Identifier id) {
        return !Alternates.is(id) ? this : new RecipeInfo(ingredients, result, ticks, fluidIngredient, fluidResult, fluidIsMain, Optional.of(Alternates.name(id)), grows);
    }

    /** The same recipe in a machine that runs at this speed, see {@link Clock#NORMAL}. */
    public RecipeInfo atSpeed(int speed) {
        return new RecipeInfo(ingredients, result, ticks * Clock.NORMAL / speed, fluidIngredient, fluidResult, fluidIsMain, name, grows, boost);
    }

    /** The same recipe in a machine with Umbrite Amplifiers, see {@link Clock#boost()}. */
    public RecipeInfo amplified(double boost) {
        return new RecipeInfo(ingredients, result, ticks, fluidIngredient, fluidResult, fluidIsMain, name, grows, boost);
    }

    /** How many items one craft makes on average. */
    public double resultCount() { return result.map(r -> r.count() * boost).orElse(0.0); }

    /** As {@link #rate}, for what it makes. */
    public String resultRate() { return number(1200 * resultCount() / ticks, false); }

    /** Items per minute for something used or made {@code count} at a time, e.g. "30" or "7.5". */
    public static String perMinute(int count, double ticks) { return rounded(1200 * count / ticks, 10); }

    /** As {@link #number}, for {@code count} items used or made per craft of this recipe. */
    public String rate(int count) { return number(1200 * count / ticks, false); }

    /** As {@link #number}, for {@code mB} of a fluid used or made per craft of this recipe. */
    public String fluidRate(int mB) { return number(1.2 * mB / ticks, true); }

    /** Whether this player wants rates as other mods show them; on a dedicated server always per minute. */
    public static boolean perSecond() { return Config.CLIENT_SPEC.isLoaded() && Config.RATES_PER_SECOND.get(); }

    /** A rate in items or buckets per minute, in the unit this player wants: per minute, or items per second and mB per tick. */
    public static double shown(double perMinute, boolean fluid) { return !perSecond() ? perMinute : fluid ? perMinute / 1.2 : perMinute / 60; }

    /** {@link #shown} as text, without its unit, e.g. "30" or "0.5". */
    public static String number(double perMinute, boolean fluid) {
        double shown = shown(perMinute, fluid);
        return rounded(shown, shown < 10 ? 100 : shown < 100 ? 10 : 1);
    }

    /** The unit of {@link #shown}, with its leading space if it needs one: "/min", " buckets/min", "/s" or " mB/t". */
    public static String unit(boolean fluid) { return perSecond() ? fluid ? " mB/t" : "/s" : fluid ? " buckets/min" : "/min"; }

    /** {@link #number} with its {@link #unit}, e.g. "30/min" or "37.5 mB/t". */
    public static String withUnit(double perMinute, boolean fluid) { return number(perMinute, fluid) + unit(fluid); }

    /** Whether the main product is a fluid. */
    public boolean mainIsFluid() { return fluidResult.isPresent() && (fluidIsMain || result.isEmpty()); }

    /** Without needless decimals; {@code precision} is 10 for one decimal, 100 for two. */
    public static String rounded(double value, int precision) {
        double result = (double) Math.round(value * precision) / precision;
        return result == (long) result ? String.valueOf((long) result) : String.valueOf(result);
    }

    /** How much of its main product one craft makes, in items or buckets. */
    public double mainAmount() {
        return mainIsFluid() ? fluidOut().getAmount() / 1000.0 : resultCount();
    }

    /** The first item that fits ingredient {@code i}, as many as one craft takes. Empty if the recipe has fewer ingredients. */
    public ItemStack ingredientIcon(int i) {
        if (i >= ingredients.size()) return ItemStack.EMPTY;
        return ingredients.get(i).ingredient().items().findFirst().map(item -> new ItemStack(item, ingredients.get(i).count())).orElse(ItemStack.EMPTY);
    }

    /** For screens: each item that fits ingredient {@code i} in turn, one a second, so that a tag shows all it takes. */
    public ItemStack shownIngredient(int i) {
        if (i >= ingredients.size()) return ItemStack.EMPTY;
        var items = ingredients.get(i).ingredient().items().toList();
        if (items.isEmpty()) return ItemStack.EMPTY;
        return new ItemStack(items.get((int) (System.currentTimeMillis() / 1000 % items.size())), ingredients.get(i).count());
    }

    /** At least this many: with some amplifiers, there is one more now and then. */
    public ItemStack resultStack() {
        ItemStack stack = result.map(MachineRecipe::create).orElse(ItemStack.EMPTY);
        if (boost > 1) stack.setCount((int) resultCount());
        return stack;
    }

    /** What the recipe is for: its item, or the bucket of its fluid. */
    public ItemStack icon() {
        return fluidResult.isPresent() && (fluidIsMain || result.isEmpty()) ? new ItemStack(fluidResult.get().fluid().value().getBucket()) : resultStack();
    }

    public FluidStack fluidIn() {
        return fluidIngredient.flatMap(i -> i.ingredient().fluids().stream().findFirst().map(f -> new FluidStack(f, i.amount()))).orElse(FluidStack.EMPTY);
    }

    public FluidStack fluidOut() { return fluidResult.map(f -> f.withAmount((int) (f.amount() * boost)).create()).orElse(FluidStack.EMPTY); }
}
