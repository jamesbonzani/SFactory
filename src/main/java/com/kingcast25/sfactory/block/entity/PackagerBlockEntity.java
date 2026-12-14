package com.kingcast25.sfactory.block.entity;

import java.util.List;
import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.block.PackagerBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.PackagerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.Nullable;

/**
 * Fills empty canisters from its tank and empties full ones into it; what comes in decides which.
 * Any item that holds exactly one bucket works, so buckets do too.
 */
public class PackagerBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, Clock.Owner, Monitored {

    public static final int IN = 0, OUT = 1, TANK = 4_000, DATA_COUNT = 7;
    private static final int BUCKET = 1_000, TICKS = 20, POWER = 50;

    private NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    private final Clock clock = new Clock(this::setChanged);
    private final Running running = new Running();
    private int progress, maxProgress = TICKS;
    /** Whether fluid leaves the items now. Pipes can only put in while filling, and only take out while emptying. */
    private boolean emptying;
    private boolean converting;
    /** What it did last, at normal speed. */
    private List<Overview.Flow> lastFlows = List.of();

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);

    public final FluidStacksResourceHandler tank = new FluidStacksResourceHandler(1, TANK) {
        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return converting || !emptying ? super.insert(index, resource, amount, transaction) : 0;
        }
        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return converting || emptying ? super.extract(index, resource, amount, transaction) : 0;
        }
        @Override
        protected void onContentsChanged(int index, FluidStack previous) { setChanged(); }
    };

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> BuiltInRegistries.FLUID.getId(tank.getResource(0).getFluid());
                case 3 -> tank.getAmountAsInt(0);
                case 4 -> emptying ? 1 : 0;
                case 5 -> energyCap.getAmountAsInt();
                default -> energyCap.getCapacityAsInt();
            };
        }
        @Override public void set(int i, int v) {} // the client menu keeps its own copy
        @Override public int getCount() { return DATA_COUNT; }
    };

    public PackagerBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.PACKAGER.get(), pos, state); }

    @Override
    public Clock clock() { return clock; }

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return clock.power(POWER); }

    @Override
    public List<Overview.Flow> flows() {
        return lastFlows.stream().map(f -> new Overview.Flow(f.thing(), f.perMinute() * clock.speed() / Clock.NORMAL)).toList();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        clock.drop(level, pos);
    }

    /** The fluid inside an item that holds one bucket, or null for other items. */
    private static @Nullable ResourceHandler<FluidResource> fluidIn(ItemAccess access) {
        ResourceHandler<FluidResource> inside = access.getCapability(Capabilities.Fluid.ITEM);
        return inside != null && inside.size() == 1 && inside.getCapacityAsInt(0, FluidResource.EMPTY) <= BUCKET ? inside : null;
    }

    /** A copy of one item, in a container because a bucket becomes another item. */
    private static ItemAccess one(ItemStack stack) {
        return ItemAccess.forHandlerIndex(VanillaContainerWrapper.ofUncached(new SimpleContainer(stack.copyWithCount(1))), 0);
    }

    // ---------------------------------------------------------------- working

    public static void serverTick(Level level, BlockPos pos, BlockState state, PackagerBlockEntity be) {
        int power = be.clock.power(POWER);
        be.energyCap.fit(power);
        Transfer.pullEnergy(level, pos, be.energyCap);
        be.chooseDirection();
        be.maxProgress = TICKS;
        Running.Stop stop = level.hasNeighborSignal(pos) ? Running.Stop.REDSTONE : be.convert(false);
        if (stop == null) {
            if (be.energyCap.getAmountAsInt() < power) {
                stop = Running.Stop.NO_POWER;
            } else {
                be.energyCap.set(be.energyCap.getAmountAsInt() - power);
                be.progress += be.clock.work(1);
                if (be.progress >= be.maxProgress && be.convert(true) == null) be.progress -= be.maxProgress;
            }
        } else {
            be.progress = 0;
        }
        be.running.tick(level, pos, state, stop);
        Direction front = state.getValue(PackagerBlock.FACING);
        if (Transfer.pushItem(level, pos.relative(front), front, be.getItem(OUT))) be.removeItem(OUT, 1);
    }

    private void chooseDirection() {
        ResourceHandler<FluidResource> inside = getItem(IN).isEmpty() ? null : fluidIn(one(getItem(IN)));
        if (inside == null || emptying == inside.getAmountAsInt(0) > 0) return;
        emptying = !emptying;
        // less than a bucket that nothing can use any more would block the next fluid
        if (tank.getAmountAsInt(0) < BUCKET) tank.set(0, FluidResource.EMPTY, 0);
        setChanged();
    }

    /** Fills or empties one item, or only looks if that is possible. Returns what stops it, or null. */
    private Running.@Nullable Stop convert(boolean really) {
        if (getItem(IN).isEmpty()) return Running.Stop.INGREDIENTS;
        ItemAccess access = one(getItem(IN));
        ResourceHandler<FluidResource> inside = fluidIn(access);
        if (inside == null) return Running.Stop.INGREDIENTS;
        converting = true;
        try (Transaction tx = Transaction.openRoot()) {
            FluidStack fluid = (emptying ? inside : tank).getResource(0).toStack(1);
            int moved = ResourceHandlerUtil.move(emptying ? inside : tank, emptying ? tank : inside, any -> true, BUCKET, tx);
            if (moved != BUCKET) return emptying ? Running.Stop.NO_ROOM : Running.Stop.FLUID;
            ItemStack made = access.getResource().toStack(), out = getItem(OUT);
            if (!out.isEmpty() && !(ItemStack.isSameItemSameComponents(out, made) && out.getCount() < out.getMaxStackSize())) return Running.Stop.NO_ROOM;
            if (really) {
                tx.commit();
                double perMinute = 1200.0 / TICKS;
                lastFlows = List.of(Overview.Flow.of(made, perMinute), Overview.Flow.of(getItem(IN), -perMinute),
                        Overview.Flow.of(fluid, (emptying ? BUCKET : -BUCKET) * perMinute));
                removeItem(IN, 1);
                setItem(OUT, made.copyWithCount(out.getCount() + 1));
            }
            return null;
        } finally {
            converting = false;
        }
    }

    // ---------------------------------------------------------------- items

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) { return slot == IN && fluidIn(one(stack)) != null; }

    @Override
    public int[] getSlotsForFace(Direction side) {
        Direction front = getBlockState().getValue(PackagerBlock.FACING);
        return side == front ? new int[]{OUT} : side == front.getOpposite() ? new int[]{IN} : new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) { return slot == IN; }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot == OUT; }

    @Override
    public int getContainerSize() { return items.size(); }

    @Override
    protected NonNullList<ItemStack> getItems() { return items; }

    @Override
    protected void setItems(NonNullList<ItemStack> items) { this.items = items; }

    @Override
    protected Component getDefaultName() { return getBlockState().getBlock().getName(); }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory playerInv) { return new PackagerMenu(id, playerInv, this); }

    // ---------------------------------------------------------------- saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        tank.serialize(output);
        energyCap.serialize(output);
        clock.save(output);
        output.putInt("progress", progress);
        output.putBoolean("emptying", emptying);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(2, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        tank.deserialize(input);
        energyCap.deserialize(input);
        clock.load(input);
        progress = input.getIntOr("progress", 0);
        emptying = input.getBooleanOr("emptying", false);
    }
}
