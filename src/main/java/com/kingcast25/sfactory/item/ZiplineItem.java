package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.entity.ZiplineRide;
import com.kingcast25.sfactory.world.Wire;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/** Hooks onto the power wire the player looks at and pulls them along it, see {@link ZiplineRide}. */
public class ZiplineItem extends Item {

    /** How far from the eyes a wire can be. */
    private static final double REACH = 6;
    /** How well the player has to look at it, as a cosine. */
    private static final double AIM = 0.8;

    public ZiplineItem(Properties props) { super(props); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player.getVehicle() instanceof ZiplineRide) player.stopRiding();
        else if (!player.isPassenger()) player.sendOverlayMessage(Component.literal(hook(level, player)));
        return InteractionResult.SUCCESS;
    }

    /** Returns what to tell the player. */
    private static String hook(Level level, Player player) {
        Vec3 eyes = player.getEyePosition(), look = player.getLookAngle();
        PowerPoleBlockEntity from = null;
        BlockPos to = null;
        double best = AIM, done = 0;
        int cx = player.chunkPosition().x(), cz = player.chunkPosition().z(), chunks = PowerPoleBlockEntity.HV_RANGE / 16;
        for (int x = cx - chunks; x <= cx + chunks; x++) {
            for (int z = cz - chunks; z <= cz + chunks; z++) {
                if (!level.hasChunk(x, z)) continue;
                LevelChunk chunk = level.getChunk(x, z);
                for (var be : chunk.getBlockEntities().values()) {
                    if (!(be instanceof PowerPoleBlockEntity pole)) continue;
                    for (BlockPos other : pole.connections) {
                        if (!level.isLoaded(other) || !ZiplineRide.isPole(level, other)) continue;
                        Wire wire = Wire.between(level, pole.getBlockPos(), other);
                        // both poles list the wire, and one of them is the way the player looks
                        if (wire.b().subtract(wire.a()).dot(look) < 0) continue;
                        for (double d = 0; d < wire.length() - 1; d += 0.5) {
                            Vec3 way = wire.at(d / wire.length()).subtract(eyes);
                            double aim = way.normalize().dot(look);
                            if (way.length() > REACH || aim <= best) continue;
                            best = aim;
                            from = pole;
                            to = other;
                            done = d;
                        }
                    }
                }
            }
        }
        if (from == null) return "Look at a power wire between two poles";
        if (!from.carriesPower()) return "This line carries no power";
        ZiplineRide.start(player, from.getBlockPos(), to, done);
        return "Look the way you want to go, sneak to let go";
    }
}
