package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class GreenhouseMenu extends RefineryMenu {

    /** Slot positions: seed, bone meal below it, output. The water tank is beside them. */
    private static final int[][] SLOTS = {{40, 22}, {40, 46}, {98, 33}};

    /** Client side. */
    public GreenhouseMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        super(ModMenuTypes.GREENHOUSE_MENU.get(), id, playerInv, buf, SLOTS);
    }

    /** Server side. */
    public GreenhouseMenu(int id, Inventory playerInv, BlockPos pos, Container container, ContainerData data) {
        super(ModMenuTypes.GREENHOUSE_MENU.get(), id, playerInv, pos, container, data, SLOTS);
    }

    @Override
    public boolean canPickRecipe() { return false; }

    /** The seed picks the recipe. */
    @Override
    public @Nullable RecipeInfo currentRecipe() {
        ItemStack seed = getSlot(0).getItem();
        return seed.isEmpty() ? null : recipes.stream().filter(r -> r.ingredients().getFirst().ingredient().test(seed)).findFirst().orElse(null);
    }
}
