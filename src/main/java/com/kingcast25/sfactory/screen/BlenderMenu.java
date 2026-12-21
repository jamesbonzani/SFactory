package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.recipe.BlenderRecipe;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class BlenderMenu extends RefineryMenu {

    /** Slot positions: two inputs above each other, output. The water tank is beside them. */
    private static final int[][] SLOTS = {{40, 20}, {40, 49}, {98, 33}};

    /** Client side. */
    public BlenderMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        super(ModMenuTypes.BLENDER_MENU.get(), id, playerInv, buf, SLOTS);
    }

    /** Server side. */
    public BlenderMenu(int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data) {
        super(ModMenuTypes.BLENDER_MENU.get(), id, playerInv, pos, container, data, SLOTS);
    }

    @Override
    public boolean canPickRecipe() { return false; }

    /** As the machine picks it, from what is in the inputs. */
    @Override
    public @Nullable RecipeInfo currentRecipe() {
        return BlenderRecipe.pick(recipes, RecipeInfo::ingredients, getSlot(0).getItem(), getSlot(1).getItem());
    }

    /** As the machine decides: there has to be a recipe for both inputs together. */
    @Override
    protected boolean mayPlace(Container container, int slot, ItemStack stack) {
        if (recipes.isEmpty()) return container.canPlaceItem(slot, stack);
        ItemStack[] inputs = {getSlot(0).getItem(), getSlot(1).getItem()};
        inputs[slot] = stack;
        return recipes.stream().anyMatch(r -> BlenderRecipe.takes(r.ingredients(), inputs));
    }

    @Override
    protected int stackLimit(Container container, ItemStack stack) { return 64; }
}
