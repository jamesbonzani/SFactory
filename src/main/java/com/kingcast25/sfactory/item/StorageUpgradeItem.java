package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Used up to give its user's Dimensional Storage room for more kinds of items, for more stacks of each, or for both. */
public class StorageUpgradeItem extends Item {

    private final Predicate<DimensionalStorage.Store> upgrade;

    public StorageUpgradeItem(Properties props, Predicate<DimensionalStorage.Store> upgrade) {
        super(props);
        this.upgrade = upgrade;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer server)) return InteractionResult.SUCCESS;
        DimensionalStorage.Store store = DimensionalStorage.of(server);
        if (!upgrade.test(store)) {
            player.sendOverlayMessage(Component.literal("Your Dimensional Storage can hold no more of these upgrades"));
            return InteractionResult.FAIL;
        }
        player.getItemInHand(hand).consume(1, player);
        player.sendOverlayMessage(Component.literal("Your Dimensional Storage now holds " + store.kinds() + " kinds, "
                + store.stacks() + (store.stacks() == 1 ? " stack" : " stacks") + " of each"));
        return InteractionResult.SUCCESS;
    }
}
