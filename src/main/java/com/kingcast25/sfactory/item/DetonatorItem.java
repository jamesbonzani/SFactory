package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.entity.BlastCharge;
import com.kingcast25.sfactory.init.ModEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Sets off every Blast Charge its user threw within {@link #RANGE} blocks, all at once. */
public class DetonatorItem extends Item {

    public static final int RANGE = 64;

    public DetonatorItem(Properties props) { super(props); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer server)) return InteractionResult.SUCCESS;
        List<BlastCharge> charges = level.getEntities(ModEntities.BLAST_CHARGE.get(), new AABB(player.blockPosition()).inflate(RANGE), charge -> charge.getOwner() == player);
        level.playSound(null, player.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.PLAYERS, 1, 1);
        if (charges.isEmpty()) player.sendOverlayMessage(Component.literal("No Blast Charges of yours nearby"));
        charges.forEach(charge -> charge.explode(server));
        return InteractionResult.SUCCESS;
    }
}
