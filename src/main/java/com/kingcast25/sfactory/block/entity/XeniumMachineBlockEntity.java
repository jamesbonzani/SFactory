package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.XeniumMachineBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModDataMaps;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.recipe.InfuserRecipe;
import com.kingcast25.sfactory.screen.XeniumMachineMenu;
import com.kingcast25.sfactory.world.Market;
import com.kingcast25.sfactory.world.Overview;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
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
import org.jetbrains.annotations.Nullable;

/**
 * The Xenium Infuser, which turns an item into another, and the Matter Duplicator, which keeps an item and copies it.
 * Both take a Xenium apart into {@link #perXenium()} units and keep what is left of it.
 */
public class XeniumMachineBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, Clock.Owner, Monitored {

    public static final int IN = 0, XENIUM = 1, OUT = 2, SLOTS = 3, DATA_COUNT = 10;
    /** Units of the Infuser are thousandths. Those of the Duplicator are credits, so this is what one Xenium copies. */
    public static final int INFUSER_UNITS = 1_000, DUPLICATOR_UNITS = 12_000;
    /** Credits it copies in a tick, which makes a Xenium last a minute, and what it copies at once at least. */
    private static final int COPY_SPEED = DUPLICATOR_UNITS / 1200, BATCH = 20 * COPY_SPEED;
    private static final int INFUSER_POWER = 1_000, DUPLICATOR_POWER = 5_000;

