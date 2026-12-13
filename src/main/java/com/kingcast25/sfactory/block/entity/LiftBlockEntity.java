package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class LiftBlockEntity extends BeltBlockEntity {

    public LiftBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONVEYOR_LIFT.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LiftBlockEntity lift) {
        if (lift.items.isEmpty()) return;
        lift.advance(ConveyorBlock.Tier.MK3.speed);
        if (!level.isClientSide() && lift.handOff(lift::push)) lift.sync();
    }

    private boolean push() {
        BlockState state = getBlockState();
        if (LiftBlock.isExit(state)) {
            Direction facing = state.getValue(LiftBlock.FACING);
            return Transfer.pushItem(level, worldPosition.relative(facing), facing, items.getFirst().stack);
        }
        BeltBlockEntity next = next();
        if (next == null || !next.canAcceptItem()) return false;
        next.setItem(next.items.size(), items.getFirst().stack);
        return true;
    }

    @Override
    protected @Nullable BeltBlockEntity next() {
        BlockState state = getBlockState();
        if (!LiftBlock.isExit(state)) return beltAt(state.getValue(LiftBlock.UP) ? worldPosition.above() : worldPosition.below());
        Direction facing = state.getValue(LiftBlock.FACING);
        BeltBlockEntity belt = beltAt(worldPosition.relative(facing));
        return belt != null && belt.getInputFace() == facing.getOpposite() ? belt : null;
    }

    @Override
    public @Nullable Direction getInputFace() {
        BlockState state = getBlockState();
        return LiftBlock.isEntry(state) ? state.getValue(LiftBlock.FACING).getOpposite() : null;
    }
}
