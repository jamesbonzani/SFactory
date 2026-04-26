package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class SolarPanelBlockEntity extends BlockEntity {

    public static final int FE_PER_TICK  = 40;
    private static final int MAX_ENERGY  = 5_000;
    private static final int MAX_EXTRACT = 1_000;

    /** Exposed to capability system — output only (no external insert). */
    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, 0, MAX_EXTRACT) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL.get(), pos, state);
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, SolarPanelBlockEntity be) {
        boolean changed = false;

        // Generate only when sky is visible, it's bright outside, and sky brightness is full
        if (be.energyCap.getAmountAsInt() < MAX_ENERGY) {
            boolean canGenerate = level.canSeeSky(pos.above())
                    && level.isBrightOutside()
                    && level.getBrightness(LightLayer.SKY, pos.above()) >= 15;
            if (canGenerate) {
                be.energyCap.set(Math.min(be.energyCap.getAmountAsInt() + FE_PER_TICK, MAX_ENERGY));
                changed = true;
            }
        }

        // Push FE to adjacent handlers (poles or machines)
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

        if (changed) be.setChanged();
    }

    // -------------------------------------------------------------------------
    // NBT
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
    }
}
