package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.MarketBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.MarketMenu;
import com.kingcast25.sfactory.world.DimensionalStorage;
import com.kingcast25.sfactory.world.Market;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/** Sells what comes in for the credits of its owner, and buys one kind of part with them. See {@link Market} for the prices. */
public class MarketBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, Monitored {

    public static final int IN = 0, OUT = 1;
    private static final int POWER = 150, TICKS_PER_MINUTE = 1_200;

    /** Why it buys nothing, or {@link #NONE} while it does or isn't meant to. */
    public enum Problem {
        NONE(""), POWER("Not enough power"), UNKNOWN("Deliver one of it first"), CREDITS("Not enough credits"), FULL("No room for what it buys"), REDSTONE("Stopped by redstone");

        public final String text;

        Problem(String text) { this.text = text; }
    }

    private NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    private @Nullable UUID owner;
    private @Nullable Item buying;
    private int progress;
    private final Running running = new Running();
    public final BurstPower energyCap = new BurstPower(POWER, this::setChanged);

    public MarketBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.MARKET.get(), pos, state); }

    public @Nullable UUID owner() { return owner; }

    public void setOwner(ServerPlayer player) {
        owner = player.getUUID();
        DimensionalStorage.of(player); // so that it knows the player's name
        setChanged();
    }

    /** Where its owner's credits are, or null if it has none. */
    public DimensionalStorage.@Nullable Store store() {
        return owner == null || !(level instanceof ServerLevel server) ? null : DimensionalStorage.of(server.getServer(), owner);
    }

    public @Nullable Item buying() { return buying; }

    /** Null to stop buying. */
    public void buy(@Nullable Item item) {
        buying = item;
        progress = 0;
        setChanged();
    }

    private Market.@Nullable Offer offer() {
        Market.Offer offer = buying == null || !(level instanceof ServerLevel server) ? null : Market.offers(server).get(buying);
        return offer == null || !offer.forSale() ? null : offer;
    }

    private static int ticks() { return Math.max(1, TICKS_PER_MINUTE / Config.MARKET_SPEED.get()); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MarketBlockEntity be) {
        be.energyCap.tick(level, pos);
        DimensionalStorage.Store store = be.store();
        boolean works = false, bought = false;
        if (store != null && !level.hasNeighborSignal(pos)) {
            works = be.sell((ServerLevel) level, store);
            works |= bought = be.buy(store);
        }
        if (works) {
            be.energyCap.work();
            be.setChanged();
        }
        boolean done = be.buying == null ? works : bought; // what it buys is what counts, if anything
        be.running.tick(level, pos, state, works, done ? 100 : 0, done ? null : be.stop());
        Direction front = state.getValue(MarketBlock.FACING);
        if (Transfer.pushItem(level, pos.relative(front), front, be.getItem(OUT))) be.removeItem(OUT, 1);
    }

    private boolean sell(ServerLevel level, DimensionalStorage.Store store) {
        ItemStack stack = getItem(IN);
        if (!energyCap.ready() || !Market.takes(level, stack)) return false;
        store.addCredits((long) Market.offers(level).get(stack.getItem()).value() * stack.getCount());
        store.deliver(stack.getItem());
        setItem(IN, ItemStack.EMPTY);
        return true;
    }

    private boolean buy(DimensionalStorage.Store store) {
        Market.Offer offer = offer();
        if (offer == null || problem() != Problem.NONE) return false;
        if (++progress < ticks()) return true;
        progress = 0;
        store.addCredits(-offer.price());
        setItem(OUT, new ItemStack(buying, getItem(OUT).getCount() + 1));
        return true;
    }

    private Running.Stop stop() {
        return switch (problem()) {
            case NONE -> Running.Stop.NOTHING_TO_DO;
            case POWER -> Running.Stop.NO_POWER;
            case UNKNOWN -> Running.Stop.UNKNOWN_PART;
            case CREDITS -> Running.Stop.CREDITS;
            case FULL -> Running.Stop.NO_ROOM;
            case REDSTONE -> Running.Stop.REDSTONE;
        };
    }

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return Config.powerUse(POWER); }

    @Override
    public List<Overview.Flow> flows() { return buying == null ? List.of() : List.of(Overview.Flow.of(new ItemStack(buying), 1200.0 / ticks())); }

    public Problem problem() {
        Market.Offer offer = offer();
        DimensionalStorage.Store store = store();
        if (level.hasNeighborSignal(worldPosition)) return Problem.REDSTONE;
        if (!energyCap.ready()) return Problem.POWER;
        if (offer == null || store == null) return Problem.NONE;
        if (!store.hasDelivered(buying)) return Problem.UNKNOWN;
        ItemStack out = getItem(OUT);
        if (!out.isEmpty() && (!out.is(buying) || out.getCount() >= out.getMaxStackSize())) return Problem.FULL;
        return store.credits() < offer.price() ? Problem.CREDITS : Problem.NONE;
    }

    // ---------------------------------------------------------------- menu

    private static List<Market.Offer> offers(ServerLevel level) { return List.copyOf(Market.offers(level).values()); }

    public void openMenu(ServerPlayer player) {
        player.openMenu(this, buf -> {
            buf.writeBlockPos(worldPosition);
            Market.Offer.LIST_CODEC.encode(buf, offers(player.level()));
        });
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) { return new MarketMenu(id, inventory, this, offers((ServerLevel) level)); }

    /** What the menu shows, in the order of {@link MarketMenu}. */
    public ContainerData data(List<Market.Offer> offers) {
        return new ContainerData() {
            @Override public int get(int i) {
                DimensionalStorage.Store store = store();
                return switch (i) {
                    case MarketMenu.CREDITS_LOW -> store == null ? 0 : store.credits() & 0xFFFF;
                    case MarketMenu.CREDITS_HIGH -> store == null ? 0 : store.credits() >>> 16;
                    case MarketMenu.BUYING -> {
                        for (int n = 0; n < offers.size(); n++) if (offers.get(n).item() == buying) yield n + 1;
                        yield 0;
                    }
                    case MarketMenu.PROGRESS -> progress;
                    case MarketMenu.TICKS -> ticks();
                    case MarketMenu.PROBLEM -> problem().ordinal();
                    case MarketMenu.ENERGY -> energyCap.getAmountAsInt();
                    case MarketMenu.CAPACITY -> energyCap.getCapacityAsInt();
                    default -> { // one bit for every item they have delivered
                        int bits = 0, first = (i - MarketMenu.DELIVERED) * 16;
                        for (int n = 0; store != null && n < 16 && first + n < offers.size(); n++) {
                            if (store.hasDelivered(offers.get(first + n).item())) bits |= 1 << n;
                        }
                        yield bits;
                    }
                };
            }
            @Override public void set(int i, int v) {} // the client menu keeps its own copy
            @Override public int getCount() { return MarketMenu.dataCount(offers.size()); }
        };
    }

    // ---------------------------------------------------------------- items

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) { return slot == IN && level instanceof ServerLevel server && Market.takes(server, stack); }

    @Override
    public int[] getSlotsForFace(Direction side) { return new int[]{side == getBlockState().getValue(MarketBlock.FACING) ? OUT : IN}; }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) { return canPlaceItem(slot, stack); }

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

    // ---------------------------------------------------------------- saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        energyCap.serialize(output);
        output.putInt("progress", progress);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
        output.storeNullable("buying", BuiltInRegistries.ITEM.byNameCodec(), buying);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(2, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        energyCap.deserialize(input);
        progress = input.getIntOr("progress", 0);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
        buying = input.read("buying", BuiltInRegistries.ITEM.byNameCodec()).orElse(null);
    }
}
