package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModFluids;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.screen.LaunchPadMenu;
import com.kingcast25.sfactory.world.AlienTrade;
import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * Loads a rocket, sends it off and gets it back. First it takes a Satellite up, then it flies an {@link AlienTrade}. The rocket is no entity:
 * where it is follows from the time since the launch, for drawing it too, so it comes back even if nobody is there.
 */
public class LaunchPadBlockEntity extends MultiblockBE {

    /** Buckets of Turbofuel for one flight, in mB. */
    public static final int FUEL = 20_000;
    /** Ticks since the launch button: the engines start, it lifts off, its boosters drop, it is out of sight, it comes into sight, stands, and can be unloaded. */
    public static final int IGNITION = 160, LIFTOFF = 200, BOOSTERS_DROP = LIFTOFF + 180, GONE = LIFTOFF + 400, STANDS = LIFTOFF + 6_000, IN_SIGHT = STANDS - 320, END = STANDS + 60;
    /** Around the middle of the pad, in blocks, and what it does to whoever stands there. */
    private static final double HOT = 6;
    private static final int OUT = AlienTrade.CARGO, HEARD = 64;
    private static final long STANDING = Long.MIN_VALUE;

    public enum Problem {
        NONE("Ready for launch"), FLYING("In flight"), UNLOADING("Take out what it brought back"), NO_ORDER("Pick what to trade"), NO_SATELLITE("Needs a Satellite on board"),
        SKY("Needs open sky above the pad"), FUEL("Needs more Turbofuel"), CARGO("Not enough on board"), REDSTONE("Held by redstone");

        public final String text;

        Problem(String text) { this.text = text; }
    }

    private final SimpleEnergyHandler noEnergy = new SimpleEnergyHandler(0, 0, 0);

