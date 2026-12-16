package com.kingcast25.sfactory.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/** A Storage Container or Bulk Bin, which keeps its contents: like a shulker box, it doesn't go into containers that check. */
public class StorageItem extends BlockItem {

    public StorageItem(Block block, Properties props) { super(block, props); }

    @Override
    public boolean canFitInsideContainerItems() { return false; }
}
