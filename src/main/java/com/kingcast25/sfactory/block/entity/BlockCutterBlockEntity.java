package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.recipe.Cutting;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.screen.BlockCutterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Runs the Stonecutter's recipes. It does nothing until one is picked, and then only takes what that one cuts. */
public class BlockCutterBlockEntity extends AbstractMultiblockControllerBE {

    private static final int POWER_PER_TICK = 10;

    public BlockCutterBlockEntity(BlockPos pos, BlockState state) {
        // the recipe type is never used: both places that read it are overridden below
        super(ModBlockEntities.BLOCK_CUTTER.get(), pos, state, ModRecipeTypes.CONSTRUCTOR.get(), 1, POWER_PER_TICK);
    }

    @Override
    protected List<RecipeHolder<Cutting>> recipes() {
        return level instanceof ServerLevel server ? Cutting.all(server) : List.of();
    }

    @Override
    public @Nullable MachineRecipe currentRecipe() {
        Identifier picked = getSelectedRecipe();
        return picked != null && level instanceof ServerLevel server ? Cutting.find(server, picked) : null;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new BlockCutterMenu(id, playerInv, worldPosition, inventory, containerData);
    }
}
