package com.kingcast25.sfactory.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Shows in the block state whether a building works, for its model, its light and {@link com.kingcast25.sfactory.block.RunningEffects}. */
public final class Running {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Ticks. A shorter wait for the next item is not shown. */
    private static final int PAUSE = 30;

    private int idle;

    /** Call this every tick on the server. */
    public void tick(Level level, BlockPos pos, BlockState state, boolean working) {
        idle = working ? 0 : idle + 1;
        boolean lit = state.getValue(LIT);
        if (working ? !lit : lit && idle >= PAUSE) level.setBlock(pos, state.setValue(LIT, working), Block.UPDATE_CLIENTS);
    }
}
