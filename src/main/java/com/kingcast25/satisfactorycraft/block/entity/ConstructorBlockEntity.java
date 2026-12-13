package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.init.ModRecipeTypes;
import com.kingcast25.satisfactorycraft.screen.ConstructorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public class ConstructorBlockEntity extends AbstractMultiblockControllerBE {

    private static final int INPUTS         = 1;
    private static final int POWER_PER_TICK = 4;

    public ConstructorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONSTRUCTOR.get(), pos, state, ModRecipeTypes.CONSTRUCTOR.get(), INPUTS, POWER_PER_TICK);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new ConstructorMenu(id, playerInv, worldPosition, inventory, containerData);
    }
}
