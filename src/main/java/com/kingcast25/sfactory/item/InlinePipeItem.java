package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.InlinePipeBlock;
import com.kingcast25.sfactory.block.PipeBlock;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

/** Pump or valve. It can be placed into an existing pipe, which gives the replaced pipe back. */
public class InlinePipeItem extends BlockItem {

    public InlinePipeItem(InlinePipeBlock block, Properties props) {
        super(block, props);
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        BlockState replaced = ctx.getLevel().getBlockState(ctx.getClickedPos());
        InteractionResult result = super.place(ctx);
        Player player = ctx.getPlayer();
        if (result.consumesAction() && !ctx.getLevel().isClientSide() && replaced.getBlock() instanceof PipeBlock
                && player != null && !player.hasInfiniteMaterials()) {
            player.getInventory().placeItemBackInInventory(new ItemStack(replaced.getBlock()), Prediction.SERVER_ONLY);
        }
        return result;
    }
}
