package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.screen.AssemblerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public class AssemblerBlockEntity extends AbstractMultiblockControllerBE {

    private static final int INPUTS         = 2;
    private static final int POWER_PER_TICK = 75;

    public AssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ASSEMBLER.get(), pos, state, ModRecipeTypes.ASSEMBLER.get(), INPUTS, POWER_PER_TICK);
    }

    @Override
    protected int amplifierSlots() { return 2; }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new AssemblerMenu(id, playerInv, worldPosition, inventory, containerData);
    }
}
