package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.init.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/** Holds a bucket of any fluid, and stacks. */
public class CanisterItem extends Item {

    public static final int CAPACITY = 1_000;

    public CanisterItem(Properties props) { super(props); }

    public static FluidStack fluid(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).copy();
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack fluid = fluid(stack);
        return fluid.isEmpty() ? super.getName(stack) : Component.translatable("item.sfactory.fluid_canister.filled", fluid.getHoverName());
    }
}