    /** What it does next: uses up {@code takes} of the item and {@code units} of Xenium. */
    private record Job(int takes, ItemStack makes, int units, int ticks) {}

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final Clock clock = new Clock(this::setChanged);
    private final Running running = new Running();
    private int progress, units;
    private @Nullable Job job;

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);

    /** Units take two values each, because menus send 16 bits a value. */
    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> progress;
                case 1 -> job == null ? 0 : job.ticks;
                case 2 -> units & 0xFFFF;
                case 3 -> units >>> 16;
                case 4 -> job == null ? 0 : job.units & 0xFFFF;
                case 5 -> job == null ? 0 : job.units >>> 16;
                case 6 -> job == null ? 0 : job.makes.getCount();
                case 7 -> job == null ? 0 : BuiltInRegistries.ITEM.getId(job.makes.getItem());
                case 8 -> energyCap.getAmountAsInt();
                default -> energyCap.getCapacityAsInt();
            };
        }
        @Override public void set(int i, int v) {} // the client menu keeps its own copy
        @Override public int getCount() { return DATA_COUNT; }
    };

    public XeniumMachineBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.XENIUM_MACHINE.get(), pos, state); }

    public boolean duplicates() { return ((XeniumMachineBlock) getBlockState().getBlock()).duplicates; }

    public int perXenium() { return duplicates() ? DUPLICATOR_UNITS : INFUSER_UNITS; }

    private int basePower() { return duplicates() ? DUPLICATOR_POWER : INFUSER_POWER; }

    @Override
    public Clock clock() { return clock; }

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return Math.min(clock.power(basePower()), PowerBuffer.MAX); }

    @Override
    public List<Overview.Flow> flows() {
        if (job == null) return List.of();
        double perMinute = 1200.0 / job.ticks * clock.speed() / Clock.NORMAL;
        return Stream.of(Overview.Flow.of(job.makes, perMinute * job.makes.getCount()), Overview.Flow.of(getItem(IN), -perMinute * job.takes),
                Overview.Flow.of(new ItemStack(ModItems.XENIUM.get()), -perMinute * job.units / perXenium())).filter(f -> f.perMinute() != 0).toList();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        clock.drop(level, pos);
    }

    // ---------------------------------------------------------------- working

    /** Credits that a copy of this item costs, or 0 if it can't be copied. Things with a name or something in them never can. */
    public static int copyCost(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty() || !stack.getComponentsPatch().isEmpty()) return 0;
        Integer given = BuiltInRegistries.ITEM.wrapAsHolder(stack.getItem()).getData(ModDataMaps.DUPLICATOR_VALUE);
        if (given != null) return given;
        Market.Offer offer = Market.offers(level).get(stack.getItem());
        return offer == null ? 0 : offer.value();
    }

    private static Stream<InfuserRecipe> recipes(ServerLevel level, ItemStack stack) {
        return level.recipeAccess().recipeMap().byType(ModRecipeTypes.INFUSER.get()).stream().map(r -> r.value()).filter(r -> r.ingredient().ingredient().test(stack));
    }

    private @Nullable Job findJob(ServerLevel level) {
        ItemStack in = getItem(IN);
        if (in.isEmpty()) return null;
        if (!duplicates()) {
            return recipes(level, in).filter(r -> r.ingredient().test(in)).findFirst()
                    .map(r -> new Job(r.ingredient().count(), r.result().create(), r.xenium(), r.duration())).orElse(null);
        }
        int cost = copyCost(level, in);
        if (cost == 0) return null;
        int count = Math.min(in.getMaxStackSize(), Mth.positiveCeilDiv(BATCH, cost));
        return new Job(0, in.copyWithCount(count), count * cost, Math.max(1, count * cost / COPY_SPEED));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, XeniumMachineBlockEntity be) {
        int power = be.mostPower();
        be.energyCap.fit(power);
        Transfer.pullEnergy(level, pos, be.energyCap);
        Job job = be.findJob((ServerLevel) level);
        if (job == null || be.job == null || !ItemStack.isSameItem(job.makes, be.job.makes)) be.progress = 0;
        be.job = job;
        Running.Stop stop = level.hasNeighborSignal(pos) ? Running.Stop.REDSTONE : be.problem(job);
        if (stop == null && be.energyCap.getAmountAsInt() < power) stop = Running.Stop.NO_POWER;
        if (stop == null) {
            be.energyCap.set(be.energyCap.getAmountAsInt() - power);
            be.progress += be.clock.work(1);
            if (be.progress >= job.ticks) {
                be.progress -= job.ticks;
                be.units -= job.units;
                be.items.get(IN).shrink(job.takes);
                be.setItem(OUT, job.makes.copyWithCount(be.getItem(OUT).getCount() + job.makes.getCount()));
            }
        }
        be.running.tick(level, pos, state, stop);
        Direction front = state.getValue(XeniumMachineBlock.FACING);
        if (Transfer.pushItem(level, pos.relative(front), front, be.getItem(OUT))) be.removeItem(OUT, 1);
    }

    /** What stops it, or null. Takes a Xenium apart once it is needed. */
    private Running.@Nullable Stop problem(@Nullable Job job) {
        if (job == null) return Running.Stop.INGREDIENTS;
        ItemStack out = getItem(OUT);
        if (!out.isEmpty() && !(ItemStack.isSameItemSameComponents(out, job.makes) && out.getCount() + job.makes.getCount() <= out.getMaxStackSize())) return Running.Stop.NO_ROOM;
        while (units < job.units && !getItem(XENIUM).isEmpty()) {
            removeItem(XENIUM, 1);
            units += perXenium();
        }
        return units < job.units ? Running.Stop.XENIUM : null;
    }

    // ---------------------------------------------------------------- items

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == XENIUM) return stack.is(ModItems.XENIUM.get());
        if (slot != IN || !(level instanceof ServerLevel server)) return false;
        return duplicates() ? copyCost(server, stack) > 0 : recipes(server, stack).findAny().isPresent();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == getBlockState().getValue(XeniumMachineBlock.FACING) ? new int[]{OUT} : duplicates() ? new int[]{XENIUM} : new int[]{XENIUM, IN};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) { return slot == XENIUM || slot == IN && !duplicates(); }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot == OUT; }

    @Override
    public int getContainerSize() { return SLOTS; }

    @Override
    protected NonNullList<ItemStack> getItems() { return items; }

    @Override
    protected void setItems(NonNullList<ItemStack> items) { this.items = items; }

    @Override
    protected Component getDefaultName() { return getBlockState().getBlock().getName(); }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory playerInv) { return new XeniumMachineMenu(id, playerInv, this); }

    // ---------------------------------------------------------------- saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        energyCap.serialize(output);
        clock.save(output);
        output.putInt("progress", progress);
        output.putInt("units", units);
        if (job != null) output.store("making", BuiltInRegistries.ITEM.byNameCodec(), job.makes.getItem());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        energyCap.deserialize(input);
        clock.load(input);
        progress = input.getIntOr("progress", 0);
        units = input.getIntOr("units", 0);
        // the first tick looks up the rest
        job = input.read("making", BuiltInRegistries.ITEM.byNameCodec()).map(item -> new Job(0, new ItemStack(item), 0, 1)).orElse(null);
    }
}
