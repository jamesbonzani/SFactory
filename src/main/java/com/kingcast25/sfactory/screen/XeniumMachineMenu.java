package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.XeniumMachineBlockEntity;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class XeniumMachineMenu extends ClockedMenu {

    public final ContainerData data;
    public final boolean duplicates;
    private final BlockPos pos;

    public XeniumMachineMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), buf.readBoolean(), new SimpleContainer(XeniumMachineBlockEntity.SLOTS), new SimpleContainerData(XeniumMachineBlockEntity.DATA_COUNT));
    }

    public XeniumMachineMenu(int id, Inventory playerInv, XeniumMachineBlockEntity be) {
        this(id, playerInv, be.getBlockPos(), be.duplicates(), be, be.containerData);
    }

    private XeniumMachineMenu(int id, Inventory playerInv, BlockPos pos, boolean duplicates, Container container, ContainerData data) {
        super(ModMenuTypes.XENIUM_MACHINE_MENU.get(), id);
        this.pos = pos;
        this.duplicates = duplicates;
        this.data = data;
        addSlot(new Slot(container, XeniumMachineBlockEntity.IN, 46, 34) {
            @Override public boolean mayPlace(ItemStack stack) { return container.canPlaceItem(getContainerSlot(), stack); }
            @Override public int getMaxStackSize() { return duplicates ? 1 : super.getMaxStackSize(); } // it stays, so one is enough
        });
        addSlot(new Slot(container, XeniumMachineBlockEntity.XENIUM, 15, 34) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(ModItems.XENIUM.get()); }
        });
        addSlot(new Slot(container, XeniumMachineBlockEntity.OUT, 112, 34) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addStandardInventorySlots(playerInv, 8, 84);
        addDataSlots(data);
        addClock(playerInv, pos);
    }

    private int get(int i) { return data.get(i) & 0xFFFF; }

    public int perXenium() { return duplicates ? XeniumMachineBlockEntity.DUPLICATOR_UNITS : XeniumMachineBlockEntity.INFUSER_UNITS; }

    /** What is left of the Xenium it took apart. */
    public int units() { return get(2) | get(3) << 16; }

    /** What one craft uses up, or 0 if there is nothing to do. */
    public int cost() { return get(4) | get(5) << 16; }

    public int makes() { return get(6); }

    public Item making() { return BuiltInRegistries.ITEM.byId(get(7)); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || quickMoveShard(index)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        int slots = XeniumMachineBlockEntity.SLOTS;
        if (!(index < slots ? moveItemStackTo(stack, slots, slots + Inventory.INVENTORY_SIZE, true) : moveItemStackTo(stack, 0, slots, false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, pos); }
}
