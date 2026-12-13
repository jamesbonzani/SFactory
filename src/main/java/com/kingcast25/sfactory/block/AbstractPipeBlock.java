package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import com.kingcast25.sfactory.fluid.PipeNetworks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A pipe, pump or valve: anything that fluid runs through. Clicking it shows what does, or why nothing does. */
public abstract class AbstractPipeBlock extends BaseEntityBlock {

    /** Buckets per minute. */
    public final int flow;

    protected AbstractPipeBlock(BlockBehaviour.Properties props, int flow) {
        super(props);
        this.flow = flow;
    }

    /** Whether this side is open. */
    public abstract boolean connects(BlockState state, Direction side);

    /** Whether fluid can come in while moving in this direction. */
    public boolean takes(BlockState state, Direction moving) { return connects(state, moving.getOpposite()); }

    /** Whether fluid can go out on this side. */
    public boolean lets(BlockState state, Direction side) { return connects(state, side); }

    protected Component describe(PipeBlockEntity pipe) { return PipeNetworks.describe(pipe); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PipeBlockEntity pipe) player.sendOverlayMessage(describe(pipe));
        return InteractionResult.SUCCESS;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
}
