package com.kingcast25.satisfactorycraft.gametest;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplate;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplates;
import com.kingcast25.satisfactorycraft.block.entity.BiomassBurnerBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.MinerBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.SmelterBlockEntity;
import com.kingcast25.satisfactorycraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;

/** In-game tests. Run with: ./gradlew runGameTestServer */
public class ModGameTests {

    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, SatisfactoryCraft.MODID);

    static {
        FUNCTIONS.register("smelter_smelts_iron", () -> ModGameTests::smelterSmeltsIron);
        FUNCTIONS.register("burner_makes_power", () -> ModGameTests::burnerMakesPower);
        FUNCTIONS.register("miner_mines_node", () -> ModGameTests::minerMinesNode);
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
                    400, 0, true, Rotation.NONE, false, 1, 1, false, 8)));
        }
    }

    private static void smelterSmeltsIron(GameTestHelper helper) {
        BlockPos controller = new BlockPos(0, 1, 0);
        for (MultiblockTemplate.WorldEntry entry : MultiblockTemplates.SMELTER.getWorldEntries(controller, Direction.NORTH)) {
            helper.setBlock(entry.pos(), entry.role() == MultiblockTemplate.BlockRole.CONTROLLER
                    ? ModBlocks.SMELTER_MK1.get() : ModBlocks.MACHINE_FRAME.get());
        }
        SmelterBlockEntity smelter = helper.getBlockEntity(controller, SmelterBlockEntity.class);
        helper.assertTrue(ModBlocks.SMELTER_MK1.get().tryForm(
                helper.getLevel(), helper.absolutePos(controller), Direction.NORTH, smelter), "smelter did not form");
        smelter.inventory.setItem(0, new ItemStack(Items.RAW_IRON));
        smelter.energyCap.set(2000);
        helper.succeedWhen(() -> helper.assertTrue(
                smelter.inventory.getItem(1).is(Items.IRON_INGOT), "no iron ingot yet"));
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
