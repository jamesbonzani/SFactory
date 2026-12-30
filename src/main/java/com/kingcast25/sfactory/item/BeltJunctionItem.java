package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.entity.BeltBlockEntity;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Splitter, Merger or belt wall. It can be placed into an existing belt, which gives the replaced belt back. */
public class BeltJunctionItem extends BlockItem {

    public BeltJunctionItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        BlockState replaced = ctx.getLevel().getBlockState(ctx.getClickedPos());
        DyeColor colour = ctx.getLevel().getBlockEntity(ctx.getClickedPos()) instanceof BeltBlockEntity belt ? belt.colour() : null;
        InteractionResult result = super.place(ctx);
        if (result.consumesAction() && colour != null && !ctx.getLevel().isClientSide()
                && ctx.getLevel().getBlockEntity(ctx.getClickedPos()) instanceof BeltBlockEntity belt) belt.setColour(colour);
        Player player = ctx.getPlayer();
        if (result.consumesAction() && !ctx.getLevel().isClientSide() && replaced.getBlock() instanceof ConveyorBlock
                && player != null && !player.hasInfiniteMaterials()) {
            player.getInventory().placeItemBackInInventory(new ItemStack(replaced.getBlock()), Prediction.SERVER_ONLY);
        }
        return result;
    }
}
