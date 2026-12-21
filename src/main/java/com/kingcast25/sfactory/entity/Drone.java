package com.kingcast25.sfactory.entity;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.SteppedInterpolationHandler;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Only shows where a Drone Port's drone is; the port moves it, and it is gone once the port stops doing so. It is never saved. */
public class Drone extends Entity {

    private int unmoved;

    public Drone(EntityType<? extends Drone> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Called by its port every tick. */
    public void flyTo(Vec3 at, float yaw) {
        unmoved = 0;
        setPos(at);
        setYRot(yaw);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && ++unmoved > 2) discard();
    }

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
