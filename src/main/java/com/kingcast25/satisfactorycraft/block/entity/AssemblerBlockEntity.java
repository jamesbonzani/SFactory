package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.block.AssemblerBlock;
import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.init.ModBlocks;
import com.kingcast25.satisfactorycraft.init.ModRecipeTypes;
import com.kingcast25.satisfactorycraft.recipe.AssemblerRecipe;
import com.kingcast25.satisfactorycraft.screen.AssemblerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Comparator;
import java.util.List;

public class AssemblerBlockEntity extends AbstractMultiblockControllerBE {

    public int selectedRecipeIndex = 0;

    /** Slot 0 = ingredient A, slot 1 = ingredient B, slot 2 = output. */
    public final SimpleContainer inventory = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            AssemblerBlockEntity.this.setChanged();
        }
    };

    private int progress    = 0;
    private int maxProgress = 400;

    private static final int MAX_ENERGY    = 2000;
    private static final int MAX_RECEIVE   = 1000;
    static final         int POWER_PER_TICK = 15;

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, MAX_RECEIVE, 0) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    @Override public SimpleEnergyHandler getEnergyHandler() { return energyCap; }

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i)         { return switch (i) { case 0 -> progress; case 1 -> maxProgress; case 2 -> selectedRecipeIndex; case 3 -> energyCap.getAmountAsInt(); case 4 -> energyCap.getCapacityAsInt(); default -> 0; }; }
        @Override public void set(int i, int v) { switch (i) { case 0 -> progress = v; case 1 -> maxProgress = v; case 2 -> selectedRecipeIndex = v; case 3 -> energyCap.set(v); default -> {} } }
        @Override public int getCount()         { return 5; }
    };

    public AssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ASSEMBLER.get(), pos, state);
    }

    @Override public SimpleContainer getInventory() { return inventory; }

    @Override
    protected boolean isControllerBlock(BlockState state) {
        return state.getBlock() instanceof AssemblerBlock;
    }

    @Override
    protected ItemStack getControllerDrop() {
        return new ItemStack(ModBlocks.ASSEMBLER_MK1.get());
    }

    @Override
    public void writeMenuOpenData(FriendlyByteBuf buf, Level level) {
        AssemblerMenu.writeRecipeResults(buf, level);
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, AssemblerBlockEntity be) {
        if (!be.formed) return;
        if (!(level instanceof ServerLevel serverLevel)) return;

        // Pull FE from adjacent sources
        for (Direction dir : Direction.values()) {
            if (be.energyCap.getAmountAsInt() >= MAX_ENERGY) break;
            EnergyHandler src = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite());
            if (src == null) continue;
            try (Transaction tx = Transaction.openRoot()) {
                if (EnergyHandlerUtil.move(src, be.energyCap, MAX_RECEIVE, tx) > 0) tx.commit();
            }
        }

        List<RecipeHolder<AssemblerRecipe>> allRecipes = serverLevel.recipeAccess()
                .recipeMap().byType(ModRecipeTypes.ASSEMBLER.get())
                .stream()
                .sorted(Comparator.comparing(r -> r.id().toString()))
                .toList();

        if (allRecipes.isEmpty()) {
            if (be.progress != 0) { be.progress = 0; be.setChanged(); }
            return;
        }

        int idx = Math.floorMod(be.selectedRecipeIndex, allRecipes.size());
        AssemblerRecipe recipe = allRecipes.get(idx).value();
        ItemStack input1 = be.inventory.getItem(0);
        ItemStack input2 = be.inventory.getItem(1);

        if (!recipe.matches(input1, input2)) {
            if (be.progress != 0) { be.progress = 0; be.setChanged(); }
            return;
        }

        be.maxProgress = Math.max(1, (int)(recipe.duration() / be.tier.speed()));
        ItemStack output = be.inventory.getItem(2);
        ItemStack result = recipe.result().create();
        boolean canOutput = output.isEmpty()
                || (ItemStack.isSameItemSameComponents(output, result) && output.getCount() < output.getMaxStackSize());

        if (canOutput) {
            int powerThisTick = Math.max(1, (int)(POWER_PER_TICK * be.tier.power()));
            if (be.energyCap.getAmountAsInt() >= powerThisTick) {
                be.energyCap.set(be.energyCap.getAmountAsInt() - powerThisTick);
                be.progress++;
                if (be.progress >= be.maxProgress) {
                    be.progress = 0;
                    be.inventory.removeItem(0, 1);
                    be.inventory.removeItem(1, 1);
                    if (output.isEmpty()) be.inventory.setItem(2, result.copy());
                    else output.grow(1);
                }
                be.setChanged();
            }
        } else {
            if (be.progress != 0) { be.progress = 0; be.setChanged(); }
        }
    }

    // -------------------------------------------------------------------------
    // MenuProvider
    // -------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return Component.translatable("menu.satisfactorycraft.assembler");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new AssemblerMenu(id, playerInv, this.worldPosition, this.inventory, this.containerData);
    }

    // -------------------------------------------------------------------------
    // NBT persistence
    // -------------------------------------------------------------------------

    @Override
    protected void saveMachineData(ValueOutput output) {
        ContainerHelper.saveAllItems(output, inventory.getItems());
        output.putInt("progress", progress);
        output.putInt("selected_recipe", selectedRecipeIndex);
        energyCap.serialize(output);
    }

    @Override
    protected void loadMachineData(ValueInput input) {
        ContainerHelper.loadAllItems(input, inventory.getItems());
        progress = input.getIntOr("progress", 0);
        selectedRecipeIndex = input.getIntOr("selected_recipe", 0);
        energyCap.deserialize(input);
    }
}
