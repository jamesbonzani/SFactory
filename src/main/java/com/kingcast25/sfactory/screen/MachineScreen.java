package com.kingcast25.sfactory.screen;

import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.item.BucketItem;
import net.minecraft.network.chat.MutableComponent;
import com.kingcast25.sfactory.network.SelectRecipePayload;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** Screen of every crafting machine, with a grid of recipes beside it if the player picks one. */
public class MachineScreen<M extends AbstractMachineMenu> extends ThemedContainerScreen<M> {

    private static final int GAP = 4, CELL = 20, COLUMNS = 4, PAD = 6, GRID_Y = 20;
    private static final int GRID_WIDTH = COLUMNS * CELL + 2 * PAD;
    private static final int GHOST_SHADE = 0xB0121417;

    public MachineScreen(M menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title, menu.canPickRecipe() ? GAP + GRID_WIDTH : 0);
    }

    @Override
    protected void init() {
        super.init();
        if (!menu.canPickRecipe()) return;
        // ponytail: 7 rows of 4 fit; add scrolling if a machine ever has more than 28 recipes
        for (int i = 0; i < menu.recipes.size(); i++) {
            int index = i;
            RecipeInfo recipe = menu.recipes.get(i);
            ItemStack result = recipe.icon();
            addRenderableWidget(new ThemeButton(
                    leftPos + WIDTH + GAP + PAD + i % COLUMNS * CELL, topPos + GRID_Y + i / COLUMNS * CELL, CELL - 1, CELL - 1,
                    name(recipe), () -> menu.getSelectedRecipeIndex() == index,
                    (g, button, mx, my) -> {
                        g.item(result, button.getX() + 1, button.getY() + 1);
                        g.itemDecorations(font, result, button.getX() + 1, button.getY() + 1);
                        if (button.isHovered()) g.setComponentTooltipForNextFrame(font, describe(recipe.atSpeed(menu.speed())), mx, my);
                    },
                    () -> ClientPacketDistributor.sendToServer(new SelectRecipePayload(index))));
        }
    }

    private static List<Component> describe(RecipeInfo recipe) {
        ItemStack result = recipe.resultStack();
        FluidStack fluidIn = recipe.fluidIn(), fluidOut = recipe.fluidOut();
        List<Component> lines = new ArrayList<>();
        lines.add(name(recipe));
        for (int i = 0; i < recipe.ingredients().size(); i++) {
            ItemStack needed = recipe.ingredientIcon(i);
            lines.add(Component.literal("In: " + needed.getCount() + " ").append(needed.getHoverName())
                    .append(", " + recipe.perMinute(needed.getCount()) + "/min").withStyle(ChatFormatting.AQUA));
        }
        if (!fluidIn.isEmpty()) lines.add(describe("In: ", fluidIn, recipe).withStyle(ChatFormatting.AQUA));
        if (!result.isEmpty()) lines.add(Component.literal("Out: " + result.getCount() + " ").append(result.getHoverName())
                .append(", " + recipe.perMinute(result.getCount()) + "/min").withStyle(ChatFormatting.GOLD));
        if (!fluidOut.isEmpty()) lines.add(describe("Out: ", fluidOut, recipe).withStyle(ChatFormatting.GOLD));
        return lines;
    }

    private static MutableComponent describe(String label, FluidStack fluid, RecipeInfo recipe) {
        return Component.literal(label).append(fluid.getHoverName())
                .append(", " + RecipeInfo.perMinute(fluid.getAmount(), recipe.ticks() * 1000) + " buckets/min");
    }

    private static Component name(RecipeInfo recipe) {
        return recipe.icon().getItem() instanceof BucketItem ? recipe.fluidOut().getHoverName() : recipe.icon().getHoverName();
    }

    @Override
    protected int slotColor(Slot slot) {
        return slot.index == menu.outputSlot() ? Theme.OUTPUT : Theme.INPUT;
    }

    public int arrowX() { return 76; }

    @Override
    protected double rate() {
        RecipeInfo recipe = menu.currentRecipe();
        return recipe == null ? 0 : 1200 * recipe.mainAmount() / recipe.ticks();
    }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        Theme.arrow(g, leftPos + arrowX(), topPos + 36, menu.getProgress(), menu.getMaxProgress());
        drawPower(g, mouseX, mouseY, menu.getEnergyStored(), menu.getEnergyCapacity());

        RecipeInfo recipe = menu.currentRecipe();
        if (recipe != null) {
            for (int i = 0; i <= menu.outputSlot(); i++) {
                boolean output = i == menu.outputSlot();
                Slot slot = menu.getSlot(i);
                int x = leftPos + slot.x, y = topPos + slot.y;
                ItemStack perCraft = output ? recipe.resultStack() : recipe.ingredientIcon(i);
                if (perCraft.isEmpty()) continue;
                if (!slot.hasItem()) {
                    // a faded picture of what belongs here, and how much one craft takes or makes
                    g.item(perCraft, x, y);
                    g.fill(x, y, x + 16, y + 16, GHOST_SHADE);
                    if (perCraft.getCount() > 1) {
                        String count = "" + perCraft.getCount();
                        g.text(font, count, x + 17 - font.width(count), y + 9, Theme.DIM);
                    }
                }
                g.centeredText(font, recipe.perMinute(perCraft.getCount()) + "/min",
                        x + 8, y + 19, output ? Theme.OUTPUT : Theme.INPUT);
            }
        }

        if (menu.canPickRecipe()) {
            int x = leftPos + WIDTH + GAP;
            Theme.panel(g, x, topPos, GRID_WIDTH, HEIGHT);
            g.text(font, "Recipes", x + PAD, topPos + titleLabelY, Theme.TEXT);
        }
    }
}
