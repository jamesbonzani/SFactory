package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.PumpBlock;
import com.kingcast25.sfactory.fluid.PipeNetworks;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

public class PumpBlockEntity extends PipeBlockEntity {

    private static final int MAX_ENERGY = 1_000;

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, MAX_ENERGY, 0) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    private boolean powered;

    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PUMP.get(), pos, state);
    }

    private PumpBlock block() { return (PumpBlock) getBlockState().getBlock(); }

    @Override
    public int lift() { return powered ? Config.lift(block().lift) : 0; }

    /** A pump only uses power while something flows through it. */
    @Override
    public void onFlow() {
        energyCap.set(Math.max(0, energyCap.getAmountAsInt() - Config.powerUse(block().powerPerTick) * PipeNetworks.INTERVAL));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PumpBlockEntity pump) {
        Transfer.pullEnergy(level, pos, pump.energyCap, MAX_ENERGY);
        boolean powered = pump.energyCap.getAmountAsInt() >= Config.powerUse(pump.block().powerPerTick) * PipeNetworks.INTERVAL;
        if (powered == pump.powered) return;
        pump.powered = powered;
        PipeNetworks.changed(pump);
    }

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
