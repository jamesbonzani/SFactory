package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.block.MinerBlock;
import com.kingcast25.satisfactorycraft.block.ResourceNodeBlock;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.init.ModBlocks;
import com.kingcast25.satisfactorycraft.init.ModItems;
import com.kingcast25.satisfactorycraft.screen.MinerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.HashMap;
import java.util.Map;

public class MinerBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {

    public static final int OUTPUT_SLOTS = 8;
    private static final int BASE_TICKS  = 100; // ticks per item at NORMAL purity

    private static final Map<Block, Item> NODE_OUTPUTS = new HashMap<>();
    static {
        NODE_OUTPUTS.put(ModBlocks.IRON_RESOURCE_NODE.get(),       Items.RAW_IRON);
        NODE_OUTPUTS.put(ModBlocks.COPPER_RESOURCE_NODE.get(),     Items.RAW_COPPER);
        NODE_OUTPUTS.put(ModBlocks.LIMESTONE_RESOURCE_NODE.get(),  ModItems.LIMESTONE.get());
        NODE_OUTPUTS.put(ModBlocks.COAL_RESOURCE_NODE.get(),       Items.COAL);
        NODE_OUTPUTS.put(ModBlocks.CATERIUM_RESOURCE_NODE.get(),   ModItems.RAW_CATERIUM.get());
        NODE_OUTPUTS.put(ModBlocks.BAUXITE_RESOURCE_NODE.get(),    ModItems.RAW_BAUXITE.get());
        NODE_OUTPUTS.put(ModBlocks.RAW_QUARTZ_RESOURCE_NODE.get(), ModItems.RAW_QUARTZ.get());
        NODE_OUTPUTS.put(ModBlocks.SULFUR_RESOURCE_NODE.get(),     ModItems.SULFUR_CRYSTAL.get());
        NODE_OUTPUTS.put(ModBlocks.SAM_RESOURCE_NODE.get(),        ModItems.SAM_FRAGMENT.get());
    }

    // SimpleContainer notifies the BE when its contents change.
    public final SimpleContainer inventory = new SimpleContainer(OUTPUT_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            MinerBlockEntity.this.setChanged();
        }
    };

    private int progress    = 0;
    private int maxProgress = BASE_TICKS;

    private static final int MAX_ENERGY    = 2000;
    private static final int MAX_RECEIVE   = 1000;
    private static final int POWER_PER_TICK = 5;

    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, MAX_RECEIVE, 0) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i)         { return switch (i) { case 0 -> progress; case 1 -> maxProgress; case 2 -> energyCap.getAmountAsInt(); case 3 -> energyCap.getCapacityAsInt(); default -> 0; }; }
        @Override public void set(int i, int v) { switch (i) { case 0 -> progress = v; case 1 -> maxProgress = v; case 2 -> energyCap.set(v); default -> {} } }
        @Override public int getCount()         { return 4; }
    };

    public MinerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MINER.get(), pos, state);
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, MinerBlockEntity be) {
        BlockState nodeState = level.getBlockState(pos.below());
        Block nodeBlock = nodeState.getBlock();

        if (!(nodeBlock instanceof ResourceNodeBlock)) {
            be.progress = 0;
            return;
        }

        Item outputItem = NODE_OUTPUTS.get(nodeBlock);
        if (outputItem == null) { be.progress = 0; return; }

        // Pull FE from adjacent sources
        for (Direction dir : Direction.values()) {
            if (be.energyCap.getAmountAsInt() >= MAX_ENERGY) break;
            EnergyHandler src = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite());
            if (src == null) continue;
            try (Transaction tx = Transaction.openRoot()) {
                if (EnergyHandlerUtil.move(src, be.energyCap, MAX_RECEIVE, tx) > 0) tx.commit();
            }
        }

        if (be.energyCap.getAmountAsInt() < POWER_PER_TICK) {
            pushOutput(level, pos, state, be);
            return;
        }
        be.energyCap.set(be.energyCap.getAmountAsInt() - POWER_PER_TICK);

        float multiplier = nodeState.getValue(ResourceNodeBlock.PURITY).getExtractionMultiplier();
        be.maxProgress = Math.round(BASE_TICKS / multiplier);

        ItemStack toOutput = new ItemStack(outputItem);
        if (canInsert(be.inventory, toOutput)) {
            be.progress++;
            if (be.progress >= be.maxProgress) {
                be.progress = 0;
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
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack s = container.getItem(i);
            if (s.isEmpty()) return true;
            if (ItemStack.isSameItemSameComponents(s, stack) && s.getCount() < s.getMaxStackSize()) return true;
        }
        return false;
    }

    private static void pushOutput(Level level, BlockPos pos, BlockState state, MinerBlockEntity be) {
        Direction facing = state.getValue(MinerBlock.FACING);
        BlockEntity targetBE = level.getBlockEntity(pos.relative(facing));
        if (!(targetBE instanceof Container target)) return;

        // Items enter the target through the face opposite to the miner's facing direction.
        Direction insertFace = facing.getOpposite();

        for (int i = 0; i < OUTPUT_SLOTS; i++) {
            ItemStack stack = be.inventory.getItem(i);
            if (stack.isEmpty()) continue;

            for (int j = 0; j < target.getContainerSize(); j++) {
                boolean canPlace = (target instanceof WorldlyContainer worldly)
                        ? worldly.canPlaceItemThroughFace(j, stack, insertFace)
                        : target.canPlaceItem(j, stack);
                if (!canPlace) continue;
                ItemStack dest = target.getItem(j);
                if (dest.isEmpty()) {
                    target.setItem(j, stack.copyWithCount(1));
                    be.inventory.removeItem(i, 1);
                    target.setChanged();
                    return;
                }
                if (ItemStack.isSameItemSameComponents(dest, stack) && dest.getCount() < dest.getMaxStackSize()) {
                    target.setItem(j, dest.copyWithCount(dest.getCount() + 1));
                    be.inventory.removeItem(i, 1);
                    target.setChanged();
                    return;
                }
            }
            break; // only attempt to push the first non-empty slot per tick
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
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, inventory.getItems());
        progress = input.getIntOr("progress", 0);
        energyCap.deserialize(input);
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
        return Component.translatable("menu.satisfactorycraft.miner");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new MinerMenu(id, playerInv, this.worldPosition, this.inventory, this.containerData);
    }
}
