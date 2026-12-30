package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.NuclearPowerPlantBlockEntity;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class NuclearPowerPlantMenu extends ClockedMenu {

    private static final int SLOTS = 2, PLAYER = 36;

    public final ContainerData data;
    private final BlockPos pos;

    public NuclearPowerPlantMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), new SimpleContainer(SLOTS), new SimpleContainerData(NuclearPowerPlantBlockEntity.DATA));
    }

    public NuclearPowerPlantMenu(int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data) {
        super(ModMenuTypes.NUCLEAR_POWER_PLANT_MENU.get(), id);
        this.pos = pos;
        this.data = data;
        addSlot(new Slot(container, 0, 56, 36) {
            @Override public boolean mayPlace(ItemStack stack) { return NuclearPowerPlantBlockEntity.isRod(stack); }
        });
        addSlot(new Slot(container, 1, 104, 36) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        addDataSlots(data);
        addClock(playerInv, pos);
    }

    public boolean makesSteam() { return data.get(6) != 0; }

    /** 0 switches between power and steam, all others set the speed. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != 0) return super.clickMenuButton(player, button);
        if (player.level().getBlockEntity(pos) instanceof NuclearPowerPlantBlockEntity plant && !player.level().isClientSide()) plant.toggleSteam();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || quickMoveShard(index)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        if (index < SLOTS ? !moveItemStackTo(stack, SLOTS, SLOTS + PLAYER, true) : !moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, pos); }
}
