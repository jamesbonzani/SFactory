package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.entity.Drone;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModEntities;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.screen.DronePortMenu;
import com.kingcast25.sfactory.world.Links;
import java.util.List;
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
 * A port whose drone flies what came in to the linked port, and brings back what that one has to send. The trip is kept here,
 * so it goes on where nobody is; {@link Drone} only shows it. The other port has to be loaded when the drone gets there.
 */
public class DronePortBlockEntity extends BlockEntity implements LinkEnd, WorldlyContainer, MenuProvider {

    /** 100 MW, as in Satisfactory, while the drone is out. */
    private static final int POWER = 500;
    /** Blocks per tick. */
    private static final double SPEED = 1;
    public static final int CARGO = 9, RECEIVED = 9, DRONE = 18;
    public static final int HOME = 0, OUT = 1, AWAY = 2, BACK = 3;
    /** The problem that is none: nothing to carry either way. */
    public static final int IDLE = 7;
    /** Why the drone waits, for the menu. */
    public static final List<String> PROBLEMS = List.of("", "Place another Drone Port to link it to this one", "Put a Drone in",
            "Needs power", "The other port is in another dimension", "The other port is not loaded", "The other port is full", "Nothing to send", "This port is full");
    private static final int[] SIDES = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17};

    public final BurstPower energyCap = new BurstPower(POWER, this::setChanged);
    /** To send, received, and the drone. */
    private final NonNullList<ItemStack> items = NonNullList.withSize(DRONE + 1, ItemStack.EMPTY);
    private final NonNullList<ItemStack> cargo = NonNullList.withSize(CARGO, ItemStack.EMPTY);
    private int phase = HOME, ticks, trip, problem;
    private @Nullable Drone drone;

    public DronePortBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.DRONE_PORT.get(), pos, state); }

    private List<ItemStack> toSend() { return items.subList(0, RECEIVED); }

    private List<ItemStack> received() { return items.subList(RECEIVED, DRONE); }

    public boolean hasDrone() { return !items.get(DRONE).isEmpty(); }

    public boolean isHome() { return phase == HOME; }

    @Override
    public void tick() {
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

    /** Takes the trip a tick further. Says why the drone waits, if it does. */
    private int fly() {
        if (phase == OUT || phase == BACK) {
            if (++ticks < trip) return 0;
            phase = phase == OUT ? AWAY : HOME;
            ticks = 0;
        }
        GlobalPos at = Links.partner((ServerLevel) level, worldPosition);
        if (phase == HOME) {
            if (!move(cargo, received())) return 8;
            if (!hasDrone()) return 2;
            if (at == null) return 1;
            if (!at.dimension().equals(level.dimension())) return 4;
            if (!energyCap.ready()) return 3;
            DronePortBlockEntity other = Links.partner((ServerLevel) level, worldPosition, DronePortBlockEntity.class);
            if (isEmpty(toSend()) && (other == null || isEmpty(other.toSend()))) return IDLE;
            move(toSend(), cargo);
            phase = OUT;
            trip = (int) Math.max(40, Math.sqrt(at.pos().distSqr(worldPosition)) / SPEED);
            return 0;
        }
        // AWAY
        if (at == null || !at.dimension().equals(level.dimension())) return comeBack();
        DronePortBlockEntity other = Links.partner((ServerLevel) level, worldPosition, DronePortBlockEntity.class);
        if (other == null) return 5;
        boolean emptied = move(cargo, other.received());
        other.setChanged();
        if (!emptied) return 6;
        move(other.toSend(), cargo);
        return comeBack();
    }

    private int comeBack() {
        phase = BACK;
        ticks = 0;
        return 0;
    }

    /** Where the drone is: on a pad, or on an arc between them. */
    private @Nullable Vec3 dronePosition() {
        Vec3 home = Vec3.atBottomCenterOf(worldPosition.above());
        GlobalPos other = Links.partner((ServerLevel) level, worldPosition);
        if (other == null || !other.dimension().equals(level.dimension())) return phase == HOME ? home : null;
        Vec3 away = Vec3.atBottomCenterOf(other.pos().above());
        if (phase == HOME || phase == AWAY) return phase == HOME ? home : away;
        double t = (double) ticks / trip;
        Vec3 from = phase == OUT ? home : away, to = phase == OUT ? away : home;
        return from.lerp(to, t).add(0, Math.sin(Math.PI * t) * Math.min(48, 4 + trip / 3.0), 0);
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
        Vec3 heading = phase == HOME || phase == AWAY ? Vec3.ZERO : at.subtract(drone.position());
        drone.flyTo(at, heading.horizontalDistanceSqr() > 1e-4 ? (float) (Mth.atan2(-heading.x, heading.z) * Mth.RAD_TO_DEG) : drone.getYRot());
    }

    /** Moves as much as fits. Returns whether everything did. */
    static boolean move(List<ItemStack> from, List<ItemStack> to) {
        boolean all = true;
        for (int i = 0; i < from.size(); i++) {
            ItemStack stack = from.get(i);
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
    public Component getDisplayName() { return Component.translatable("block.sfactory.drone_port"); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) { return new DronePortMenu(id, inventory, this, worldPosition, data, partner()); }

    /** Where the linked port is, or "". */
    public String partner() {
        GlobalPos at = Links.partner((ServerLevel) level, worldPosition);
        return at == null ? "" : Links.describe(at, (ServerLevel) level);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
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
    }
}
