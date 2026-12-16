package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.DronePortBlockEntity;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** To send on the left, received on the right, the drone between them. */
public class DronePortMenu extends AbstractContainerMenu {

    private static final int SLOTS = DronePortBlockEntity.DRONE + 1;

    public final ContainerData data;
    private final Container port;
    private final BlockPos pos;
    /** The linked port, or "" if there is none, as it was when the menu opened. */
    public final String partner;

    public DronePortMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, new SimpleContainer(SLOTS), BlockPos.ZERO, new SimpleContainerData(3), buf.readUtf());
    }

    public DronePortMenu(int id, Inventory playerInv, Container port, BlockPos pos, ContainerData data, String partner) {
        super(ModMenuTypes.DRONE_PORT_MENU.get(), id);
        this.port = port;
        this.pos = pos;
        this.data = data;
        this.partner = partner;
        for (int i = 0; i < DronePortBlockEntity.CARGO; i++) {
            addSlot(new Slot(port, i, 8 + i % 3 * 18, 17 + i / 3 * 18));
        }
        for (int i = 0; i < DronePortBlockEntity.CARGO; i++) {
            addSlot(new Slot(port, DronePortBlockEntity.RECEIVED + i, 116 + i % 3 * 18, 17 + i / 3 * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
            });
        }
        addSlot(new Slot(port, DronePortBlockEntity.DRONE, 80, 17) {
            @Override public boolean mayPlace(ItemStack stack) { return port.canPlaceItem(DronePortBlockEntity.DRONE, stack); }
            @Override public boolean mayPickup(Player player) { return phase() == DronePortBlockEntity.HOME; }
            @Override public int getMaxStackSize() { return 1; }
        });
        addStandardInventorySlots(playerInv, 8, 84);
        addDataSlots(data);
    }

    public int phase() { return data.get(0); }

    public int progress() { return data.get(1); }

    public int problem() { return data.get(2); }

    /** Shift-click: from the port to the inventory, a drone onto its slot, anything else into the slots to send. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        if (stack.isEmpty() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack before = stack.copy();
        boolean moved = index < SLOTS ? moveItemStackTo(stack, SLOTS, slots.size(), true)
                : slots.get(SLOTS - 1).mayPlace(stack) ? moveItemStackTo(stack, SLOTS - 1, SLOTS, false)
                : moveItemStackTo(stack, 0, DronePortBlockEntity.CARGO, false);
        if (!moved) return ItemStack.EMPTY;
        slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) { return port.stillValid(player) && AbstractMachineMenu.isInReach(player, pos); }
}
