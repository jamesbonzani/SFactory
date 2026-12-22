package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.entity.DataPort;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Joins meters, Data Connectors and displays: click one end, then the other. Clicking both again takes the cable off; sneaking takes off all of a block's. */
public class DataCableItem extends Item {

    private static final String TAG_START = "data_start";

    public DataCableItem(Properties props) { super(props); }

    public static @Nullable BlockPos getStart(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getLong(TAG_START).map(BlockPos::of).orElse(null);
    }

    private static void setStart(ItemStack stack, @Nullable BlockPos start) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (start == null) tag.remove(TAG_START);
            else tag.putLong(TAG_START, start.asLong());
        });
    }

    /** Before the block's own click, so that a meter or display doesn't react to it. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        BlockPos pos = ctx.getClickedPos();
        if (player == null || DataPort.at(level, pos) == null) return InteractionResult.PASS;
        if (!level.isClientSide()) player.sendOverlayMessage(click(level, player, stack, pos));
        return InteractionResult.SUCCESS;
    }

    private static Component click(Level level, Player player, ItemStack stack, BlockPos pos) {
        DataPort port = DataPort.at(level, pos);
        Component name = level.getBlockState(pos).getBlock().getName();
        if (player.isShiftKeyDown()) {
            setStart(stack, null);
            List<BlockPos> cables = List.copyOf(port.cables());
            for (BlockPos other : cables) unlink(level, pos, other);
            giveBack(player, cables.size());
            return Component.literal(cables.size() == 1 ? "Removed 1 cable" : "Removed " + cables.size() + " cables");
        }
        BlockPos start = getStart(stack);
        DataPort from = start == null ? null : DataPort.at(level, start);
        if (from == null || start.distSqr(pos) > DataPort.RANGE * DataPort.RANGE) {
            setStart(stack, pos);
            return Component.literal(from != null ? "Too far, " + DataPort.RANGE + " blocks at most. " : "").append("Cabling from ").append(name).append(": click the other end");
        }
        setStart(stack, null);
        if (start.equals(pos)) return Component.literal("Cable cancelled");
        if (from.cables().contains(pos)) {
            unlink(level, start, pos);
            giveBack(player, 1);
            return Component.literal("Removed the cable");
        }
        if (!player.hasInfiniteMaterials() && stack.isEmpty()) return Component.literal("You have no Data Cable left");
        from.add(pos);
        port.add(start);
        stack.consume(1, player);
        return Component.literal("Connected ").append(level.getBlockState(start).getBlock().getName()).append(" and ").append(name);
    }

    private static void unlink(Level level, BlockPos a, BlockPos b) {
        if (DataPort.at(level, a) instanceof DataPort port) port.remove(b);
        if (DataPort.at(level, b) instanceof DataPort port) port.remove(a);
    }

    private static void giveBack(Player player, int cables) {
        if (cables > 0 && !player.hasInfiniteMaterials()) {
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.DATA_CABLE.get(), cables), Prediction.SERVER_ONLY);
        }
    }
}
