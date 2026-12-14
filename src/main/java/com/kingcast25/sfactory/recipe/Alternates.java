package com.kingcast25.sfactory.recipe;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Machine recipes that a player has to learn at a Research Bench: all in a folder called {@code alternate}, also those of datapacks.
 * The recipe book of a player remembers them, so {@code /recipe give} works too. Only picking one in a menu needs it,
 * so a machine that is set to one can be copied by everyone.
 */
public final class Alternates {

    public static boolean is(Identifier recipe) { return recipe.getPath().startsWith("alternate/"); }

    public static boolean learned(Player player, RecipeHolder<?> recipe) {
        return player instanceof ServerPlayer server && server.getRecipeBook().contains(recipe.id());
    }

    public static boolean canPick(Player player, RecipeHolder<?> recipe) {
        return !is(recipe.id().identifier()) || player.isCreative() || learned(player, recipe);
    }

    public static List<RecipeHolder<?>> all(ServerLevel level) {
        List<RecipeHolder<?>> all = new ArrayList<>();
        for (RecipeHolder<?> recipe : level.recipeAccess().recipeMap().values()) {
            if (recipe.value() instanceof MachineRecipe && is(recipe.id().identifier())) all.add(recipe);
        }
        all.sort(Comparator.comparing(r -> r.id().identifier().toString()));
        return all;
    }

    public static Component name(Identifier recipe) { return Component.translatable(recipe.toLanguageKey("recipe").replace('/', '.')); }

    private Alternates() {}
}
