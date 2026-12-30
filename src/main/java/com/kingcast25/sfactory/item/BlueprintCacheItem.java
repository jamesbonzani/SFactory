package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.init.ModDataComponents;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Holds saved Blueprints, kept in {@code minecraft:container}, and builds the chosen one as if that was in hand. */
public class BlueprintCacheItem extends BlueprintItem {

    /** All its contents are sent to the client at once, and a packet can't hold more than about ten times these blocks. */
    public static final int SLOTS = 54, MOST_BLOCKS = 100_000;

    public BlueprintCacheItem(Properties props) { super(props); }

    @Override
    public boolean canFitInsideContainerItems() { return false; }

    public static List<ItemStack> contents(ItemStack cache) {
        return new ArrayList<>(cache.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemCopyStream().toList());
    }

    /** Which of its contents it builds. */
    public static int chosen(ItemStack cache) { return cache.getOrDefault(ModDataComponents.CHOSEN_BLUEPRINT.get(), 0); }

    private static void set(ItemStack cache, List<ItemStack> contents, int chosen) {
        cache.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
        cache.set(ModDataComponents.CHOSEN_BLUEPRINT.get(), Math.clamp(chosen, 0, Math.max(0, contents.size() - 1)));
    }

    private static int blocks(ItemStack sheet) { return saved(sheet).blocks().size() / 2; }

    /** {@code which} is the number of one of its Blueprints, for those actions that need one. */
    static void act(Player player, ItemStack cache, Action action, String which) {
        List<ItemStack> contents = contents(cache);
        int i = which.matches("\\d{1,3}") ? Integer.parseInt(which) : -1, chosen = chosen(cache);
        if (action == Action.STORE) {
            store(player, cache, contents);
        } else if (action == Action.MIRROR && chosen < contents.size()) {
            mirror(contents.get(chosen));
            set(cache, contents, chosen);
        } else if (i < 0 || i >= contents.size()) {
            return;
        } else if (action == Action.CHOOSE) {
            set(cache, contents, i);
        } else if (action == Action.TAKE) {
            ItemStack taken = contents.remove(i);
            set(cache, contents, chosen > i ? chosen - 1 : chosen);
            player.getInventory().placeItemBackInInventory(taken, Prediction.SERVER_ONLY);
        }
    }

    /** Puts every saved Blueprint of the inventory in, as far as there is room. */
    private static void store(Player player, ItemStack cache, List<ItemStack> contents) {
        int blocks = contents.stream().mapToInt(BlueprintCacheItem::blocks).sum(), stored = 0, left = 0;
        for (ItemStack sheet : player.getInventory().getNonEquipmentItems()) {
            if (!sheet.is(ModItems.BLUEPRINT.get()) || saved(sheet) == null) continue;
            if (contents.size() >= SLOTS || blocks + blocks(sheet) > MOST_BLOCKS) {
                left++;
                continue;
            }
            blocks += blocks(sheet);
            stored++;
            contents.add(sheet.split(1));
        }
        if (stored > 0) set(cache, contents, chosen(cache));
        player.sendOverlayMessage(Component.literal(left > 0 ? "Stored " + stored + ", no room for " + left + " more" : stored > 0 ? "Stored " + stored : "You carry no saved Blueprints"));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        if (saved(stack) == null) {
            tooltipAdder.accept(Component.literal("Holds up to " + SLOTS + " saved Blueprints and builds from them").withStyle(ChatFormatting.GRAY));
            tooltipAdder.accept(Component.literal("Click to open it").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltipAdder.accept(Component.literal("Chosen: ").append(sheet(stack).getHoverName()).withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.literal("Click to build it, sneak and click to choose another").withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(keys());
    }
}
