package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.world.DimensionalStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Its item capability is the whole Dimensional Storage of its owner, so an AE2 Storage Bus on it makes that part of the network.
 * Items go in only as fast as with a Mk.2 input; that also limits what can be moved through it, because nothing else fills the storage for free.
 */
public class DimensionalInterfaceBlockEntity extends BlockEntity implements ResourceHandler<ItemResource> {

    private static final int POWER = 250, PER_MINUTE = 480, MOST_AT_ONCE = 64;

    public final BurstPower energyCap = new BurstPower(POWER, this::setChanged);
    private @Nullable UUID owner;
    /** How many items may go in, growing every tick. */
    private double allowed;
    private final SnapshotJournal<Double> journal = new SnapshotJournal<>() {
        @Override protected Double createSnapshot() { return allowed; }
        @Override protected void revertToSnapshot(Double snapshot) { allowed = snapshot; }
    };

    public DimensionalInterfaceBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.DIMENSIONAL_INTERFACE.get(), pos, state); }

    public void tick() {
        energyCap.tick(level, worldPosition);
        allowed = Math.min(MOST_AT_ONCE, allowed + PER_MINUTE / 1200.0);
    }

    public @Nullable UUID owner() { return owner; }

    public void setOwner(ServerPlayer player) {
        owner = player.getUUID();
        DimensionalStorage.of(player); // so that it knows the player's name
        setChanged();
    }

    /** The items of its owner, or null if it has none. */
    public DimensionalStorage.@Nullable Store store() {
        return owner == null || !(level instanceof ServerLevel server) ? null : DimensionalStorage.of(server.getServer(), owner);
    }

    /** What others may use now, or null. */
    private DimensionalStorage.@Nullable Store open() {
        DimensionalStorage.Store store = energyCap.ready() ? store() : null;
        return store == DimensionalStorage.hidden ? null : store;
    }

    // ---------------------------------------------------------------- items: one place for each kind, and an empty one for the next

    @Override
    public int size() { return open() == null ? 0 : open().entries().size() + 1; }

    private DimensionalStorage.@Nullable Entry entry(int index) {
        DimensionalStorage.Store store = open();
        return store == null || index >= store.entries().size() ? null : store.entries().get(index);
    }

    @Override
    public ItemResource getResource(int index) { return entry(index) == null ? ItemResource.EMPTY : entry(index).item(); }

    @Override
    public long getAmountAsLong(int index) { return entry(index) == null ? 0 : entry(index).count(); }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) { return open() == null ? 0 : (long) open().stacks() * (resource.isEmpty() ? 64 : resource.getMaxStackSize()); }

    @Override
    public boolean isValid(int index, ItemResource resource) { return open() != null && (open().count(resource) > 0 || open().room(resource) > 0); }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return entry(index) == null || entry(index).item().equals(resource) ? insert(resource, amount, transaction) : 0;
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        DimensionalStorage.Store store = open();
        int most = Math.min(amount, (int) allowed);
        if (store == null || most <= 0) return 0;
        journal.updateSnapshots(transaction);
        int moved = store.insert(resource, most, transaction);
        allowed -= moved;
        if (moved > 0) energyCap.work();
        return moved;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return entry(index) != null && entry(index).item().equals(resource) ? extract(resource, amount, transaction) : 0;
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        DimensionalStorage.Store store = open();
        int moved = store == null ? 0 : store.extract(resource, amount, transaction);
        if (moved > 0) energyCap.work();
        return moved;
    }

    // ---------------------------------------------------------------- saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
    }
}
