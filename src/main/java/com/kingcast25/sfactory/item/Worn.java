package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.compat.CuriosCompat;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.transfer.access.ItemAccess;

/** Gear in its armor slot, or in a Curios slot when Curios is installed. */
public final class Worn {

    public static final boolean CURIOS = ModList.get().isLoaded("curios");

    private Worn() {}

    /** The worn item of that kind, or whatever is in the armor slot. */
    public static ItemStack get(Player player, EquipmentSlot slot, Class<? extends Item> kind) {
        ItemStack armor = player.getItemBySlot(slot);
        if (kind.isInstance(armor.getItem()) || !CURIOS) return armor;
        return CuriosCompat.find(player, s -> kind.isInstance(s.getItem()));
    }

    /** Everything in Curios slots, which the inventory does not include. */
    public static List<ItemAccess> curios(Player player) { return CURIOS ? CuriosCompat.all(player) : List.of(); }
}
