package com.kingcast25.satisfactorycraft.screen;

import com.kingcast25.satisfactorycraft.block.entity.SmelterBlockEntity;
import com.kingcast25.satisfactorycraft.init.ModMenuTypes;
import com.kingcast25.satisfactorycraft.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SmelterMenu extends AbstractMachineMenu {

    private static final int SMELTER_SLOTS = 2;

    // Client constructor
    public SmelterMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos());
    }

    private SmelterMenu(int id, Inventory playerInv, BlockPos pos) {
        super(ModMenuTypes.SMELTER_MENU.get(), id, pos, resolveData(playerInv, pos));
        addSmelterSlots(resolveContainer(playerInv, pos));
        addPlayerSlots(playerInv);
        addDataSlots(data);
    }

    // Server constructor
    public SmelterMenu(int id, Inventory playerInv, BlockPos pos,
                       Container container, ContainerData containerData) {
        super(ModMenuTypes.SMELTER_MENU.get(), id, pos, containerData);
        addSmelterSlots(container);
        addPlayerSlots(playerInv);
        addDataSlots(containerData);
    }

    private static Container resolveContainer(Inventory playerInv, BlockPos pos) {
        Level level = playerInv.player.level();
        if (level.getBlockEntity(pos) instanceof SmelterBlockEntity smelter) return smelter.inventory;
        return new SimpleContainer(SMELTER_SLOTS);
    }

    private static ContainerData resolveData(Inventory playerInv, BlockPos pos) {
        Level level = playerInv.player.level();
        if (level.getBlockEntity(pos) instanceof SmelterBlockEntity smelter) return smelter.containerData;
        return new SimpleContainerData(2);
    }

    private void addSmelterSlots(Container container) {
        addSlot(new Slot(container, 0, 56, 35));
        addSlot(new Slot(container, 1, 116, 35) {
            @Override public boolean mayPlace(ItemStack s) { return false; }
        });
    }

    @Override
    protected int getMachineSlotCount() { return SMELTER_SLOTS; }
}
