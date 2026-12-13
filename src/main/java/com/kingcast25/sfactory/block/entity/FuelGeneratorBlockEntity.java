package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.FuelGeneratorBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModDataMaps;
import com.kingcast25.sfactory.screen.FluidExtractorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * Makes 250 FE per tick from any fluid in the {@link ModDataMaps#GENERATOR_FUEL} data map, which also says how fast it burns.
 * Stops burning while nothing uses the power.
 */
public class FuelGeneratorBlockEntity extends BlockEntity implements MenuProvider {

    public static final int FE_PER_TICK = 250;
    public static final int TANK = 4_000;
    private static final int MAX_ENERGY = 20_000, MAX_EXTRACT = 1_000;

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, 0, MAX_EXTRACT) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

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
        super(ModBlockEntities.FUEL_GENERATOR.get(), pos, state);
    }

    private static @Nullable Float bucketsPerMinute(FluidResource fluid) {
        return fluid.isEmpty() ? null : fluid.typeHolder().getData(ModDataMaps.GENERATOR_FUEL);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FuelGeneratorBlockEntity be) {
        boolean lit = be.burn();
        if (lit != state.getValue(FuelGeneratorBlock.LIT) && (lit || level.getGameTime() % 20 == 0)) {
            level.setBlock(pos, state.setValue(FuelGeneratorBlock.LIT, lit), Block.UPDATE_ALL);
        }
        Transfer.pushEnergy(level, pos, be.energyCap, MAX_EXTRACT);
    }

    private boolean burn() {
        FluidResource fluid = fluidCap.getResource(0);
        Float rate = bucketsPerMinute(fluid);
        int made = Config.powerMade(FE_PER_TICK);
        if (rate == null || energyCap.getAmountAsInt() + made > MAX_ENERGY) return false;
        float needed = owed + rate * 1000 / 1200;
        int take = (int) needed, left = fluidCap.getAmountAsInt(0) - take;
        if (left < 0) return false;
        owed = needed - take;
        fluidCap.set(0, left == 0 ? FluidResource.EMPTY : fluid, left);
        energyCap.set(energyCap.getAmountAsInt() + made);
        return true;
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new FluidExtractorMenu(id, playerInv, worldPosition, containerData);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        output.store("fluid", FluidStack.OPTIONAL_CODEC, fluidCap.getResource(0).toStack(fluidCap.getAmountAsInt(0)));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        FluidStack fluid = input.read("fluid", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY);
        fluidCap.set(0, FluidResource.of(fluid), fluid.getAmount());
    }
}
