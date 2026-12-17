package com.kingcast25.sfactory.gametest;

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.blockentity.storage.MEChestBlockEntity;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.item.BuildingStock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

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

    private static Block block(String name) { return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("ae2", name)); }

    private Ae2GameTests() {}
}
