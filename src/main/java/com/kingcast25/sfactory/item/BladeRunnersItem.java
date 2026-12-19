package com.kingcast25.sfactory.item;

import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Boots to run faster and jump higher with, and to land softly. */
public class BladeRunnersItem extends PoweredArmorItem {

    /** Only running uses power. */
    private static final int FE_PER_TICK = 20;

    public BladeRunnersItem(Properties props) { super(props); }

    static void tick(Player player) {
        if (player.level().isClientSide()) return;
        ItemStack boots = Worn.get(player, EquipmentSlot.FEET, BladeRunnersItem.class);
        boolean on = boots.getItem() instanceof BladeRunnersItem && energy(boots) > 0;
        modify(player, Attributes.MOVEMENT_SPEED, "blade_runners_speed", 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, on);
        modify(player, Attributes.STEP_HEIGHT, "blade_runners_step", 0.5, AttributeModifier.Operation.ADD_VALUE, on);
        modify(player, Attributes.JUMP_STRENGTH, "blade_runners_jump", 0.2, AttributeModifier.Operation.ADD_VALUE, on);
        modify(player, Attributes.SAFE_FALL_DISTANCE, "blade_runners_fall", 5, AttributeModifier.Operation.ADD_VALUE, on);
        modify(player, Attributes.FALL_DAMAGE_MULTIPLIER, "blade_runners_landing", -0.8, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, on);
        // once a second, because every change of an item is sent to all players nearby
        if (on && player.isSprinting() && player.tickCount % 20 == 0) use(player, boots, FE_PER_TICK * 20);
    }

    @Override
    protected List<String> help() { return List.of("Run faster, jump higher and land softly"); }
}
