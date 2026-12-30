package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.screen.FoundryMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public class FoundryBlockEntity extends AbstractMultiblockControllerBE {

    private static final int INPUTS         = 2;
    private static final int POWER_PER_TICK = 80;

    public FoundryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOUNDRY.get(), pos, state, ModRecipeTypes.FOUNDRY.get(), INPUTS, POWER_PER_TICK);
    }

    @Override
    protected int amplifierSlots() { return 2; }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new FoundryMenu(id, playerInv, worldPosition, inventory, containerData);
    }
}
