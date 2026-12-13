package com.kingcast25.satisfactorycraft.screen;

import com.kingcast25.satisfactorycraft.block.entity.AssemblerBlockEntity;
import com.kingcast25.satisfactorycraft.init.ModMenuTypes;
import com.kingcast25.satisfactorycraft.init.ModRecipeTypes;
import com.kingcast25.satisfactorycraft.recipe.AssemblerRecipe;
import com.kingcast25.satisfactorycraft.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AssemblerMenu extends AbstractMachineMenu {

    private static final int ASSEMBLER_SLOTS = 3;

    public List<ItemStack> recipeResults = List.of();

    // Client constructor
    public AssemblerMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), buf);
    }

    private AssemblerMenu(int id, Inventory playerInv, BlockPos pos, FriendlyByteBuf buf) {
        super(ModMenuTypes.ASSEMBLER_MENU.get(), id, pos, resolveData(playerInv, pos));
        addAssemblerSlots(resolveContainer(playerInv, pos));
        addPlayerSlots(playerInv);
        addDataSlots(data);

        int count = buf.readVarInt();
        List<ItemStack> items = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            CompoundTag tag = buf.readNbt();
            if (tag != null) {
                Identifier itemId = Identifier.parse(tag.getStringOr("id", "minecraft:air"));
                int stackCount = tag.getIntOr("count", 0);
                Item item = BuiltInRegistries.ITEM.getValue(itemId);
                if (item != null) items.add(new ItemStack(item, stackCount));
            }
        }
        this.recipeResults = items;
    }

    // Server constructor
    public AssemblerMenu(int id, Inventory playerInv, BlockPos pos,
                         Container container, ContainerData containerData) {
        super(ModMenuTypes.ASSEMBLER_MENU.get(), id, pos, containerData);
        addAssemblerSlots(container);
        addPlayerSlots(playerInv);
        addDataSlots(containerData);
    }

    private static Container resolveContainer(Inventory playerInv, BlockPos pos) {
        Level level = playerInv.player.level();
        if (level.getBlockEntity(pos) instanceof AssemblerBlockEntity be) return be.inventory;
        return new SimpleContainer(ASSEMBLER_SLOTS);
    }

    private static ContainerData resolveData(Inventory playerInv, BlockPos pos) {
        Level level = playerInv.player.level();
        if (level.getBlockEntity(pos) instanceof AssemblerBlockEntity be) return be.containerData;
        return new SimpleContainerData(3);
    }

    private void addAssemblerSlots(Container container) {
        addSlot(new Slot(container, 0, 35, 22));  // ingredient A
        addSlot(new Slot(container, 1, 35, 48));  // ingredient B
        addSlot(new Slot(container, 2, 116, 35) { // output
            @Override public boolean mayPlace(ItemStack s) { return false; }
        });
    }

    @Override
    protected int getMachineSlotCount() { return ASSEMBLER_SLOTS; }

    /** Override to allow shift-clicking items into both input slots (0 and 1). */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack     = slot.getItem();
        ItemStack stackCopy = stack.copy();

        if (index < ASSEMBLER_SLOTS) {
            if (!this.moveItemStackTo(stack, ASSEMBLER_SLOTS, ASSEMBLER_SLOTS + PLAYER_INV + HOTBAR, true))
                return ItemStack.EMPTY;
        } else {
            if (!this.moveItemStackTo(stack, 0, 2, false))
                return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();

        return stackCopy;
    }

    public int getSelectedRecipeIndex() { return data.get(2); }

    // -------------------------------------------------------------------------
    // Static helper — write recipe results into the menu-open packet
    // -------------------------------------------------------------------------

    public static void writeRecipeResults(FriendlyByteBuf buf, Level level) {
        if (!(level instanceof ServerLevel serverLevel)) { buf.writeVarInt(0); return; }
        List<ItemStack> results = serverLevel.recipeAccess()
                .recipeMap().byType(ModRecipeTypes.ASSEMBLER.get())
                .stream()
                .sorted(Comparator.comparing(r -> r.id().toString()))
                .map(r -> (RecipeHolder<AssemblerRecipe>) r)
                .map(r -> r.value().result().create())
                .toList();
        buf.writeVarInt(results.size());
        for (ItemStack stack : results) {
            CompoundTag tag = new CompoundTag();
            tag.putString("id", BuiltInRegistries.ITEM.getResourceKey(stack.getItem()).orElseThrow().identifier().toString());
            tag.putInt("count", stack.getCount());
            buf.writeNbt(tag);
        }
    }
}
