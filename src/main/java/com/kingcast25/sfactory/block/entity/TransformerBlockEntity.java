package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.TransformerBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** A pole that takes one wire from a Transmission Tower ({@link com.kingcast25.sfactory.item.WireItem} checks that) and more to ordinary ones. */
public class TransformerBlockEntity extends PowerPoleBlockEntity {

    public TransformerBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.TRANSFORMER.get(), pos, state); }

    @Override
    public int maxWires() { return ((TransformerBlock) getBlockState().getBlock()).maxWires; }
}
