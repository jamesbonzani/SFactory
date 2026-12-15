package com.kingcast25.sfactory.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.stream.IntStream;

/** Moves items and power between neighbouring blocks. Never loads an unloaded chunk. */
public final class Transfer {

    private Transfer() {}

    /**
     * Push one item of {@code stack} into the block at {@code target}, travelling in {@code dir}.
     * Does not change {@code stack}; the caller removes the item when this returns true.
     */
    public static boolean pushItem(Level level, BlockPos target, Direction dir, ItemStack stack) {
        if (stack.isEmpty() || !level.isLoaded(target)) return false;
        BlockEntity be = level.getBlockEntity(target);
        Direction face = dir.getOpposite();

        if (be instanceof BeltBlockEntity belt) {
            if (face != belt.getInputFace() || !belt.canAcceptItem()) return false;
            belt.setItem(belt.items.size(), stack.copyWithCount(1));
            return true;
        }
        if (!(be instanceof Container container)) return false;

        WorldlyContainer sided = container instanceof WorldlyContainer w ? w : null;
        int[] slots = sided != null ? sided.getSlotsForFace(face)
                : IntStream.range(0, container.getContainerSize()).toArray();
        for (int slot : slots) {
            if (!container.canPlaceItem(slot, stack)) continue;
            if (sided != null && !sided.canPlaceItemThroughFace(slot, stack, face)) continue;
            ItemStack dest = container.getItem(slot);
            if (dest.isEmpty()) {
                container.setItem(slot, stack.copyWithCount(1));
            } else if (ItemStack.isSameItemSameComponents(dest, stack) && dest.getCount() < container.getMaxStackSize(dest)) {
                container.setItem(slot, dest.copyWithCount(dest.getCount() + 1));
            } else {
                continue;
            }
            container.setChanged();
            return true;
        }
        return false;
    }

    /** Fill {@code to} from any adjacent power source. */
    public static void pullEnergy(Level level, BlockPos pos, EnergyHandler to) {
        for (Direction dir : Direction.values()) {
            if (to.getAmountAsInt() >= to.getCapacityAsInt()) return;
            moveEnergy(energyAt(level, pos, dir), to);
        }
    }

    /** Offer the power in {@code from} to every adjacent block. */
    public static void pushEnergy(Level level, BlockPos pos, EnergyHandler from) {
        for (Direction dir : Direction.values()) {
            if (from.getAmountAsInt() <= 0) return;
            moveEnergy(from, energyAt(level, pos, dir));
        }
    }

    private static EnergyHandler energyAt(Level level, BlockPos pos, Direction dir) {
        BlockPos target = pos.relative(dir);
        return level.isLoaded(target)
                ? level.getCapability(Capabilities.Energy.BLOCK, target, dir.getOpposite()) : null;
    }

    /** As much as fits; how fast that goes is up to the two handlers. */
    static void moveEnergy(EnergyHandler from, EnergyHandler to) {
        if (from == null || to == null) return;
        try (Transaction tx = Transaction.openRoot()) {
            if (EnergyHandlerUtil.move(from, to, Integer.MAX_VALUE, tx) > 0) tx.commit();
        }
    }
}
