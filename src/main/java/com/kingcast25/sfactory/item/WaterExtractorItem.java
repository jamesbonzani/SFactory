package com.kingcast25.sfactory.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;

/** Goes on top of water if that is what the player looks at, also when the ground below is in reach. */
public class WaterExtractorItem extends BlockItem {

    public WaterExtractorItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        InteractionResult onWater = ctx.getPlayer() == null ? InteractionResult.PASS : use(ctx.getLevel(), ctx.getPlayer(), ctx.getHand());
        return onWater == InteractionResult.PASS ? super.useOn(ctx) : onWater;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        BlockPos water = hit.getBlockPos();
        if (level.getFluidState(water).isEmpty() || !level.getFluidState(water.above()).isEmpty()) return InteractionResult.PASS;
        return super.useOn(new UseOnContext(player, hand, hit.withPosition(water.above())));
    }
}
