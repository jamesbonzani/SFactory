package com.kingcast25.sfactory.block.entity;

import java.util.List;
import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.ResourceNodeBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.recipe.MinerRecipe;
import com.kingcast25.sfactory.screen.MinerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class MinerBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer, Clock.Owner, Monitored {

    public static final int OUTPUT_SLOTS = 8;

    // SimpleContainer notifies the BE when its contents change.
    public final SimpleContainer inventory = new SimpleContainer(OUTPUT_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            MinerBlockEntity.this.setChanged();
        }
    };

    private int progress    = 0;
    private int maxProgress = 100;
    /** Progress is counted in tenths of a tick, so that a pure node under a Miner Mk.3 (2.5 ticks an item) is not rounded to 3. */
    private static final int STEPS = 10;

    private final RecipeManager.CachedCheck<MinerRecipe.Input, MinerRecipe> recipes = RecipeManager.createCheck(ModRecipeTypes.MINER.get());

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);

    private final Clock clock = new Clock(this::setChanged);
    private final Running running = new Running();
    /** What one round of digging gives, empty without a node. */
    private ItemStack mined = ItemStack.EMPTY;

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i)         { return switch (i) { case 0 -> progress; case 1 -> maxProgress; case 2 -> energyCap.getAmountAsInt(); case 3 -> energyCap.getCapacityAsInt(); default -> 0; }; }
        @Override public void set(int i, int v) { switch (i) { case 0 -> progress = v; case 1 -> maxProgress = v; case 2 -> energyCap.set(v); default -> {} } }
        @Override public int getCount()         { return 4; }
    };

    public MinerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MINER.get(), pos, state);
    }

    @Override
    public Clock clock() { return clock; }

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return clock.power(((MinerBlock) getBlockState().getBlock()).powerPerTick); }

    @Override
    public List<Overview.Flow> flows() {
        return mined.isEmpty() ? List.of() : List.of(Overview.Flow.of(mined, 1200.0 * STEPS * mined.getCount() / maxProgress * clock.speed() / Clock.NORMAL));
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        clock.drop(level, pos);
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, MinerBlockEntity be) {
        BlockState nodeState = level.getBlockState(pos.below());
        MinerRecipe recipe = be.recipes.getRecipeFor(new MinerRecipe.Input(nodeState), (ServerLevel) level).map(RecipeHolder::value).orElse(null);
        if (recipe == null) {
            be.progress = 0;
            be.mined = ItemStack.EMPTY;
            be.running.tick(level, pos, state, Running.Stop.NO_NODE);
            return;
        }

        MinerBlock miner = (MinerBlock) state.getBlock();

        // Pull FE from adjacent sources
        int power = be.clock.power(miner.powerPerTick);
        be.energyCap.fit(power);
        Transfer.pullEnergy(level, pos, be.energyCap);

        float multiplier = nodeState.getBlock() instanceof ResourceNodeBlock node ? node.getExtractionMultiplier(nodeState) : 1;
        be.maxProgress = Math.round(recipe.duration() * STEPS / (multiplier * miner.speed));

        ItemStack toOutput = recipe.result().create();
        be.mined = toOutput;
        Running.Stop stop = level.hasNeighborSignal(pos) ? Running.Stop.REDSTONE : !canInsert(be.inventory, toOutput) ? Running.Stop.NO_ROOM : be.energyCap.getAmountAsInt() < power ? Running.Stop.NO_POWER : null;
        be.running.tick(level, pos, state, stop);
        if (stop == null) {
            be.energyCap.set(be.energyCap.getAmountAsInt() - power);
            be.progress += be.clock.work(STEPS);
            if (be.progress >= be.maxProgress) {
                be.progress -= be.maxProgress;
                be.inventory.addItem(toOutput); // SimpleContainer handles slot selection
                be.setChanged();
            }
        }

        pushOutput(level, pos, state, be);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static boolean canInsert(SimpleContainer container, ItemStack stack) {
        int room = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack s = container.getItem(i);
            if (s.isEmpty()) room += stack.getMaxStackSize();
            else if (ItemStack.isSameItemSameComponents(s, stack)) room += s.getMaxStackSize() - s.getCount();
        }
        return room >= stack.getCount();
    }

    private static void pushOutput(Level level, BlockPos pos, BlockState state, MinerBlockEntity be) {
        Direction facing = state.getValue(MinerBlock.FACING);
        for (int i = 0; i < OUTPUT_SLOTS; i++) {
            ItemStack stack = be.inventory.getItem(i);
            if (stack.isEmpty()) continue;
            if (Transfer.pushItem(level, pos.relative(facing), facing, stack)) be.inventory.removeItem(i, 1);
            return; // only attempt to push the first non-empty slot per tick
        }
    }

    // -------------------------------------------------------------------------
    // NBT
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, inventory.getItems());
        output.putInt("progress", progress);
        energyCap.serialize(output);
        clock.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, inventory.getItems());
        progress = input.getIntOr("progress", 0);
        energyCap.deserialize(input);
        clock.load(input);
    }

    // -------------------------------------------------------------------------
    // WorldlyContainer — restricts hopper access to the output face only
    // -------------------------------------------------------------------------

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == getBlockState().getValue(MinerBlock.FACING)) {
            int[] slots = new int[OUTPUT_SLOTS];
            for (int i = 0; i < OUTPUT_SLOTS; i++) slots[i] = i;
            return slots;
        }
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return false; // output only
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return dir == getBlockState().getValue(MinerBlock.FACING);
    }

    // -------------------------------------------------------------------------
    // Container delegation
    // -------------------------------------------------------------------------

    @Override public int getContainerSize()                      { return inventory.getContainerSize(); }
    @Override public boolean isEmpty()                           { return inventory.isEmpty(); }
    @Override public ItemStack getItem(int slot)                 { return inventory.getItem(slot); }
    @Override public ItemStack removeItem(int slot, int count)   { return inventory.removeItem(slot, count); }
    @Override public ItemStack removeItemNoUpdate(int slot)      { return inventory.removeItemNoUpdate(slot); }
    @Override public void setItem(int slot, ItemStack stack)     { inventory.setItem(slot, stack); }
    @Override public boolean canPlaceItem(int slot, ItemStack s) { return false; } // output only
    @Override public void clearContent()                         { inventory.clearContent(); }
    @Override public boolean stillValid(Player player)           { return Container.stillValidBlockEntity(this, player); }

    // -------------------------------------------------------------------------
    // MenuProvider
    // -------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new MinerMenu(id, playerInv, this.worldPosition, this.inventory, this.containerData);
    }
}
