package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerInterfaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

/** Power poles charge what players near them carry, also items of other mods. */
public final class PoleCharging {

    public static final int RANGE = 8;
    /** For each player, however many poles and items there are. */
    public static final int FE_PER_TICK = 100;
    private static final int INTERVAL = 20;

    private PoleCharging() {}

    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % INTERVAL == 0) charge(player);
    }

    /** Gives one second's worth of power. */
    public static void charge(Player player) {
        int left = FE_PER_TICK * INTERVAL;
        PowerPoleBlockEntity pole = null;
        var carried = new java.util.ArrayList<ItemAccess>(Worn.curios(player));
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (!player.getInventory().getItem(slot).isEmpty()) carried.add(ItemAccess.forPlayerSlot(player, slot));
        }
        for (ItemAccess access : carried) {
            if (left <= 0) break;
            EnergyHandler item = access.getCapability(Capabilities.Energy.ITEM);
            if (item == null || item.getAmountAsLong() >= item.getCapacityAsLong()) continue;
            if (pole == null && (pole = poweredPole(player, RANGE)) == null) return;
            try (Transaction tx = Transaction.openRoot()) {
                left -= EnergyHandlerUtil.move(pole.energyCap, item, left, tx);
                tx.commit();
            }
        }
    }

    static @Nullable PowerPoleBlockEntity poweredPole(Player player, int range) {
        BlockPos at = player.blockPosition();
        for (int x = SectionPos.blockToSectionCoord(at.getX() - range); x <= SectionPos.blockToSectionCoord(at.getX() + range); x++) {
            for (int z = SectionPos.blockToSectionCoord(at.getZ() - range); z <= SectionPos.blockToSectionCoord(at.getZ() + range); z++) {
                LevelChunk chunk = player.level().getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof PowerPoleBlockEntity pole && !(be instanceof PowerInterfaceBlockEntity) && pole.energyCap.getAmountAsInt() > 0 && pole.getBlockPos().closerThan(at, range)) return pole;
                }
            }
        }
        return null;
    }
}
