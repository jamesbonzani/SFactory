package com.kingcast25.sfactory.block.entity.multiblock;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.kingcast25.sfactory.block.entity.Clock;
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

/**
 * A building that burns something to make power. It stops while nothing uses the power.
 * Its clock burns more or less often in a tick, so power and fuel change alike, as in Satisfactory.
 */
public abstract class AbstractGeneratorBE extends MultiblockBE implements Clock.Owner, Monitored {

    private final int powerPerTick;
    /** Whether it made power in this tick. The fire also burns while nothing needs any. */
    private boolean made;
    /** What it burned last. */
    protected Overview.@Nullable Flow fuel;
    /** Whether the fire was on after its last burn, for ticks in which a slow clock doesn't burn. */
    private boolean fire;
    private final Clock clock = new Clock(this::setChanged);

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
        store();
    }

    /** Keeps what one tick of burning made. There is room for it. */
    protected void store() { energyCap.set(energyCap.getAmountAsInt() + Config.powerMade(powerPerTick)); }

    /** What it has too little of, or null. */
    protected abstract Running.@Nullable Stop lacking();

    @Override
    public Clock clock() { return clock; }

    @Override
    protected void dropExtras() { clock.drop(level, worldPosition); }

    /** FE per tick while it burns, at its speed. */
    protected int made() { return (int) ((long) Config.powerMade(powerPerTick) * clock.speed() / Clock.NORMAL); }

    @Override
    public int mostPower() { return -made(); }

    @Override
    public List<Overview.Flow> flows() {
        return burned().stream().map(flow -> new Overview.Flow(flow.thing(), flow.perMinute() * clock.speed() / Clock.NORMAL)).toList();
    }

    /** What it burns per minute at normal speed. */
    protected List<Overview.Flow> burned() { return fuel == null ? List.of() : List.of(fuel); }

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
        clock.show(made());
        int burns = isStopped() ? 0 : clock.work(1);
        if (isStopped()) fire = false;
        for (int i = 0; i < burns; i++) fire = burn();
        Running.Stop stop = made || burns == 0 && fire ? null : isStopped() ? Running.Stop.REDSTONE : !hasRoom() ? Running.Stop.NOT_NEEDED : lacking();
        running.tick(level, worldPosition, state, fire, stop == null ? 100 : 0, stop);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        clock.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        clock.load(input);
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }
}
