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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import com.kingcast25.sfactory.block.entity.DronePortBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/** Only shows where a Drone Port's drone is; the port moves it, and it is gone once the port stops doing so. It is never saved. */
public class Drone extends Entity {

    private int unmoved;
    /** Only on the server. */
    private @Nullable DronePortBlockEntity port;

    public Drone(EntityType<? extends Drone> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Called by its port every tick. */
    public void flyTo(DronePortBlockEntity port, Vec3 at, float yaw) {
        this.port = port;
        setCustomName(port.droneName());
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
    public boolean isCustomNameVisible() { return hasCustomName(); }

    @Override
    public boolean isPickable() { return true; }

    /** A renamed Name Tag names it, without being used up. Anything else opens its port, which it covers while it is home. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        ItemStack held = player.getItemInHand(hand);
        if (port == null) return InteractionResult.SUCCESS;
        if (held.is(Items.NAME_TAG) && held.has(DataComponents.CUSTOM_NAME)) port.nameDrone(held.get(DataComponents.CUSTOM_NAME));
        else if (port.isHome()) port.getBlockState().useWithoutItem(level(), player, new BlockHitResult(Vec3.atCenterOf(port.getBlockPos()), Direction.UP, port.getBlockPos(), false));
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return false; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {}

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}
}
