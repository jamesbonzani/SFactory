package com.kingcast25.sfactory.block.entity.multiblock;

import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import com.kingcast25.sfactory.block.entity.Monitored;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.multiblock.GeneratorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

/** A building that burns something to make power. It stops while nothing uses the power. */
public abstract class AbstractGeneratorBE extends MultiblockBE implements Monitored {

    private final int powerPerTick;
    /** Whether it made power in this tick. The fire also burns while nothing needs any. */
    private boolean made;
    /** What it burned last. */
    protected Overview.@Nullable Flow fuel;

    public final SimpleEnergyHandler energyCap;

    protected AbstractGeneratorBE(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots, int powerPerTick, int maxEnergy) {
        super(type, pos, state, slots);
        this.powerPerTick = powerPerTick;
        energyCap = new SimpleEnergyHandler(maxEnergy, 0, maxEnergy) {
            @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
        };
    }

    @Override
    public SimpleEnergyHandler energy() { return energyCap; }

    @Override
    protected boolean accepts(int slot, ItemStack stack) { return false; }

    protected boolean hasRoom() { return energyCap.getAmountAsInt() + Config.powerMade(powerPerTick) <= energyCap.getCapacityAsInt(); }

    protected void makePower() {
        made = true;
        energyCap.set(energyCap.getAmountAsInt() + Config.powerMade(powerPerTick));
    }

    /** What it has too little of, or null. */
    protected abstract Running.@Nullable Stop lacking();

    @Override
    public int mostPower() { return -Config.powerMade(powerPerTick); }

    @Override
    public List<Overview.Flow> flows() { return fuel == null ? List.of() : List.of(fuel); }

    @Override
    protected int measure() {
        FluidStacksResourceHandler tank = tank(false);
        if (inventory.getContainerSize() == 0) return strength((double) tank.getAmountAsInt(0) / tank.getCapacityAsInt(0, FluidResource.EMPTY));
        ItemStack fuel = inventory.getItem(0);
        return strength((double) fuel.getCount() / fuel.getMaxStackSize());
    }

    /** Burns for a tick if it can, and returns whether the fire is on. */
    protected abstract boolean burn();

    @Override
    protected void tick(BlockState state) {
        if (!formed) { // a single block from before generators had frames: hand it back
            formed = true;
            disassemble(level);
            return;
        }
        made = false;
        boolean fire = !isStopped() && burn();
        Running.Stop stop = made ? null : isStopped() ? Running.Stop.REDSTONE : !hasRoom() ? Running.Stop.NOT_NEEDED : lacking();
        running.tick(level, worldPosition, state, fire, stop == null ? 100 : 0, stop);
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }
}
