package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.DronePortBlockEntity;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** To send on the left, received on the right, the drone between them; the route beside it, each stop with a filter slot. */
public class DronePortMenu extends AbstractContainerMenu {

    private static final int SLOTS = DronePortBlockEntity.DRONE + 1, INVENTORY_END = SLOTS + 36;
    /** Where the route is, right of the main panel. */
    public static final int ROUTE_X = 186, ROUTE_Y = 18, ROW = 22;
    /** Button ids: 0 to 3 pick the next port for that stop, this one the next wait, the 4 after it what each stop does. */
    public static final int WAIT_BUTTON = DronePortBlockEntity.STOPS, ACTION_BUTTON = WAIT_BUTTON + 1;

    public final ContainerData data;
    private final Container port;
    private final BlockPos pos;
    /** The linked port, or "" if there is none, as it was when the menu opened. */
    public final String partner;
    /** The ports that can be stops, as they were when the menu opened. */
    public final List<BlockPos> ports;
    /** What to call each of them: its name or where it is. Only known to the client. */
    private final List<String> labels;
    private final @Nullable DronePortBlockEntity owner;

    public DronePortMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, new SimpleContainer(SLOTS), BlockPos.ZERO, new SimpleContainerData(4 + 2 * DronePortBlockEntity.STOPS), buf.readUtf(),
                net.minecraft.network.codec.ByteBufCodecs.<io.netty.buffer.ByteBuf, BlockPos>list().apply(BlockPos.STREAM_CODEC).decode(buf),
                net.minecraft.network.codec.ByteBufCodecs.<io.netty.buffer.ByteBuf, String>list().apply(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8).decode(buf), null);
    }

    public DronePortMenu(int id, Inventory playerInv, Container port, BlockPos pos, ContainerData data, String partner, List<BlockPos> ports,
                         List<String> labels, @Nullable DronePortBlockEntity owner) {
        super(ModMenuTypes.DRONE_PORT_MENU.get(), id);
        this.port = port;
        this.pos = pos;
        this.data = data;
        this.partner = partner;
        this.ports = ports;
        this.labels = labels;
        this.owner = owner;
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
        Container filters = owner != null ? owner.filters : new SimpleContainer(DronePortBlockEntity.STOPS);
        for (int i = 0; i < DronePortBlockEntity.STOPS; i++) {
            addSlot(new Slot(filters, i, ROUTE_X + 6, ROUTE_Y + i * ROW) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
                @Override public boolean mayPickup(Player player) { return false; }
            });
        }
        addDataSlots(data);
    }

    public int phase() { return data.get(0); }

    public int progress() { return data.get(1); }

    public int problem() { return data.get(2); }

    /** The port of stop {@code i}, or null if it has none. */
    public @Nullable BlockPos stop(int i) {
        int at = data.get(3 + i);
        return at > 0 && at <= ports.size() ? ports.get(at - 1) : null;
    }

    /** The name of stop {@code i}, or where it is; null if it has none. */
    public @Nullable String label(int i) {
        int at = data.get(3 + i);
        return at > 0 && at <= labels.size() ? labels.get(at - 1) : null;
    }

    /** Seconds, or {@link DronePortBlockEntity#FULL}. */
    public int waitSeconds() { return DronePortBlockEntity.WAITS[data.get(3 + DronePortBlockEntity.STOPS)]; }

    /** What stop {@code i} does: {@link DronePortBlockEntity#BOTH}, {@code DROP} or {@code PICK_UP}. */
    public int action(int i) { return data.get(4 + DronePortBlockEntity.STOPS + i); }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (owner == null) return false;
        if (id < DronePortBlockEntity.STOPS) owner.nextStop(id, ports);
        else if (id == WAIT_BUTTON) owner.nextWait();
        else if (id >= ACTION_BUTTON && id < ACTION_BUTTON + DronePortBlockEntity.STOPS) owner.nextAction(id - ACTION_BUTTON);
        else return false;
        return true;
    }

    /** Clicking a filter copies the held item into it, as in the Filter Splitter. */
    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        if (slot < INVENTORY_END) super.clicked(slot, button, input, player);
        else if (input == ContainerInput.PICKUP || input == ContainerInput.QUICK_MOVE) slots.get(slot).container.setItem(slots.get(slot).getContainerSlot(), getCarried().copyWithCount(1));
    }

    /** Shift-click: from the port to the inventory, a drone onto its slot, anything else into the slots to send. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        if (stack.isEmpty() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack before = stack.copy();
        if (index >= INVENTORY_END) return ItemStack.EMPTY;
        boolean moved = index < SLOTS ? moveItemStackTo(stack, SLOTS, INVENTORY_END, true)
                : slots.get(SLOTS - 1).mayPlace(stack) ? moveItemStackTo(stack, SLOTS - 1, SLOTS, false)
                : moveItemStackTo(stack, 0, DronePortBlockEntity.CARGO, false);
        if (!moved) return ItemStack.EMPTY;
        slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) { return port.stillValid(player) && AbstractMachineMenu.isInReach(player, pos); }
}
