package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.BreakerBlock;
import com.kingcast25.sfactory.block.BreakerBlock.Position;
import com.kingcast25.sfactory.block.entity.BreakerBlockEntity;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** No items, only the switch and its settings. */
public class BreakerMenu extends AbstractContainerMenu {

    public static final int LOWER = 0, RAISE = 1, SWITCH = 2, RESETS = 3;

    private final @Nullable BreakerBlockEntity breaker;
    private final ContainerData data;

    /** Client side. */
    public BreakerMenu(int id, Inventory playerInv) { this(id, (BreakerBlockEntity) null); }

    /** Server side. */
    public BreakerMenu(int id, @Nullable BreakerBlockEntity breaker) {
        super(ModMenuTypes.BREAKER_MENU.get(), id);
        this.breaker = breaker;
        this.data = breaker == null ? new SimpleContainerData(4) : new ContainerData() {
            @Override public int get(int i) {
                return switch (i) {
                    case 0 -> breaker.priority();
                    case 1 -> breaker.position().ordinal();
                    case 2 -> breaker.resets() ? 1 : 0;
                    default -> breaker.getBlockState().getValue(BreakerBlock.POWERED) ? 1 : 0;
                };
            }
            @Override public void set(int i, int value) {}
            @Override public int getCount() { return 4; }
        };
        addDataSlots(data);
    }

    public int priority() { return data.get(0); }

    public Position position() { return Position.values()[data.get(1)]; }

    public boolean resets() { return data.get(2) == 1; }

    /** Whether redstone holds it off. */
    public boolean isHeld() { return data.get(3) == 1; }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (breaker == null) return false;
        switch (button) {
            case LOWER -> breaker.setPriority(breaker.priority() - 1);
            case RAISE -> breaker.setPriority(breaker.priority() + 1);
            case RESETS -> breaker.setResets(!breaker.resets());
            case SWITCH -> {
                if (isHeld()) return false;
                breaker.set(breaker.isOpen() ? Position.ON : Position.OFF);
            }
            default -> { return false; }
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) { return breaker == null || AbstractMachineMenu.isInReach(player, breaker.getBlockPos()); }
}
