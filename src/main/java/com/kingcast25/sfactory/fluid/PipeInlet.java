package com.kingcast25.sfactory.fluid;

import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** One side of a pipe, for machines and pipes of other mods that push fluid. It goes straight on to whatever the line leads to. */
public record PipeInlet(PipeBlockEntity pipe, Direction side) implements ResourceHandler<FluidResource> {

    @Override
    public int size() { return 1; }

    @Override
    public FluidResource getResource(int index) { return FluidResource.EMPTY; }

    @Override
    public long getAmountAsLong(int index) { return 0; }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) { return pipe.flowPerMinute() * 1000L; }

    @Override
    public boolean isValid(int index, FluidResource resource) { return true; }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return PipeNetworks.push(pipe, side, resource, amount, transaction);
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
}
