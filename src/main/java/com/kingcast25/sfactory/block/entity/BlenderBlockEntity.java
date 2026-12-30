package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.recipe.BlenderRecipe;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.screen.BlenderMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Two items and water: concrete, dyed blocks and, through the game's own brewing recipes, potions. Like the Smelter it
 * has no recipe picker; it makes whatever its inputs fit. Its slots hold 64 of anything, so potions stack in it.
 */
public class BlenderBlockEntity extends AbstractMultiblockControllerBE {

    private static final int INPUTS = 2, POWER_PER_TICK = 40;

    private final FluidStacksResourceHandler in = new FluidStacksResourceHandler(1, RefineryBlockEntity.TANK) {
        @Override public boolean isValid(int index, FluidResource resource) {
            FluidStack fluid = resource.toStack(1);
            return recipes().stream().anyMatch(h -> h.value().fluidIngredient().map(f -> f.ingredient().test(fluid)).orElse(false));
        }
        @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };

    public BlenderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLENDER.get(), pos, state, ModRecipeTypes.BLENDER.get(), INPUTS, POWER_PER_TICK);
    }

    @Override
    public @Nullable FluidStacksResourceHandler tank(boolean output) { return output ? null : in; }

    @Override
    protected List<RecipeHolder<BlenderRecipe>> recipes() {
        return level instanceof ServerLevel server ? BlenderRecipe.all(server) : List.of();
    }

    @Override
    public @Nullable MachineRecipe currentRecipe() {
        var picked = BlenderRecipe.pick(recipes(), h -> h.value().ingredients(), inventory.getItem(0), inventory.getItem(1));
        return picked == null ? null : picked.value();
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        if (level == null || level.isClientSide()) return true;
        ItemStack[] inputs = {inventory.getItem(0), inventory.getItem(1)};
        inputs[slot] = stack;
        return recipes().stream().anyMatch(h -> BlenderRecipe.takes(h.value().ingredients(), inputs));
    }

    @Override
    protected int stackLimit(ItemStack stack) { return 64; }

    @Override
    protected boolean hasIngredients(MachineRecipe recipe) {
        return super.hasIngredients(recipe) && ((BlenderRecipe) recipe).fluidIngredient().map(needed -> needed.test(contents())).orElse(true);
    }

    @Override
    protected void craft(MachineRecipe recipe) {
        super.craft(recipe);
        ((BlenderRecipe) recipe).fluidIngredient().ifPresent(used -> set(contents().copyWithAmount(contents().getAmount() - used.amount())));
    }

    private FluidStack contents() { return in.getResource(0).toStack(in.getAmountAsInt(0)); }

    private void set(FluidStack stack) { in.set(0, FluidResource.of(stack), stack.getAmount()); }

    @Override
    protected int amplifierSlots() { return 4; }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new BlenderMenu(id, playerInv, worldPosition, inventory, containerData);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("fluid_in", FluidStack.OPTIONAL_CODEC, contents());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        set(input.read("fluid_in", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY));
    }
}
