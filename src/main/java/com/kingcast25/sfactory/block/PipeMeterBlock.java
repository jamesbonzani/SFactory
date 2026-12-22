package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.PipeMeterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Shows on its sides how much goes through it. Like a valve, it lets fluid go one way only. */
public class PipeMeterBlock extends InlinePipeBlock {

    public PipeMeterBlock(BlockBehaviour.Properties props, int flow) { super(props, flow); }

    /** A Name Tag names it for displays. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof PipeMeterBlockEntity meter && meter.port().nameWith(stack, player) instanceof InteractionResult named) return named;
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new PipeMeterBlockEntity(pos, state); }
}
