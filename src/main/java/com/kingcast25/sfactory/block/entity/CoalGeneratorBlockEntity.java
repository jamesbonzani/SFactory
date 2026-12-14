package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import net.minecraft.world.Containers;
import com.kingcast25.sfactory.block.CoalGeneratorBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.CoalGeneratorMenu;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Coal Generator Block Entity.
 * Burns coal fuel (much faster than a furnace) and consumes 45 buckets of water per minute to produce {@link #FE_PER_TICK}.
 */
public class CoalGeneratorBlockEntity extends BlockEntity implements MenuProvider {

    public static final int FE_PER_TICK    = 375;
    /** How many times faster than a furnace it burns: 9 coal per minute. */
    private static final int BURN_SPEED    = 12;
    /** 45 buckets per minute are 37.5 mB per tick. */
    public static final int WATER_PER_2_TICKS = 75;
    private static final int MAX_ENERGY    = 10_000;
    private static final int MAX_WATER     = 1_000;

    public final SimpleContainer inventory = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            CoalGeneratorBlockEntity.this.setChanged();
        }
    };

    /** Output-only energy handler — machines/poles pull from it. */
    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, 0, MAX_ENERGY) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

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
        super(ModBlockEntities.COAL_GENERATOR.get(), pos, state);
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, CoalGeneratorBlockEntity be) {
        boolean changed = false;
        boolean wasLit = state.getValue(CoalGeneratorBlock.LIT);

        int made = Config.powerMade(FE_PER_TICK);
        boolean room = be.energyCap.getAmountAsInt() + made <= MAX_ENERGY;
        if (be.burnTime > 0) {
            // The fire waits while there is too little water or nothing uses the power
            int waterStored = be.fluidCap.getAmountAsInt(0);
            if (room && waterStored >= WATER_PER_2_TICKS) {
                be.burnTime--;
                int newWater = waterStored - (WATER_PER_2_TICKS + (int) (level.getGameTime() % 2)) / 2;
                if (newWater == 0) be.fluidCap.set(0, FluidResource.EMPTY, 0);
                else be.fluidCap.set(0, FluidResource.of(Fluids.WATER), newWater);
                be.energyCap.set(be.energyCap.getAmountAsInt() + made);
                changed = true;
            }
        } else {
            // Try to ignite next fuel item
            ItemStack fuel = be.inventory.getItem(0);
            int duration = FuelBurnTime.of((ServerLevel) level, be, be.inventory, fuel);
            if (duration > 0 && be.fluidCap.getAmountAsInt(0) >= WATER_PER_2_TICKS && room) {
                fuel.shrink(1);
                be.burnTime = be.maxBurnTime = Math.max(1, duration / BURN_SPEED);
                changed = true;
            }
        }

        // Update LIT blockstate
        boolean isLit = be.burnTime > 0;
        if (isLit != wasLit) {
            level.setBlock(pos, state.setValue(CoalGeneratorBlock.LIT, isLit), Block.UPDATE_ALL);
            changed = true;
        }

        // Push FE to adjacent energy handlers (poles or machines)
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
        return Component.translatable("menu.sfactory.coal_generator");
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
        ContainerHelper.saveAllItems(output, inventory.getItems());
        energyCap.serialize(output);
        output.putInt("burn_time",    burnTime);
        output.putInt("max_burn",     maxBurnTime);
        output.putInt("water_amount", fluidCap.getAmountAsInt(0));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, inventory.getItems());
        energyCap.deserialize(input);
        burnTime    = input.getIntOr("burn_time", 0);
        maxBurnTime = input.getIntOr("max_burn",  0);
        int water   = input.getIntOr("water_amount", 0);
        if (water > 0) fluidCap.set(0, FluidResource.of(Fluids.WATER), Math.min(water, MAX_WATER));
        else fluidCap.set(0, FluidResource.EMPTY, 0);
    }

}
