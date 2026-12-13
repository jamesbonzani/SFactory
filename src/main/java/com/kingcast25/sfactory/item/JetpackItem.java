package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.init.ModDataComponents;
import com.kingcast25.sfactory.init.ModDataMaps;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.function.Consumer;

/** Lifts whoever wears it while they hold jump. Refills itself from canisters of anything a Fuel Generator burns. */
public class JetpackItem extends Item {

    /** Ticks of flight. */
    public static final int FULL = 1_200;
    /** For a bucket of fuel that a generator burns at one bucket per minute; stronger fuel burns slower there and lasts longer here. */
    private static final int TICKS_PER_BUCKET = 6_000;
    private static final double THRUST = 0.15, MAX_SPEED = 0.45;
    /** The item is sent to every client nearby when it changes, so don't change it every tick. */
    private static final int INTERVAL = 5;

    public JetpackItem(Properties props) { super(props); }

    public static int fuel(ItemStack stack) { return stack.getOrDefault(ModDataComponents.JETPACK_FUEL.get(), 0); }

    public static void onPlayerTick(PlayerTickEvent.Pre event) { tick(event.getEntity()); }

    /** Runs on both sides: the client moves its own player, the server uses up the fuel. */
    public static void tick(Player player) {
        ItemStack pack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(pack.getItem() instanceof JetpackItem)) return;
        ServerPlayer server = player instanceof ServerPlayer s ? s : null;
        if (server != null && player.tickCount % 20 == 0) refuel(player, pack);

        boolean jumping = server != null ? server.getLastClientInput().jump() : player.isJumping();
        if (!jumping || fuel(pack) <= 0 || player.onGround() || player.getAbilities().flying || player.isInLiquid()
                || player.isPassenger() || player.isFallFlying() || player.isSpectator()) return;
        Vec3 speed = player.getDeltaMovement();
        if (speed.y < MAX_SPEED) player.setDeltaMovement(speed.x, Math.min(speed.y + THRUST, MAX_SPEED), speed.z);
        player.resetFallDistance();
        if (server == null) return;

        server.connection.resetFlyingTicks(); // or the server kicks for flying
        if (player.tickCount % INTERVAL != 0) return;
        if (!player.hasInfiniteMaterials()) pack.set(ModDataComponents.JETPACK_FUEL.get(), Math.max(0, fuel(pack) - INTERVAL));
        Vec3 back = Vec3.directionFromRotation(0, player.yBodyRot).scale(-0.35);
        ((ServerLevel) player.level()).sendParticles(ParticleTypes.CLOUD, player.getX() + back.x, player.getY() + 0.6, player.getZ() + back.z, 3, 0.1, 0, 0.1, 0.02);
        player.level().playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.15f, 0.6f);
        if (player.tickCount % 20 == 0) player.sendOverlayMessage(Component.literal("Jetpack: " + fuel(pack) / 20 + " seconds left"));
    }

    private static void refuel(Player player, ItemStack pack) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.is(ModItems.FLUID_CANISTER.get())) continue;
            FluidStack fluid = CanisterItem.fluid(stack);
            Float rate = fluid.typeHolder().getData(ModDataMaps.GENERATOR_FUEL);
            if (rate == null) continue;
            int ticks = (int) Math.min(FULL, TICKS_PER_BUCKET / rate * fluid.getAmount() / CanisterItem.CAPACITY);
            if (fuel(pack) + ticks > FULL) continue;
            stack.shrink(1);
            pack.set(ModDataComponents.JETPACK_FUEL.get(), fuel(pack) + ticks);
            inventory.placeItemBackInInventory(new ItemStack(ModItems.FLUID_CANISTER.get()), Prediction.SERVER_ONLY);
            return;
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return Math.round(13f * fuel(stack) / FULL); }

    @Override
    public int getBarColor(ItemStack stack) { return 0xFFF08224; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal("Flies for " + fuel(stack) / 20 + " seconds").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("[Hold jump] Fly").withStyle(ChatFormatting.DARK_GRAY));
        lines.accept(Component.literal("Refills from canisters of Fuel or Turbofuel you carry").withStyle(ChatFormatting.DARK_GRAY));
    }
}
