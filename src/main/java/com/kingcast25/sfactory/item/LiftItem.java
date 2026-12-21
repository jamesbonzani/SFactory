package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.LiftBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A column costs two lifts, its ends. Place one end, then the other straight above or below it, up to
 * {@link LiftBlock#MAX_HEIGHT} high: the blocks between fill in. Used on a column, it makes it one higher (or deeper, on its
 * underside) for free. Sneak to place it beside the column.
 */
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

    @Override
    protected boolean placeBlock(BlockPlaceContext ctx, BlockState state) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        int below = joined(level, pos, state, Direction.DOWN), above = joined(level, pos, state, Direction.UP);
        // a lone end straight above or below, with room between: the column fills in up to it
        BlockPos other = below + above > 0 ? null : loneEnd(level, pos, Direction.UP);
        if (below + above == 0 && other == null) other = loneEnd(level, pos, Direction.DOWN);
        int height = below + above + 1 + (other == null ? 0 : Math.abs(other.getY() - pos.getY()));
        if (height > LiftBlock.MAX_HEIGHT) {
            if (ctx.getPlayer() != null) ctx.getPlayer().sendOverlayMessage(Component.literal("A lift is at most " + LiftBlock.MAX_HEIGHT + " blocks high"));
            return false;
        }
        if (!super.placeBlock(ctx, state)) return false;
        if (other != null) {
            BlockState column = level.getBlockState(other);
            boolean up = column.getValue(LiftBlock.UP);
            Direction way = other.getY() > pos.getY() ? Direction.UP : Direction.DOWN;
            // the end placed first decides the direction; no shape updates until all blocks are there
            for (BlockPos part = pos; !part.equals(other); part = part.relative(way)) {
                BlockState placed = part.equals(pos) ? level.getBlockState(pos).setValue(LiftBlock.UP, up)
                        : column.setValue(LiftBlock.TOP, false).setValue(LiftBlock.BOTTOM, false);
                level.setBlock(part, placed, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            for (BlockPos part = pos; ; part = part.relative(way)) {
                level.setBlockAndUpdate(part, LiftBlock.fitted(level, part, level.getBlockState(part)));
                if (part.equals(other)) break;
            }
        }
        // the column costs its two ends: give back what the columns it joined cost on top of that
        int spent = Math.min(below, 2) + Math.min(above, 2) + 1 + (other == null ? 0 : 1);
        Player player = ctx.getPlayer();
        if (player == null || !player.hasInfiniteMaterials()) ctx.getItemInHand().grow(spent - Math.min(height, 2));
        return true;
    }

    /** How many lifts of the column right beside {@code pos} on {@code way} the new one joins. */
    private static int joined(Level level, BlockPos pos, BlockState lift, Direction way) {
        if (!LiftBlock.joins(lift, level.getBlockState(pos.relative(way)))) return 0;
        return Math.abs(LiftBlock.end(level, pos.relative(way), way == Direction.UP).getY() - pos.getY());
    }

    /** A lift on its own, straight on from {@code pos} with only room between them, or null. */
    private static @Nullable BlockPos loneEnd(Level level, BlockPos pos, Direction way) {
        for (int i = 1; i < LiftBlock.MAX_HEIGHT; i++) {
            BlockPos at = pos.relative(way, i);
            BlockState state = level.getBlockState(at);
            if (state.getBlock() instanceof LiftBlock) return i > 1 && state.getValue(LiftBlock.TOP) && state.getValue(LiftBlock.BOTTOM) ? at : null;
            if (!state.canBeReplaced()) return null;
        }
        return null;
    }
}
