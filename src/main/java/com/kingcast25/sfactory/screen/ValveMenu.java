package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.ValveBlockEntity;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** No items, only the flow limit. The buttons are numbered as in {@link #STEPS}. */
public class ValveMenu extends AbstractContainerMenu {

    public static final int[] STEPS = {-60, -10, -1, 1, 10, 60};

    /** Instead of the limit, while redstone closes it. */
    public static final int CLOSED = -1;

    private final @Nullable ValveBlockEntity valve;
    private final DataSlot limit;

    /** Client side. */
    public ValveMenu(int id, Inventory playerInv) {
        this(id, (ValveBlockEntity) null);
    }

    /** Server side. */
    public ValveMenu(int id, @Nullable ValveBlockEntity valve) {
        super(ModMenuTypes.VALVE_MENU.get(), id);
        this.valve = valve;
        this.limit = addDataSlot(valve == null ? DataSlot.standalone() : new DataSlot() {
            @Override public int get() { return valve.isClosed() ? CLOSED : valve.limit(); }
            @Override public void set(int value) { valve.setLimit(value); }
        });
    }

    public int limit() { return limit.get(); }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (valve == null || button < 0 || button >= STEPS.length) return false;
        valve.setLimit(valve.limit() + STEPS[button]);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) { return valve == null || AbstractMachineMenu.isInReach(player, valve.getBlockPos()); }
}
