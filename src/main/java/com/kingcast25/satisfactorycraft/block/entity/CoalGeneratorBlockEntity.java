package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.block.CoalGeneratorBlock;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.screen.CoalGeneratorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Coal Generator Block Entity.
 * Burns coal fuel (vanilla burn values) and consumes 45 mB/t water to produce 75 FE/t.
 * Water is delivered by FluidExtractorBlockEntity through the pipe network.
 */
public class CoalGeneratorBlockEntity extends BlockEntity implements MenuProvider {

    public static final int FE_PER_TICK    = 75;
    public static final int WATER_PER_TICK = 45;
    private static final int MAX_ENERGY    = 10_000;
    private static final int MAX_EXTRACT   = 1_000;
    private static final int MAX_WATER     = 1_000;

    public final SimpleContainer inventory = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            CoalGeneratorBlockEntity.this.setChanged();
        }
    };

    /** Output-only energy handler — machines/poles pull from it. */
    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, 0, MAX_EXTRACT) {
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

        if (be.burnTime > 0) {
            be.burnTime--;
            // Only produce FE if we have enough water
            int waterStored = be.fluidCap.getAmountAsInt(0);
            if (waterStored >= WATER_PER_TICK) {
                int newWater = waterStored - WATER_PER_TICK;
                if (newWater == 0) be.fluidCap.set(0, FluidResource.EMPTY, 0);
                else be.fluidCap.set(0, FluidResource.of(Fluids.WATER), newWater);
                be.energyCap.set(Math.min(be.energyCap.getAmountAsInt() + FE_PER_TICK, MAX_ENERGY));
            }
            changed = true;
        } else {
            // Try to ignite next fuel item
            ItemStack fuel = be.inventory.getItem(0);
            int duration = FuelBurnTime.of((ServerLevel) level, be, be.inventory, fuel);
            if (duration > 0 && be.fluidCap.getAmountAsInt(0) >= WATER_PER_TICK
                    && be.energyCap.getAmountAsInt() < MAX_ENERGY) {
                fuel.shrink(1);
                be.burnTime    = duration;
                be.maxBurnTime = duration;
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
        if (be.energyCap.getAmountAsInt() > 0) {
            for (Direction dir : Direction.values()) {
                EnergyHandler dest = level.getCapability(
                        Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite());
                if (dest == null) continue;
                try (Transaction tx = Transaction.openRoot()) {
                    if (EnergyHandlerUtil.move(be.energyCap, dest, MAX_EXTRACT, tx) > 0) {
                        tx.commit();
                        changed = true;
                    }
                }
            }
        }

        if (changed) {
            be.setChanged();
            level.sendBlockUpdated(pos, state, level.getBlockState(pos), Block.UPDATE_CLIENTS);
        }
    }

    // -------------------------------------------------------------------------
    // MenuProvider
    // -------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return Component.translatable("menu.satisfactorycraft.coal_generator");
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

    // -------------------------------------------------------------------------
    // Client sync
    // -------------------------------------------------------------------------

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        loadAdditional(input);
    }
}
