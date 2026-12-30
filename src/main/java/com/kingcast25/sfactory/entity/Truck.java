package com.kingcast25.sfactory.entity;

import com.kingcast25.sfactory.init.ModDataComponents;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.init.ModSounds;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.gamerules.GameRules;
import com.kingcast25.sfactory.item.ChainsawItem;
import com.kingcast25.sfactory.item.RouteCopierItem;
import net.minecraft.core.BlockPos;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * A vehicle you drive with the movement keys: forward and back speed up and brake, left and right steer. It climbs one block,
 * burns furnace fuel while it moves, and carries {@link #SLOTS} slots of cargo (sneak and use it to open them).
 * Like a boat, whoever drives moves it on their own client; Truck Stations load and unload it.
 * <p>
 * A driver can record a loop ({@link #toggleRecording}); the truck then drives that loop on the server, also with someone on it,
 * until the autopilot is paused ({@link #togglePause}).
 * Where the road ahead isn't loaded, {@link TruckTransit} takes it and moves it along the loop until it reaches loaded chunks again.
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

    /** What it does about its route, for its rider's client. */
    public enum Mode { NONE, AUTOPILOT, PAUSED, RECORDING }

    /** RGB, or -1 for its usual orange. */
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(Truck.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(Truck.class, EntityDataSerializers.INT);
    /** Where the recording began. */
    private static final EntityDataAccessor<Optional<BlockPos>> START = SynchedEntityData.defineId(Truck.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    /** A recording ends this close to where it began. */
    public static final int CLOSE = 3;
    /** The autopilot only goes on this close to its route, because it drives straight back to it. */
    private static final int BACK = 16;

    private NonNullList<ItemStack> cargo = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    /** A loop of points about a block apart, and the one the autopilot drives to. */
    private List<Vec3> route = List.of();
    private ResourceKey<Level> routeIn = Level.OVERWORLD;
    private int next;
    private @Nullable List<Vec3> recording;
    /** Ticks a station still holds the truck, and ticks it hasn't moved on autopilot. */
    private int held, stuck;
    private boolean inTransit, wasDriven, paused;
    /** The station that filled its tank last, where TruckTransit fills it too. */
    private @Nullable BlockPos refuelStop;
    private boolean forward, back;
    /** From -1 (left) to 1 (right). */
    private float steer;
    private float speed, turned;
    private @Nullable Vec3 lastPosition;

    public Truck(EntityType<? extends Truck> type, Level level) { super(type, level); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(FUEL, 0);
        data.define(COLOUR, -1);
        data.define(MODE, 0);
        data.define(START, Optional.empty());
    }

    public Mode mode() { return Mode.values()[entityData.get(MODE)]; }

    public Optional<BlockPos> recordingStart() { return entityData.get(START); }

    private void showMode() {
        entityData.set(MODE, (recording != null ? Mode.RECORDING : route.isEmpty() ? Mode.NONE : paused ? Mode.PAUSED : Mode.AUTOPILOT).ordinal());
        entityData.set(START, recording == null ? Optional.empty() : Optional.of(BlockPos.containing(recording.getFirst())));
    }

    public int fuel() { return entityData.get(FUEL); }

    public void setFuel(int fuel) { entityData.set(FUEL, fuel); }

    public int colour() { return entityData.get(COLOUR); }

    public void setColour(int rgb) { entityData.set(COLOUR, rgb); }

    /** The truck as an item, with only its colour. */
    public ItemStack asItem() {
        ItemStack truck = new ItemStack(ModItems.TRUCK.get());
        if (colour() != -1) truck.set(DataComponents.DYED_COLOR, new DyedItemColor(colour()));
        return truck;
    }

    private long honkedAt;

    /** A chord of two notes, at most twice a second. */
    public void honk() {
        if (level().getGameTime() - honkedAt < 10) return;
        honkedAt = level().getGameTime();
        for (float pitch : new float[]{0.8f, 1}) level().playSound(null, this, ModSounds.TRUCK_HORN.get(), SoundSource.NEUTRAL, 3, pitch);
    }

    /** A name can be read from afar, as it is there to tell trucks apart. */
    @Override
    public boolean isCustomNameVisible() { return hasCustomName(); }

    /** The driver's keys, from their client. */
    public void setInput(boolean forward, boolean back, boolean left, boolean right) {
        this.forward = forward;
        this.back = back;
        this.steer = left == right ? 0 : left ? -1 : 1;
    }

    public List<Vec3> route() { return route; }

    public int next() { return next; }

    /** For TruckTransit, which moves it while it isn't in the world. */
    void moved(int next, int fuel) {
        this.next = next;
        setFuel(fuel);
    }

    public void setRoute(List<Vec3> route) {
        this.route = List.copyOf(route);
        routeIn = level().dimension();
        next = 0;
        paused = false;
        showMode();
    }

    /** Its route for an item, or null. */
    public @Nullable TruckRoute savedRoute() { return route.isEmpty() ? null : new TruckRoute(routeIn, route); }

    /** Takes a route from an item, and says whether it is close enough to go on from here. Else it is paused until someone drives it there. */
    public boolean follow(TruckRoute saved) {
        setRoute(saved.points());
        routeIn = saved.dimension();
        wasDriven = true; // so that it starts where the route is nearest
        paused = !isNearRoute();
        showMode();
        return !paused;
    }

    private boolean isNearRoute() { return routeIn == level().dimension() && route.stream().anyMatch(point -> point.closerThan(position(), BACK)); }

    /** What to do when it isn't near its route. */
    public String tooFar() { return routeIn == level().dimension() ? "Too far from the route: drive within " + BACK + " blocks of it" : "The route is in another dimension"; }

    /** The rider takes over from the autopilot, or lets it carry on. It stays paused when they get off. */
    public void togglePause(Player rider) {
        if (route.isEmpty()) return;
        if (paused && !isNearRoute()) {
            rider.sendOverlayMessage(Component.literal(tooFar()));
            return;
        }
        paused = !paused;
        setInput(false, false, false, false);
        speed = 0;
        wasDriven = !paused; // it may have been driven elsewhere
        showMode();
        rider.sendOverlayMessage(Component.literal(paused ? "Autopilot paused: you drive" : "Autopilot on"));
    }

    /** Called by a station that moved items to or from it, or has a redstone signal. */
    public void hold() { held = 10; }

    public boolean isHeld() { return held > 0; }

    /** Whether a station holds it this tick. */
    boolean waits() { return held > 0 && held-- > 0; }

    public @Nullable BlockPos refuelStop() { return refuelStop; }

    public void setRefuelStop(BlockPos station) { refuelStop = station; }

    /** Starts recording a route at the truck, or stops and forgets it. */
    public void toggleRecording(Player driver) {
        if (mode() == Mode.AUTOPILOT) {
            driver.sendOverlayMessage(Component.literal("Pause the autopilot before you record a new route"));
            return;
        }
        boolean stop = recording != null;
        recording = stop ? null : new ArrayList<>(List.of(position()));
        setRoute(List.of());
        if (stop) {
            driver.sendOverlayMessage(Component.literal("Route cleared"));
        } else {
            driver.sendOverlayMessage(Component.literal("Recording: drive a loop back to here"));
        }
    }

    private void record(Player driver) {
        if (recording == null) return;
        Vec3 now = position();
        if (now.distanceTo(recording.getLast()) >= 1) recording.add(now);
        if (recording.size() > 16 && now.subtract(recording.getFirst()).horizontalDistance() < CLOSE) {
            List<Vec3> recorded = recording;
            recording = null;
            setRoute(recorded);
            driver.sendOverlayMessage(Component.literal("Route saved: " + route.size() + " blocks. It drives itself now"));
        }
    }

    // ---------------------------------------------------------------- driving

    @Override
    public void tick() {
        if (getHurtTime() > 0) setHurtTime(getHurtTime() - 1);
        if (getDamage() > 0) setDamage(getDamage() - 1);
        super.tick();
        boolean driven = getControllingPassenger() instanceof Player;
        if (level() instanceof ServerLevel && onAutopilot() && !isVehicle()) TruckTransit.DRIVING.add(this);
        if (isLocalInstanceAuthoritative()) {
            if (!driven) setInput(false, false, false, false);
            if (!driven && !route.isEmpty() && !paused && level() instanceof ServerLevel) autopilot();
            drive();
            move(MoverType.SELF, getDeltaMovement());
        } else {
            setDeltaMovement(Vec3.ZERO);
            speed = turned = 0; // or it would go on at its old speed once this side moves it again
        }
        if (level() instanceof ServerLevel) {
            wasDriven = driven;
            if (getControllingPassenger() instanceof Player driver) record(driver);
            burnFuel();
        }
    }

    /** Whether it drives itself now: a route, not paused, and fuel. */
    boolean onAutopilot() { return !route.isEmpty() && !paused && fuel() > 0; }

    private float turnTo(Vec3 target) {
        Vec3 to = target.subtract(position());
        return Mth.wrapDegrees((float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG) - getYRot());
    }

    private double distanceTo(Vec3 target) { return target.subtract(position()).horizontalDistance(); }

    /** Hands the truck to {@link TruckTransit}, which brings it back where it can drive again. */
    public void leave(ServerLevel level) {
        TruckTransit.get(level).add(this);
        inTransit = true;
        discard();
    }

    /** Whether a truck right ahead that goes the same way is held or queued itself. */
    private boolean isQueued() {
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
        return level().getEntitiesOfClass(Truck.class, getBoundingBox().move(ahead.scale(1.5)), other -> other != this && other.isHeld()
                && other.position().subtract(position()).dot(ahead) > 1 && Math.abs(Mth.wrapDegrees(other.getYRot() - getYRot())) < 90).size() > 0;
    }

    /** Steers to the next point of the route; slows down for sharp turns and stops while a station works on it. */
    private void autopilot() {
        if (isQueued()) hold();
        if (waits()) {
            speed = 0;
            return;
        }
        if (wasDriven) { // back onto the route where it's nearest
            for (int i = 0; i < route.size(); i++) if (route.get(i).distanceToSqr(position()) < route.get(next).distanceToSqr(position())) next = i;
        }
        // on to the next point when this one is reached, or close and passed (it would circle around it)
        Vec3 target = route.get(next);
        float turn = turnTo(target);
        for (int i = 0; i < route.size() && (distanceTo(target) < 2 || distanceTo(target) < 5 && Math.abs(turn) > 90); i++) {
            next = (next + 1) % route.size();
            target = route.get(next);
            turn = turnTo(target);
        }
        forward = true;
        if (Math.abs(turn) > 30) speed = Math.min(speed, 0.15f);
        steer = Mth.clamp(turn / Math.max(0.01f, TURN * Math.min(1, Math.abs(speed) / 0.1f)), -1, 1);
        // ponytail: a truck that can't get on (a block in the way) jumps to its next point after 3 seconds
        stuck = position().subtract(xo, yo, zo).horizontalDistanceSqr() < 4e-4 && fuel() > 0 ? stuck + 1 : 0;
        if (stuck > 60) {
            setPos(target);
            stuck = 0;
        }
    }

    private void drive() {
        boolean fuelled = fuel() > 0;
        if (fuelled && forward) speed = speed < 0 ? Math.min(0, speed + BRAKE) : Math.min(TOP_SPEED, speed + ACCELERATION);
        else if (fuelled && back) speed = speed > 0 ? Math.max(0, speed - BRAKE) : Math.max(-REVERSE, speed - ACCELERATION);
        else speed *= onGround() ? 0.9f : 0.98f;
        if (Math.abs(speed) < 0.002f) speed = 0;
        turned = steer * TURN * Math.signum(speed) * Math.min(1, Math.abs(speed) / 0.1f);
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

    /** On autopilot nobody does, so that the server moves it with its rider. */
    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        if (mode() == Mode.AUTOPILOT) return null;
        return getFirstPassenger() instanceof Player driver ? driver : super.getControllingPassenger();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) { return getPassengers().isEmpty(); }

    /** On the roof of the cab, which is at the front. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return new Vec3(0, 1.85, 0.9).yRot(-getYRot() * Mth.DEG_TO_RAD);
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

    /** A dye paints it, a wet sponge takes that off, and a renamed Name Tag names it. None of them is used up, as with belts and links. Returns whether it was one of those. */
    private boolean decorate(Player player, ItemStack held) {
        DyeColor dye = held.get(DataComponents.DYE);
        boolean clean = held.is(Items.WET_SPONGE), names = held.is(Items.NAME_TAG) && held.has(DataComponents.CUSTOM_NAME);
        if (player.isSecondaryUseActive() || dye == null && !clean && !names) return false;
        if (level().isClientSide()) return true;
        if (names) {
            setCustomName(held.getHoverName());
            return true;
        }
        setColour(clean ? -1 : dye.getTextureDiffuseColor() & 0xFFFFFF);
        level().playSound(null, this, clean ? SoundEvents.SPONGE_ABSORB : SoundEvents.DYE_USE, SoundSource.NEUTRAL, 1, 1);
        return true;
    }

    /** Fuel goes in, sneaking opens the cargo, anything else gets in. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof RouteCopierItem) {
            if (!level().isClientSide()) RouteCopierItem.use(held, player, this);
            return InteractionResult.SUCCESS;
        }
        if (decorate(player, held)) return InteractionResult.SUCCESS;
        if (held.has(DataComponents.COOKING_FUEL)) {
            if (level() instanceof ServerLevel server) {
                int used = refuel(server, held);
                if (!player.hasInfiniteMaterials()) held.shrink(used);
                player.sendOverlayMessage(describeFuel());
            }
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive()) return interactWithContainerVehicle(player);
        if (!level().isClientSide() && !player.startRiding(this)) return InteractionResult.PASS;
        return InteractionResult.SUCCESS;
    }

    /** Fills the tank with as much of {@code fuel} as fits, and says how many of it that takes. */
    public int refuel(ServerLevel level, ItemStack fuel) {
        int used = fits(level, fuel, fuel());
        setFuel(fuel() + used * ChainsawItem.burnTime(level, fuel));
        return used;
    }

    /** How many of {@code fuel} fit into a tank that has {@code tank} in it. */
    public static int fits(ServerLevel level, ItemStack fuel, int tank) {
        int each = ChainsawItem.burnTime(level, fuel);
        return each <= 0 ? 0 : Math.min(fuel.getCount(), (FUEL_CAPACITY - tank) / each);
    }

    public Component describeFuel() { return Component.literal("Fuel: " + fuel() * 100 / FUEL_CAPACITY + "%"); }

    @Override
    public void openCustomInventoryScreen(Player player) { player.openMenu(this); }

    @Override
    protected Item getDropItem() { return ModItems.TRUCK.get(); }

    @Override
    public ItemStack getPickResult() { return asItem(); }

    @Override
    public void destroy(ServerLevel level, DamageSource source) {
        kill(level);
        if (level.getGameRules().get(GameRules.ENTITY_DROPS)) { // as VehicleEntity does, but with the fuel, route and colour
            ItemStack truck = asItem();
            truck.set(DataComponents.CUSTOM_NAME, getCustomName());
            if (fuel() > 0) truck.set(ModDataComponents.TRUCK_FUEL, fuel());
            truck.set(ModDataComponents.TRUCK_ROUTE, savedRoute());
            spawnAtLocation(level, truck);
        }
        chestVehicleDestroyed(source, level, this);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy() && !inTransit) Containers.dropContents(level(), this, this);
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
        output.putInt("colour", colour());
        output.store("route", Vec3.CODEC.listOf(), route);
        output.store("route_dimension", Level.RESOURCE_KEY_CODEC, routeIn);
        output.putInt("next", next);
        output.putBoolean("paused", paused);
        output.storeNullable("refuel_stop", BlockPos.CODEC, refuelStop);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        readChestVehicleSaveData(input);
        setFuel(input.getIntOr("fuel", 0));
        setColour(input.getIntOr("colour", -1));
        route = input.read("route", Vec3.CODEC.listOf()).orElse(List.of());
        routeIn = input.read("route_dimension", Level.RESOURCE_KEY_CODEC).orElse(level().dimension());
        next = route.isEmpty() ? 0 : Math.floorMod(input.getIntOr("next", 0), route.size());
        paused = input.getBooleanOr("paused", false) || routeIn != level().dimension();
        refuelStop = input.read("refuel_stop", BlockPos.CODEC).orElse(null);
        showMode();
    }
}
