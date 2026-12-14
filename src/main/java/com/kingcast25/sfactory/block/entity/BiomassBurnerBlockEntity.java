package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import net.minecraft.world.Containers;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.BiomassBurnerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

public class BiomassBurnerBlockEntity extends BlockEntity implements MenuProvider {

    public static final int FE_PER_TICK = 150;
    /** How many times faster than a furnace it burns; a bit more per fuel and the Coal Generator would not be worth it. */
    public static final int BURN_SPEED = 5;

    private static final int MAX_ENERGY   = 10_000;

    private int burnTime    = 0;
    private int maxBurnTime = 0;

    public final SimpleContainer inventory = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            BiomassBurnerBlockEntity.this.setChanged();
        }
    };

    /** Exposed to capability system — output only (no external insert). */
    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, 0, MAX_ENERGY) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> burnTime;
                case 1 -> maxBurnTime;
                case 2 -> energyCap.getAmountAsInt();
                case 3 -> energyCap.getCapacityAsInt();
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {
            switch (i) {
                case 0 -> burnTime    = v;
                case 1 -> maxBurnTime = v;
                case 2 -> energyCap.set(v);
            }
        }
        @Override public int getCount() { return 4; }
    };

    public BiomassBurnerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIOMASS_BURNER.get(), pos, state);
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, BiomassBurnerBlockEntity be) {
        boolean changed = false;

        // The fire waits while nothing uses the power
        int made = Config.powerMade(FE_PER_TICK);
        boolean room = be.energyCap.getAmountAsInt() + made <= MAX_ENERGY;
        if (be.burnTime > 0) {
            if (room) {
                be.burnTime--;
                be.energyCap.set(be.energyCap.getAmountAsInt() + made);
                changed = true;
            }
        } else {
            // Try to ignite next item
            ItemStack fuel = be.inventory.getItem(0);
            int duration = FuelBurnTime.of((ServerLevel) level, be, be.inventory, fuel);
            if (duration > 0 && room) {
                fuel.shrink(1);
                be.burnTime = be.maxBurnTime = Math.max(1, duration / BURN_SPEED);
                changed = true;
            }
        }

        // Push FE to adjacent IEnergyStorage (poles or machines)
        Transfer.pushEnergy(level, pos, be.energyCap);

        if (changed) be.setChanged();
    }

    /** Drop stored fuel when the block is broken. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null) Containers.dropContents(level, pos, inventory);
    }

    // -------------------------------------------------------------------------
    // MenuProvider
    // -------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return Component.translatable("menu.sfactory.biomass_burner");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new BiomassBurnerMenu(id, playerInv, this.worldPosition, this.inventory, this.containerData);
    }

    // -------------------------------------------------------------------------
    // NBT
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, inventory.getItems());
        energyCap.serialize(output);
        output.putInt("burn_time", burnTime);
        output.putInt("max_burn",  maxBurnTime);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, inventory.getItems());
        energyCap.deserialize(input);
        burnTime    = input.getIntOr("burn_time", 0);
        maxBurnTime = input.getIntOr("max_burn",  0);
    }

}
