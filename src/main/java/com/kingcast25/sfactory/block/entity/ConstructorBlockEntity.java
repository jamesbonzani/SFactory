package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.screen.ConstructorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public class ConstructorBlockEntity extends AbstractMultiblockControllerBE {

    private static final int INPUTS         = 1;
    private static final int POWER_PER_TICK = 20;

    public ConstructorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONSTRUCTOR.get(), pos, state, ModRecipeTypes.CONSTRUCTOR.get(), INPUTS, POWER_PER_TICK);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new ConstructorMenu(id, playerInv, worldPosition, inventory, containerData);
    }
}
