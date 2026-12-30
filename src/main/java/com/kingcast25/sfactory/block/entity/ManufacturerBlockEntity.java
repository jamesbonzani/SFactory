package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.screen.ManufacturerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public class ManufacturerBlockEntity extends AbstractMultiblockControllerBE {

    private static final int INPUTS         = 3;
    private static final int POWER_PER_TICK = 275;

    public ManufacturerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MANUFACTURER.get(), pos, state, ModRecipeTypes.MANUFACTURER.get(), INPUTS, POWER_PER_TICK);
    }

    @Override
    protected int amplifierSlots() { return 4; }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new ManufacturerMenu(id, playerInv, worldPosition, inventory, containerData);
    }
}
