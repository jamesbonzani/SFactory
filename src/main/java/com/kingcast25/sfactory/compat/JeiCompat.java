package com.kingcast25.sfactory.compat;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.SFactoryClient;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.block.entity.XeniumMachineBlockEntity;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModDataComponents;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.item.CanisterItem;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.screen.MachineScreen;
import com.kingcast25.sfactory.screen.ThemedContainerScreen;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Shows the machines' recipes in JEI, at the speed of the lowest tier that can build the machine. */
@JeiPlugin
public class JeiCompat implements IModPlugin {

    /** {@code xenium} is what one craft in an Infuser takes of it, as the last ingredient; 0 for all other machines. */
    public record Entry(Identifier id, RecipeInfo info, double xenium) {
        Entry(Identifier id, RecipeInfo info) { this(id, info, 0); }
    }

    /** A machine with its recipes. {@code recipes} and {@code menu} are null for the ones that aren't a crafting machine. */
    private record Machine(IRecipeType<Entry> type, Block block, RecipeType<? extends MachineRecipe> recipes, MenuType<?> menu) {
        static Machine of(String name, Block block, RecipeType<? extends MachineRecipe> recipes, MenuType<?> menu) {
            return new Machine(IRecipeType.create(SFactory.MODID, name, Entry.class), block, recipes, menu);
        }
    }

    private static final IRecipeType<Entry> MINER = IRecipeType.create(SFactory.MODID, "miner", Entry.class);
    private static final IRecipeType<Entry> PACKAGER = IRecipeType.create(SFactory.MODID, "packager", Entry.class);
    private static final IRecipeType<Entry> INFUSER = IRecipeType.create(SFactory.MODID, "infuser", Entry.class);

    /** Filled in when JEI asks for the categories, because it creates this plugin before there are any blocks. */
    private List<Machine> machines = List.of();

    @Override
    public Identifier getPluginUid() { return Identifier.fromNamespaceAndPath(SFactory.MODID, "jei"); }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerFromDataComponentTypes(ModItems.FLUID_CANISTER.get(), ModDataComponents.FLUID.get());
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        machines = List.of(
                Machine.of("smelter", ModBlocks.SMELTER_MK1.get(), ModRecipeTypes.SMELTER.get(), ModMenuTypes.SMELTER_MENU.get()),
                Machine.of("constructor", ModBlocks.CONSTRUCTOR_MK1.get(), ModRecipeTypes.CONSTRUCTOR.get(), ModMenuTypes.CONSTRUCTOR_MENU.get()),
                Machine.of("assembler", ModBlocks.ASSEMBLER_MK1.get(), ModRecipeTypes.ASSEMBLER.get(), ModMenuTypes.ASSEMBLER_MENU.get()),
                Machine.of("foundry", ModBlocks.FOUNDRY.get(), ModRecipeTypes.FOUNDRY.get(), ModMenuTypes.FOUNDRY_MENU.get()),
                Machine.of("manufacturer", ModBlocks.MANUFACTURER.get(), ModRecipeTypes.MANUFACTURER.get(), ModMenuTypes.MANUFACTURER_MENU.get()),
                Machine.of("refinery", ModBlocks.REFINERY.get(), ModRecipeTypes.REFINERY.get(), ModMenuTypes.REFINERY_MENU.get()),
                Machine.of("greenhouse", ModBlocks.GREENHOUSE.get(), ModRecipeTypes.GREENHOUSE.get(), ModMenuTypes.GREENHOUSE_MENU.get()),
                Machine.of("blender", ModBlocks.BLENDER.get(), ModRecipeTypes.BLENDER.get(), ModMenuTypes.BLENDER_MENU.get()));
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        for (Machine machine : machines) registration.addRecipeCategories(new Category(machine.type, machine.block, gui));
        registration.addRecipeCategories(new Category(MINER, ModBlocks.MINER_MK1.get(), gui), new Category(PACKAGER, ModBlocks.PACKAGER.get(), gui), new Category(INFUSER, ModBlocks.XENIUM_INFUSER.get(), gui));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (Machine machine : machines) registration.addCraftingStation(machine.type, machine.block);
        registration.addCraftingStation(MINER, ModBlocks.MINER_MK1.get(), ModBlocks.MINER_MK2.get(), ModBlocks.MINER_MK3.get());
        registration.addCraftingStation(PACKAGER, ModBlocks.PACKAGER.get());
        registration.addCraftingStation(INFUSER, ModBlocks.XENIUM_INFUSER.get());
        registration.addCraftingStation(mezz.jei.api.constants.RecipeTypes.STONECUTTING, ModBlocks.BLOCK_CUTTER.get());
        registration.addCraftingStation(mezz.jei.api.constants.RecipeTypes.SMELTING, ModBlocks.SMELTER_MK1.get());
        registration.addCraftingStation(mezz.jei.api.constants.RecipeTypes.BREWING, ModBlocks.BLENDER.get());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeMap recipes = SFactoryClient.recipes;
        for (Machine machine : machines) {
            float speed = ((AbstractMultiblockControllerBlock) machine.block).getMinTier().speed();
            registration.addRecipes(machine.type, recipes.byType(machine.recipes).stream()
                    .map(r -> new Entry(r.id().identifier(), RecipeInfo.of(r.value(), r.value().duration() / speed).named(r.id().identifier()))).toList());
        }
        registration.addRecipes(MINER, recipes.byType(ModRecipeTypes.MINER.get()).stream().flatMap(r -> {
            Item[] blocks = r.value().block().stream().map(b -> b.value().asItem()).filter(i -> i != Items.AIR).toArray(Item[]::new);
            return blocks.length == 0 ? java.util.stream.Stream.empty() : java.util.stream.Stream.of(new Entry(r.id().identifier(),
                    info(Ingredient.of(blocks), r.value().result(), r.value().duration(), Optional.empty())));
        }).toList());

