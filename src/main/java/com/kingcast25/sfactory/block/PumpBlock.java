package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import com.kingcast25.sfactory.block.entity.PumpBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Lets fluid rise {@link #lift} blocks above itself while it has power. Pumps don't add up: each one counts from its own height. */
public class PumpBlock extends InlinePipeBlock {

    public final int lift, powerPerTick;

    public PumpBlock(BlockBehaviour.Properties props, int flow, int lift, int powerPerTick) {
        super(props, flow);
        this.lift = lift;
        this.powerPerTick = powerPerTick;
    }

    @Override
    protected Component describe(PipeBlockEntity pipe) {
        return pipe.lift() > 0 ? super.describe(pipe) : Component.literal("No power, so this Pump doesn't lift anything");
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new PumpBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.PUMP.get(), PumpBlockEntity::serverTick);
    }
}
