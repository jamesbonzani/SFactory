package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.world.DimensionalStorage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * What a player can build with: their inventory, then the storage they linked ({@link LinkedStorage}), then their Dimensional Storage if they carry its bag.
 * Works on both sides. Items with a name or contents, such as a full buffer, aren't used up.
 */
public final class BuildingStock {

    public static int count(Player player, Item item) {
        int carried = player.getInventory().getNonEquipmentItems().stream().filter(s -> isPart(s, item)).mapToInt(ItemStack::getCount).sum();
        carried += LinkedStorage.count(player, item);
        if (!DimensionalBagItem.isCarriedBy(player)) return carried;
        ItemResource resource = ItemResource.of(item);
        return carried + (player instanceof ServerPlayer server ? DimensionalStorage.of(server).count(resource) : DimensionalStorage.client.count(resource));
    }

    /** Uses up {@code count} of an item; check that there are enough first. */
    public static void take(Player player, Item item, int count) {
        for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
            if (count == 0) return;
            if (!isPart(s, item)) continue;
            int n = Math.min(count, s.getCount());
            s.shrink(n);
            count -= n;
        }
        if (count <= 0 || !(player instanceof ServerPlayer server)) return;
        count -= LinkedStorage.take(server, item, count);
        if (count > 0) DimensionalStorage.of(server).extract(ItemResource.of(item), count);
    }

    private static boolean isPart(ItemStack stack, Item item) { return stack.is(item) && stack.getComponentsPatch().isEmpty(); }

    private BuildingStock() {}
}
