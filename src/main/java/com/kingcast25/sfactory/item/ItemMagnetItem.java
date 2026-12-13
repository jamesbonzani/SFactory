package com.kingcast25.sfactory.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** Pulls items on the ground towards the player from anywhere in the inventory. Use it to switch it on or off; it shimmers while on. */
public class ItemMagnetItem extends Item {

    private static final double RANGE = 8, SPEED = 0.5;

    public ItemMagnetItem(Properties props) {
        super(props);
    }

    private static boolean isOn(ItemStack stack) {
        return stack.getOrDefault(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        boolean on = !isOn(stack);
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, on);
        player.sendOverlayMessage(Component.literal("Item Magnet " + (on ? "on" : "off")));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (!isOn(stack) || !(owner instanceof Player player) || player.isSpectator()) return;
        Vec3 to = player.position().add(0, 0.5, 0);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(RANGE))) {
            if (item.hasPickUpDelay() || !hasRoom(player.getInventory(), item.getItem())) continue;
            item.setDeltaMovement(to.subtract(item.position()).normalize().scale(SPEED));
            item.needsSync = true;
        }
    }

    private static boolean hasRoom(Inventory inventory, ItemStack stack) {
        return inventory.getFreeSlot() != -1 || inventory.getSlotWithRemainingSpace(stack) != -1;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal(isOn(stack) ? "On" : "Off").withStyle(isOn(stack) ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        lines.accept(Component.literal("[Use] Switch on or off").withStyle(ChatFormatting.DARK_GRAY));
    }
}
