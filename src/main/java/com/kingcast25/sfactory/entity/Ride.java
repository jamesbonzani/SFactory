package com.kingcast25.sfactory.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SteppedInterpolationHandler;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Something unseen that carries a player along a path, until they sneak or it ends. It is where their feet are. */
public abstract class Ride extends Entity {

    /** The game saves what a player rides together with them, but not this, so a ride that was loaded ends. */
    private boolean started;

    protected Ride(EntityType<? extends Ride> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    protected void start(LivingEntity rider, Vec3 at) {
        started = true;
        setPos(at);
        level().addFreshEntity(this);
        rider.startRiding(this, true, true);
    }

    /** Moves on by a tick on the server. Ends the ride by ejecting the rider. */
    protected abstract void step(ServerLevel level, LivingEntity rider);

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (!started || !(getFirstPassenger() instanceof LivingEntity rider)) {
            ejectPassengers();
            discard();
            return;
        }
        rider.resetFallDistance();
        step(level, rider);
    }

    /** Goes there, or waits while that chunk isn't loaded yet. */
    protected boolean moveOn(ServerLevel level, Vec3 to) {
        if (!level.isPositionEntityTicking(BlockPos.containing(to))) return false;
        setPos(to);
        return true;
    }

    protected static AABB bodyAt(LivingEntity rider, Vec3 feet) { return rider.getDimensions(rider.getPose()).makeBoundingBox(feet).deflate(0.05); }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) { return passenger.getVehicleAttachmentPoint(this); }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) { return position(); }

    @Override
    public boolean shouldRiderSit() { return false; }

    /** Clients glide between the positions the server sends, instead of jumping to each. */
    @Override
    protected InterpolationHandler createInterpolationHandler() { return SteppedInterpolationHandler.create(this); }

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return false; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {}

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}
}
