package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.entity.Rebar;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Unit;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Shoots rods, one at a time. Better rods hit harder, the gun stays the same.
 * Takes the enchantments of bows and crossbows: Power, Punch and Piercing work because {@link Rebar} is an arrow
 * (in {@code #minecraft:arrows}), Flame and Multishot through {@link #draw}, Infinity for Iron Rods and Quick Charge here.
 */
public class RebarGunItem extends ProjectileWeaponItem {

    private static final int RELOAD_TICKS = 20;

    public RebarGunItem(Properties props) { super(props); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand), rod = getHeldProjectile(player, RebarGunItem::isAmmo);
        ItemStack box = rod.isEmpty() ? RebarCaseItem.find(player) : ItemStack.EMPTY;
        NonNullList<ItemStack> rods = box.isEmpty() ? null : RebarCaseItem.contents(box);
        if (rods != null) rod = rods.stream().filter(stack -> !stack.isEmpty()).findFirst().orElseThrow();
        else if (rod.isEmpty()) rod = player.getProjectile(gun);
        if (rod.isEmpty()) {
            if (!level.isClientSide()) player.sendOverlayMessage(Component.literal("No Iron Rods or Rebar to shoot"));
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) {
            boolean infinite = rod.is(ModItems.IRON_ROD.get()) && EnchantmentHelper.getItemEnchantmentLevel(
                    server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY), gun) > 0;
            List<ItemStack> shots = draw(gun, infinite ? rod.copy() : rod, player);
            if (rods != null) RebarCaseItem.setContents(box, rods);
            if (infinite) shots.forEach(shot -> shot.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE)); // can't be picked up
            shoot(server, player, hand, gun, shots, Rebar.SPEED, 0.5f, false, null);
            level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1, 0.7f);
        }
        player.getCooldowns().addCooldown(gun, Math.round(RELOAD_TICKS * EnchantmentHelper.modifyCrossbowChargingTime(gun, player, 1)));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack rod, boolean crit) {
        return new Rebar(level, shooter, rod, weapon);
    }

    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile rod, int index, float power, float uncertainty, float angle, @Nullable LivingEntity target) {
        rod.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot() + angle, 0, power, uncertainty);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return RebarGunItem::isAmmo;
    }

    static boolean isAmmo(ItemStack stack) { return stack.is(ModItems.IRON_ROD.get()) || stack.is(ModItems.STEEL_REBAR.get()) || stack.is(ModItems.EXPLOSIVE_REBAR.get()) || stack.is(ModItems.DEPLETED_URANIUM_REBAR.get()); }

    @Override
    public ItemStack getDefaultCreativeAmmo(@Nullable Player player, ItemStack gun) { return new ItemStack(ModItems.IRON_ROD.get()); }

    @Override
    public int getDefaultProjectileRange() { return 15; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal("Iron Rod: " + Rebar.IRON + " damage").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("Steel Rebar: " + Rebar.STEEL + " damage").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("Explosive Rebar: damages everything nearby, breaks no blocks").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("[Use] Shoot the ammo in your other hand, in a Rebar Case, or the first you carry").withStyle(ChatFormatting.DARK_GRAY));
    }
}
