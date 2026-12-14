package com.kingcast25.sfactory.block.entity;

import net.minecraft.network.chat.Component;
import java.util.List;
import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

public class SolarPanelBlockEntity extends BlockEntity implements Monitored {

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

    private final Running running = new Running();

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return -Config.powerMade(FE_PER_TICK); }

    @Override
    public List<Overview.Flow> flows() { return List.of(); }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    public static boolean hasSun(Level level, BlockPos pos) {
        return level.canSeeSky(pos.above())
                && level.isBrightOutside()
                && level.getBrightness(LightLayer.SKY, pos.above()) >= 15;
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, SolarPanelBlockEntity be) {
        boolean changed = false;

        // Generate only when sky is visible, it's bright outside, and sky brightness is full
        if (be.energyCap.getAmountAsInt() < MAX_ENERGY) {
            if (hasSun(level, pos)) {
                be.energyCap.set(Math.min(be.energyCap.getAmountAsInt() + Config.powerMade(FE_PER_TICK), MAX_ENERGY));
                changed = true;
            }
        }
        be.running.count(changed ? 100 : 0, changed ? null : be.energyCap.getAmountAsInt() < MAX_ENERGY ? Running.Stop.NO_SUN : Running.Stop.NOT_NEEDED);

        // Push FE to adjacent handlers (poles or machines)
        Transfer.pushEnergy(level, pos, be.energyCap);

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
