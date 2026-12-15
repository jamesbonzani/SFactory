package com.kingcast25.sfactory.recipe;

import com.kingcast25.sfactory.init.ModRecipeBookCategories;
import com.kingcast25.sfactory.init.ModRecipeSerializers;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;

/**
 * Up to two items, and a fluid or not, make an item. The game's brewing recipes become these too ({@link #all}):
 * three potions and the reagent make three potions, so other mods' potions work as well.
 */
public record BlenderRecipe(List<SizedIngredient> ingredients, Optional<SizedFluidIngredient> fluidIngredient,
                            ItemStackTemplate result, int duration) implements MachineRecipe {

    /** A brewing stand takes 400 ticks for three; the Blender is five times as fast, like the Smelter with a furnace. */
    public static final int BREW_TICKS = 80;

    public static final MapCodec<BlenderRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            SIZED.listOf(1, 2).fieldOf("ingredients").forGetter(BlenderRecipe::ingredients),
            SizedFluidIngredient.CODEC.optionalFieldOf("fluid_ingredient").forGetter(BlenderRecipe::fluidIngredient),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(BlenderRecipe::result),
            Codec.INT.optionalFieldOf("duration", 20).forGetter(BlenderRecipe::duration)
    ).apply(inst, BlenderRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BlenderRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), BlenderRecipe::ingredients,
            ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC), BlenderRecipe::fluidIngredient,
            ItemStackTemplate.STREAM_CODEC, BlenderRecipe::result,
            ByteBufCodecs.INT, BlenderRecipe::duration,
            BlenderRecipe::new);

    private static @Nullable RecipeMap cachedFor;
    private static List<RecipeHolder<BlenderRecipe>> cached = List.of();

    /** Its own recipes, then all brewing, each by id; the same list until the recipes are loaded again. */
    public static List<RecipeHolder<BlenderRecipe>> all(ServerLevel level) {
        RecipeMap now = level.recipeAccess().recipeMap();
        if (now == cachedFor) return cached;
        List<RecipeHolder<BlenderRecipe>> all = new ArrayList<>(now.byType(ModRecipeTypes.BLENDER.get()));
        List<RecipeHolder<BlenderRecipe>> brewing = new ArrayList<>();
        for (RecipeHolder<BrewingRecipe> holder : now.byType(RecipeType.BREWING)) {
            BlenderRecipe recipe = brewing(holder.value());
            if (recipe != null) brewing.add(new RecipeHolder<>(holder.id(), recipe));
        }
        Comparator<RecipeHolder<BlenderRecipe>> byId = Comparator.comparing(h -> h.id().identifier().toString());
        all.sort(byId);
        brewing.sort(byId);
        all.addAll(brewing);
        cachedFor = now;
        return cached = List.copyOf(all);
    }

    private static @Nullable BlenderRecipe brewing(BrewingRecipe recipe) {
        Ingredient potion = ingredient(recipe.getInput()), reagent = ingredient(recipe.getReagent());
        if (potion == null || reagent == null) return null;
        ItemStack made = recipe.getOutput().create();
        made.setCount(3);
        return new BlenderRecipe(List.of(new SizedIngredient(potion, 3), new SizedIngredient(reagent, 1)), Optional.empty(),
                ItemStackTemplate.fromNonEmptyStack(made), BREW_TICKS);
    }

    /** As an ingredient that the rest of the mod can test and show; null for one that asks for effects, which no game recipe does. */
    private static @Nullable Ingredient ingredient(PotionIngredient ingredient) {
        if (ingredient.potions().isEmpty()) return ingredient.ingredient();
        PotionsPredicate predicate = ingredient.potions().get();
        if (predicate.effects().isPresent() || predicate.potions().isEmpty()) return null;
        var items = HolderSet.direct(ingredient.ingredient().items().toList());
        Ingredient[] each = predicate.potions().get().stream().map(potion -> DataComponentIngredient.of(false,
                DataComponentPatch.builder().set(DataComponents.POTION_CONTENTS, new PotionContents(potion)).build(), items)).toArray(Ingredient[]::new);
        return each.length == 1 ? each[0] : CompoundIngredient.of(each);
    }

    /**
     * The recipe for what is in the inputs: one that has all it needs, else the first that could still get it, so the
     * screen can say what is missing. A slot the recipe doesn't use has to be empty.
     */
    public static <T> @Nullable T pick(List<T> recipes, Function<T, List<SizedIngredient>> ingredients, ItemStack... inputs) {
        T guess = null;
        for (T recipe : recipes) {
            List<SizedIngredient> needed = ingredients.apply(recipe);
            if (!takes(needed, inputs)) continue;
            if (IntStream.range(0, needed.size()).noneMatch(slot -> inputs[slot].isEmpty())) return recipe;
            if (guess == null) guess = recipe;
        }
        return guess;
    }

    /** Whether these inputs, of which at least one is there, can all be used together by a recipe with these ingredients. */
    public static boolean takes(List<SizedIngredient> ingredients, ItemStack... inputs) {
        boolean any = false;
        for (int slot = 0; slot < inputs.length; slot++) {
            if (inputs[slot].isEmpty()) continue;
            if (slot >= ingredients.size() || !ingredients.get(slot).ingredient().test(inputs[slot])) return false;
            any = true;
        }
        return any;
    }

    @Override public boolean matches(SingleRecipeInput input, Level level) { return ingredients.getFirst().test(input.item()); }
    @Override public ItemStack assemble(SingleRecipeInput input) { return result.create(); }
    @Override public boolean showNotification() { return false; }
    @Override public String group() { return ""; }
    @Override public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() { return ModRecipeSerializers.BLENDER.get(); }
    @Override public RecipeType<? extends Recipe<SingleRecipeInput>> getType() { return ModRecipeTypes.BLENDER.get(); }
    @Override public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }
    @Override public RecipeBookCategory recipeBookCategory() { return ModRecipeBookCategories.MACHINES.get(); }
}
