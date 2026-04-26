package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.fluid.FluidPipeNetwork;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.screen.FluidExtractorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Fluid Extractor Block Entity.
 * Consumes 20 FE/t and extracts 100 mB/t of water when ≥2 adjacent water source blocks exist.
 * Distributes water through the pipe network to any adjacent fluid handler.
 */
public class FluidExtractorBlockEntity extends BlockEntity implements MenuProvider {

    public static final int FE_PER_TICK    = 20;
    public static final int WATER_PER_TICK = 100;
    public static final int MAX_WATER      = 1_000;
    public static final int MAX_FE         = 2_000;
    public static final int MAX_FE_RECEIVE = 2_000;

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_FE, MAX_FE_RECEIVE, 0) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    public final FluidStacksResourceHandler fluidCap = new FluidStacksResourceHandler(1, MAX_WATER) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.getFluid() == Fluids.WATER;
        }
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };

    private int sourceCount = 0;
    private int scanTimer   = 0;
    private FluidPipeNetwork.ScanResult cachedNetwork = null;

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> fluidCap.getAmountAsInt(0);
                case 1 -> MAX_WATER;
                case 2 -> energyCap.getAmountAsInt();
                case 3 -> energyCap.getCapacityAsInt();
                case 4 -> sourceCount;
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {
            switch (i) {
                case 0 -> {
                    if (v <= 0) fluidCap.set(0, FluidResource.EMPTY, 0);
                    else fluidCap.set(0, FluidResource.of(Fluids.WATER), Math.min(v, MAX_WATER));
                }
                case 2 -> energyCap.set(v);
                case 4 -> sourceCount = v;
            }
        }
        @Override public int getCount() { return 5; }
    };

    public FluidExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_EXTRACTOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FluidExtractorBlockEntity be) {
        boolean changed = false;

        // Pull FE from adjacent energy sources (poles, generators)
        for (Direction dir : Direction.values()) {
            if (be.energyCap.getAmountAsInt() >= MAX_FE) break;
            EnergyHandler src = level.getCapability(
                    Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite());
            if (src == null) continue;
            try (Transaction tx = Transaction.openRoot()) {
                if (EnergyHandlerUtil.move(src, be.energyCap, MAX_FE_RECEIVE, tx) > 0) {
                    tx.commit();
                    changed = true;
                }
            }
        }

        // Re-scan network every 20 ticks
        be.scanTimer++;
        if (be.scanTimer >= 20) {
            be.scanTimer = 0;
            be.cachedNetwork = FluidPipeNetwork.scan(level, pos);
        }

        // Count adjacent water source blocks (require ≥2)
        be.sourceCount = 0;
        for (Direction dir : Direction.values()) {
            if (level.getFluidState(pos.relative(dir)).isSource()) {
                be.sourceCount++;
            }
        }

        // Extract water if enough energy and ≥2 source blocks
        if (be.energyCap.getAmountAsInt() >= FE_PER_TICK
                && be.sourceCount >= 2
                && be.fluidCap.getAmountAsInt(0) < MAX_WATER) {
            be.energyCap.set(be.energyCap.getAmountAsInt() - FE_PER_TICK);
            int currentWater = be.fluidCap.getAmountAsInt(0);
            int newWater = Math.min(currentWater + WATER_PER_TICK, MAX_WATER);
            if (newWater == 0) be.fluidCap.set(0, FluidResource.EMPTY, 0);
            else be.fluidCap.set(0, FluidResource.of(Fluids.WATER), newWater);
            changed = true;
        }

        // Push water to consumer fluid handlers in the network
        if (be.cachedNetwork != null && be.fluidCap.getAmountAsInt(0) > 0) {
            for (BlockPos consumerPos : be.cachedNetwork.consumers()) {
                if (be.fluidCap.getAmountAsInt(0) <= 0) break;
                // Try each side to find a fluid handler (null direction works for most impls)
                ResourceHandler<FluidResource> dest = null;
                for (Direction side : Direction.values()) {
                    ResourceHandler<FluidResource> h = level.getCapability(
                            Capabilities.Fluid.BLOCK, consumerPos, side);
                    if (h != null) { dest = h; break; }
                }
                if (dest == null) continue;
                try (Transaction tx = Transaction.openRoot()) {
                    int moved = ResourceHandlerUtil.move(be.fluidCap, dest,
                            fr -> fr.getFluid() == Fluids.WATER, WATER_PER_TICK, tx);
                    if (moved > 0) {
                        tx.commit();
                        changed = true;
                    }
                }
            }
        }

        if (changed) be.setChanged();
    }

    // -------------------------------------------------------------------------
    // MenuProvider
    // -------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return Component.translatable("menu.satisfactorycraft.fluid_extractor");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new FluidExtractorMenu(id, playerInv, this.worldPosition, this.containerData);
    }

    // -------------------------------------------------------------------------
    // NBT
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        output.putInt("water_amount", fluidCap.getAmountAsInt(0));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        int water = input.getIntOr("water_amount", 0);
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
