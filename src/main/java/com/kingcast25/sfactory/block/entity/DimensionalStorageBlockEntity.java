package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/** Items wait in its one slot until there is power to send them off. */
public class DimensionalStorageBlockEntity extends BlockEntity implements WorldlyContainer {

    private static final int POWER = 100;
    private static final int[] SLOTS = {0};

    private ItemStack waiting = ItemStack.EMPTY;
    private @Nullable UUID owner;

    public final BurstPower energyCap = new BurstPower(POWER, this::setChanged);

    public DimensionalStorageBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.DIMENSIONAL_STORAGE.get(), pos, state); }

    public @Nullable UUID owner() { return owner; }

    public void setOwner(ServerPlayer player) {
        owner = player.getUUID();
        DimensionalStorage.of(player); // so that it knows the player's name
        DimensionalStorage.setBlock((ServerLevel) level, worldPosition, owner);
        setChanged();
    }

    /** The items of its owner, or null if it has none. */
    public DimensionalStorage.@Nullable Store store() {
        return owner == null || !(level instanceof ServerLevel server) ? null : DimensionalStorage.of(server.getServer(), owner);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DimensionalStorageBlockEntity be) {
        be.energyCap.tick(level, pos);
        DimensionalStorage.Store store = be.store();
        if (store == null || be.waiting.isEmpty() || !be.energyCap.ready()) return;
        int moved = store.insert(ItemResource.of(be.waiting), be.waiting.getCount());
        if (moved == 0) return;
        be.waiting.shrink(moved);
        be.energyCap.work();
        be.setChanged();
    }

    /** Why it takes nothing in, or null. */
    public @Nullable String problem() { return energyCap.ready() ? null : "Needs power to take items in from belts"; }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (!(level instanceof ServerLevel server)) return;
        Block.popResource(level, pos, waiting);
        DimensionalStorage.setBlock(server, pos, null);
    }

    // ---------------------------------------------------------------- items

    /** Only what fits into the storage, so nothing gets stuck in here. */
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        DimensionalStorage.Store store = store();
        return store != null && store.room(ItemResource.of(stack)) > waiting.getCount();
    }

    @Override public int[] getSlotsForFace(Direction side) { return SLOTS; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) { return canPlaceItem(slot, stack); }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return false; }
    @Override public int getContainerSize() { return 1; }
    @Override public boolean isEmpty() { return waiting.isEmpty(); }
    @Override public ItemStack getItem(int slot) { return waiting; }
    @Override public boolean stillValid(Player player) { return true; }
    @Override public void clearContent() { waiting = ItemStack.EMPTY; }

    @Override
    public ItemStack removeItem(int slot, int count) {
        setChanged();
        return waiting.split(count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack all = waiting;
        waiting = ItemStack.EMPTY;
        return all;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        waiting = stack;
        setChanged();
    }

    // ---------------------------------------------------------------- saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        output.store("waiting", ItemStack.OPTIONAL_CODEC, waiting);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        waiting = input.read("waiting", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
    }
}
