package com.kingcast25.sfactory.compat;

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/** Lets building tools use a whole AE2 network through any block of it. Nothing may call this class without AE2: loading it already fails. */
public final class Ae2Compat {

    /** More than anyone builds with, and adding to it can't overflow. */
    private static final int MOST = 1_000_000_000;

    /** Whether the block belongs to an AE2 network, also while that is offline. */
    public static boolean isNetwork(Level level, BlockPos pos) { return level.isLoaded(pos) && node(level, pos) != null; }

    private static @Nullable IGridNode node(Level level, BlockPos pos) {
        IInWorldGridNodeHost host = GridHelper.getNodeHost(level, pos);
        if (host == null) return null;
        IGridNode node = host.getGridNode(null);
        for (Direction side : Direction.values()) if (node == null) node = host.getGridNode(side);
        return node;
    }

    /** The items of the network, or null while the block has no power or channel. */
    private static @Nullable MEStorage storage(Level level, BlockPos pos) {
        IGridNode node = node(level, pos);
        return node == null || !node.isActive() ? null : node.getGrid().getStorageService().getInventory();
    }

    /** Asks the storage itself: AE2's cached counts can be old, and tools count and take many times in a tick. */
    public static int count(Level level, BlockPos pos, Player player, ItemResource item) { return extract(level, pos, player, item, MOST, Actionable.SIMULATE); }

    /** Takes up to {@code count} and says how many it got. */
    public static int take(Level level, BlockPos pos, Player player, ItemResource item, int count) { return extract(level, pos, player, item, count, Actionable.MODULATE); }

    private static int extract(Level level, BlockPos pos, Player player, ItemResource item, int count, Actionable mode) {
        MEStorage storage = storage(level, pos);
        return storage == null ? 0 : (int) storage.extract(AEItemKey.of(item), count, mode, IActionSource.ofPlayer(player));
    }

    /** Adds everything in the network to {@code counts}. */
    public static void addContents(Level level, BlockPos pos, Map<ItemResource, Integer> counts) {
        IGridNode node = node(level, pos);
        if (node == null || !node.isActive()) return;
        for (var entry : node.getGrid().getStorageService().getCachedInventory()) {
            if (entry.getKey() instanceof AEItemKey item && entry.getLongValue() > 0) counts.put(item.toResource(), (int) Math.min(MOST, entry.getLongValue()));
        }
    }

    private Ae2Compat() {}
}
