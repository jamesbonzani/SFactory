package com.kingcast25.sfactory.entity;

import com.kingcast25.sfactory.init.ModEntities;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/** A rod in flight. What it does depends on the item it was shot as. */
public class Rebar extends AbstractArrow {

    public static final float SPEED = 4;
    /** How hard a rod hits close by. */
    public static final int IRON = 8, STEEL = 14, EXPLOSIVE = 8, DEPLETED_URANIUM = 22;
    private static final float BLAST = 3;

    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(Rebar.class, EntityDataSerializers.ITEM_STACK);

    public Rebar(EntityType<? extends Rebar> type, Level level) {
        super(type, level);
    }

    public Rebar(Level level, LivingEntity owner, ItemStack rod, ItemStack gun) {
        super(ModEntities.REBAR.get(), owner, level, rod, gun);
        setUp();
    }

    private void setUp() {
        entityData.set(ITEM, getPickupItemStackOrigin().copy());
        int damage = item().is(ModItems.DEPLETED_URANIUM_REBAR.get()) ? DEPLETED_URANIUM : item().is(ModItems.STEEL_REBAR.get()) ? STEEL : isExplosive() ? EXPLOSIVE : IRON;
        setBaseDamage((damage - 0.5) / SPEED); // rounded up, and the air slows it a little
    }

    public ItemStack item() { return entityData.get(ITEM); }

    private boolean isExplosive() { return item().is(ModItems.EXPLOSIVE_REBAR.get()); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ITEM, ItemStack.EMPTY);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setUp();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        explode();
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        explode();
    }

    /** Hurts what is around it, but breaks no blocks. */
    private void explode() {
        if (level().isClientSide() || !isExplosive()) return;
        level().explode(this, getX(), getY(), getZ(), BLAST, Level.ExplosionInteraction.NONE);
        discard();
    }

    @Override
    protected ItemStack getDefaultPickupItem() { return new ItemStack(ModItems.IRON_ROD.get()); }
}
