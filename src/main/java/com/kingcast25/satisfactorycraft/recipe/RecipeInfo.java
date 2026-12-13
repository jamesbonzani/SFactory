package com.kingcast25.satisfactorycraft.recipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;

/** What a machine's screen shows about a recipe; the client has no recipes of its own. Ticks are at the machine's tier. */
public record RecipeInfo(List<SizedIngredient> ingredients, ItemStackTemplate result, int ticks) {

    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeInfo> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), RecipeInfo::ingredients,
            ItemStackTemplate.STREAM_CODEC, RecipeInfo::result,
            ByteBufCodecs.VAR_INT, RecipeInfo::ticks,
            RecipeInfo::new);

    /** Items per minute for something used or made {@code count} at a time, e.g. "30" or "7.5". */
    public String perMinute(int count) {
        return perMinute(count, ticks);
    }

    public static String perMinute(int count, int ticks) {
        long tenths = Math.round(12000.0 * count / ticks);
        return tenths % 10 == 0 ? String.valueOf(tenths / 10) : tenths / 10 + "." + tenths % 10;
    }

    /** The first item that fits ingredient {@code i}, as many as one craft takes. */
    public ItemStack ingredientIcon(int i) {
        return ingredients.get(i).ingredient().items().findFirst().map(item -> new ItemStack(item, ingredients.get(i).count())).orElse(ItemStack.EMPTY);
    }
}
