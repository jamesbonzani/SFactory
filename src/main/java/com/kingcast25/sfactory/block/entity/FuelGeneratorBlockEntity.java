package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModDataMaps;
import com.kingcast25.sfactory.screen.FluidExtractorMenu;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractGeneratorBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * Makes power from any fluid in the {@link ModDataMaps#GENERATOR_FUEL} data map, which also says how fast it burns.
 */
public class FuelGeneratorBlockEntity extends AbstractGeneratorBE {

    public static final int FE_PER_TICK = 1_250;
    public static final int TANK = 4_000;
    private static final int MAX_ENERGY = 30_000;

    public final FluidStacksResourceHandler fluidCap = new FluidStacksResourceHandler(1, TANK) {
        @Override public boolean isValid(int index, FluidResource resource) { return bucketsPerMinute(resource) != null; }
        @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };

    /** Parts of a millibucket that were burned but not yet taken from the tank. */
    private float owed;

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> fluidCap.getAmountAsInt(0);
                case 1 -> TANK;
                case 2 -> energyCap.getAmountAsInt();
                case 3 -> energyCap.getCapacityAsInt();
                case 4 -> {
                    Float rate = bucketsPerMinute(fluidCap.getResource(0));
                    yield rate == null ? 0 : Math.round(rate * 10); // in tenths, for the screen
                }
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {} // the client menu keeps its own copy
        @Override public int getCount() { return 5; }
    };

    public FuelGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUEL_GENERATOR.get(), pos, state, 0, FE_PER_TICK, MAX_ENERGY);
    }

    private static @Nullable Float bucketsPerMinute(FluidResource fluid) {
        return fluid.isEmpty() ? null : fluid.typeHolder().getData(ModDataMaps.GENERATOR_FUEL);
    }

    @Override
    public FluidStacksResourceHandler tank(boolean output) { return output ? null : fluidCap; }

    @Override
    protected Running.Stop lacking() { return Running.Stop.FUEL; }

    @Override
    protected boolean burn() {
        FluidResource fluid = fluidCap.getResource(0);
        Float rate = bucketsPerMinute(fluid);
        if (rate == null || !hasRoom()) return false;
        float needed = owed + rate * 1000 / 1200;
        int take = (int) needed, left = fluidCap.getAmountAsInt(0) - take;
        if (left < 0) return false;
        owed = needed - take;
        fuel = Overview.Flow.of(fluid.toStack(1), -rate * 1000);
        fluidCap.set(0, left == 0 ? FluidResource.EMPTY : fluid, left);
        makePower();
        return true;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new FluidExtractorMenu(id, playerInv, worldPosition, containerData);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("fluid", FluidStack.OPTIONAL_CODEC, fluidCap.getResource(0).toStack(fluidCap.getAmountAsInt(0)));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        FluidStack fluid = input.read("fluid", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY);
        fluidCap.set(0, FluidResource.of(fluid), fluid.getAmount());
    }
}
