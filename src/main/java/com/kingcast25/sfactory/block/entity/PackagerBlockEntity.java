package com.kingcast25.sfactory.block.entity;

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
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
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
public class PackagerBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, Clock.Owner {

    public static final int IN = 0, OUT = 1, TANK = 4_000, DATA_COUNT = 7;
    private static final int BUCKET = 1_000, TICKS = 20, POWER = 15, MAX_ENERGY = 2_000;

    private NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    private final Clock clock = new Clock(this::setChanged);
    private int progress, maxProgress = TICKS;
    /** Whether fluid leaves the items now. Pipes can only put in while filling, and only take out while emptying. */
    private boolean emptying;
    private boolean converting;

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, MAX_ENERGY, 0) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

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
                default -> MAX_ENERGY;
            };
        }
        @Override public void set(int i, int v) {} // the client menu keeps its own copy
        @Override public int getCount() { return DATA_COUNT; }
    };

    public PackagerBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.PACKAGER.get(), pos, state); }

    @Override
    public Clock clock() { return clock; }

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
        Transfer.pullEnergy(level, pos, be.energyCap, MAX_ENERGY);
        be.chooseDirection();
        be.maxProgress = TICKS;
        int power = be.clock.power(POWER);
        if (be.convert(false)) {
            if (be.energyCap.getAmountAsInt() >= power) {
                be.energyCap.set(be.energyCap.getAmountAsInt() - power);
                be.progress += be.clock.work(1);
                if (be.progress >= be.maxProgress && be.convert(true)) be.progress -= be.maxProgress;
            }
        } else {
            be.progress = 0;
        }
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

    /** Fills or empties one item, or only says if that is possible. */
    private boolean convert(boolean really) {
        if (getItem(IN).isEmpty()) return false;
        ItemAccess access = one(getItem(IN));
        ResourceHandler<FluidResource> inside = fluidIn(access);
        if (inside == null) return false;
        converting = true;
        try (Transaction tx = Transaction.openRoot()) {
            int moved = ResourceHandlerUtil.move(emptying ? inside : tank, emptying ? tank : inside, fluid -> true, BUCKET, tx);
            if (moved != BUCKET) return false;
            ItemStack made = access.getResource().toStack(), out = getItem(OUT);
            if (!out.isEmpty() && !(ItemStack.isSameItemSameComponents(out, made) && out.getCount() < out.getMaxStackSize())) return false;
            if (really) {
                tx.commit();
                removeItem(IN, 1);
                setItem(OUT, made.copyWithCount(out.getCount() + 1));
            }
            return true;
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
