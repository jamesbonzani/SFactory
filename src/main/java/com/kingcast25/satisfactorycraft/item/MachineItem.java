package com.kingcast25.satisfactorycraft.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/** A machine that can't be placed by hand: the Build Gun uses the item up and places the whole structure. */
public class MachineItem extends BlockItem {

    public MachineItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (ctx.getPlayer() != null) {
            ctx.getPlayer().sendOverlayMessage(Component.literal("Use the Build Gun to place this"));
        }
        return InteractionResult.FAIL;
    }
}
