package com.kingcast25.satisfactorycraft.recipe;

import com.kingcast25.satisfactorycraft.init.ModRecipeBookCategories;
import com.kingcast25.satisfactorycraft.init.ModRecipeSerializers;
import com.kingcast25.satisfactorycraft.init.ModRecipeTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a Miner gets out of the block below it; the block is never used up. {@code block} can be one block, a list
 * or a tag. {@code duration} is in ticks per result, before the purity of a resource node.
 */
public record MinerRecipe(HolderSet<Block> block, ItemStackTemplate result, int duration) implements Recipe<MinerRecipe.Input> {

    /** The block below the miner. */
    public record Input(BlockState state) implements RecipeInput {
        @Override public ItemStack getItem(int slot) { return ItemStack.EMPTY; }
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return false; } // otherwise no recipe is looked up
    }

    public static final MapCodec<MinerRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("block").forGetter(MinerRecipe::block),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(MinerRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 100).forGetter(MinerRecipe::duration)
    ).apply(inst, MinerRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MinerRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.holderSet(Registries.BLOCK), MinerRecipe::block,
            ItemStackTemplate.STREAM_CODEC, MinerRecipe::result,
            ByteBufCodecs.VAR_INT, MinerRecipe::duration,
            MinerRecipe::new);

    @Override
    public boolean matches(Input input, Level level) { return input.state().is(block); }

    @Override
    public ItemStack assemble(Input input) { return result.create(); }

    @Override
    public boolean isSpecial() { return true; } // nothing to show in the recipe book

    @Override
    public boolean showNotification() { return false; }

    @Override
    public String group() { return ""; }

    @Override
    public RecipeSerializer<MinerRecipe> getSerializer() { return ModRecipeSerializers.MINER.get(); }

    @Override
    public RecipeType<MinerRecipe> getType() { return ModRecipeTypes.MINER.get(); }

    @Override
    public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }

    @Override
    public RecipeBookCategory recipeBookCategory() { return ModRecipeBookCategories.MACHINES.get(); }
}
