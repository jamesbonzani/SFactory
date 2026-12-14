package com.kingcast25.sfactory.block.entity.multiblock;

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
public abstract class AbstractGeneratorBE extends MultiblockBE {

    private final int powerPerTick;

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

    protected void makePower() { energyCap.set(energyCap.getAmountAsInt() + Config.powerMade(powerPerTick)); }

    /** Burns for a tick if it can, and returns whether the fire is on. */
    protected abstract boolean burn();

    @Override
    protected void tick(BlockState state) {
        if (!formed) { // a single block from before generators had frames: hand it back
            formed = true;
            disassemble(level);
            return;
        }
        boolean lit = burn();
        if (lit != state.getValue(GeneratorBlock.LIT) && (lit || level.getGameTime() % 20 == 0)) {
            level.setBlock(worldPosition, state.setValue(GeneratorBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }
}
