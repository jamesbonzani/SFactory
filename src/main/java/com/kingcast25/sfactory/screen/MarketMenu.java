package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.MarketBlockEntity;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import com.kingcast25.sfactory.world.Market;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** The button with the number of an offer buys it, 0 stops buying. */
public class MarketMenu extends AbstractContainerMenu {

    public static final int CREDITS_LOW = 0, CREDITS_HIGH = 1, BUYING = 2, PROGRESS = 3, TICKS = 4, PROBLEM = 5, ENERGY = 6, CAPACITY = 7, DELIVERED = 8;
    static final int INVENTORY_Y = 152, SLOT_Y = 117, OUT_X = 122;
    private static final int SLOTS = 2;

    public final List<Market.Offer> offers;
    private final ContainerData data;
    private final BlockPos pos;
    /** Null on the client. */
    private final @Nullable MarketBlockEntity market;

    public MarketMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), Market.Offer.LIST_CODEC.decode(buf));
    }

    private MarketMenu(int id, Inventory inventory, BlockPos pos, List<Market.Offer> offers) {
        this(id, inventory, pos, offers, new SimpleContainer(SLOTS), new SimpleContainerData(dataCount(offers.size())), null);
    }

    public MarketMenu(int id, Inventory inventory, MarketBlockEntity market, List<Market.Offer> offers) {
        this(id, inventory, market.getBlockPos(), offers, market, market.data(offers), market);
    }

    private MarketMenu(int id, Inventory inventory, BlockPos pos, List<Market.Offer> offers, Container container, ContainerData data, @Nullable MarketBlockEntity market) {
        super(ModMenuTypes.MARKET_MENU.get(), id);
        this.pos = pos;
        this.offers = offers;
        this.data = data;
        this.market = market;
        addSlot(new Slot(container, MarketBlockEntity.IN, 8, SLOT_Y) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getComponentsPatch().isEmpty() && offers.stream().anyMatch(o -> stack.is(o.item())); }
        });
        addSlot(new Slot(container, MarketBlockEntity.OUT, OUT_X, SLOT_Y) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addStandardInventorySlots(inventory, 8, INVENTORY_Y);
        addDataSlots(data);
    }

    public static int dataCount(int offers) { return DELIVERED + (offers + 15) / 16; }

    /** Numbers are sent as shorts, which would turn the larger ones negative. */
    private int get(int i) { return data.get(i) & 0xFFFF; }

    public int credits() { return get(CREDITS_HIGH) << 16 | get(CREDITS_LOW); }

    public Market.@Nullable Offer buying() { return get(BUYING) == 0 ? null : offers.get(get(BUYING) - 1); }

    public int progress() { return get(PROGRESS); }

    public int ticks() { return get(TICKS); }

    public MarketBlockEntity.Problem problem() { return MarketBlockEntity.Problem.values()[get(PROBLEM)]; }

    public int energy() { return get(ENERGY); }

    public int capacity() { return get(CAPACITY); }

    public boolean canBuy(int offer) { return offers.get(offer).forSale() && (get(DELIVERED + offer / 16) >> offer % 16 & 1) != 0; }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (market == null || id < 0 || id > offers.size() || id > 0 && !canBuy(id - 1)) return false;
        market.buy(id == 0 ? null : offers.get(id - 1).item());
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        if (!(index < SLOTS ? moveItemStackTo(stack, SLOTS, slots.size(), true) : moveItemStackTo(stack, 0, 1, false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, pos) && (market == null || !market.isRemoved()); }
}
