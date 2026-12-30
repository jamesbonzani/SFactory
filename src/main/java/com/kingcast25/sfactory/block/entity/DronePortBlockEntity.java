package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.entity.Drone;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModEntities;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.screen.DronePortMenu;
import com.kingcast25.sfactory.world.Links;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Stream;
import com.kingcast25.sfactory.network.VehiclesPayload;
import net.minecraft.core.component.DataComponents;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A port whose drone flies what came in along its route, and brings back what the stops have to send. The route is up to
 * {@link #STOPS} other ports of the same owner, set in the menu, or else the linked port. At each stop the drone drops what that
 * stop's filter lets through (everything without one) and takes what the stop has to send; it brings the rest home. The trip is
 * kept here, so it goes on where nobody is; {@link Drone} only shows it. A stop has to be loaded when the drone gets there.
 */
public class DronePortBlockEntity extends BlockEntity implements LinkEnd, WorldlyContainer, MenuProvider {

    /** 100 MW, as in Satisfactory, while the drone is out. */
    private static final int POWER = 500;
    /** Blocks per tick. */
    private static final double SPEED = 1;
    public static final int CARGO = 9, RECEIVED = 9, DRONE = 18, STOPS = 4;
    /** Seconds the drone waits at home between trips, so that it leaves with more; {@link #FULL} waits until every slot to send is full. */
    public static final int FULL = -1;
    public static final int[] WAITS = {0, 10, 30, 60, FULL};
    /** What the drone does at a stop. */
    public static final int BOTH = 0, DROP = 1, PICK_UP = 2;
    public static final int HOME = 0, OUT = 1, AWAY = 2, BACK = 3;
    /** The problem that is none: nothing to carry either way. */
    public static final int IDLE = 7;
    /** Why the drone waits, for the menu. */
    public static final List<String> PROBLEMS = List.of("", "Place another Drone Port to link it to this one", "Put a Drone in",
            "Needs power", "The other port is in another dimension", "The other port is not loaded", "The other port is full", "Nothing to send", "This port is full", "Waits before it leaves again",
            "Waits for a full load", "Stopped by a redstone signal");
    private static final int[] SIDES = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17};

    public final BurstPower energyCap = new BurstPower(POWER, this::setChanged);
    /** To send, received, and the drone. */
    private final NonNullList<ItemStack> items = NonNullList.withSize(DRONE + 1, ItemStack.EMPTY);
    private final NonNullList<ItemStack> cargo = NonNullList.withSize(CARGO, ItemStack.EMPTY);
    private final BlockPos[] stops = new BlockPos[STOPS];
    private final int[] actions = new int[STOPS];
    /** What each stop takes; empty takes everything. Ghost items, set in the menu. */
    public final SimpleContainer filters = new SimpleContainer(STOPS) {
        @Override public void setChanged() { DronePortBlockEntity.this.setChanged(); }
    };
    private int phase = HOME, ticks, trip, problem, wait, waited, leg;
    /** Where the drone flies from and to, or where it is while away. */
    private BlockPos from = BlockPos.ZERO, to = BlockPos.ZERO;
    private @Nullable Drone drone;
    /** Those that tick, on the server. */
    private static final Set<DronePortBlockEntity> LOADED = Collections.newSetFromMap(new WeakHashMap<>());

    public DronePortBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.DRONE_PORT.get(), pos, state); }

    private List<ItemStack> toSend() { return items.subList(0, RECEIVED); }

    private List<ItemStack> received() { return items.subList(RECEIVED, DRONE); }

    public boolean hasDrone() { return !items.get(DRONE).isEmpty(); }

    /** The name of the Drone item, which it keeps wherever it goes. */
    public @Nullable Component droneName() { return items.get(DRONE).get(DataComponents.CUSTOM_NAME); }

    public void nameDrone(Component name) {
        items.get(DRONE).set(DataComponents.CUSTOM_NAME, name);
        setChanged();
    }

    /** Where every loaded port's drone is, for maps. */
    public static Stream<VehiclesPayload.Vehicle> drones(ServerLevel level) {
        return LOADED.stream().filter(port -> port.level == level && !port.isRemoved() && port.hasDrone())
                .map(port -> new VehiclesPayload.Vehicle(true, Optional.ofNullable(port.droneName()), BlockPos.containing(port.dronePosition()), -1));
    }

    public boolean isHome() { return phase == HOME; }

    @Override
    public void tick() {
        LOADED.add(this);
        energyCap.tick(level, worldPosition);
        Direction front = getBlockState().getValue(LinkBlock.FACING);
        for (ItemStack stack : received()) {
            if (stack.isEmpty()) continue;
            if (Transfer.pushItem(level, worldPosition.relative(front), front, stack)) stack.shrink(1);
            break;
        }
        problem = fly();
        if (phase != HOME) {
            energyCap.work();
            setChanged();
        }
        showDrone();
    }

    private record Stop(BlockPos pos, ItemStack filter, int action) {
        boolean takes(ItemStack stack) { return filter.isEmpty() || stack.is(filter.getItem()); }
        boolean drops() { return action != PICK_UP; }
        boolean picksUp() { return action != DROP; }
    }

    /** The stops set in the menu, or the linked port if there are none and it is in this dimension. */
    private List<Stop> route() {
        List<Stop> route = new ArrayList<>();
        for (int i = 0; i < STOPS; i++) if (stops[i] != null) route.add(new Stop(stops[i], filters.getItem(i), actions[i]));
        GlobalPos at = Links.partner((ServerLevel) level, worldPosition);
        if (route.isEmpty() && at != null && at.dimension().equals(level.dimension())) route.add(new Stop(at.pos(), ItemStack.EMPTY, BOTH));
        return route;
    }

    private @Nullable DronePortBlockEntity port(BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof DronePortBlockEntity port ? port : null;
    }

    /** Takes the trip a tick further. Says why the drone waits, if it does. */
    private int fly() {
        if (phase == OUT || phase == BACK) {
            if (++ticks < trip) return 0;
            phase = phase == OUT ? AWAY : HOME;
            ticks = 0;
        }
        List<Stop> route = route();
        if (phase == HOME) {
            if (!move(cargo, received(), stack -> true)) return 8;
            if (!hasDrone()) return 2;
            if (route.isEmpty()) return Links.partner((ServerLevel) level, worldPosition) == null ? 1 : 4;
            if (!energyCap.ready()) return 3;
            if (level.hasNeighborSignal(worldPosition)) return 11;
            waited++;
            if (isEmpty(toSend()) && route.stream().filter(Stop::picksUp).map(stop -> port(stop.pos())).noneMatch(p -> p != null && !isEmpty(p.toSend()))) return IDLE;
            if (WAITS[wait] == FULL ? toSend().stream().anyMatch(stack -> stack.getCount() < stack.getMaxStackSize()) : waited < WAITS[wait] * 20) return WAITS[wait] == FULL ? 10 : 9;
            move(toSend(), cargo, stack -> true);
            waited = 0;
            leg = 0;
            return flyTo(worldPosition, route.getFirst().pos(), OUT);
        }
        // AWAY
        if (leg >= route.size()) return flyTo(to, worldPosition, BACK); // the route changed
        Stop stop = route.get(leg);
        if (Links.isKnown((ServerLevel) level, stop.pos())) {
            DronePortBlockEntity other = port(stop.pos());
            if (other == null) return 5;
            boolean emptied = !stop.drops() || move(cargo, other.received(), stop::takes);
            other.setChanged();
            if (!emptied) return 6;
            if (stop.picksUp()) move(other.toSend(), cargo, stack -> true);
        } // else the port is gone, and the drone flies on
        leg++;
        return leg < route.size() ? flyTo(to, route.get(leg).pos(), OUT) : flyTo(to, worldPosition, BACK);
    }

    private int flyTo(BlockPos start, BlockPos end, int flying) {
        from = start;
        to = end;
        phase = flying;
        ticks = 0;
        trip = (int) Math.max(40, Math.sqrt(start.distSqr(end)) / SPEED);
        return 0;
    }

    /** Where the drone is: on a pad, or on an arc between them. */
    private Vec3 dronePosition() {
        if (phase == HOME) return Vec3.atBottomCenterOf(worldPosition.above());
        Vec3 to = Vec3.atBottomCenterOf(this.to.above());
        if (phase == AWAY) return to;
        double t = (double) ticks / trip;
        t = t * t * (3 - 2 * t); // speeds up after take-off and slows down before landing
        return Vec3.atBottomCenterOf(from.above()).lerp(to, t).add(0, Math.sin(Math.PI * t) * Math.min(48, 4 + trip / 3.0), 0);
    }

    /** Keeps the drone that shows the trip where it should be, while that is a place where entities tick. */
    private void showDrone() {
        Vec3 at = hasDrone() ? dronePosition() : null;
        if (at == null || !((ServerLevel) level).isPositionEntityTicking(BlockPos.containing(at))) {
            if (drone != null) drone.discard();
            drone = null;
            return;
        }
        if (drone == null || drone.isRemoved()) {
            drone = ModEntities.DRONE.get().create(level, EntitySpawnReason.TRIGGERED);
            if (drone == null) return;
            drone.snapTo(at);
            level.addFreshEntity(drone);
        }
        // it faces where the leg goes, so it does not swing about while it climbs and sinks
        Vec3 heading = phase == HOME || phase == AWAY ? Vec3.ZERO : Vec3.atLowerCornerOf(to.subtract(from));
        drone.flyTo(this, at, heading.horizontalDistanceSqr() > 1e-4 ? (float) (Mth.atan2(-heading.x, heading.z) * Mth.RAD_TO_DEG) : drone.getYRot());
    }

    /** Moves as much as fits of what {@code moves}. Returns whether all of that did. */
    static boolean move(List<ItemStack> from, List<ItemStack> to, Predicate<ItemStack> moves) {
        boolean all = true;
        for (int i = 0; i < from.size(); i++) {
            ItemStack stack = from.get(i);
            if (stack.isEmpty() || !moves.test(stack)) continue;
            for (int j = 0; j < to.size() && !stack.isEmpty(); j++) {
                ItemStack there = to.get(j);
                if (there.isEmpty()) {
                    to.set(j, stack);
                    stack = ItemStack.EMPTY;
                } else if (ItemStack.isSameItemSameComponents(stack, there)) {
                    int n = Math.min(stack.getCount(), there.getMaxStackSize() - there.getCount());
                    there.grow(n);
                    stack.shrink(n);
                }
            }
            from.set(i, stack.isEmpty() ? ItemStack.EMPTY : stack);
            all &= stack.isEmpty();
        }
        return all;
    }

    private static boolean isEmpty(List<ItemStack> stacks) { return stacks.stream().allMatch(ItemStack::isEmpty); }

    @Override
    public @Nullable String problem() { return problem == 0 ? null : PROBLEMS.get(problem); }

    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return i == 0 ? phase : i == 1 ? (trip == 0 ? 0 : ticks * 100 / trip) : problem; }
        @Override public void set(int i, int value) {}
        @Override public int getCount() { return 3; }
    };

    @Override
    public Component getDisplayName() {
        String name = level instanceof ServerLevel server ? Links.name(server, worldPosition) : null;
        return name != null ? Component.literal(name) : Component.translatable("block.sfactory.drone_port");
    }

    /** What the route shows for the port at {@code at}: its name, or where it is. */
    public static String label(ServerLevel level, BlockPos at) {
        String name = Links.name(level, at);
        return name != null ? name : at.toShortString();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        List<BlockPos> ports = ports();
        ContainerData shown = new ContainerData() {
            @Override public int get(int i) { return i < 3 ? data.get(i) : i < 3 + STOPS ? ports.indexOf(stops[i - 3]) + 1 : i == 3 + STOPS ? wait : actions[i - 4 - STOPS]; }
            @Override public void set(int i, int value) {}
            @Override public int getCount() { return 4 + 2 * STOPS; }
        };
        return new DronePortMenu(id, inventory, this, worldPosition, shown, partner(), ports, List.of(), this);
    }

    /** The other ports that can be stops: those of this one's owner in this dimension. */
    public List<BlockPos> ports() {
        UUID owner = Links.owner((ServerLevel) level, worldPosition);
        if (owner == null) return List.of();
        return Links.ends((ServerLevel) level, getBlockState().getBlock(), owner).stream().filter(pos -> !pos.equals(worldPosition)).toList();
    }

    /** Sets stop {@code i} to the next of {@code ports}, or to none after the last. */
    public void nextStop(int i, List<BlockPos> ports) {
        int next = (ports.indexOf(stops[i]) + 2) % (ports.size() + 1);
        stops[i] = next == 0 ? null : ports.get(next - 1);
        setChanged();
    }

    public void nextAction(int i) {
        actions[i] = (actions[i] + 1) % 3;
        setChanged();
    }

    public void nextWait() {
        wait = (wait + 1) % WAITS.length;
        setChanged();
    }

    /** Where the linked port is, or "". */
    public String partner() {
        GlobalPos at = Links.partner((ServerLevel) level, worldPosition);
        return at == null ? "" : Links.describe(at, (ServerLevel) level);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED.remove(this);
        if (drone != null) drone.discard();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) Links.remove(server, pos);
        Containers.dropContents(level, pos, items);
        Containers.dropContents(level, pos, cargo); // the drone falls apart wherever it is
    }

    // belts and hoppers put into the slots to send and take from those received
    @Override public int[] getSlotsForFace(Direction side) { return SIDES; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) { return slot < RECEIVED; }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot >= RECEIVED && slot < DRONE; }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return slot < RECEIVED || slot == DRONE && stack.is(ModItems.DRONE.get()); }
    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { return isEmpty(items); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int count) { return ContainerHelper.removeItem(items, slot, count); }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public boolean stillValid(Player player) { return true; }
    @Override public void clearContent() { items.clear(); }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        ContainerHelper.saveAllItems(output, items);
        ContainerHelper.saveAllItems(output.child("cargo"), cargo);
        output.putInt("phase", phase);
        output.putInt("ticks", ticks);
        output.putInt("trip", trip);
        for (int i = 0; i < STOPS; i++) if (stops[i] != null) output.putLong("stop" + i, stops[i].asLong());
        ContainerHelper.saveAllItems(output.child("filters"), filters.getItems());
        output.putIntArray("actions", actions);
        output.putInt("wait", wait);
        output.putInt("waited", waited);
        output.putInt("leg", leg);
        output.putLong("from", from.asLong());
        output.putLong("to", to.asLong());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        cargo.clear();
        input.child("cargo").ifPresent(c -> ContainerHelper.loadAllItems(c, cargo));
        phase = input.getIntOr("phase", HOME);
        ticks = input.getIntOr("ticks", 0);
        trip = input.getIntOr("trip", 0);
        for (int i = 0; i < STOPS; i++) stops[i] = input.getLong("stop" + i).map(BlockPos::of).orElse(null);
        filters.clearContent();
        input.child("filters").ifPresent(f -> ContainerHelper.loadAllItems(f, filters.getItems()));
        int[] saved = input.getIntArray("actions").orElse(new int[STOPS]);
        System.arraycopy(saved, 0, actions, 0, Math.min(STOPS, saved.length));
        wait = input.getIntOr("wait", 0) % WAITS.length;
        waited = input.getIntOr("waited", 0);
        leg = input.getIntOr("leg", 0);
        from = BlockPos.of(input.getLongOr("from", worldPosition.asLong()));
        to = BlockPos.of(input.getLongOr("to", worldPosition.asLong()));
    }
}
