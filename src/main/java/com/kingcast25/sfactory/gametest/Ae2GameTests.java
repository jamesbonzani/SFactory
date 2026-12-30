package com.kingcast25.sfactory.gametest;

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.parts.IPartItem;
import appeng.api.parts.PartHelper;
import appeng.api.stacks.AEItemKey;
import appeng.blockentity.storage.MEChestBlockEntity;
import com.kingcast25.sfactory.block.entity.DimensionalInterfaceBlockEntity;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.item.BuildingStock;
import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.item.ItemResource;

/** Tests that need AE2. They only run with {@code -Pae2}, and nothing may load this class without it. */
final class Ae2GameTests {

    /** Linking any block of a network, here its energy cell, gives building tools all that the network stores. */
    static void toolsUseAe2Network(GameTestHelper helper) {
        ServerPlayer player = ModGameTests.builder(helper);
        BlockPos chest = new BlockPos(1, 1, 1), cell = new BlockPos(2, 1, 1);
        Item belt = ModItems.CONVEYOR_MK1.get();
        helper.setBlock(chest, block("me_chest"));
        helper.setBlock(cell, block("creative_energy_cell"));
        helper.getBlockEntity(chest, MEChestBlockEntity.class).setCell(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("ae2:item_storage_cell_1k"))));
        helper.startSequence().thenWaitUntil(() -> { // the network takes a few ticks to start
            var host = GridHelper.getNodeHost(helper.getLevel(), helper.absolutePos(chest));
            IGridNode node = null;
            for (Direction side : Direction.values()) if (host != null && node == null) node = host.getGridNode(side);
            helper.assertTrue(node != null && node.isActive(), "the network doesn't start");
            helper.assertTrue(node.getGrid().getStorageService().getInventory()
                    .insert(AEItemKey.of(belt), 10, Actionable.MODULATE, IActionSource.ofPlayer(player)) == 10, "nothing stored");
        }).thenExecute(() -> {
            player.setShiftKeyDown(true);
            ModGameTests.place(helper, player, new ItemStack(ModItems.BUILD_GUN.get()), cell, Direction.UP);
            helper.assertTrue(BuildingStock.count(player, belt) == 10, "the network isn't linked: " + BuildingStock.count(player, belt));
            BuildingStock.take(player, belt, 4);
            helper.assertTrue(BuildingStock.count(player, belt) == 6, "not taken, or counted late: " + BuildingStock.count(player, belt));
            ModGameTests.place(helper, player, player.getMainHandItem(), cell, Direction.UP);
            helper.assertTrue(BuildingStock.count(player, belt) == 0, "clicking it again doesn't unlink it");
        }).thenSucceed();
    }

    /** A Storage Bus on a Dimensional Interface makes the Dimensional Storage part of the network, both ways, and tools count it once. */
    static void ae2UsesDimensionalStorage(GameTestHelper helper) {
        ServerPlayer player = ModGameTests.builder(helper);
        player.setUUID(UUID.randomUUID());
        BlockPos at = new BlockPos(1, 1, 1), cable = at.east(), cell = cable.east();
        Item belt = ModItems.CONVEYOR_MK1.get();
        helper.setBlock(at, ModBlocks.DIMENSIONAL_INTERFACE.get());
        DimensionalInterfaceBlockEntity block = helper.getBlockEntity(at, DimensionalInterfaceBlockEntity.class);
        block.setOwner(player);
        DimensionalStorage.Store store = DimensionalStorage.of(player);
        store.insert(ItemResource.of(belt), 40);
        helper.setBlock(cell, block("creative_energy_cell"));
        PartHelper.setPart(helper.getLevel(), helper.absolutePos(cable), null, player, part("fluix_glass_cable"));
        PartHelper.setPart(helper.getLevel(), helper.absolutePos(cable), Direction.WEST, player, part("storage_bus"));
        helper.onEachTick(() -> block.energyCap.set(100_000));
        helper.startSequence().thenIdle(40).thenWaitUntil(() -> {
            var host = GridHelper.getNodeHost(helper.getLevel(), helper.absolutePos(cable));
            IGridNode node = host == null ? null : host.getGridNode(null);
            helper.assertTrue(node != null && node.isActive(), "the network doesn't start");
            var network = node.getGrid().getStorageService();
            helper.assertTrue(network.getCachedInventory().get(AEItemKey.of(belt)) == 40, "the network shows " + network.getCachedInventory().get(AEItemKey.of(belt)));
            IActionSource source = IActionSource.ofPlayer(player);
            helper.assertTrue(network.getInventory().extract(AEItemKey.of(belt), 10, Actionable.SIMULATE, source) == 10 && store.count(ItemResource.of(belt)) == 40, "asking takes them");
            helper.assertTrue(network.getInventory().extract(AEItemKey.of(belt), 10, Actionable.MODULATE, source) == 10 && store.count(ItemResource.of(belt)) == 30, "nothing taken");
            helper.assertTrue(network.getInventory().insert(AEItemKey.of(Items.APPLE), 5, Actionable.MODULATE, source) == 5 && store.count(ItemResource.of(Items.APPLE)) == 5, "nothing stored");
        }).thenExecute(() -> {
            player.setShiftKeyDown(true);
            ModGameTests.place(helper, player, new ItemStack(ModItems.BUILD_GUN.get()), cell, Direction.UP);
            helper.assertTrue(BuildingStock.count(player, belt) == 30, "not linked: " + BuildingStock.count(player, belt));
            player.getInventory().setItem(5, new ItemStack(ModItems.DIMENSIONAL_BAG.get()));
            helper.assertTrue(BuildingStock.count(player, belt) == 30, "counted twice: " + BuildingStock.count(player, belt));
            BuildingStock.take(player, belt, 12);
            helper.assertTrue(store.count(ItemResource.of(belt)) == 18, "took a wrong number");
        }).thenSucceed();
    }

    private static IPartItem<?> part(String name) { return (IPartItem<?>) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ae2", name)); }

    private static Block block(String name) { return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("ae2", name)); }

    private Ae2GameTests() {}
}
