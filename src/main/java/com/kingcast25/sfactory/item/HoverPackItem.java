package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.SFactory;
import net.minecraft.resources.Identifier;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

/** Flies freely near powered poles, like in creative mode. Away from them it only slows a fall. */
public class HoverPackItem extends PoweredArmorItem {

    /** From a powered pole, in blocks. */
    public final int range;
    private final int powerPerTick;
    /** Flies twice as fast as in creative mode. */
    private final boolean fast;
    private static final int INTERVAL = 10;
    private static final float NORMAL_SPEED = 0.05f, FAST_SPEED = 0.1f;
    private static final double FALL_SPEED = 0.2;

    public HoverPackItem(Properties props, int range, int powerPerTick, boolean fast) {
        super(props);
        this.range = range;
        this.powerPerTick = powerPerTick;
        this.fast = fast;
    }

    /** Whether it lets this player fly now. Their client knows it too. */
    public static boolean nearPole(Player player) {
        return player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT).hasModifier(Identifier.fromNamespaceAndPath(SFactory.MODID, "hover_pack"));
    }

    static void tick(Player player) {
        ItemStack pack = Worn.get(player, EquipmentSlot.CHEST, HoverPackItem.class);
        HoverPackItem item = pack.getItem() instanceof HoverPackItem worn ? worn : null;
        boolean powered = item != null && energy(pack) > 0, check = player.tickCount % INTERVAL == 0;
        if (!player.level().isClientSide() && (check || !powered)) {
            boolean flies = powered && PoleCharging.poweredPole(player, item.range) != null;
            modify(player, NeoForgeMod.CREATIVE_FLIGHT, "hover_pack", 1, AttributeModifier.Operation.ADD_VALUE, flies);
            float speed = flies && item.fast ? FAST_SPEED : NORMAL_SPEED, now = player.getAbilities().getFlyingSpeed();
            if (speed != now && (now == FAST_SPEED || now == NORMAL_SPEED)) { // other speeds come from elsewhere
                player.getAbilities().setFlyingSpeed(speed);
                player.onUpdateAbilities();
            }
        }
        if (!powered || player.onGround() || player.isInLiquid() || player.isPassenger() || player.isFallFlying() || player.isSpectator()) return;
        boolean flying = player.getAbilities().flying;
        if (!flying) {
            // the client moves its own player, and the server only sees how far it got
            Vec3 speed = player.getKnownMovement();
            if (speed.y > -0.9 * FALL_SPEED || player.isShiftKeyDown()) return;
            if (player.level().isClientSide()) player.setDeltaMovement(speed.x, Math.max(speed.y, -FALL_SPEED), speed.z);
        }
        player.resetFallDistance();
        if (check) use(player, pack, item.powerPerTick * INTERVAL);
    }

    @Override
    protected List<String> help() {
        return List.of("[Jump twice] Fly" + (fast ? " fast" : "") + " within " + range + " blocks of a powered pole", "Falls slowly elsewhere   [Sneak] Fall fast");
    }
}
