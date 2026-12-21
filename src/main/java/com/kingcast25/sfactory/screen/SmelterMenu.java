package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class SmelterMenu extends AbstractMachineMenu {

    /** Slot positions: inputs first, output last. */
    private static final int[][] SLOTS = {{56, 35}, {116, 35}};

    /** Client side. */
    public SmelterMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        super(ModMenuTypes.SMELTER_MENU.get(), id, playerInv, buf, SLOTS);
    }

    /** Server side. */
    public SmelterMenu(int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data) {
        super(ModMenuTypes.SMELTER_MENU.get(), id, playerInv, pos, container, data, SLOTS);
    }

    @Override
    public boolean canPickRecipe() { return false; }

    /** The Smelter's recipe depends on what is in its input slot. */
    @Override
    public @Nullable RecipeInfo currentRecipe() {
        ItemStack input = getSlot(0).getItem();
        return recipes.stream().filter(r -> r.ingredients().getFirst().ingredient().test(input)).findFirst().orElse(null);
    }

    @Override
    protected boolean mayPlace(Container container, int slot, ItemStack stack) {
        return recipes.isEmpty() ? container.canPlaceItem(slot, stack) : recipes.stream().anyMatch(r -> r.ingredients().getFirst().ingredient().test(stack));
    }
}
