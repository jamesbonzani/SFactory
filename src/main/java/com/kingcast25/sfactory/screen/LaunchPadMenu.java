package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity;
import com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity.Problem;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import com.kingcast25.sfactory.world.AlienTrade;
import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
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

/** Trades are sent as their number in the registry, which is the same on both sides, plus one. */
public class LaunchPadMenu extends AbstractContainerMenu {

    public static final int LAUNCH = 0, AUTO = 1, SWAP = 2, NO_ORDER = 9, ORDER = 10;
    private static final int FUEL = 0, PROBLEM = 1, LEFT = 2, IS_AUTO = 3, SATELLITE = 4, CAN_SWAP = 5, PICKED = 6, CONTRACT = 7, DATA = CONTRACT + DimensionalStorage.CONTRACTS;
    private static final int SLOTS = AlienTrade.CARGO + 1, PLAYER = 36;
    static final int OUT_X = 306, OUT_Y = 172;

    public final Registry<AlienTrade> trades;
    public final Container cargo;
    private final ContainerData data;
    private final BlockPos pos;
    /** Null on the client. */
    private final @Nullable LaunchPadBlockEntity pad;

    public LaunchPadMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), new SimpleContainer(SLOTS), new SimpleContainerData(DATA), null);
    }

    public LaunchPadMenu(int id, Inventory inventory, LaunchPadBlockEntity pad) {
        this(id, inventory, pad.getBlockPos(), pad.inventory, data(pad), pad);
    }

    private LaunchPadMenu(int id, Inventory inventory, BlockPos pos, Container cargo, ContainerData data, @Nullable LaunchPadBlockEntity pad) {
        super(ModMenuTypes.LAUNCH_PAD_MENU.get(), id);
        this.pos = pos;
        this.cargo = cargo;
        this.data = data;
        this.pad = pad;
        trades = AlienTrade.all(inventory.player.level());
        for (int slot = 0; slot < AlienTrade.CARGO; slot++) {
            addSlot(new Slot(cargo, slot, 8 + slot % 9 * 18, 20 + slot / 9 * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return takes(stack); }
            });
        }
        addSlot(new Slot(cargo, AlienTrade.CARGO, OUT_X, OUT_Y) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlots(data);
    }

    private static ContainerData data(LaunchPadBlockEntity pad) {
        return new ContainerData() {
            @Override public int get(int i) {
                DimensionalStorage.Store store = pad.store();
                return switch (i) {
                    case FUEL -> pad.fuel.getAmountAsInt(0);
                    case PROBLEM -> pad.problem().ordinal();
                    case LEFT -> pad.flight(0) < 0 ? 0 : (int) (LaunchPadBlockEntity.END - pad.flight(0)) / 20;
                    case IS_AUTO -> pad.auto() ? 1 : 0;
                    case SATELLITE -> store != null && store.hasSatellite() ? 1 : 0;
                    case CAN_SWAP -> store != null && store.canSwap() ? 1 : 0;
                    case PICKED -> number(pad.trade());
                    default -> store == null || i - CONTRACT >= store.contracts().size() ? 0 : number(AlienTrade.all(pad.getLevel()).getValue(store.contracts().get(i - CONTRACT)));
                };
            }
            private int number(@Nullable AlienTrade trade) { return trade == null ? 0 : AlienTrade.all(pad.getLevel()).getId(trade) + 1; }
            @Override public void set(int i, int v) {}
            @Override public int getCount() { return DATA; }
        };
    }

    private @Nullable AlienTrade trade(int i) { return data.get(i) == 0 ? null : trades.byId(data.get(i) - 1); }

    /** What is loaded for. */
    public @Nullable AlienTrade picked() { return trade(PICKED); }

    /** Null while there is none for this place. */
    public @Nullable AlienTrade contract(int i) { return trade(CONTRACT + i); }

    public List<AlienTrade> always() { return trades.stream().filter(trade -> !trade.contract()).toList(); }

    public int fuel() { return data.get(FUEL); }

    public Problem problem() { return Problem.values()[data.get(PROBLEM)]; }

    /** Seconds until it is back. */
    public int left() { return data.get(LEFT); }

    public boolean auto() { return data.get(IS_AUTO) != 0; }

    public boolean hasSatellite() { return data.get(SATELLITE) != 0; }

    public boolean canSwap() { return data.get(CAN_SWAP) != 0; }

    private boolean takes(ItemStack stack) {
        if (!hasSatellite()) return stack.is(ModItems.SATELLITE.get()) && cargo.countItem(ModItems.SATELLITE.get()) == 0;
        AlienTrade trade = picked();
        return trade != null && trade.takes(cargo, stack);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (pad == null || !(player instanceof ServerPlayer server)) return false;
        if (id == LAUNCH) return pad.launch();
        if (id == AUTO) pad.setAuto(!pad.auto());
        else if (id == NO_ORDER) pad.order(server, null);
        else if (id >= SWAP && id < SWAP + DimensionalStorage.CONTRACTS) DimensionalStorage.of(server).swapContract(server, id - SWAP);
        else {
            AlienTrade trade = trades.byId(id - ORDER);
            Identifier key = trade == null ? null : trades.getKey(trade);
            if (key == null || trade.contract() && !DimensionalStorage.of(server).contracts().contains(key)) return false;
            pad.order(server, key);
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        if (index < SLOTS ? !moveItemStackTo(stack, SLOTS, SLOTS + PLAYER, true) : !moveItemStackTo(stack, 0, AlienTrade.CARGO, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, pos) && (pad == null || !pad.isRemoved()); }
}
