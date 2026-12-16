package com.kingcast25.sfactory.entity;

import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.item.ChainsawItem;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A vehicle you drive with the movement keys: forward and back speed up and brake, left and right steer. It climbs one block,
 * burns furnace fuel while it moves, and carries {@link #SLOTS} slots of cargo (sneak and use it to open them).
 * Like a boat, whoever drives moves it on their own client; Truck Stations load and unload it.
 */
public class Truck extends VehicleEntity implements HasCustomInventoryScreen, ContainerEntity {

    public static final int SLOTS = 54;
    /** In furnace ticks: a piece of coal is 1,600. */
    public static final int FUEL_CAPACITY = 32_000;
    /** In blocks per tick. */
    private static final float TOP_SPEED = 0.5f, ACCELERATION = 0.02f, BRAKE = 0.05f, REVERSE = 0.15f;
    /** In degrees per tick at speed. */
    private static final float TURN = 4;

    private static final EntityDataAccessor<Integer> FUEL = SynchedEntityData.defineId(Truck.class, EntityDataSerializers.INT);

    private NonNullList<ItemStack> cargo = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private boolean forward, back, left, right;
    private float speed, turned;
    private @Nullable Vec3 lastPosition;

    public Truck(EntityType<? extends Truck> type, Level level) { super(type, level); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(FUEL, 0);
    }

    public int fuel() { return entityData.get(FUEL); }

    private void setFuel(int fuel) { entityData.set(FUEL, fuel); }

    /** The driver's keys, from their client. */
    public void setInput(boolean forward, boolean back, boolean left, boolean right) {
        this.forward = forward;
        this.back = back;
        this.left = left;
        this.right = right;
    }

    // ---------------------------------------------------------------- driving

    @Override
    public void tick() {
        if (getHurtTime() > 0) setHurtTime(getHurtTime() - 1);
        if (getDamage() > 0) setDamage(getDamage() - 1);
        super.tick();
        if (isLocalInstanceAuthoritative()) {
            if (!(getControllingPassenger() instanceof Player)) setInput(false, false, false, false);
            drive();
            move(MoverType.SELF, getDeltaMovement());
        } else {
            setDeltaMovement(Vec3.ZERO);
            turned = 0;
        }
        if (level() instanceof ServerLevel) burnFuel();
    }

    private void drive() {
        boolean fuelled = fuel() > 0;
        if (fuelled && forward) speed = speed < 0 ? Math.min(0, speed + BRAKE) : Math.min(TOP_SPEED, speed + ACCELERATION);
        else if (fuelled && back) speed = speed > 0 ? Math.max(0, speed - BRAKE) : Math.max(-REVERSE, speed - ACCELERATION);
        else speed *= onGround() ? 0.9f : 0.98f;
        if (Math.abs(speed) < 0.002f) speed = 0;
        turned = (left == right ? 0 : left ? -TURN : TURN) * Math.signum(speed) * Math.min(1, Math.abs(speed) / 0.1f);
        setYRot(getYRot() + turned);
        double fall = onGround() ? 0 : (getDeltaMovement().y - 0.08) * 0.98;
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        setDeltaMovement(-Mth.sin(yaw) * speed, fall, Mth.cos(yaw) * speed);
    }

    /** On the server, which only sees where the driver moved it. */
    private void burnFuel() {
        Vec3 now = position();
        if (lastPosition != null && now.subtract(lastPosition).horizontalDistanceSqr() > 1e-4 && fuel() > 0) setFuel(fuel() - 1);
        lastPosition = now;
    }

    @Override
    public float maxUpStep() { return 1.0f; }

    @Override
    protected InterpolationHandler createInterpolationHandler() { return LinearInterpolationHandler.create(this, 3); }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player driver ? driver : super.getControllingPassenger();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) { return getPassengers().isEmpty(); }

    /** In the cab, which is at the front. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return new Vec3(0, 0.3, 0.6).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** The driver turns with the truck. */
    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunction) {
        super.positionRider(passenger, moveFunction);
        if (passenger.isLocalInstanceAuthoritative()) {
            passenger.setYRot(passenger.getYRot() + turned);
            passenger.setYHeadRot(passenger.getYHeadRot() + turned);
        }
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) { return true; }

    @Override
    public boolean canCollideWith(Entity entity) { return (entity.canBeCollidedWith(this) || entity.isPushable()) && !isPassengerOfSameVehicle(entity); }

    @Override
    public boolean isPushable() { return true; }

    @Override
    public boolean isPickable() { return !isRemoved(); }

    @Override
    public void animateHurt(float yaw) {
        setHurtDir(-getHurtDir());
        setHurtTime(10);
        setDamage(getDamage() * 11);
    }

    // ---------------------------------------------------------------- using it

    /** Fuel goes in, sneaking opens the cargo, anything else gets in. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        ItemStack held = player.getItemInHand(hand);
        if (held.has(DataComponents.COOKING_FUEL)) {
            if (level() instanceof ServerLevel server) {
                int each = ChainsawItem.burnTime(server, held), used = each <= 0 ? 0 : Math.min(held.getCount(), (FUEL_CAPACITY - fuel()) / each);
                if (used > 0) {
                    setFuel(fuel() + used * each);
                    if (!player.hasInfiniteMaterials()) held.shrink(used);
                }
                player.sendOverlayMessage(describeFuel());
            }
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive()) return interactWithContainerVehicle(player);
        if (!level().isClientSide() && !player.startRiding(this)) return InteractionResult.PASS;
        return InteractionResult.SUCCESS;
    }

    public Component describeFuel() { return Component.literal("Fuel: " + fuel() * 100 / FUEL_CAPACITY + "%"); }

    @Override
    public void openCustomInventoryScreen(Player player) { player.openMenu(this); }

    @Override
    protected Item getDropItem() { return ModItems.TRUCK.get(); }

    @Override
    public ItemStack getPickResult() { return new ItemStack(ModItems.TRUCK.get()); }

    @Override
    public void destroy(ServerLevel level, DamageSource source) {
        destroy(level, getDropItem());
        chestVehicleDestroyed(source, level, this);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy()) Containers.dropContents(level(), this, this);
        super.remove(reason);
    }

    // ---------------------------------------------------------------- cargo

    @Override
    public int getContainerSize() { return SLOTS; }

    @Override
    public ItemStack getItem(int slot) { return getChestVehicleItem(slot); }

    @Override
    public ItemStack removeItem(int slot, int count) { return removeChestVehicleItem(slot, count); }

    @Override
    public ItemStack removeItemNoUpdate(int slot) { return removeChestVehicleItemNoUpdate(slot); }

    @Override
    public void setItem(int slot, ItemStack stack) { setChestVehicleItem(slot, stack); }

    @Override
    public SlotAccess getSlot(int slot) { return getChestVehicleSlot(slot); }

    @Override
    public void setChanged() {}

    @Override
    public boolean stillValid(Player player) { return isChestVehicleStillValid(player); }

    @Override
    public void clearContent() { clearChestVehicleContent(); }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) { return ChestMenu.sixRows(id, inventory, this); }

    @Override
    public NonNullList<ItemStack> getItemStacks() { return cargo; }

    @Override
    public void clearItemStacks() { cargo = NonNullList.withSize(SLOTS, ItemStack.EMPTY); }

    @Override
    public @Nullable ResourceKey<LootTable> getContainerLootTable() { return null; }

    @Override
    public void setContainerLootTable(@Nullable ResourceKey<LootTable> lootTable) {}

    @Override
    public long getContainerLootTableSeed() { return 0; }

    @Override
    public void setContainerLootTableSeed(long seed) {}

    // ---------------------------------------------------------------- saving

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        addChestVehicleSaveData(output);
        output.putInt("fuel", fuel());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        readChestVehicleSaveData(input);
        setFuel(input.getIntOr("fuel", 0));
    }
}
