package com.kingcast25.satisfactorycraft.screen;

import com.kingcast25.satisfactorycraft.screen.multiblock.AbstractMachineScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ConstructorScreen extends AbstractMachineScreen<ConstructorMenu> {

    private static final int COL_ARROW_FILL = 0xFF0055CC;

    public ConstructorScreen(ConstructorMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
    }

    @Override
    protected int getArrowFillColor() { return COL_ARROW_FILL; }

    @Override
    protected boolean hasRecipePicker() { return true; }
}
