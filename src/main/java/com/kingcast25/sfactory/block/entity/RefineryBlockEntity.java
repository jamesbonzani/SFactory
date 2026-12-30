package com.kingcast25.sfactory.block.entity;

import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.recipe.RefineryRecipe;
import com.kingcast25.sfactory.screen.RefineryMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Besides the item slots it has a tank for what goes in and one for what comes out. */
public class RefineryBlockEntity extends AbstractMultiblockControllerBE {

    private static final int INPUTS = 1, POWER_PER_TICK = 150;
    public static final int TANK = 20_000;

    private final FluidStacksResourceHandler in = new FluidStacksResourceHandler(1, TANK) {
        @Override public boolean isValid(int index, FluidResource resource) { return accepts(resource.toStack(1)); }
        @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };
    private final FluidStacksResourceHandler out = new FluidStacksResourceHandler(1, TANK) {
        @Override public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };

    public RefineryBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.REFINERY.get(), pos, state, ModRecipeTypes.REFINERY.get(), INPUTS, POWER_PER_TICK);
    }

    protected RefineryBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<? extends MachineRecipe> recipeType, int inputs, int power) {
        super(type, pos, state, recipeType, inputs, power);
    }

    @Override
    public FluidStacksResourceHandler tank(boolean output) { return output ? out : in; }

    protected boolean accepts(FluidStack fluid) {
        return currentRecipe() instanceof RefineryRecipe recipe && recipe.fluidIngredient().isPresent()
                && recipe.fluidIngredient().get().ingredient().test(fluid);
    }

    /** Pours away what the new recipe can't use, so that it can't get stuck on the old fluids. */
    @Override
    public void selectRecipe(Identifier id) {
        super.selectRecipe(id);
        if (!(currentRecipe() instanceof RefineryRecipe recipe)) return;
        if (!accepts(contents(in))) set(in, FluidStack.EMPTY);
        if (recipe.fluidResult().isEmpty() || !FluidStack.isSameFluidSameComponents(contents(out), recipe.fluidResult().get().create())) set(out, FluidStack.EMPTY);
    }

    @Override
    protected boolean hasIngredients(MachineRecipe recipe) {
        return super.hasIngredients(recipe) && ((RefineryRecipe) recipe).fluidIngredient().map(needed -> needed.test(contents(in))).orElse(true);
    }

    @Override
    protected boolean fits(MachineRecipe recipe) {
        if (Config.BYPRODUCTS_BLOCK.get()) return itemFits(recipe) && fluidFits((RefineryRecipe) recipe);
        return isFluidMain((RefineryRecipe) recipe) ? fluidFits((RefineryRecipe) recipe) : itemFits(recipe);
    }

    private static boolean isFluidMain(RefineryRecipe recipe) { return recipe.fluidIsMain() || recipe.itemResult().isEmpty(); }

    private boolean fluidFits(RefineryRecipe recipe) {
        if (recipe.fluidResult().isEmpty()) return true;
        FluidStack made = madeFluid(recipe), stored = contents(out);
        return stored.isEmpty() || FluidStack.isSameFluidSameComponents(stored, made) && stored.getAmount() + made.getAmount() <= TANK;
    }

    private FluidStack madeFluid(RefineryRecipe recipe) {
        FluidStack made = recipe.fluidResult().get().create();
        return made.copyWithAmount((int) (made.getAmount() * clock().boost()));
    }

    @Override
    protected void craft(MachineRecipe machineRecipe) {
        super.craft(machineRecipe);
        RefineryRecipe recipe = (RefineryRecipe) machineRecipe;
        recipe.fluidIngredient().ifPresent(used -> set(in, contents(in).copyWithAmount(contents(in).getAmount() - used.amount())));
        if (recipe.fluidResult().isPresent() && fluidFits(recipe)) {
            FluidStack made = madeFluid(recipe);
            set(out, made.copyWithAmount(contents(out).getAmount() + made.getAmount()));
        }
    }

    private static FluidStack contents(FluidStacksResourceHandler tank) { return tank.getResource(0).toStack(tank.getAmountAsInt(0)); }

    private static void set(FluidStacksResourceHandler tank, FluidStack stack) { tank.set(0, FluidResource.of(stack), stack.getAmount()); }

    @Override
    protected int amplifierSlots() { return 2; }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new RefineryMenu(id, playerInv, worldPosition, inventory, containerData);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("fluid_in", FluidStack.OPTIONAL_CODEC, contents(in));
        output.store("fluid_out", FluidStack.OPTIONAL_CODEC, contents(out));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        set(in, input.read("fluid_in", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY));
        set(out, input.read("fluid_out", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY));
    }
}
