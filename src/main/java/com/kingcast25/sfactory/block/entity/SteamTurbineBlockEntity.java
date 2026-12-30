package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractGeneratorBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModFluids;
import com.kingcast25.sfactory.screen.FluidExtractorMenu;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.List;

/** Makes three times the power of the two plants whose steam it takes, and gives most of their water back. What nothing takes of that is lost, so it never blocks. */
public class SteamTurbineBlockEntity extends AbstractGeneratorBE {

    public static final int FE_PER_TICK = 75_000;
    /** The steam of two plants, and 80% of it as water. */
    public static final int STEAM_PER_TICK = 2 * NuclearPowerPlantBlockEntity.WATER_PER_TICK, WATER_PER_TICK = STEAM_PER_TICK * 4 / 5;
    /** In the menu, power is in these, because numbers are sent as 16 bits. */
    public static final int POWER_UNIT = 100;
    private static final int TANK = 8_000;

    /** Takes steam in and gives nothing back. */
    public final FluidStacksResourceHandler steamCap = new FluidStacksResourceHandler(1, TANK) {
        @Override public boolean isValid(int index, FluidResource resource) { return resource.getFluid() == ModFluids.STEAM.get(); }
        @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };
    public final FluidStacksResourceHandler waterCap = outlet(TANK, this::setChanged);

    /** A tank that only its machine fills. */
    static FluidStacksResourceHandler outlet(int capacity, Runnable changed) {
        return new FluidStacksResourceHandler(1, capacity) {
            @Override public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
            @Override protected void onContentsChanged(int index, FluidStack previousContents) { changed.run(); }
        };
    }

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> steamCap.getAmountAsInt(0);
                case 1 -> TANK;
                case 2 -> energyCap.getAmountAsInt() / POWER_UNIT;
                case 3 -> energyCap.getCapacityAsInt() / POWER_UNIT;
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 5; }
    };

    public SteamTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_TURBINE.get(), pos, state, 0, FE_PER_TICK, 600_000);
    }

    @Override
    public FluidStacksResourceHandler tank(boolean output) { return output ? waterCap : steamCap; }

    @Override
    protected Running.Stop lacking() { return Running.Stop.FLUID; }

    @Override
    protected List<Overview.Flow> burned() {
        return List.of(Overview.Flow.of(new FluidStack(ModFluids.STEAM.get(), 1), -STEAM_PER_TICK * 1200), Overview.Flow.of(new FluidStack(Fluids.WATER, 1), WATER_PER_TICK * 1200));
    }

    @Override
    protected boolean burn() {
        int left = steamCap.getAmountAsInt(0) - STEAM_PER_TICK;
        if (left < 0 || !hasRoom()) return false;
        steamCap.set(0, left == 0 ? FluidResource.EMPTY : steamCap.getResource(0), left);
        waterCap.set(0, FluidResource.of(Fluids.WATER), Math.min(TANK, waterCap.getAmountAsInt(0) + WATER_PER_TICK));
        makePower();
        return true;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) { return new FluidExtractorMenu(id, playerInv, worldPosition, containerData); }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("steam_amount", steamCap.getAmountAsInt(0));
        output.putInt("water_amount", waterCap.getAmountAsInt(0));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int steam = Math.min(input.getIntOr("steam_amount", 0), TANK), water = Math.min(input.getIntOr("water_amount", 0), TANK);
        steamCap.set(0, steam > 0 ? FluidResource.of(ModFluids.STEAM.get()) : FluidResource.EMPTY, steam);
        waterCap.set(0, water > 0 ? FluidResource.of(Fluids.WATER) : FluidResource.EMPTY, water);
    }
}
