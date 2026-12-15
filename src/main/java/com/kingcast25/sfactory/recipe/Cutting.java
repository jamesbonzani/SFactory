package com.kingcast25.sfactory.recipe;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A Stonecutter recipe as the Block Cutter runs it. Every Stonecutter recipe works, also those of other mods and datapacks,
 * and keeps its id, so a picked one is saved like any other.
 */
public record Cutting(StonecutterRecipe recipe) implements MachineRecipe {

    public static final int TICKS = 20;

    private static @Nullable RecipeMap cachedFor;
    private static Map<Identifier, RecipeHolder<Cutting>> cached = Map.of();

    /** All of them, by id; the same list until the recipes are loaded again. */
    public static List<RecipeHolder<Cutting>> all(ServerLevel level) { return List.copyOf(byId(level).values()); }

    public static @Nullable Cutting find(ServerLevel level, Identifier id) {
        RecipeHolder<Cutting> holder = byId(level).get(id);
        return holder == null ? null : holder.value();
    }

    private static Map<Identifier, RecipeHolder<Cutting>> byId(ServerLevel level) {
        RecipeMap now = level.recipeAccess().recipeMap();
        if (now != cachedFor) {
            Map<Identifier, RecipeHolder<Cutting>> map = new LinkedHashMap<>();
            now.byType(RecipeType.STONECUTTING).stream().sorted(Comparator.comparing(h -> h.id().identifier().toString()))
                    .forEach(h -> map.put(h.id().identifier(), new RecipeHolder<>(h.id(), new Cutting(h.value()))));
            cached = map;
            cachedFor = now;
        }
        return cached;
    }

    @Override public List<SizedIngredient> ingredients() { return List.of(new SizedIngredient(recipe.input(), 1)); }
    @Override public ItemStackTemplate result() { return ItemStackTemplate.fromNonEmptyStack(recipe.assemble(new SingleRecipeInput(ItemStack.EMPTY))); }
    @Override public int duration() { return TICKS; }

    @Override public boolean matches(SingleRecipeInput input, Level level) { return recipe.matches(input, level); }
    @Override public ItemStack assemble(SingleRecipeInput input) { return recipe.assemble(input); }
    @Override public boolean showNotification() { return false; }
    @Override public String group() { return recipe.group(); }
    @Override public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() { return recipe.getSerializer(); }
    @Override public RecipeType<? extends Recipe<SingleRecipeInput>> getType() { return recipe.getType(); }
    @Override public PlacementInfo placementInfo() { return recipe.placementInfo(); }
    @Override public RecipeBookCategory recipeBookCategory() { return recipe.recipeBookCategory(); }
}