    public final FluidStacksResourceHandler fuel = new FluidStacksResourceHandler(1, FUEL) {
        @Override public boolean isValid(int index, FluidResource resource) { return resource.getFluid().isSame(ModFluids.TURBOFUEL.still().get()); }
        @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack before) {
            setChanged();
            if (level != null && before.getAmount() >= FUEL != isFueled()) sync();
        }
    };

    private @Nullable UUID owner;
    private @Nullable Identifier order;
    /** Whether it leaves by itself once it is full. */
    private boolean auto;
    /** Game time of the launch, or {@link #STANDING}. */
    private long launched = STANDING;
    /** What is on the rocket in flight, and what it comes back with. */
    private final List<ItemStack> sent = new ArrayList<>(), coming = new ArrayList<>();

    public LaunchPadBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.LAUNCH_PAD.get(), pos, state, AlienTrade.CARGO + 1); }

    // ---------------------------------------------------------------- where the rocket is

    /** Ticks since the launch, or -1 while it stands. */
    public double flight(float partialTick) { return launched == STANDING || level == null ? -1 : Math.max(0, level.getGameTime() - launched + partialTick); }

    /** How far above the pad it is at this time of its flight, or NaN while it is out of sight. */
    public static double height(double t) {
        if (t <= LIFTOFF || t >= STANDS) return 0;
        double up = t - LIFTOFF, down = STANDS - t;
        return t < GONE ? 0.0007 * up * up * (1 + up / 80) : t > IN_SIGHT ? 0.0009 * down * down * (1 + down / 100) : Double.NaN;
    }

    public boolean isFueled() { return fuel.getAmountAsInt(0) >= FUEL; }

    // ---------------------------------------------------------------- orders

    public DimensionalStorage.@Nullable Store store() {
        return owner == null || !(level instanceof ServerLevel server) ? null : DimensionalStorage.of(server.getServer(), owner);
    }

    private void setOwner(ServerPlayer player) {
        owner = player.getUUID();
        DimensionalStorage.of(player); // so that it knows the player's name
        setChanged();
    }

    public @Nullable AlienTrade trade() {
        return order == null || level == null ? null : AlienTrade.all(level).getValue(order);
    }

    /** Null for none. */
    public void order(ServerPlayer player, @Nullable Identifier trade) {
        setOwner(player);
        order = trade;
        sync();
    }

    public boolean auto() { return auto; }

    public void setAuto(boolean auto) {
        this.auto = auto;
        setChanged();
    }

    private boolean hasSatellite() {
        DimensionalStorage.Store store = store();
        return store != null && store.hasSatellite();
    }

    private boolean takesUpSatellite() { return !hasSatellite(); }

    @Override
    protected boolean accepts(int slot, ItemStack stack) {
        if (slot >= OUT) return false;
        if (takesUpSatellite()) return stack.is(ModItems.SATELLITE.get()) && inventory.countItem(ModItems.SATELLITE.get()) == 0;
        AlienTrade trade = trade();
        return trade != null && trade.takes(inventory, stack);
    }

    public Problem problem() {
        if (launched != STANDING) return Problem.FLYING;
        if (!coming.isEmpty() || !inventory.getItem(OUT).isEmpty()) return Problem.UNLOADING;
        AlienTrade trade = trade();
        if (takesUpSatellite()) {
            if (inventory.countItem(ModItems.SATELLITE.get()) == 0) return Problem.NO_SATELLITE;
        } else if (trade == null || trade.contract() && !store().contracts().contains(order)) return Problem.NO_ORDER;
        else if (trade.loaded(inventory) == 0) return Problem.CARGO;
        if (!isFueled()) return Problem.FUEL;
        if (BlockPos.betweenClosedStream(worldPosition.offset(-1, 0, -1), worldPosition.offset(1, 0, 1))
                .anyMatch(pos -> level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) > pos.getY() + 1)) return Problem.SKY;
        return isStopped() ? Problem.REDSTONE : Problem.NONE;
    }

    /** Returns false if something is missing. */
    public boolean launch() {
        if (problem() != Problem.NONE) return false;
        coming.clear();
        sent.clear();
        AlienTrade trade = trade();
        if (takesUpSatellite()) {
            sent.add(new ItemStack(ModItems.SATELLITE.get()));
            for (int slot = 0; slot < OUT; slot++) if (inventory.getItem(slot).is(ModItems.SATELLITE.get())) inventory.setItem(slot, ItemStack.EMPTY);
        } else {
            int times = trade.loaded(inventory);
            trade.take(inventory, times);
            for (AlienTrade.Goods goods : trade.wants()) pack(sent, goods, times);
            for (AlienTrade.Goods goods : trade.gives()) pack(coming, goods, times);
            if (trade.contract()) {
                store().finish(order);
                order = null;
            }
        }
        fuel.set(0, FluidResource.EMPTY, 0);
        launched = level.getGameTime();
        sync();
        return true;
    }

    private static void pack(List<ItemStack> into, AlienTrade.Goods goods, int times) {
        for (int left = goods.count() * times; left > 0; ) {
            ItemStack stack = goods.stack();
            stack.setCount(Math.min(left, stack.getMaxStackSize()));
            left -= stack.getCount();
            into.add(stack);
        }
    }

    // ---------------------------------------------------------------- flight

    @Override
    protected void tick(BlockState state) {
        long t = launched == STANDING ? -1 : level.getGameTime() - launched;
        if (t >= END) {
            launched = STANDING;
            sent.clear();
            sync();
        } else if (t >= 0) fly((ServerLevel) level, (int) t);
        else if (level.getGameTime() % 20 == 0) {
            if (coming.isEmpty() && auto && isFull()) launch();
        }
        if (launched == STANDING && !coming.isEmpty()) unload();
        boolean bright = t >= 0 && (t < GONE || t > IN_SIGHT);
        running.tick(level, worldPosition, state, bright, t >= 0 ? 100 : 0, t >= 0 ? null : Running.Stop.NOTHING_TO_DO);
    }

    /** Whether nothing more would fit, or the contract is complete. */
    private boolean isFull() {
        if (takesUpSatellite()) return true;
        AlienTrade trade = trade();
        return trade != null && trade.loaded(inventory) == trade.most();
    }

    private void fly(ServerLevel level, int t) {
        if (t < LIFTOFF && t % 20 == 0) {
            for (Player player : level.players()) {
                if (player.blockPosition().closerThan(worldPosition, HEARD)) player.sendOverlayMessage(Component.literal("Liftoff in " + (LIFTOFF - t) / 20));
            }
        }
        if (t == LIFTOFF && sent.stream().anyMatch(stack -> stack.is(ModItems.SATELLITE.get()))) {
            sent.clear();
            store().launchedSatellite();
            level.getServer().overworld().setData(AlienTrade.SATELLITE.get(), true);
        }
        if ((t > IGNITION && t < LIFTOFF + 60 || t > STANDS - 60 && t < STANDS) && t % 10 == 0) {
            Vec3 middle = Vec3.atBottomCenterOf(worldPosition.above());
            for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition.above()).inflate(HOT, 4, HOT))) {
                if (near.position().subtract(middle).horizontalDistance() > HOT) continue;
                near.igniteForSeconds(5);
                near.hurtServer(level, level.damageSources().inFire(), 6);
            }
        }
    }

    /** Moves what it brought back to the output slot, one kind after the other. */
    private void unload() {
        ItemStack out = inventory.getItem(OUT), next = coming.getFirst();
        if (out.isEmpty()) inventory.setItem(OUT, coming.removeFirst());
        else if (ItemStack.isSameItemSameComponents(out, next) && out.getCount() < out.getMaxStackSize()) {
            int moved = Math.min(next.getCount(), out.getMaxStackSize() - out.getCount());
            out.grow(moved);
            next.shrink(moved);
            if (next.isEmpty()) coming.removeFirst();
        } else return;
        setChanged();
    }

    // ---------------------------------------------------------------- the rest

    @Override
    public int outputSlot() { return OUT; }

    @Override
    public SimpleEnergyHandler energy() { return noEnergy; }

    @Override
    public @Nullable FluidStacksResourceHandler tank(boolean output) { return output ? null : fuel; }

    @Override
    protected int measure() {
        AlienTrade trade = trade();
        if (trade == null) return 0;
        double loaded = trade.wants().stream().mapToDouble(goods -> Math.min(1, (double) goods.loaded(inventory) / goods.count() / trade.most())).average().orElse(0);
        return strength(loaded);
    }

    /** Whoever takes the pad down during a flight gets back what was sent, not what the flight was for. */
    @Override
    protected void dropExtras() {
        for (ItemStack stack : launched != STANDING ? sent : coming) Block.popResource(level, worldPosition, stack.copy());
        sent.clear();
        coming.clear();
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        if (owner == null) setOwner((ServerPlayer) player);
        store().offerContracts((ServerPlayer) player);
        return new LaunchPadMenu(id, inventory, this);
    }

    private void sync() {
        setChanged();
        if (level instanceof ServerLevel server) server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("fuel", fuel.getAmountAsInt(0));
        output.putBoolean("auto", auto);
        output.putLong("launched", launched);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
        output.storeNullable("order", Identifier.CODEC, order);
        output.store("sent", ItemStack.CODEC.listOf(), sent);
        output.store("coming", ItemStack.CODEC.listOf(), coming);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int amount = input.getIntOr("fuel", 0);
        fuel.set(0, amount > 0 ? FluidResource.of(ModFluids.TURBOFUEL.still().get()) : FluidResource.EMPTY, amount);
        auto = input.getBooleanOr("auto", false);
        launched = input.getLongOr("launched", STANDING);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
        order = input.read("order", Identifier.CODEC).orElse(null);
        sent.clear();
        coming.clear();
        input.read("sent", ItemStack.CODEC.listOf()).ifPresent(sent::addAll);
        input.read("coming", ItemStack.CODEC.listOf()).ifPresent(coming::addAll);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveCustomOnly(registries); }
}
