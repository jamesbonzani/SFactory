package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.world.Catchers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A cushion that Launchers aim at. Falling onto it doesn't hurt either. */
public class CatcherBlock extends Block {

    /** In sixteenths of a block. */
    public static final int HEIGHT = 8;
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, HEIGHT, 16);

    public CatcherBlock(BlockBehaviour.Properties props) { super(props); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPE; }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double distance) {}

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (level instanceof ServerLevel server) Catchers.add(server, pos);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) { Catchers.remove(level, pos); }
}
