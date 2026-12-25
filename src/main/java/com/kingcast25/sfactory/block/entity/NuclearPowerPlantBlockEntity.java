package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractGeneratorBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.screen.NuclearPowerPlantMenu;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Burns Uranium Fuel Rods with a lot of water, and stops when nothing takes its Uranium Waste away. */
public class NuclearPowerPlantBlockEntity extends AbstractGeneratorBE {

    public static final int FE_PER_TICK = 12_500;
    /** Five minutes. */
    public static final int ROD_TICKS = 6_000;
    public static final int WASTE_PER_ROD = 10;
    /** 240 buckets per minute. */
    public static final int WATER_PER_TICK = 200;
    private static final int FUEL = 0, WASTE = 1;
    private static final int MAX_WATER = 4_000;

    /** Takes water in and gives nothing back. */
    public final FluidStacksResourceHandler fluidCap = new FluidStacksResourceHandler(1, MAX_WATER) {
        @Override public boolean isValid(int index, FluidResource resource) { return resource.getFluid() == Fluids.WATER; }
        @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };

    /** Ticks left of the rod inside. */
    private int burnTime;

    /** Numbers are sent as 16 bits, so the power in tens. */
    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> burnTime;
                case 1 -> energyCap.getAmountAsInt() / 10;
                case 2 -> energyCap.getCapacityAsInt() / 10;
                case 3 -> fluidCap.getAmountAsInt(0);
                default -> MAX_WATER;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 5; }
    };

    public NuclearPowerPlantBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NUCLEAR_POWER_PLANT.get(), pos, state, 2, FE_PER_TICK, 100_000);
    }

    @Override
    protected boolean accepts(int slot, ItemStack stack) { return slot == FUEL && stack.is(ModItems.URANIUM_FUEL_ROD.get()); }

    @Override
    public int outputSlot() { return WASTE; }

    @Override
    public @Nullable FluidStacksResourceHandler tank(boolean output) { return output ? null : fluidCap; }

    private boolean isFull() { return inventory.getItem(WASTE).getCount() >= inventory.getItem(WASTE).getMaxStackSize(); }

    @Override
    protected Running.@Nullable Stop lacking() {
        return isFull() ? Running.Stop.NO_ROOM : fluidCap.getAmountAsInt(0) < WATER_PER_TICK ? Running.Stop.WATER : burnTime > 0 ? null : Running.Stop.FUEL;
    }

    @Override
    protected List<Overview.Flow> burned() {
        double rods = 1200.0 / ROD_TICKS;
        return List.of(Overview.Flow.of(new ItemStack(ModItems.URANIUM_FUEL_ROD.get()), -rods), Overview.Flow.of(new ItemStack(ModItems.URANIUM_WASTE.get()), rods * WASTE_PER_ROD),
                Overview.Flow.of(new FluidStack(Fluids.WATER, 1), -WATER_PER_TICK * 1200));
    }

    @Override
    protected boolean burn() {
        // the reaction waits while there is too little water, no room for waste or nothing uses the power
        int water = fluidCap.getAmountAsInt(0);
        if (isFull() || water < WATER_PER_TICK || !hasRoom()) return burnTime > 0;
        if (burnTime == 0) {
            ItemStack rod = inventory.getItem(FUEL);
            if (!accepts(FUEL, rod)) return false;
            rod.shrink(1);
            burnTime = ROD_TICKS;
        }
        burnTime--;
        fluidCap.set(0, water == WATER_PER_TICK ? FluidResource.EMPTY : FluidResource.of(Fluids.WATER), water - WATER_PER_TICK);
        makePower();
        if (burnTime % (ROD_TICKS / WASTE_PER_ROD) == 0) {
            ItemStack waste = inventory.getItem(WASTE);
            if (waste.isEmpty()) inventory.setItem(WASTE, new ItemStack(ModItems.URANIUM_WASTE.get()));
            else waste.grow(1);
        }
        setChanged();
        return true;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new NuclearPowerPlantMenu(id, playerInv, worldPosition, inventory, containerData);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("burn_time", burnTime);
        output.putInt("water_amount", fluidCap.getAmountAsInt(0));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        burnTime = input.getIntOr("burn_time", 0);
        int water = Math.min(input.getIntOr("water_amount", 0), MAX_WATER);
        fluidCap.set(0, water > 0 ? FluidResource.of(Fluids.WATER) : FluidResource.EMPTY, water);
    }
}
