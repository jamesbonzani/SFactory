package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.PowerConnectorBlock;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.entity.PersonalPowerLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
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
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

/** Power poles charge what players near them carry, also items of other mods; better poles charge faster. Without one, a Personal Power Link does. */
public final class PoleCharging {

    public static final int RANGE = 8;
    /** For each player, however many items there are: this part of what the best pole nearby passes on a tick (100 FE/t for a Mk.1). */
    private static final int SHARE = 10;

    private PoleCharging() {}

    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        // every tick, because a pole only holds about two ticks of what goes through it
        if (event.getEntity() instanceof ServerPlayer player) charge(player);
    }

    /** Gives one tick's worth of power. */
    public static void charge(Player player) {
        SimpleEnergyHandler source = null;
        int left = 0;
        var carried = new java.util.ArrayList<ItemAccess>(Worn.curios(player));
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (!player.getInventory().getItem(slot).isEmpty()) carried.add(ItemAccess.forPlayerSlot(player, slot));
        }
        for (ItemAccess access : carried) {
            if (source != null && left <= 0) break;
            EnergyHandler item = access.getCapability(Capabilities.Energy.ITEM);
            if (item == null || item.getAmountAsLong() >= item.getCapacityAsLong()) continue;
            if (source == null) {
                PowerPoleBlockEntity pole = poweredPole(player, RANGE);
                PersonalPowerLinkBlockEntity link = pole == null ? PersonalPowerLinkBlockEntity.of(player.getUUID()) : null;
                if (pole == null && link == null) return;
                source = pole != null ? pole.energyCap : link.energyCap;
                left = pole != null ? rate(pole) : PersonalPowerLinkBlockEntity.RATE;
            }
            try (Transaction tx = Transaction.openRoot()) { // the link takes no power out by itself, so the source is set by hand
                int moved = item.insert(Math.min(left, source.getAmountAsInt()), tx);
                tx.commit();
                source.set(source.getAmountAsInt() - moved);
                left -= moved;
            }
        }
    }

    private static int rate(PowerPoleBlockEntity pole) {
        return pole.getBlockState().getBlock() instanceof PowerPoleBlock block ? block.capacity / SHARE
                : pole.getBlockState().getBlock() instanceof PowerConnectorBlock connector ? connector.capacity / SHARE : 100;
    }

    /** The powered pole within {@code range} that charges fastest. */
    static @Nullable PowerPoleBlockEntity poweredPole(Player player, int range) {
        BlockPos at = player.blockPosition();
        PowerPoleBlockEntity best = null;
        for (int x = SectionPos.blockToSectionCoord(at.getX() - range); x <= SectionPos.blockToSectionCoord(at.getX() + range); x++) {
            for (int z = SectionPos.blockToSectionCoord(at.getZ() - range); z <= SectionPos.blockToSectionCoord(at.getZ() + range); z++) {
                LevelChunk chunk = player.level().getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof PowerPoleBlockEntity pole && !(be instanceof PowerInterfaceBlockEntity) && pole.energyCap.getAmountAsInt() > 0 && pole.getBlockPos().closerThan(at, range)
                            && (best == null || rate(pole) > rate(best))) best = pole;
                }
            }
        }
        return best;
    }
}
