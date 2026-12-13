package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.PackagerBlockEntity;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public class PackagerMenu extends ClockedMenu {

    private static final int SLOTS = 2;

    public final ContainerData data;
    private final BlockPos pos;

    public PackagerMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), new SimpleContainer(SLOTS), new SimpleContainerData(PackagerBlockEntity.DATA_COUNT));
    }

    public PackagerMenu(int id, Inventory playerInv, PackagerBlockEntity be) {
        this(id, playerInv, be.getBlockPos(), be, be.containerData);
    }

    private PackagerMenu(int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data) {
        super(ModMenuTypes.PACKAGER_MENU.get(), id);
        this.pos = pos;
        this.data = data;
        addSlot(new Slot(container, PackagerBlockEntity.IN, 46, 34) {
            @Override public boolean mayPlace(ItemStack stack) { return container.canPlaceItem(getContainerSlot(), stack); }
        });
        addSlot(new Slot(container, PackagerBlockEntity.OUT, 112, 34) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addStandardInventorySlots(playerInv, 8, 84);
        addDataSlots(data);
        addClock(playerInv, pos);
    }

    public FluidStack fluid() {
        return data.get(3) == 0 ? FluidStack.EMPTY : new FluidStack(BuiltInRegistries.FLUID.byId(data.get(2)), data.get(3));
    }

    public boolean emptying() { return data.get(4) != 0; }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || quickMoveShard(index)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        if (!(index < SLOTS ? moveItemStackTo(stack, SLOTS, SLOTS + Inventory.INVENTORY_SIZE, true) : moveItemStackTo(stack, 0, 1, false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, pos); }
}
