package com.kingcast25.sfactory.block.entity;

import org.jetbrains.annotations.Nullable;
import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.BiomassBurnerMenu;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractGeneratorBE;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class BiomassBurnerBlockEntity extends AbstractGeneratorBE {

    public static final int FE_PER_TICK = 150;
    /** How many times faster than a furnace it burns; a bit more per fuel and the Coal Generator would not be worth it. */
    public static final int BURN_SPEED = 5;

    private static final int MAX_ENERGY   = 10_000;

    private int burnTime    = 0;
    private int maxBurnTime = 0;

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
        super(ModBlockEntities.BIOMASS_BURNER.get(), pos, state, 1, FE_PER_TICK, MAX_ENERGY);
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    /** Belts bring fuel only. */
    @Override
    protected boolean accepts(int slot, ItemStack stack) { return level instanceof ServerLevel server && FuelBurnTime.of(server, this, inventory, stack) > 0; }

    @Override
    protected Running.@Nullable Stop lacking() { return burnTime > 0 ? null : Running.Stop.FUEL; }

    @Override
    protected boolean burn() {
        if (!hasRoom()) return burnTime > 0; // the fire waits while nothing uses the power
        if (burnTime > 0) {
            burnTime--;
            makePower();
        } else {
            ItemStack fuel = inventory.getItem(0);
            int duration = FuelBurnTime.of((ServerLevel) level, this, inventory, fuel);
            if (fuel.is(ItemTags.LOGS)) duration *= 4; // as long as the four planks it would make
            if (duration <= 0) return false;
            burnTime = maxBurnTime = Math.max(1, duration / BURN_SPEED);
            this.fuel = Overview.Flow.of(fuel, -1200.0 / maxBurnTime);
            fuel.shrink(1);
            setChanged();
        }
        return burnTime > 0;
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
        output.putInt("burn_time", burnTime);
        output.putInt("max_burn",  maxBurnTime);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        burnTime    = input.getIntOr("burn_time", 0);
        maxBurnTime = input.getIntOr("max_burn",  0);
    }

}
