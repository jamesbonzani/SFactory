package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.init.ModDataComponents;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Protects like the same piece of diamond armor, never wears out, and does more while it has power. */
public abstract class PoweredArmorItem extends Item {

    public static final int CAPACITY = 200_000;

    protected PoweredArmorItem(Properties props) { super(props); }

    public static int energy(ItemStack stack) { return stack.getOrDefault(ModDataComponents.ENERGY.get(), 0); }

    protected static void use(Player player, ItemStack stack, int energy) {
        if (!player.level().isClientSide() && !player.hasInfiniteMaterials()) stack.set(ModDataComponents.ENERGY.get(), Math.max(0, energy(stack) - Config.powerUse(energy)));
    }

    /** Gives or takes away what the worn piece does. Everyone's client hears about it from the server. */
    protected static void modify(Player player, Holder<Attribute> attribute, String id, double amount, AttributeModifier.Operation operation, boolean on) {
        AttributeInstance value = player.getAttribute(attribute);
        Identifier key = Identifier.fromNamespaceAndPath(SFactory.MODID, id);
        if (value == null || value.hasModifier(key) == on) return;
        if (on) value.addTransientModifier(new AttributeModifier(key, amount, operation));
        else value.removeModifier(key);
    }

    /** What both pieces do, on both sides. */
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        BladeRunnersItem.tick(event.getEntity());
        HoverPackItem.tick(event.getEntity());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return Math.round(13f * energy(stack) / CAPACITY); }

    @Override
    public int getBarColor(ItemStack stack) { return 0xFFF7CB45; }

    protected abstract List<String> help();

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal(String.format("%,d / %,d FE", energy(stack), CAPACITY)).withStyle(ChatFormatting.GRAY));
        for (String line : help()) lines.accept(Component.literal(line).withStyle(ChatFormatting.DARK_GRAY));
        lines.accept(Component.literal("Charges within " + PoleCharging.RANGE + " blocks of a powered pole").withStyle(ChatFormatting.DARK_GRAY));
    }
}
