package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.PowerInterfaceBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A power pole for the one machine it sits on. Unlike a wire it uses the power of that side of the machine,
 * and machines can push power into it. Nothing else can, so all that comes in without a wire is from the machine.
 */
public class PowerInterfaceBlockEntity extends PowerPoleBlockEntity {

    private static final int MAX_WIRES = 4;

    public PowerInterfaceBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.POWER_INTERFACE.get(), pos, state); }

    @Override
    public int maxWires() { return MAX_WIRES; }

    private Direction facing() { return getBlockState().getValue(PowerInterfaceBlock.FACING); }

    private BlockPos machine() { return worldPosition.relative(facing()); }

    /** What the machine may use to give or take power. Without a side it is for wires. */
    public @Nullable EnergyHandler energy(@Nullable Direction side) { return side == null || side == facing() ? energyCap : null; }

    @Override
    protected void serveNeighbours() {
        BlockPos machine = machine();
        if (!level.isLoaded(machine) || level.getBlockState(machine).isAir() || level.getBlockEntity(machine) instanceof PowerPoleBlockEntity) return;
        EnergyHandler power = level.getCapability(Capabilities.Energy.BLOCK, machine, facing().getOpposite());
        if (power == null) power = level.getCapability(Capabilities.Energy.BLOCK, machine, null);
        // some generators only push, and not in every tick
        if (power != null || pushed != 0 || averagePower(machine) != 0) measure(machine, pushed);
        if (power != null) exchange(machine, power);
    }

    /** What the machine is doing, in one line. */
    public Component describe() {
        if (!meters.containsKey(machine())) return Component.literal("Put it on the side of a machine that takes or makes power");
        int power = averagePower(machine());
        return Component.empty().append(level.getBlockState(machine()).getBlock().getName())
                .append(power == 0 ? " makes and uses no power" : (power > 0 ? " makes " : " uses ") + Math.abs(power) + " FE/t");
    }
}
