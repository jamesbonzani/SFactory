package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.init.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Digs 3 by 3 blocks at once (the Mk.3 5 by 5), or one while sneaking. Runs on power and is as slow as a hand without it. */
public class PowerDrillItem extends Item {

    public static final int CAPACITY = 200_000, FE_PER_BLOCK = 100;
    /** Blocks around the aimed one may be this much harder, so ore in deepslate comes along but obsidian doesn't. */
    private static final float HARDER = 3;

    /** How many blocks it digs on each side of the aimed one, and the FE it holds. */
    public final int reach, capacity;

    public PowerDrillItem(Properties props) { this(props, 1, CAPACITY); }

    public PowerDrillItem(Properties props, int reach, int capacity) {
        super(props);
        this.reach = reach;
        this.capacity = capacity;
    }

    public static int energy(ItemStack stack) { return stack.getOrDefault(ModDataComponents.ENERGY.get(), 0); }

    private static boolean hasPower(ItemStack stack) { return energy(stack) >= FE_PER_BLOCK; }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return hasPower(stack) ? super.getDestroySpeed(stack, state) : 1;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity owner) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0) {
            stack.set(ModDataComponents.ENERGY.get(), Math.max(0, energy(stack) - FE_PER_BLOCK));
        }
        return super.mineBlock(stack, level, state, pos, owner);
    }

    /** The blocks that go along with the one the player digs. */
    public static List<BlockPos> around(Player player, BlockPos pos) {
        ItemStack drill = player.getMainHandItem();
        Level level = player.level();
        BlockState dug = level.getBlockState(pos);
        if (!(drill.getItem() instanceof PowerDrillItem item) || player.isShiftKeyDown()
                || !player.hasInfiniteMaterials() && !hasPower(drill) || !drill.isCorrectToolForDrops(dug)) return List.of();
        Direction.Axis axis = player.pick(player.blockInteractionRange() + 1, 1, false) instanceof BlockHitResult hit && hit.getBlockPos().equals(pos)
                ? hit.getDirection().getAxis() : Direction.getApproximateNearest(player.getLookAngle()).getAxis();
        int x = axis == Direction.Axis.X ? 0 : item.reach, y = axis == Direction.Axis.Y ? 0 : item.reach, z = axis == Direction.Axis.Z ? 0 : item.reach;
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos other : BlockPos.betweenClosed(pos.offset(-x, -y, -z), pos.offset(x, y, z))) {
            BlockState state = level.getBlockState(other);
            float hardness = state.getDestroySpeed(level, other);
            // never takes a machine, belt or chest along
            if (!other.equals(pos) && hardness >= 0 && hardness <= dug.getDestroySpeed(level, pos) + HARDER
                    && !state.hasBlockEntity() && drill.isCorrectToolForDrops(state)) found.add(other.immutable());
        }
        return found;
    }

    private static boolean digging;

    /** Each block is dug by the player the normal way, so protection, enchantments and drops all apply. */
    public static void onBreakBlock(BreakBlockEvent event) {
        if (digging || !(event.getPlayer() instanceof ServerPlayer player)) return;
        digging = true;
        try {
            for (BlockPos pos : around(player, event.getPos())) {
                if (!player.hasInfiniteMaterials() && !hasPower(player.getMainHandItem())) break;
                player.gameMode.destroyBlock(pos);
            }
        } finally {
            digging = false;
        }
    }

    // the charge changes all the time, and neither the arm nor the digging should start over for it
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(this);
    }

    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) { return !newStack.is(this); }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return Math.round(13f * energy(stack) / capacity); }

    @Override
    public int getBarColor(ItemStack stack) { return 0xFFF7CB45; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal(String.format("%,d / %,d FE", energy(stack), capacity)).withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("Digs " + (2 * reach + 1) + " by " + (2 * reach + 1) + " blocks   [Sneak] One block").withStyle(ChatFormatting.DARK_GRAY));
        lines.accept(Component.literal("Charges within " + PoleCharging.RANGE + " blocks of a powered pole").withStyle(ChatFormatting.DARK_GRAY));
    }
}
