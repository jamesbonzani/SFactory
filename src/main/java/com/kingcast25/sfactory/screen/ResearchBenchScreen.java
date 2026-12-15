package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.ResearchBenchBlockEntity;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** The bench, with the recipes of the drive as cards beside it. */
public class ResearchBenchScreen extends ThemedContainerScreen<ResearchBenchMenu> {

    private static final int GAP = 4, SIDE = 148, CARD_Y = 18, CARD = 48;

    private final List<ThemeButton> cards = new ArrayList<>();

    public ResearchBenchScreen(ResearchBenchMenu menu, Inventory playerInv, Component title) { super(menu, playerInv, title, GAP + SIDE); }

    @Override
    protected void init() {
        super.init();
        cards.clear();
        for (int i = 0; i < ResearchBenchBlockEntity.CHOICES; i++) {
            int choice = i;
            cards.add(addRenderableWidget(new ThemeButton(leftPos + WIDTH + GAP + 5, topPos + CARD_Y + i * CARD, SIDE - 10, CARD - 3,
                    Component.literal("Choice " + (i + 1)), () -> false, (g, button, mx, my) -> drawCard(g, button, choice, mx, my),
                    () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, choice))));
        }
        showCards();
    }

    private void showCards() {
        for (int i = 0; i < cards.size(); i++) {
            cards.get(i).visible = menu.choice(i) != null;
            cards.get(i).active = !menu.isKnown(i);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        showCards();
    }

    private void drawCard(GuiGraphicsExtractor g, ThemeButton card, int choice, int mouseX, int mouseY) {
        ResearchBenchMenu.Offer offer = menu.choice(choice);
        if (offer == null) return;
        RecipeInfo recipe = offer.info();
        int x = card.getX() + 5, y = card.getY();
        g.text(font, MachineScreen.name(recipe), x, y + 5, card.active ? Theme.TEXT : Theme.DIM);
        List<ItemStack> in = new ArrayList<>(), out = new ArrayList<>();
        for (int i = 0; i < recipe.ingredients().size(); i++) in.add(recipe.shownIngredient(i));
        if (!recipe.fluidIn().isEmpty()) in.add(new ItemStack(recipe.fluidIn().getFluid().getBucket()));
        if (!recipe.resultStack().isEmpty()) out.add(recipe.resultStack());
        if (!recipe.fluidOut().isEmpty()) out.add(new ItemStack(recipe.fluidOut().getFluid().getBucket()));
        x = items(g, in, x, y + 15);
        Theme.arrow(g, x + 2, y + 17, 1, 1);
        items(g, out, x + 36, y + 15);
        g.text(font, menu.isKnown(choice) ? Component.literal("You know this one") : Component.translatable(offer.machine()), card.getX() + 5, y + 34, Theme.DIM);
        if (card.isHovered()) g.setComponentTooltipForNextFrame(font, MachineScreen.describe(recipe), mouseX, mouseY);
    }

    /** Draws them in a row and says where it ends. */
    private int items(GuiGraphicsExtractor g, List<ItemStack> stacks, int x, int y) {
        for (ItemStack stack : stacks) {
            g.item(stack, x, y);
            g.itemDecorations(font, stack, x, y);
            x += 19;
        }
        return x;
    }

    @Override
    protected int slotColor(Slot slot) { return Theme.INPUT; }

    @Override
    public List<Rect2i> besidePanel() { return List.of(new Rect2i(leftPos + WIDTH + GAP, topPos, SIDE, HEIGHT)); }

    @Override
    protected void drawMachine(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        Theme.arrow(g, leftPos + 73, topPos + 36, menu.progress(), ResearchBenchBlockEntity.TICKS);
        boolean drive = menu.slots.getFirst().hasItem(), offers = menu.choice(0) != null;
        int seconds = Math.ceilDiv(ResearchBenchBlockEntity.TICKS - menu.progress(), 20);
        g.centeredText(font, !drive ? "Needs a Hard Drive" : menu.done() ? offers ? "Pick a recipe" : "Nothing left to learn"
                : menu.energy() == 0 ? "Not enough power" : "Reading, " + seconds + " s left", leftPos + WIDTH / 2 - 8, topPos + 60, drive && menu.done() ? Theme.GOOD : Theme.DIM);
        drawPower(g, mouseX, mouseY, menu.energy(), menu.capacity());

        int x = leftPos + WIDTH + GAP;
        Theme.panel(g, x, topPos, SIDE, HEIGHT);
        g.text(font, "Alternate recipes", x + 6, topPos + titleLabelY, Theme.TEXT);
        if (!offers) g.textWithWordWrap(font, Component.literal("Hard Drives lie in crash sites, in every dimension. Each one teaches you one of three recipes."
                + " Engineers in villages sell maps to crash sites."), x + 6, topPos + 22, SIDE - 12, Theme.DIM);
    }
}
