package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.screen.StorageMenu;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Opens its owner's Dimensional Storage from anywhere. Whoever carries one also builds from that storage, see {@link BuildingStock}. */
public class DimensionalBagItem extends Item {

    public DimensionalBagItem(Properties props) { super(props.stacksTo(1)); }

    public static boolean isCarriedBy(Player player) { return player.getInventory().contains(stack -> stack.getItem() instanceof DimensionalBagItem); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) StorageMenu.open(player, player.getItemInHand(hand).getHoverName(), null);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal("Opens your Dimensional Storage from anywhere").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("Build Gun, Blueprints and planners use what is in it").withStyle(ChatFormatting.GRAY));
    }
}
