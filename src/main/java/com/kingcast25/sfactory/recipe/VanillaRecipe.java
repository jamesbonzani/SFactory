package com.kingcast25.sfactory.recipe;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A recipe of the game's own Stonecutter or furnace, as a machine runs it. Those of other mods and datapacks work too,
 * and each keeps its id, so a picked one is saved like any other.
 */
public record VanillaRecipe(SingleItemRecipe recipe) implements MachineRecipe {

    /** A cut takes a second; smelting takes a fifth of a furnace's time, as fast as the Smelter's own recipes. */
    public static final int CUT_TICKS = 20, FURNACE_SPEED = 5;

    private static @Nullable RecipeMap cachedFor;
    private static final Map<RecipeType<?>, Map<Identifier, RecipeHolder<VanillaRecipe>>> cached = new HashMap<>();

    /** All of one type, by id; the same list until the recipes are loaded again. */
    public static List<RecipeHolder<VanillaRecipe>> all(ServerLevel level, RecipeType<? extends SingleItemRecipe> type) {
        return List.copyOf(byId(level, type).values());
    }

    public static @Nullable VanillaRecipe find(ServerLevel level, RecipeType<? extends SingleItemRecipe> type, Identifier id) {
        RecipeHolder<VanillaRecipe> holder = byId(level, type).get(id);
        return holder == null ? null : holder.value();
    }

    private static Map<Identifier, RecipeHolder<VanillaRecipe>> byId(ServerLevel level, RecipeType<? extends SingleItemRecipe> type) {
        RecipeMap now = level.recipeAccess().recipeMap();
        if (now != cachedFor) {
            cached.clear();
            cachedFor = now;
        }
        return cached.computeIfAbsent(type, t -> {
            Map<Identifier, RecipeHolder<VanillaRecipe>> map = new LinkedHashMap<>();
            now.byType(type).stream().sorted(Comparator.comparing(h -> h.id().identifier().toString()))
                    .forEach(h -> map.put(h.id().identifier(), new RecipeHolder<>(h.id(), new VanillaRecipe(h.value()))));
            return map;
        });
    }

    @Override public List<SizedIngredient> ingredients() { return List.of(new SizedIngredient(recipe.input(), 1)); }
    @Override public ItemStackTemplate result() { return ItemStackTemplate.fromNonEmptyStack(recipe.assemble(new SingleRecipeInput(ItemStack.EMPTY))); }
    @Override public int duration() { return recipe instanceof AbstractCookingRecipe cooking ? Math.max(1, cooking.cookingTime() / FURNACE_SPEED) : CUT_TICKS; }

    @Override public boolean matches(SingleRecipeInput input, Level level) { return recipe.matches(input, level); }
    @Override public ItemStack assemble(SingleRecipeInput input) { return recipe.assemble(input); }
    @Override public boolean showNotification() { return false; }
    @Override public String group() { return recipe.group(); }
    @Override public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() { return recipe.getSerializer(); }
    @Override public RecipeType<? extends Recipe<SingleRecipeInput>> getType() { return recipe.getType(); }
    @Override public PlacementInfo placementInfo() { return recipe.placementInfo(); }
    @Override public RecipeBookCategory recipeBookCategory() { return recipe.recipeBookCategory(); }
}
