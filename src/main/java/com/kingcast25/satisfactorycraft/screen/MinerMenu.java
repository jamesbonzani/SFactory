package com.kingcast25.satisfactorycraft.screen;

import com.kingcast25.satisfactorycraft.screen.multiblock.AbstractMachineMenu;
import com.kingcast25.satisfactorycraft.block.entity.MinerBlockEntity;
import com.kingcast25.satisfactorycraft.init.ModMenuTypes;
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
import net.minecraft.world.level.Level;

public class MinerMenu extends AbstractContainerMenu {

    private static final int MINER_SLOTS = MinerBlockEntity.OUTPUT_SLOTS; // 8
    private static final int PLAYER_INV  = 27;
    private static final int HOTBAR      = 9;

    private static final int SLOT_COL_START = 52;
    private static final int SLOT_ROW1_Y    = 22;
    private static final int SLOT_ROW2_Y    = 40;

    public final ContainerData data;
    private final BlockPos blockPos;

    // -------------------------------------------------------------------------
    // Client constructor — receives BlockPos from the server packet
    // -------------------------------------------------------------------------
    public MinerMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos());
    }

    private MinerMenu(int id, Inventory playerInv, BlockPos pos) {
        super(ModMenuTypes.MINER_MENU.get(), id);
        this.blockPos = pos;
        Level level = playerInv.player.level();
        MinerBlockEntity be = (MinerBlockEntity) level.getBlockEntity(pos);

        Container container;
        ContainerData containerData;
        if (be != null) {
            container     = be.inventory;
            containerData = be.containerData;
        } else {
            container     = new SimpleContainer(MINER_SLOTS);
            containerData = new SimpleContainerData(2);
        }
        this.data = containerData;
        addMinerSlots(container);
        addPlayerSlots(playerInv);
        addDataSlots(containerData);
    }

    // -------------------------------------------------------------------------
    // Server constructor — called from MinerBlockEntity.createMenu
    // -------------------------------------------------------------------------
    public MinerMenu(int id, Inventory playerInv, BlockPos pos,
                     Container container, ContainerData containerData) {
        super(ModMenuTypes.MINER_MENU.get(), id);
        this.blockPos = pos;
        this.data = containerData;
        addMinerSlots(container);
        addPlayerSlots(playerInv);
        addDataSlots(containerData);
    }

    // -------------------------------------------------------------------------
    // Slot layout
    // -------------------------------------------------------------------------

    private void addMinerSlots(Container container) {
        for (int col = 0; col < 4; col++) {
            final int c = col;
            addSlot(new Slot(container, c, SLOT_COL_START + c * 18, SLOT_ROW1_Y) {
                @Override public boolean mayPlace(ItemStack s) { return false; }
            });
            addSlot(new Slot(container, 4 + c, SLOT_COL_START + c * 18, SLOT_ROW2_Y) {
                @Override public boolean mayPlace(ItemStack s) { return false; }
            });
        }
    }

    private void addPlayerSlots(Inventory playerInv) {
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
    }

    // -------------------------------------------------------------------------
    // Shift-click: miner output → player only
    // -------------------------------------------------------------------------

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack     = slot.getItem();
        ItemStack stackCopy = stack.copy();

        if (index < MINER_SLOTS) {
            if (!this.moveItemStackTo(stack, MINER_SLOTS, MINER_SLOTS + PLAYER_INV + HOTBAR, true))
                return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY; // can't insert into miner
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();

        return stackCopy;
    }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, blockPos); }

    public int getProgress()      { return data.get(0); }
    public int getMaxProgress()   { return data.get(1); }
    public int getEnergyStored()  { return data.get(2); }
    public int getEnergyCapacity(){ return data.get(3); }
}
