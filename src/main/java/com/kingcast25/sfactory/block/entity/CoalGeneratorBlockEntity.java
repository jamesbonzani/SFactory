package com.kingcast25.sfactory.block.entity;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.CoalGeneratorMenu;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractGeneratorBE;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Coal Generator Block Entity.
 * Burns coal fuel (much faster than a furnace) and consumes 45 buckets of water per minute to produce {@link #FE_PER_TICK}.
 */
public class CoalGeneratorBlockEntity extends AbstractGeneratorBE {

    public static final int FE_PER_TICK    = 375;
    /** How many times faster than a furnace it burns: 9 coal per minute. */
    private static final int BURN_SPEED    = 12;
    /** 45 buckets per minute are 37.5 mB per tick. */
    public static final int WATER_PER_2_TICKS = 75;
    private static final int MAX_ENERGY    = 10_000;
    private static final int MAX_WATER     = 1_000;

    /** Input-only fluid handler — accepts water, disallows extraction by external callers. */
    public final FluidStacksResourceHandler fluidCap = new FluidStacksResourceHandler(1, MAX_WATER) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.getFluid() == Fluids.WATER;
        }
        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return 0; // external extraction not allowed
        }
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };

    private int burnTime    = 0;
    private int maxBurnTime = 0;

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> burnTime;
                case 1 -> maxBurnTime;
                case 2 -> energyCap.getAmountAsInt();
                case 3 -> energyCap.getCapacityAsInt();
                case 4 -> fluidCap.getAmountAsInt(0);
                case 5 -> MAX_WATER;
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {
            switch (i) {
                case 0 -> burnTime    = v;
                case 1 -> maxBurnTime = v;
                case 2 -> energyCap.set(v);
                case 4 -> {
                    if (v <= 0) fluidCap.set(0, FluidResource.EMPTY, 0);
                    else fluidCap.set(0, FluidResource.of(Fluids.WATER), Math.min(v, MAX_WATER));
                }
            }
        }
        @Override public int getCount() { return 6; }
    };

    public CoalGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COAL_GENERATOR.get(), pos, state, 1, FE_PER_TICK, MAX_ENERGY);
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    /** Belts bring fuel only. */
    @Override
    protected boolean accepts(int slot, ItemStack stack) { return level instanceof ServerLevel server && FuelBurnTime.of(server, this, inventory, stack) > 0; }

    @Override
    public FluidStacksResourceHandler tank(boolean output) { return output ? null : fluidCap; }

    @Override
    protected Running.@Nullable Stop lacking() {
        return fluidCap.getAmountAsInt(0) < WATER_PER_2_TICKS ? Running.Stop.WATER : burnTime > 0 ? null : Running.Stop.FUEL;
    }

    @Override
    protected List<Overview.Flow> burned() {
        List<Overview.Flow> flows = new ArrayList<>(super.burned());
        flows.add(Overview.Flow.of(new FluidStack(Fluids.WATER, 1), -WATER_PER_2_TICKS * 600));
        return flows;
    }

    @Override
    protected boolean burn() {
        // The fire waits while there is too little water or nothing uses the power
        int water = fluidCap.getAmountAsInt(0);
        if (water < WATER_PER_2_TICKS || !hasRoom()) return burnTime > 0;
        if (burnTime > 0) {
            burnTime--;
            int left = water - (WATER_PER_2_TICKS + (int) (level.getGameTime() % 2)) / 2;
            fluidCap.set(0, left == 0 ? FluidResource.EMPTY : FluidResource.of(Fluids.WATER), left);
            makePower();
        } else {
            ItemStack fuel = inventory.getItem(0);
            int duration = FuelBurnTime.of((ServerLevel) level, this, inventory, fuel);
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
        return new CoalGeneratorMenu(id, playerInv, this.worldPosition, this.inventory, this.containerData);
    }

    // -------------------------------------------------------------------------
    // NBT
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("burn_time",    burnTime);
        output.putInt("max_burn",     maxBurnTime);
        output.putInt("water_amount", fluidCap.getAmountAsInt(0));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        burnTime    = input.getIntOr("burn_time", 0);
        maxBurnTime = input.getIntOr("max_burn",  0);
        int water   = input.getIntOr("water_amount", 0);
        if (water > 0) fluidCap.set(0, FluidResource.of(Fluids.WATER), Math.min(water, MAX_WATER));
        else fluidCap.set(0, FluidResource.EMPTY, 0);
    }

}
