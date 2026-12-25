package com.kingcast25.sfactory.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Holds ammo for the {@link RebarGunItem}, which shoots from it, in {@code minecraft:container}. A better Mk. has more rows of 9 stacks. */
public class RebarCaseItem extends Item {

    public final int rows;

    public RebarCaseItem(Properties props, int rows) {
        super(props);
        this.rows = rows;
    }

    @Override
    public boolean canFitInsideContainerItems() { return false; }

    public static NonNullList<ItemStack> contents(ItemStack box) {
        NonNullList<ItemStack> rods = NonNullList.withSize(((RebarCaseItem) box.getItem()).rows * 9, ItemStack.EMPTY);
        box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(rods);
        return rods;
    }

    static void setContents(ItemStack box, NonNullList<ItemStack> rods) { box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(rods)); }

    /** The first case the player carries that isn't empty, or EMPTY. */
    static ItemStack find(Player player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.getItem() instanceof RebarCaseItem && contents(stack).stream().anyMatch(rod -> !rod.isEmpty())) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack box = player.getItemInHand(hand);
        HeldContainer.open(player, hand, rows == 1 ? MenuType.GENERIC_9x1 : rows == 3 ? MenuType.GENERIC_9x3 : MenuType.GENERIC_9x6, rows,
                contents(box), RebarGunItem::isAmmo, rods -> setContents(box, rods));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        Map<Item, Integer> counts = new LinkedHashMap<>();
        for (ItemStack rod : contents(stack)) if (!rod.isEmpty()) counts.merge(rod.getItem(), rod.getCount(), Integer::sum);
        counts.forEach((rod, count) -> lines.accept(Component.literal(count + " ").append(new ItemStack(rod).getHoverName()).withStyle(ChatFormatting.GRAY)));
        lines.accept(Component.literal("Holds " + rows * 9 + " stacks of Iron Rods and Rebar for the Rebar Gun").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("[Use] Open").withStyle(ChatFormatting.DARK_GRAY));
    }
}
