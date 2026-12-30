package com.kingcast25.sfactory.entity;

import com.kingcast25.sfactory.block.PowerConnectorBlock;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.init.ModEntities;
import com.kingcast25.sfactory.world.Wire;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Hangs a player from a power line and pulls them along, from pole to pole, while the line carries power. */
public class ZiplineRide extends Ride {

    /** Blocks per tick: 12 a second. */
    public static final double SPEED = 0.6;
    /** From the wire down to the feet, and how much of it the player can pull up their legs to get over something. */
    private static final double HANG = 2.1, LEGS = 1.2;
    /** Where to hang on a pole that is the last one: this far from it, so the player doesn't end up inside. */
    private static final double SHORT = 1;

    private BlockPos from = BlockPos.ZERO, to = BlockPos.ZERO;
    private double done;
    /** The line lost its power, so it goes only as far as the next pole. */
    private boolean coasting;

    public ZiplineRide(EntityType<? extends ZiplineRide> type, Level level) { super(type, level); }

    /** Rides from {@code from} to {@code to}, starting {@code done} blocks along the wire. */
    public static ZiplineRide start(LivingEntity rider, BlockPos from, BlockPos to, double done) {
        ZiplineRide ride = new ZiplineRide(ModEntities.ZIPLINE_RIDE.get(), rider.level());
        ride.from = from;
        ride.to = to;
        ride.done = done;
        Wire wire = Wire.between(rider.level(), from, to);
        Vec3 at = ride.feet(rider, wire.at(done / wire.length()));
        ride.start(rider, at == null ? rider.position() : at);
        return ride;
    }

    @Override
    protected void step(ServerLevel level, LivingEntity rider) {
        if (!level.isLoaded(to)) return; // until it is
        if (!(level.getBlockEntity(from) instanceof PowerPoleBlockEntity pole) || !pole.connections.contains(to)) {
            ejectPassengers();
            return;
        }
        coasting |= !pole.carriesPower();
        Wire wire = Wire.between(level, from, to);
        done += SPEED;
        if (done > wire.length() - SHORT) {
            BlockPos next = coasting ? null : next(level, rider, wire);
            if (next == null) {
                ejectPassengers();
                return;
            }
            if (done >= wire.length()) {
                done -= wire.length();
                from = to;
                to = next;
                wire = Wire.between(level, from, to);
            }
        }
        Vec3 feet = feet(rider, wire.at(Math.min(1, done / wire.length())));
        if (feet == null) {
            ejectPassengers();
            return;
        }
        if (!moveOn(level, feet)) done -= SPEED;
        else if (tickCount % 5 == 0) level.playSound(null, blockPosition(), SoundEvents.CHAIN_STEP, SoundSource.PLAYERS, 0.4f, 1.6f);
    }

    /** The wire to go on with: of those that don't turn back, the one the player looks along the most. */
    private @Nullable BlockPos next(ServerLevel level, LivingEntity rider, Wire wire) {
        Vec3 way = wire.b().subtract(wire.a()).multiply(1, 0, 1).normalize(), look = rider.getLookAngle();
        BlockPos best = null;
        double most = Double.NEGATIVE_INFINITY;
        for (BlockPos other : level.getBlockEntity(to) instanceof PowerPoleBlockEntity pole ? pole.connections : java.util.List.<BlockPos>of()) {
            Vec3 on = Vec3.atLowerCornerOf(other.subtract(to)).normalize();
            if (other.equals(from) || way.dot(on) < -0.5 || look.dot(on) <= most || !isPole(level, other)) continue;
            best = other;
            most = look.dot(on);
        }
        return best;
    }

    /** Whether a wire goes on there. Poles in chunks that aren't loaded count, because the ride waits for them. */
    public static boolean isPole(Level level, BlockPos pos) { return !level.isLoaded(pos) || level.getBlockEntity(pos) instanceof PowerPoleBlockEntity; }

    /** Where the feet are under this point of a wire, or null if something is in the way there. */
    private @Nullable Vec3 feet(LivingEntity rider, Vec3 wire) {
        for (double up = 0; up <= LEGS; up += 0.05) {
            Vec3 feet = wire.subtract(0, HANG - up, 0);
            if (isFree(bodyAt(rider, feet))) return feet;
        }
        return null;
    }

    private boolean isFree(AABB body) {
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(body.getMinPosition()), BlockPos.containing(body.getMaxPosition()))) {
            BlockState state = level().getBlockState(pos);
            if (state.getBlock() instanceof PowerPoleBlock || state.getBlock() instanceof PowerConnectorBlock) continue; // past those it swings
            if (state.getCollisionShape(level(), pos).toAabbs().stream().anyMatch(box -> box.move(pos).intersects(body))) return false;
        }
        return true;
    }
}
