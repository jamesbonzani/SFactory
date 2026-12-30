package com.kingcast25.sfactory.entity;

import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A flight from a Launcher, in an arc to where it aims. Hitting something ends it, and so does sneaking. On the way to a Catcher both leave the player falling slowly;
 * without one every end leaves them falling with the speed and the height they had, so how they land is up to them.
 */
public class LaunchRide extends Ride {

    /** Blocks per tick over the ground: 40 a second. */
    private static final double SPEED = 2;
    private static final double MOST_HEIGHT = 100;
    /** It slows down over the last blocks to a Catcher. Without one, the player falls by themselves over the last few. */
    private static final double BRAKES = 14, FREE = 4;
    /** How long the player still falls slowly after an early end, in ticks. */
    private static final int SLOW_FALL = 400;

    private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
    private boolean caught;
    private double done, highest;

    public LaunchRide(EntityType<? extends LaunchRide> type, Level level) { super(type, level); }

    public static void start(LivingEntity rider, Vec3 from, Vec3 to, boolean caught) {
        LaunchRide ride = new LaunchRide(ModEntities.LAUNCH_RIDE.get(), rider.level());
        ride.from = from;
        ride.to = to;
        ride.caught = caught;
        ride.highest = from.y;
        ride.start(rider, from);
        if (caught) ride.slowFall(rider);
    }

    /** Where a flight is after {@code t} of its way, from 0 to 1. */
    public static Vec3 point(Vec3 from, Vec3 to, double t) {
        double length = to.subtract(from).horizontalDistance();
        // high enough to leave upwards and come down from above, also if one end is far below the other
        double height = Math.max(Math.min(MOST_HEIGHT, length / 4), Math.abs(to.y - from.y) / 4 + length / 16);
        return from.lerp(to, t).add(0, 4 * height * t * (1 - t), 0);
    }

    /** Ambient, which tells it from the effect of a potion. It lasts beyond the flight, also when the player leaves the game. */
    private void slowFall(LivingEntity rider) {
        if (!rider.hasEffect(MobEffects.SLOW_FALLING)) rider.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SLOW_FALL, 0, true, false, true));
    }

    private double length() { return Math.max(1, to.subtract(from).horizontalDistance()); }

    /** However it ends. */
    @Override
    protected void removePassenger(Entity rider) {
        super.removePassenger(rider);
        if (caught || level().isClientSide()) return;
        Vec3 speed = point(from, to, (done + SPEED) / length()).subtract(point(from, to, done / length()));
        rider.setDeltaMovement(speed);
        if (rider instanceof ServerPlayer player) player.setKnownMovement(speed); // the teleport that sets them down goes on with that
        rider.fallDistance = highest - getY();
        rider.syncVelocity = true; // tells the client of the player
    }

    private void land(ServerLevel level, LivingEntity rider) {
        ejectPassengers();
        BlockPos below = BlockPos.containing(to.subtract(0, 0.1, 0));
        if (!level.getBlockState(below).is(ModBlocks.CATCHER.get())) return;
        MobEffectInstance ours = rider.getEffect(MobEffects.SLOW_FALLING);
        if (ours != null && ours.isAmbient()) rider.removeEffect(MobEffects.SLOW_FALLING);
        level.playSound(null, below, SoundEvents.WOOL_FALL, SoundSource.PLAYERS, 1.5f, 0.7f);
        level.sendParticles(ParticleTypes.CLOUD, to.x, to.y, to.z, 20, 0.5, 0.1, 0.5, 0.05);
    }

    @Override
    protected void step(ServerLevel level, LivingEntity rider) {
        double length = length();
        double speed = caught ? SPEED * Math.clamp((length - done) / BRAKES, 0.15, 1) : SPEED;
        double before = done;
        // in small steps, so that it doesn't jump through walls
        for (int i = 1; i <= 4; i++) {
            Vec3 next = point(from, to, Math.min(1, (before + speed * i / 4) / length));
            if (!level.isPositionEntityTicking(BlockPos.containing(next))) break;
            if (!level.noCollision(rider, bodyAt(rider, next))) {
                ejectPassengers();
                return;
            }
            done = before + speed * i / 4;
            setPos(next);
            highest = Math.max(highest, next.y);
        }
        if (caught) slowFall(rider);
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 1, 0.1, 0.1, 0.1, 0);
        if (!caught && done >= length - FREE) ejectPassengers();
        else if (done >= length) land(level, rider);
    }
}
