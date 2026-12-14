package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/** Takes fluid at the back and gives what came from the other end at the front, with fresh lift like any machine. */
public class PipeLinkBlockEntity extends LinkBlockEntity<PipeLinkBlockEntity> {

    private static final int TANK = 4_000;

    private final FluidStacksResourceHandler in = new FluidStacksResourceHandler(1, TANK) {
        @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };
    private final FluidStacksResourceHandler out = new FluidStacksResourceHandler(1, TANK) {
        @Override public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };

    public PipeLinkBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.PIPE_LINK.get(), pos, state); }

    public @Nullable FluidStacksResourceHandler tank(@Nullable Direction side) {
        Direction front = getBlockState().getValue(LinkBlock.FACING);
        return side == front ? out : side == front.getOpposite() ? in : null;
    }

    @Override
    protected boolean hasSome() { return in.getAmountAsInt(0) > 0; }

    @Override
    protected boolean send(PipeLinkBlockEntity other) {
        FluidResource fluid = in.getResource(0);
        int there = other.out.getAmountAsInt(0), moved = Math.min(in.getAmountAsInt(0), TANK - there);
        if (moved == 0 || there > 0 && !other.out.getResource(0).equals(fluid)) return false;
        other.out.set(0, fluid, there + moved);
        int left = in.getAmountAsInt(0) - moved;
        in.set(0, left == 0 ? FluidResource.EMPTY : fluid, left);
        return true;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("in", FluidStack.OPTIONAL_CODEC, in.getResource(0).toStack(in.getAmountAsInt(0)));
        output.store("out", FluidStack.OPTIONAL_CODEC, out.getResource(0).toStack(out.getAmountAsInt(0)));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        FluidStack a = input.read("in", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY), b = input.read("out", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY);
        in.set(0, FluidResource.of(a), a.getAmount());
        out.set(0, FluidResource.of(b), b.getAmount());
    }
}
