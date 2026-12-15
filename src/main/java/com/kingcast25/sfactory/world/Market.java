package com.kingcast25.sfactory.world;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.init.ModDataMaps;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.recipe.BlenderRecipe;
import com.kingcast25.sfactory.recipe.RefineryRecipe;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * What the Market pays for items. Raw ones have a value in the data map {@code market_value}, as has what comes out of a Refinery.
 * Everything else is worth what it takes to make it in the cheapest way, plus a little for the work.
 */
public final class Market {

    /** Each step of work adds this much. With enough steps it would beat the price, see {@link Config#MARKET_PRICE}. */
    private static final double WORK = 1.1;
    private static final int MAX_STEPS = 50;

    /** An item the Market takes, with what it pays for one. */
    public record Offer(Item item, int value, boolean forSale) {
        public static final StreamCodec<RegistryFriendlyByteBuf, List<Offer>> LIST_CODEC = StreamCodec.composite(
                ByteBufCodecs.registry(Registries.ITEM), Offer::item, ByteBufCodecs.VAR_INT, Offer::value, ByteBufCodecs.BOOL, Offer::forSale, Offer::new)
                .apply(ByteBufCodecs.list());

        /** What one costs. */
        public int price() { return (int) Math.ceil(Math.min(value * Config.MARKET_PRICE.get(), Integer.MAX_VALUE)); }
    }

    private static RecipeMap recipes = RecipeMap.EMPTY;
    private static Map<Item, Offer> offers = Map.of();

    /** Cheapest first. */
    public static Map<Item, Offer> offers(ServerLevel level) {
        RecipeMap now = level.recipeAccess().recipeMap();
        if (now != recipes) { // reloading data makes a new one
            offers = compute(now);
            recipes = now;
        }
        return offers;
    }

    /** Only plain items: one with a name, a charge or something in it would be a pity to lose. */
    public static boolean takes(ServerLevel level, ItemStack stack) {
        return !stack.isEmpty() && stack.getComponentsPatch().isEmpty() && offers(level).containsKey(stack.getItem());
    }

    private static Map<Item, Offer> compute(RecipeMap recipes) {
        Map<Item, ModDataMaps.MarketValue> given = new HashMap<>();
        BuiltInRegistries.ITEM.getDataMap(ModDataMaps.MARKET_VALUE).forEach((key, value) -> given.put(BuiltInRegistries.ITEM.getValue(key), value));
        Map<Item, Double> values = new HashMap<>();
        given.forEach((item, value) -> value.value().ifPresent(v -> values.put(item, v)));

        boolean changed = true;
        for (int step = 0; changed && step < MAX_STEPS; step++) {
            changed = false;
            for (RecipeHolder<?> holder : recipes.values()) {
                if (!(holder.value() instanceof MachineRecipe recipe) || recipe instanceof RefineryRecipe || recipe instanceof BlenderRecipe || recipe.result() == null) continue;
                ItemStack made = recipe.result().create();
                Item item = made.getItem();
                if (!made.getComponentsPatch().isEmpty() || given.containsKey(item) && given.get(item).value().isPresent()) continue;
                double cost = 0;
                for (SizedIngredient needed : recipe.ingredients()) {
                    cost += needed.count() * needed.ingredient().items()
                            .mapToDouble(i -> values.getOrDefault(i.value(), Double.POSITIVE_INFINITY)).min().orElse(Double.POSITIVE_INFINITY);
                }
                double value = cost * WORK / made.getCount();
                if (value >= values.getOrDefault(item, Double.POSITIVE_INFINITY)) continue;
                values.put(item, value);
                changed = true;
            }
        }
        Map<Item, Offer> all = new LinkedHashMap<>();
        values.entrySet().stream().filter(e -> e.getValue() >= 1)
                .sorted(Map.Entry.<Item, Double>comparingByValue().thenComparing(e -> BuiltInRegistries.ITEM.getKey(e.getKey()).toString()))
                .forEach(e -> all.put(e.getKey(), new Offer(e.getKey(), e.getValue().intValue(), !given.containsKey(e.getKey()) || given.get(e.getKey()).forSale())));
        return all;
    }

    private Market() {}
}
