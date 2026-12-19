package com.kingcast25.sfactory.compat;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/** Gear worn in Curios slots. Loading this class without Curios crashes, so only call it after {@code Worn.CURIOS} said yes. */
public final class CuriosCompat {

    private CuriosCompat() {}

    /** The first worn item that passes, or EMPTY. It is the worn stack itself, so changes to it stay. */
    public static ItemStack find(Player player, Predicate<ItemStack> test) {
        return CuriosApi.getCuriosInventory(player).flatMap(h -> h.findFirstCurio(test)).map(SlotResult::stack).orElse(ItemStack.EMPTY);
    }

    /** Every worn item, to charge them. */
    public static List<ItemAccess> all(Player player) {
        return CuriosApi.getCuriosInventory(player).map(h -> h.findCurios(s -> !s.isEmpty()).stream().map(SlotResult::getItemAccess).toList()).orElse(List.of());
    }
}
