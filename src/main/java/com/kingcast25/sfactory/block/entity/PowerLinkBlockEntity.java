package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.world.Links;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A low power pole. Power flows to whichever end has less, and a little of it is lost on the way. */
public class PowerLinkBlockEntity extends PowerPoleBlockEntity implements LinkEnd {

    public static final int MAX_WIRES = 8, FE_PER_TICK = 10_000;
    private static final double ARRIVES = 0.95;

    public PowerLinkBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.POWER_LINK.get(), pos, state); }

    @Override
    public int maxWires() { return MAX_WIRES; }

    @Override
    public void tick() {
        serverTick(level, worldPosition, getBlockState(), this);
        PowerLinkBlockEntity other = Links.partner((ServerLevel) level, worldPosition, PowerLinkBlockEntity.class);
        if (other == null) return;
        int here = energyCap.getAmountAsInt(), there = other.energyCap.getAmountAsInt(), sent = Math.min(FE_PER_TICK, (here - there) / 2);
        int arrives = (int) (sent * ARRIVES);
        if (arrives <= 0) return;
        energyCap.set(here - sent);
        other.energyCap.set(there + arrives);
    }

    @Override
    public @Nullable String problem() {
        return Links.partner((ServerLevel) level, worldPosition, PowerLinkBlockEntity.class) == null ? "the other end is not loaded" : null;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) Links.remove(server, pos);
    }
}
