package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.init.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/** Fells a whole tree at once, or cuts one log while sneaking. Burns what a furnace burns, put in by clicking it with the fuel. */
public class ChainsawItem extends Item {

    /** In furnace ticks: a piece of coal is 1,600. */
    public static final int CAPACITY = 16_000, PER_LOG = 50;
    /** The largest tree it fells at once. */
    private static final int MOST_LOGS = 256;
    /** Added to the fist's 1, like a Netherite Axe, though it swings faster. */
    public static final float DAMAGE = 9, SPEED = -2.6f;

    public ChainsawItem(Properties props) { super(props); }

    public static int fuel(ItemStack stack) { return stack.getOrDefault(ModDataComponents.CHAINSAW_FUEL.get(), 0); }

    private static boolean hasFuel(ItemStack stack) { return fuel(stack) >= PER_LOG; }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return hasFuel(stack) ? super.getDestroySpeed(stack, state) : 1;
    }

    /** Without fuel it hits like a fist: the attributes' damage is taken back off. */
    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource source) {
        return source.getWeaponItem() != null && !hasFuel(source.getWeaponItem()) ? -DAMAGE : 0;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!(attacker instanceof Player player && player.hasInfiniteMaterials()) && hasFuel(stack)) {
            stack.set(ModDataComponents.CHAINSAW_FUEL.get(), fuel(stack) - PER_LOG);
        }
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity owner) {
        if (!level.isClientSide() && state.is(BlockTags.LOGS) && !(owner instanceof Player player && player.hasInfiniteMaterials())) {
            stack.set(ModDataComponents.CHAINSAW_FUEL.get(), Math.max(0, fuel(stack) - PER_LOG));
        }
        return super.mineBlock(stack, level, state, pos, owner);
    }

    // ---------------------------------------------------------------- fuel

    /** Fuel clicked onto the chainsaw. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack saw, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess carried) {
        return action == ClickAction.SECONDARY && refuel(saw, other, player);
    }

    /** The chainsaw clicked onto fuel. */
    @Override
    public boolean overrideStackedOnOther(ItemStack saw, Slot slot, ClickAction action, Player player) {
        return action == ClickAction.SECONDARY && slot.allowModification(player) && refuel(saw, slot.getItem(), player);
    }

    /** Burns as much of {@code fuel} as fits. Whether it was fuel at all. */
    public static boolean refuel(ItemStack saw, ItemStack fuel, Player player) {
        if (!fuel.has(DataComponents.COOKING_FUEL)) return false;
        if (!(player.level() instanceof ServerLevel level)) return true; // the server decides
        int each = burnTime(level, fuel), room = CAPACITY - fuel(saw);
        int used = each <= 0 ? 0 : Math.min(fuel.getCount(), room / each); // a lava bucket never fits, so its bucket is never lost
        if (used > 0) {
            fuel.shrink(used);
            saw.set(ModDataComponents.CHAINSAW_FUEL.get(), fuel(saw) + used * each);
        }
        return true;
    }

    /** Like a furnace, which also knows where it is; a fuel that asks for that gets nothing here. */
    public static int burnTime(ServerLevel level, ItemStack fuel) {
        LootContext context = new LootContext.Builder(new LootParams.Builder(level).create(LootContextParamSets.EMPTY)).create(Optional.empty());
        return ResolvableInt.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
    }

    // ---------------------------------------------------------------- trees

    /**
     * The logs of the tree that the log at {@code pos} belongs to, nearest first and starting with that one, or none if it isn't a tree.
     * A bush may have only that one.
     * A tree has leaves that grew there; logs below the one cut stay, so that a log house is safe.
     */
    public static List<BlockPos> tree(Level level, BlockPos pos) {
        List<BlockPos> logs = new ArrayList<>(List.of(pos));
        Set<BlockPos> seen = new HashSet<>(List.of(pos));
        Deque<BlockPos> next = new ArrayDeque<>(List.of(pos));
        boolean leaves = false;
        while (!next.isEmpty() && logs.size() < MOST_LOGS) {
            BlockPos log = next.poll();
            for (BlockPos near : BlockPos.betweenClosed(log.offset(-1, -1, -1), log.offset(1, 1, 1))) {
                if (near.getY() < pos.getY() || !seen.add(near.immutable())) continue;
                BlockState state = level.getBlockState(near);
                if (state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT)) leaves = true;
                if (state.is(BlockTags.LOGS)) {
                    logs.add(near.immutable());
                    next.add(near.immutable());
                }
            }
        }
        return leaves ? logs : List.of();
    }

    /** The leaves that grew on these logs: natural ones joined to them, at most as far as leaves reach from a log, and not those nearer to another tree. */
    public static List<BlockPos> leaves(Level level, List<BlockPos> logs) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(logs);
        List<BlockPos> next = logs;
        for (int distance = 1; distance <= LeavesBlock.DECAY_DISTANCE; distance++) {
            List<BlockPos> ring = new ArrayList<>();
            for (BlockPos from : next) {
                for (Direction side : Direction.values()) {
                    BlockPos near = from.relative(side);
                    BlockState state = level.getBlockState(near);
                    if (state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT) && state.getValue(LeavesBlock.DISTANCE) >= distance && seen.add(near)) ring.add(near);
                }
            }
            found.addAll(ring);
            next = ring;
        }
        return found;
    }

    private static boolean cutting;

    /** Each log is cut by the player the normal way, so protection, enchantments and drops all apply. */
    public static void onBreakBlock(BreakBlockEvent event) {
        if (cutting || !(event.getPlayer() instanceof ServerPlayer player) || player.isShiftKeyDown() || !event.getState().is(BlockTags.LOGS)) return;
        ItemStack saw = player.getMainHandItem();
        if (!(saw.getItem() instanceof ChainsawItem) || !player.hasInfiniteMaterials() && !hasFuel(saw)) return;
        cutting = true;
        try {
            List<BlockPos> logs = tree(player.level(), event.getPos());
            if (logs.isEmpty()) return;
            List<BlockPos> leaves = leaves(player.level(), logs);
            for (BlockPos log : logs.subList(1, logs.size())) { // the first is being broken already
                if (!player.hasInfiniteMaterials() && !hasFuel(player.getMainHandItem())) return; // a tree cut halfway keeps its leaves
                player.gameMode.destroyBlock(log);
            }
            for (BlockPos leaf : leaves) player.gameMode.destroyBlock(leaf); // they cost no fuel
        } finally {
            cutting = false;
        }
    }

    // ---------------------------------------------------------------- looks

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(this);
    }

    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) { return !newStack.is(this); }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return Math.round(13f * fuel(stack) / CAPACITY); }

    @Override
    public int getBarColor(ItemStack stack) { return 0xFFE07A2E; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal("Fuel for " + fuel(stack) / PER_LOG + " logs").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("Fells whole trees   [Sneak] One log").withStyle(ChatFormatting.DARK_GRAY));
        lines.accept(Component.literal("Right-click it with fuel in your inventory").withStyle(ChatFormatting.DARK_GRAY));
    }
}