        registration.addRecipes(INFUSER, recipes.byType(ModRecipeTypes.INFUSER.get()).stream().map(r -> new Entry(r.id().identifier(),
                new RecipeInfo(List.of(r.value().ingredient(), new SizedIngredient(Ingredient.of(ModItems.XENIUM.get()), 1)), Optional.of(r.value().result()), r.value().duration(),
                        Optional.empty(), Optional.empty(), false, Optional.empty(), false), r.value().xenium() / (double) XeniumMachineBlockEntity.INFUSER_UNITS)).toList());

        List<Entry> filling = new ArrayList<>();
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (!fluid.isSource(fluid.defaultFluidState())) continue;
            ItemStack full = new ItemStack(ModItems.FLUID_CANISTER.get());
            full.set(ModDataComponents.FLUID.get(), SimpleFluidContent.copyOf(new FluidStack(fluid, CanisterItem.CAPACITY)));
            filling.add(new Entry(Identifier.fromNamespaceAndPath(SFactory.MODID, "package/" + BuiltInRegistries.FLUID.getKey(fluid).toString().replace(':', '/')),
                    info(Ingredient.of(ModItems.FLUID_CANISTER.get()), ItemStackTemplate.fromNonEmptyStack(full), 20,
                            Optional.of(new SizedFluidIngredient(FluidIngredient.of(fluid), CanisterItem.CAPACITY)))));
        }
        registration.addRecipes(PACKAGER, filling);
        registration.addIngredientInfo(ModBlocks.PACKAGER.get(), Component.literal("Put full canisters or buckets in at the back and it empties them into its pipes."));
        registration.addIngredientInfo(ModBlocks.MARKET.get(), Component.literal("Belt parts into the back or sides to sell them. Pick a part and it comes out the front, for more than it costs to make. You can only buy parts you have sold before. Teams share credits."));
        for (var pole : List.of(ModBlocks.POWER_POLE, ModBlocks.POWER_POLE_MK2)) registration.addIngredientInfo(pole.get(), Component.literal("Click it with an empty hand to see the power, production and stopped machines on its line."));
        registration.addIngredientInfo(ModBlocks.POWER_INTERFACE.get(), Component.literal("Put it on a machine or generator from another mod and wire it to a pole, and the Factory Overview shows its power. Machines that take power on every side can be wired directly."));
        registration.addIngredientInfo(ModBlocks.FACTORY_BEACON.get(), Component.literal("Keeps everything on its power line running while powered, also with nobody nearby."));
        registration.addIngredientInfo(ModBlocks.FACTORY_BEACON_MK2.get(), Component.literal("Keeps everything on its power line running while powered, also with nobody nearby. Reaches three times as many chunks as a Mk.1."));
        registration.addIngredientInfo(ModBlocks.MATTER_DUPLICATOR.get(), Component.literal("Put in one item and it copies that for Xenium. Anything the Market has a price for works, and many other materials."));
        registration.addIngredientInfo(ModBlocks.POWER_AUGMENTER.get(), Component.literal("Wire it to a line and the generators there give 20% more. A second one on the same line adds nothing."));
        registration.addIngredientInfo(ModItems.XENIUM.get(), Component.literal("Aliens pay with it for parts that a rocket brings them from a Launch Pad."));
        registration.addIngredientInfo(ModBlocks.CREEPER_REPELLER.get(), Component.literal("Keeps creepers 32 blocks away while powered. Their explosions break no blocks there."));
        registration.addIngredientInfo(ModItems.HARD_DRIVE.get(), Component.literal("Found in crash sites in every dimension; look for the smoke. A Research Bench reads it and lets you pick one of three alternate recipes. Village Engineers sell maps to crash sites."));
        registration.addIngredientInfo(ModItems.POWER_SHARD.get(), Component.literal("Up to 2 go in the slot beside a machine, miner or extractor. Each allows 50% more speed, for more power. Mine them from the glowing ore around umbrite nodes, deep underground."));
    }

    private static RecipeInfo info(Ingredient ingredient, ItemStackTemplate result, int ticks, Optional<SizedFluidIngredient> fluid) {
        return new RecipeInfo(List.of(new SizedIngredient(ingredient, 1)), Optional.of(result), ticks, fluid, Optional.<FluidStackTemplate>empty(), false, Optional.empty(), false);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(ThemedContainerScreen.class, new IGuiContainerHandler<ThemedContainerScreen<?>>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(ThemedContainerScreen<?> screen) { return screen.besidePanel(); }

            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(ThemedContainerScreen<?> screen, double mouseX, double mouseY) {
                if (!(screen instanceof MachineScreen<?> machineScreen)) return List.of();
                return machines.stream().filter(m -> m.menu == screen.getMenu().getType())
                        .map(m -> IGuiClickableArea.createBasic(machineScreen.arrowX(), 36, 28, 13, m.type)).toList();
            }
        });
    }

    /** Ingredients, arrow and results in a row, each with its amount per minute below it. */
    private static class Category extends AbstractRecipeCategory<Entry> {

        private static final int SLOT = 34, TOP = 4, ARROW = 24;

        Category(IRecipeType<Entry> type, Block machine, IGuiHelper gui) {
            super(type, machine.getName(), gui.createDrawableItemLike(machine), 4 * SLOT + ARROW + 8, 36);
        }

        private static int inputs(RecipeInfo info) { return info.ingredients().size() + (info.fluidIngredient().isPresent() ? 1 : 0); }

        private static int x(int slot) { return 10 + slot * SLOT; }

        @Override
        public Identifier getIdentifier(Entry entry) { return entry.id; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Entry entry, IFocusGroup focuses) {
            RecipeInfo info = entry.info;
            int slot = 0;
            for (SizedIngredient ingredient : info.ingredients()) {
                builder.addInputSlot(x(slot++), TOP).setStandardSlotBackground().addItemStacks(
                        ingredient.ingredient().items().map(item -> new ItemStack(item, ingredient.count())).toList());
            }
            if (info.fluidIngredient().isPresent()) {
                SizedFluidIngredient fluid = info.fluidIngredient().get();
                fluid(builder.addInputSlot(x(slot++), TOP), fluid.ingredient().fluids().stream().map(f -> new FluidStack(f, fluid.amount())).toList());
            }
            int x = x(slot) + ARROW;
            if (info.result().isPresent()) {
                builder.addOutputSlot(x, TOP).setStandardSlotBackground().add(info.resultStack());
                x += SLOT;
            }
            if (info.fluidResult().isPresent()) fluid(builder.addOutputSlot(x, TOP), List.of(info.fluidOut()));
        }

        private static void fluid(IRecipeSlotBuilder slot, List<FluidStack> fluids) {
            slot.setStandardSlotBackground().setFluidRenderer(1, false, 16, 16).addIngredients(NeoForgeTypes.FLUID_STACK, fluids);
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, Entry entry, IFocusGroup focuses) {
            RecipeInfo info = entry.info;
            int slot = 0;
            for (SizedIngredient ingredient : info.ingredients()) {
                boolean xenium = entry.xenium > 0 && slot == info.ingredients().size() - 1;
                rate(builder, x(slot++), info.grows() ? "stays" : xenium ? RecipeInfo.number(1200 * entry.xenium / info.ticks(), false) : info.rate(ingredient.count()));
            }
            if (info.fluidIngredient().isPresent()) rate(builder, x(slot++), info.fluidRate(info.fluidIngredient().get().amount()));
            builder.addAnimatedRecipeArrow(Math.max(1, (int) info.ticks())).setPosition(x(slot) - 8, TOP);
            rate(builder, x(slot) - 4, info.name().isPresent() ? "Alt." : !RecipeInfo.perSecond() ? "/min" : info.fluidIngredient().isPresent() || info.fluidResult().isPresent() ? "/s /t" : "/s");
            int x = x(slot) + ARROW;
            if (info.result().isPresent()) {
                rate(builder, x, info.rate(info.resultStack().getCount()));
                x += SLOT;
            }
            if (info.fluidResult().isPresent()) rate(builder, x, info.fluidRate(info.fluidOut().getAmount()));
        }

        @Override
        public void getTooltip(ITooltipBuilder tooltip, Entry entry, IRecipeSlotsView slots, double mouseX, double mouseY) {
            int arrow = x(inputs(entry.info)) - 8;
            if (entry.info.name().isEmpty() || mouseX < arrow || mouseX > arrow + 28) return;
            tooltip.add(entry.info.name().get());
            tooltip.add(Component.literal("Alternate recipe, learned from a Hard Drive at a Research Bench"));
        }

        private static void rate(IRecipeExtrasBuilder builder, int x, String rate) {
            builder.addText(Component.literal(rate), SLOT + 6, 9).setPosition(x - 12, TOP + 22)
                    .setTextAlignment(mezz.jei.api.gui.placement.HorizontalAlignment.CENTER).setColor(0xFF404040);
        }
    }
}
