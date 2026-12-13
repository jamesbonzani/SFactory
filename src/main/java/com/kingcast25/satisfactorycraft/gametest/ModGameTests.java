package com.kingcast25.satisfactorycraft.gametest;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.block.ConveyorBlock;
import com.kingcast25.satisfactorycraft.block.MachineTier;
import com.kingcast25.satisfactorycraft.block.MinerBlock;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplate;
import com.kingcast25.satisfactorycraft.block.PowerPoleBlock;
import com.kingcast25.satisfactorycraft.block.ResourceNodeBlock;
import com.kingcast25.satisfactorycraft.block.SplitterBlock;
import com.kingcast25.satisfactorycraft.block.entity.BiomassBurnerBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.ConstructorBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.MinerBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.SmelterBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.Transfer;
import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.satisfactorycraft.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.satisfactorycraft.init.ModBlocks;
import com.kingcast25.satisfactorycraft.init.ModItems;
import com.kingcast25.satisfactorycraft.screen.ConstructorMenu;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;

/** In-game tests. Run with: ./gradlew runGameTestServer */
public class ModGameTests {

    private static final Identifier IRON_PLATE_RECIPE =
            Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "construct_iron_plate");

    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, SatisfactoryCraft.MODID);

    static {
        FUNCTIONS.register("smelter_smelts_iron", () -> ModGameTests::smelterSmeltsIron);
        FUNCTIONS.register("burner_makes_power", () -> ModGameTests::burnerMakesPower);
        FUNCTIONS.register("miner_mines_node", () -> ModGameTests::minerMinesNode);
        FUNCTIONS.register("iron_plate_line", () -> ModGameTests::ironPlateLine);
        FUNCTIONS.register("constructor_filters_and_saves", () -> ModGameTests::constructorFiltersAndSaves);
        FUNCTIONS.register("constructor_menu_and_recipe_change", () -> ModGameTests::constructorMenuAndRecipeChange);
        FUNCTIONS.register("steel_smelter_is_faster", () -> ModGameTests::steelSmelterIsFaster);
        FUNCTIONS.register("broken_burner_drops_fuel", () -> ModGameTests::brokenBurnerDropsFuel);
        FUNCTIONS.register("blocks_drop_themselves", () -> ModGameTests::blocksDropThemselves);
    }

    public static void register(IEventBus modBus) {
        FUNCTIONS.register(modBus);
        modBus.addListener(ModGameTests::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(
                Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "default"));
        for (DeferredHolder<Consumer<GameTestHelper>, ? extends Consumer<GameTestHelper>> fn : FUNCTIONS.getEntries()) {
            event.registerTest(fn.getId(), new FunctionGameTestInstance(fn.getKey(), new TestData<>(
                    env, Level.OVERWORLD, Identifier.withDefaultNamespace("empty"),
                    1200, 0, true, Rotation.NONE, false, 1, 1, false, 16)));
        }
    }

    /** Places frames and controller the way the Build Gun does, then forms the machine. Faces north. */
    private static <T extends AbstractMultiblockControllerBE> T build(
            GameTestHelper helper, AbstractMultiblockControllerBlock block, MachineTier tier, BlockPos controller, Class<T> type) {
        for (MultiblockTemplate.WorldEntry entry : block.getTemplate().getWorldEntries(controller, Direction.NORTH)) {
            helper.setBlock(entry.pos(), entry.role() == MultiblockTemplate.BlockRole.CONTROLLER
                    ? block : ModBlocks.frameBlockForTier(tier));
        }
        T machine = helper.getBlockEntity(controller, type);
        helper.assertTrue(block.tryForm(helper.getLevel(), helper.absolutePos(controller), Direction.NORTH, machine),
                "machine did not form");
        return machine;
    }

    private static void smelterSmeltsIron(GameTestHelper helper) {
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC,
                new BlockPos(0, 1, 0), SmelterBlockEntity.class);
        smelter.inventory.setItem(0, new ItemStack(Items.RAW_IRON));
        smelter.energyCap.set(2000);
        helper.succeedWhen(() -> helper.assertTrue(
                smelter.inventory.getItem(1).is(Items.IRON_INGOT), "no iron ingot yet"));
    }

    /** Node → miner → smelter → constructor → splitter → two chests, joined by belts running east. */
    private static void ironPlateLine(GameTestHelper helper) {
        int y = 2, z = 1;
        helper.setBlock(new BlockPos(-3, y - 1, z), ModBlocks.IRON_RESOURCE_NODE.get());
        helper.setBlock(new BlockPos(-3, y, z), ModBlocks.MINER_MK1.get().defaultBlockState()
                .setValue(MinerBlock.FACING, Direction.EAST));
        belt(helper, new BlockPos(-2, y, z), Direction.EAST);
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC,
                new BlockPos(0, y - 1, 0), SmelterBlockEntity.class);
        belt(helper, new BlockPos(2, y, z), Direction.EAST);
        ConstructorBlockEntity constructor = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC,
                new BlockPos(4, y, 0), ConstructorBlockEntity.class);
        constructor.selectRecipe(IRON_PLATE_RECIPE);
        belt(helper, new BlockPos(6, y, z), Direction.EAST);
        helper.setBlock(new BlockPos(7, y, z), ModBlocks.SPLITTER.get().defaultBlockState()
                .setValue(SplitterBlock.FACING, Direction.EAST));
        belt(helper, new BlockPos(7, y, z - 1), Direction.NORTH);
        belt(helper, new BlockPos(7, y, z + 1), Direction.SOUTH);
        BlockPos chestA = new BlockPos(7, y, z - 2), chestB = new BlockPos(7, y, z + 2);
        helper.setBlock(chestA, Blocks.CHEST);
        helper.setBlock(chestB, Blocks.CHEST);

        MinerBlockEntity miner = helper.getBlockEntity(new BlockPos(-3, y, z), MinerBlockEntity.class);
        helper.onEachTick(() -> {
            miner.energyCap.set(2000);
            smelter.energyCap.set(2000);
            constructor.energyCap.set(2000);
        });
        // The recipe makes 2 plates per ingot, so both chests fill only if the full amount comes out.
        helper.succeedWhen(() -> {
            helper.assertContainerContains(chestA, ModItems.IRON_PLATE.get());
            helper.assertContainerContains(chestB, ModItems.IRON_PLATE.get());
        });
    }

    private static void belt(GameTestHelper helper, BlockPos pos, Direction facing) {
        helper.setBlock(pos, ModBlocks.CONVEYOR_MK1.get().defaultBlockState().setValue(ConveyorBlock.FACING, facing));
    }

    private static void constructorFiltersAndSaves(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        ConstructorBlockEntity constructor = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC,
                pos, ConstructorBlockEntity.class);
        constructor.selectRecipe(IRON_PLATE_RECIPE);
        helper.assertTrue(constructor.inventory.canPlaceItem(0, new ItemStack(Items.IRON_INGOT)), "refused its ingredient");

        BlockPos port = helper.absolutePos(pos.offset(-1, 0, 1));
        helper.assertFalse(Transfer.pushItem(helper.getLevel(), port, Direction.EAST, new ItemStack(Items.COBBLESTONE)),
                "input port took an item the recipe can't use");
        helper.assertTrue(Transfer.pushItem(helper.getLevel(), port, Direction.EAST, new ItemStack(Items.IRON_INGOT)),
                "input port refused the ingredient");

        var registries = helper.getLevel().registryAccess();
        ConstructorBlockEntity reloaded = new ConstructorBlockEntity(constructor.getBlockPos(), constructor.getBlockState());
        reloaded.setLevel(helper.getLevel());
        reloaded.loadWithComponents(TagValueInput.create(
                ProblemReporter.DISCARDING, registries, constructor.saveWithoutMetadata(registries)));
        helper.assertTrue(reloaded.inventory.canPlaceItem(0, new ItemStack(Items.IRON_INGOT))
                && !reloaded.inventory.canPlaceItem(0, new ItemStack(ModItems.WIRE.get())), "recipe was not saved");
        helper.assertTrue(reloaded.inventory.getItem(0).is(Items.IRON_INGOT), "contents were not saved");
        helper.succeed();
    }

    private static void constructorMenuAndRecipeChange(GameTestHelper helper) {
        ConstructorBlockEntity constructor = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC,
                new BlockPos(0, 1, 0), ConstructorBlockEntity.class);
        constructor.selectRecipe(IRON_PLATE_RECIPE);
        constructor.inventory.setItem(0, new ItemStack(Items.IRON_INGOT, 3));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), helper.getLevel().registryAccess(), ConnectionType.NEOFORGE);
        constructor.writeMenuData(buf);
        ConstructorMenu menu = new ConstructorMenu(0, player.getInventory(), buf);
        helper.assertTrue(buf.readableBytes() == 0 && menu.blockPos.equals(constructor.getBlockPos()), "menu data mismatch");
        helper.assertTrue(menu.recipeResults.get(constructor.containerData.get(2)).is(ModItems.IRON_PLATE.get()),
                "the menu shows a different recipe from the one selected");

        // Step until the recipe no longer uses iron ingots: the ingots must come back to the player.
        for (int i = 0; i < menu.recipeResults.size() && !constructor.inventory.getItem(0).isEmpty(); i++) {
            constructor.cycleRecipe(1, player);
        }
        helper.assertTrue(constructor.inventory.getItem(0).isEmpty()
                && player.getInventory().countItem(Items.IRON_INGOT) == 3, "ingredients were not returned");
        helper.succeed();
    }

    private static void steelSmelterIsFaster(GameTestHelper helper) {
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.STEEL,
                new BlockPos(0, 1, 0), SmelterBlockEntity.class);
        smelter.inventory.setItem(0, new ItemStack(Items.RAW_IRON));
        helper.onEachTick(() -> smelter.energyCap.set(2000));
        helper.assertTrue(smelter.getDisplayName().getString().contains("Steel"), "tier missing from the screen title");
        // 200 ticks at basic tier, 66 at steel (3x)
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(smelter.inventory.getItem(1).is(Items.IRON_INGOT), "steel tier is not faster");
            helper.succeed();
        });
    }

    private static void brokenBurnerDropsFuel(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, ModBlocks.BIOMASS_BURNER.get());
        BiomassBurnerBlockEntity burner = helper.getBlockEntity(pos, BiomassBurnerBlockEntity.class);
        burner.inventory.setItem(0, new ItemStack(Items.COAL, 5));
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityPresent(Items.COAL, pos, 2);
        helper.assertItemEntityPresent(ModItems.BIOMASS_BURNER.get(), pos, 2);
        helper.succeed();
    }

    /** Every block except resource nodes (permanent) and power poles (dropped by code) has a working loot table. */
    private static void blocksDropThemselves(GameTestHelper helper) {
        ItemStack pickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
        for (var holder : ModBlocks.BLOCKS.getEntries()) {
            Block block = holder.get();
            if (block instanceof ResourceNodeBlock || block instanceof PowerPoleBlock) continue;
            helper.assertTrue(pickaxe.isCorrectToolForDrops(block.defaultBlockState()), holder.getId() + " can't be mined");
            helper.assertTrue(!Block.getDrops(block.defaultBlockState(), helper.getLevel(), helper.absolutePos(BlockPos.ZERO),
                    null, null, pickaxe).isEmpty(), holder.getId() + " drops nothing");
        }
        helper.succeed();
    }

    private static void burnerMakesPower(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, ModBlocks.BIOMASS_BURNER.get());
        BiomassBurnerBlockEntity burner = helper.getBlockEntity(pos, BiomassBurnerBlockEntity.class);
        burner.inventory.setItem(0, new ItemStack(Items.OAK_PLANKS));
        // Planks burn for 300 ticks, so this also checks the fuel value is the vanilla one.
        helper.succeedWhen(() -> helper.assertTrue(
                burner.energyCap.getAmountAsInt() == 300 * BiomassBurnerBlockEntity.FE_PER_TICK, "burn not finished"));
    }

    private static void minerMinesNode(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 2, 0);
        helper.setBlock(pos.below(), ModBlocks.IRON_RESOURCE_NODE.get());
        helper.setBlock(pos, ModBlocks.MINER_MK1.get());
        MinerBlockEntity miner = helper.getBlockEntity(pos, MinerBlockEntity.class);
        miner.energyCap.set(2000);
        helper.succeedWhen(() -> helper.assertTrue(
                miner.inventory.getItem(0).is(Items.RAW_IRON), "no raw iron yet"));
    }
}
