package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.PowerStorageMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A battery for a line of poles. Nothing moves power in or out by itself: the poles it is wired to fill it with what
 * their generators could make beyond what the machines use, and empty it when the generators fall short
 * ({@link PowerPoleBlockEntity}'s {@code share()}). As in Satisfactory it charges at 100 MW at most and gives any amount.
 */
public class PowerStorageBlockEntity extends MultiblockBE {

    /** 100 MWh, at 5 FE/t to the MW. */
    public static final int CAPACITY = 36_000_000;
    /** 100 MW. */
    public static final int CHARGE_RATE = 500;

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(CAPACITY, 0, 0) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    /** What it took (positive) or gave in its last exchange, and when that was. */
    private int flow;
    private long flowAt = -1;

    /** Stored FE in two halves, because menus send 16 bits a value, and the flow. */
    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> energyCap.getAmountAsInt() & 0xFFFF;
                case 1 -> energyCap.getAmountAsInt() >>> 16;
                default -> flow();
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 3; }
    };

    public PowerStorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_STORAGE.get(), pos, state, 0);
    }

    /** The storage that this block is part of, or null. */
    public static @Nullable PowerStorageBlockEntity at(Level level, BlockPos pos) {
        Object be = level.getBlockEntity(pos);
        if (be instanceof MachineFrameBlockEntity frame) be = frame.getController();
        return be instanceof PowerStorageBlockEntity storage && storage.formed ? storage : null;
    }

    /** What it would take in a tick. */
    int takes() { return Math.min(CHARGE_RATE, CAPACITY - energyCap.getAmountAsInt()); }

    /** Gives up to {@code need} FE, or takes up to {@code -need}, and returns what it gave (negative for what it took). */
    long even(long need) {
        int stored = energyCap.getAmountAsInt();
        int change = (int) (need > 0 ? Math.min(need, stored) : -Math.min(Math.min(-need, CHARGE_RATE), CAPACITY - stored));
        energyCap.set(stored - change);
        long now = level.getGameTime();
        flow = flowAt == now ? flow - change : -change; // wired to two lines, it can be asked twice in a tick
        flowAt = now;
        return change;
    }

    /** FE per tick it takes in, negative for what it gives. */
    public int flow() { return level != null && level.getGameTime() - flowAt <= 1 ? flow : 0; }

    @Override
    public SimpleEnergyHandler energy() { return energyCap; }

    @Override
    protected boolean accepts(int slot, ItemStack stack) { return false; }

    @Override
    protected int measure() { return strength((double) energyCap.getAmountAsInt() / CAPACITY); }

    @Override
    protected void tick(BlockState state) {
        boolean busy = flow() != 0;
        running.tick(level, worldPosition, state, busy, busy ? 100 : 0, busy ? null : Running.Stop.NOT_NEEDED);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new PowerStorageMenu(id, playerInv, worldPosition, containerData);
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }
}
