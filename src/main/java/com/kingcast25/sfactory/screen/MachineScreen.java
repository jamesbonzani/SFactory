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
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/** Screen of every crafting machine, with a grid of recipes beside it if the player picks one. */
public class MachineScreen<M extends AbstractMachineMenu> extends ThemedContainerScreen<M> {

    private static final int GAP = 4, CELL = 19, COLUMNS = 5, PAD = 6, GRID_Y = 18, HEADER = 10;
    private static final int GRID_WIDTH = COLUMNS * CELL + 2 * PAD;
    private static final int GHOST_SHADE = 0xB0121417;

    /** A faded picture of what belongs in a slot. */
    protected void ghost(GuiGraphicsExtractor g, ItemStack stack, int x, int y) {
        g.item(stack, x, y);
        g.fill(x, y, x + 16, y + 16, GHOST_SHADE);
    }

    /** Names of the tiers in the recipe list, by how far down they are. */
    private final Map<Integer, String> headers = new LinkedHashMap<>();
    private int listHeight;

    public MachineScreen(M menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title, menu.canPickRecipe() ? GAP + GRID_WIDTH : 0);
    }

    @Override
    protected void init() {
        super.init();
        if (!menu.canPickRecipe()) return;
        headers.clear();
        // ponytail: the list gets longer with every row; add scrolling if a machine ever needs more than 9
        int y = GRID_Y - CELL, column = 0;
        for (int index : IntStream.range(0, menu.recipes.size()).filter(this::shows).boxed().sorted(Comparator.comparingInt(i -> menu.recipes.get(i).order())).toList()) {
            RecipeInfo recipe = menu.recipes.get(index);
            if (!headers.containsValue(recipe.tierName())) {
                headers.put(y + CELL, recipe.tierName());
                y += CELL + HEADER;
                column = 0;
            } else if (column == COLUMNS) {
                y += CELL;
                column = 0;
            }
            ItemStack result = recipe.icon();
            addRenderableWidget(new ThemeButton(
                    leftPos + WIDTH + GAP + PAD + column++ * CELL, topPos + y, CELL - 1, CELL - 1,
                    name(recipe), () -> menu.getSelectedRecipeIndex() == index,
                    (g, button, mx, my) -> {
                        g.item(result, button.getX() + 1, button.getY() + 1);
                        g.itemDecorations(font, result, button.getX() + 1, button.getY() + 1);
                        if (recipe.name().isPresent()) g.fill(button.getX() + 1, button.getY() + 1, button.getX() + 4, button.getY() + 4, Theme.ALTERNATE);
                        if (button.isHovered()) g.setComponentTooltipForNextFrame(font, describe(menu.now(recipe)), mx, my);
                    },
                    () -> ClientPacketDistributor.sendToServer(new SelectRecipePayload(index))));
        }
        listHeight = Math.max(HEIGHT, y + CELL + PAD - 1);
    }

    /** Whether the list shows this recipe. */
    protected boolean shows(int index) { return !menu.locked.get(index); }

    static List<Component> describe(RecipeInfo recipe) {
        ItemStack result = recipe.resultStack();
        FluidStack fluidIn = recipe.fluidIn(), fluidOut = recipe.fluidOut();
        List<Component> lines = new ArrayList<>();
        lines.add(name(recipe));
        if (recipe.name().isPresent()) lines.add(Component.literal("Alternate recipe").withStyle(ChatFormatting.LIGHT_PURPLE));
        for (int i = 0; i < recipe.ingredients().size(); i++) {
            ItemStack needed = recipe.shownIngredient(i);
            lines.add(Component.literal("In: " + needed.getCount() + " ").append(needed.getHoverName())
                    .append(recipe.grows() ? ", stays in the machine" : ", " + recipe.rate(needed.getCount()) + RecipeInfo.unit(false)).withStyle(ChatFormatting.AQUA));
        }
        if (!fluidIn.isEmpty()) lines.add(describe("In: ", fluidIn, recipe).withStyle(ChatFormatting.AQUA));
        if (!result.isEmpty()) lines.add(Component.literal("Out: " + result.getCount() + " ").append(result.getHoverName())
                .append(", " + recipe.resultRate() + RecipeInfo.unit(false)).withStyle(ChatFormatting.GOLD));
        if (!fluidOut.isEmpty()) lines.add(describe("Out: ", fluidOut, recipe).withStyle(ChatFormatting.GOLD));
        return lines;
    }

    private static MutableComponent describe(String label, FluidStack fluid, RecipeInfo recipe) {
        return Component.literal(label).append(fluid.getHoverName())
                .append(", " + recipe.fluidRate(fluid.getAmount()) + RecipeInfo.unit(true));
    }

    static Component name(RecipeInfo recipe) {
        if (recipe.name().isPresent()) return recipe.name().get();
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
    protected boolean rateIsFluid() { return menu.currentRecipe() != null && menu.currentRecipe().mainIsFluid(); }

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
                ItemStack perCraft = output ? recipe.resultStack() : recipe.shownIngredient(i);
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
                if (!output && recipe.grows()) continue; // the seed stays
                g.centeredText(font, (output ? recipe.resultRate() : recipe.rate(perCraft.getCount())) + RecipeInfo.unit(false),
                        x + 8, y + 19, output ? Theme.OUTPUT : Theme.INPUT);
            }
        }

        if (menu.canPickRecipe()) {
            int x = leftPos + WIDTH + GAP;
            Theme.panel(g, x, topPos, GRID_WIDTH, listHeight);
            headers.forEach((y, tier) -> g.text(font, tier, x + PAD, topPos + y, Theme.DIM));
            g.text(font, "Recipes", x + PAD, topPos + titleLabelY, Theme.TEXT);
        }
    }
}
