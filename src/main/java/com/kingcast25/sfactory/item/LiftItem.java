package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.LiftBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/** Used on a lift, it makes that column higher; used on its underside, deeper. Sneak to place it beside the column. */
public class LiftItem extends BlockItem {

    public LiftItem(Block block, Properties props) { super(block, props); }

    @Override
    public @Nullable BlockPlaceContext updatePlacementContext(BlockPlaceContext ctx) {
        BlockPos clicked = ctx.getClickedPos().relative(ctx.getClickedFace().getOpposite());
        if (ctx.replacingClickedOnBlock() || ctx.isSecondaryUseActive()
                || !(ctx.getLevel().getBlockState(clicked).getBlock() instanceof LiftBlock)) return ctx;
        Direction way = ctx.getClickedFace() == Direction.DOWN ? Direction.DOWN : Direction.UP;
        BlockPos space = LiftBlock.end(ctx.getLevel(), clicked, way == Direction.UP).relative(way);
        return ctx.getLevel().getBlockState(space).canBeReplaced() ? BlockPlaceContext.at(ctx, space, way) : null;
    }
}
