package com.kingcast25.satisfactorycraft.item;

import com.kingcast25.satisfactorycraft.block.BeltJunctionBlock;
import com.kingcast25.satisfactorycraft.block.ConveyorBlock;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

/** Splitter or Merger. It can be placed into an existing belt, which gives the replaced belt back. */
public class BeltJunctionItem extends BlockItem {

    public BeltJunctionItem(BeltJunctionBlock block, Properties props) {
        super(block, props);
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        BlockState replaced = ctx.getLevel().getBlockState(ctx.getClickedPos());
        InteractionResult result = super.place(ctx);
        Player player = ctx.getPlayer();
        if (result.consumesAction() && !ctx.getLevel().isClientSide() && replaced.getBlock() instanceof ConveyorBlock
                && player != null && !player.hasInfiniteMaterials()) {
            player.getInventory().placeItemBackInInventory(new ItemStack(replaced.getBlock()), Prediction.SERVER_ONLY);
        }
        return result;
    }
}
