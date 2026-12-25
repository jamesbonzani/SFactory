package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.compat.CuriosCompat;
import com.kingcast25.sfactory.init.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;

import java.util.function.Consumer;
import java.util.function.Predicate;

/** Doubles the experience of every orb its owner picks up while it has power, from a Curios slot or anywhere in the inventory. */
public class ExperienceCharmItem extends Item {

    public static final int CAPACITY = 200_000;
    /** For each point it adds. */
    private static final int POWER = 100;

    public ExperienceCharmItem(Properties props) { super(props); }

    private static int energy(ItemStack stack) { return stack.getOrDefault(ModDataComponents.ENERGY.get(), 0); }

    /** Orbs only, not all experience: taking stored experience out of another mod's tank must not make more of it. */
    public static void onPickup(PlayerXpEvent.PickupXp event) {
        Player player = event.getEntity();
        int cost = Math.max(1, Config.powerUse(POWER));
        ItemStack charm = find(player, stack -> stack.getItem() instanceof ExperienceCharmItem && energy(stack) >= cost);
        if (charm.isEmpty()) return;
        int bonus = Math.min(event.getOrb().getValue(), energy(charm) / cost);
        charm.set(ModDataComponents.ENERGY.get(), energy(charm) - bonus * cost);
        player.giveExperiencePoints(bonus);
    }

    /** Several charms do not add up: only one is used at a time. */
    private static ItemStack find(Player player, Predicate<ItemStack> test) {
        ItemStack worn = Worn.CURIOS ? CuriosCompat.find(player, test) : ItemStack.EMPTY;
        for (int slot = 0; worn.isEmpty() && slot < player.getInventory().getContainerSize(); slot++) {
            if (test.test(player.getInventory().getItem(slot))) worn = player.getInventory().getItem(slot);
        }
        return worn;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return Math.round(13f * energy(stack) / CAPACITY); }

    @Override
    public int getBarColor(ItemStack stack) { return 0xFFF7CB45; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal(String.format("%,d / %,d FE", energy(stack), CAPACITY)).withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("Doubles the experience of orbs you pick up").withStyle(ChatFormatting.DARK_GRAY));
        lines.accept(Component.literal("Works anywhere in your inventory" + (Worn.CURIOS ? " or in a charm slot" : "")).withStyle(ChatFormatting.DARK_GRAY));
        lines.accept(Component.literal("Charges within " + PoleCharging.RANGE + " blocks of a powered pole").withStyle(ChatFormatting.DARK_GRAY));
    }
}
