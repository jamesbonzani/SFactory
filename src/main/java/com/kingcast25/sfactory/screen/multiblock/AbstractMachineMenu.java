package com.kingcast25.sfactory.screen.multiblock;

import com.kingcast25.sfactory.screen.ClockedMenu;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.jetbrains.annotations.Nullable;

import java.util.BitSet;
import java.util.List;

/** Shared menu for the crafting machines: ingredient slots, output slot, player inventory, synced values. */
public abstract class AbstractMachineMenu extends ClockedMenu {

    private static final int PLAYER_SLOTS = 36;

    public final ContainerData data;
    public final BlockPos blockPos;
    /** Every recipe this machine knows, in selection order. Only filled on the client. */
    public List<RecipeInfo> recipes = List.of();
    /** Which of them the player hasn't learned yet. */
    public BitSet locked = new BitSet();

    private final int machineSlots;

    /** Client side: the server sends the position and the recipes. */
    protected AbstractMachineMenu(MenuType<?> type, int id, Inventory playerInv, RegistryFriendlyByteBuf buf, int[][] slots) {
        this(type, id, playerInv, buf.readBlockPos(), new SimpleContainer(slots.length) {
                    // a copy of what the server sends, which has already decided how many fit
                    @Override public int getMaxStackSize(ItemStack stack) { return getMaxStackSize(); }
                },
                new SimpleContainerData(AbstractMultiblockControllerBE.DATA_COUNT), slots);
        this.recipes = RecipeInfo.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
        this.locked = buf.readBitSet();
    }

    /** Server side. {@code slots} are screen positions, inputs first and output last. */
    protected AbstractMachineMenu(MenuType<?> type, int id, Inventory playerInv, BlockPos blockPos,
                                  Container container, ContainerData data, int[][] slots) {
        super(type, id);
        this.blockPos     = blockPos;
        this.data         = data;
        this.machineSlots = slots.length;

        for (int i = 0; i < slots.length; i++) {
            boolean output = i == slots.length - 1;
            addSlot(new Slot(container, i, slots[i][0], slots[i][1]) {
                @Override public boolean mayPlace(ItemStack s) {
                    return !output && AbstractMachineMenu.this.mayPlace(container, getContainerSlot(), s);
                }
                @Override public int getMaxStackSize(ItemStack s) { return stackLimit(container, s); }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        addDataSlots(data);
        addClock(playerInv, blockPos);
    }

    /** Whether the player may put this into an input slot. The client checks the recipe it was sent, so nothing is put in and given back. */
    protected boolean mayPlace(Container container, int slot, ItemStack stack) {
        if (recipes.isEmpty()) return container.canPlaceItem(slot, stack); // the server, which asks the machine
        RecipeInfo recipe = currentRecipe();
        return recipe != null && slot < recipe.ingredients().size() && recipe.ingredients().get(slot).ingredient().test(stack);
    }

    /** How many of an item a machine slot holds; the client's copy of the container doesn't know the machine's own limit. */
    protected int stackLimit(Container container, ItemStack stack) { return Math.min(container.getMaxStackSize(), stack.getMaxStackSize()); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem() || quickMoveShard(index)) return ItemStack.EMPTY;
        ItemStack stack     = slot.getItem();
        ItemStack stackCopy = stack.copy();
        boolean moved = index < machineSlots
                ? this.moveItemStackTo(stack, machineSlots, machineSlots + PLAYER_SLOTS, true)
                : this.moveItemStackTo(stack, 0, machineSlots - 1, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return stackCopy;
    }

    @Override
    public boolean stillValid(Player player) { return isInReach(player, blockPos); }

    /** True while the block still exists and the player is near it. Used by all the mod's menus. */
    public static boolean isInReach(Player player, BlockPos pos) {
        BlockEntity be = player.level().getBlockEntity(pos);
        return be != null && Container.stillValidBlockEntity(be, player);
    }

    public int outputSlot() { return machineSlots - 1; }

    /** Whether the player chooses the recipe (the Smelter picks its own). */
    public boolean canPickRecipe() { return true; }

    /** The recipe the screen should show, or null if there is none. Client only. */
    public @Nullable RecipeInfo currentRecipe() {
        int index = getSelectedRecipeIndex();
        return index < recipes.size() ? now(recipes.get(index)) : null;
    }

    /** The recipe as this machine runs it. Client only. */
    public RecipeInfo now(RecipeInfo recipe) { return recipe.atSpeed(speed()).amplified(boost()); }

    public int getProgress()            { return data.get(0); }
    public int getMaxProgress()         { return data.get(1); }
    public int getSelectedRecipeIndex() { return data.get(2); }
    /** In millibuckets, see {@link AbstractMultiblockControllerBE#tank}. */
    public int getFluid(boolean output) { return data.get(output ? 4 : 3); }
    /** Energy stored — always the second-to-last ContainerData slot. */
    public int getEnergyStored()        { return data.get(data.getCount() - 2); }
    /** Energy capacity — always the last ContainerData slot. */
    public int getEnergyCapacity()      { return data.get(data.getCount() - 1); }
}
