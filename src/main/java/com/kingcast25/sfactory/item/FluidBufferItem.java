package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.FluidBufferBlock;
import com.kingcast25.sfactory.init.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import java.util.function.Consumer;

public class FluidBufferItem extends BlockItem {

    private final int capacity;

    public FluidBufferItem(FluidBufferBlock block, Properties props) {
        super(block, props);
        this.capacity = block.capacity;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        SimpleFluidContent contents = stack.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY);
        lines.accept(Component.empty().append(FluidBufferBlock.describe(contents.copy(), capacity)).withStyle(ChatFormatting.GRAY));
    }
}
