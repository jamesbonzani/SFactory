package com.kingcast25.satisfactorycraft.init;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.block.ConveyorBlock;
import com.kingcast25.satisfactorycraft.block.MinerBlock;
import com.kingcast25.satisfactorycraft.block.ResourceNodeBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(SatisfactoryCraft.MODID);

    // -------------------------------------------------------------------------
    // ORE BLOCKS — finite, hand-mineable, drop raw resources with fortune
    // -------------------------------------------------------------------------

    // Caterium — golden rare-earth metal used for Quickwire
    public static final DeferredBlock<Block> CATERIUM_ORE =
            BLOCKS.registerBlock(
                    "caterium_ore",
                    Block::new,
                    () -> BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
            );

    public static final DeferredBlock<Block> DEEPSLATE_CATERIUM_ORE =
            BLOCKS.registerBlock("deepslate_caterium_ore",
                    Block::new,
                            () -> BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE)
                            .requiresCorrectToolForDrops()
                            .strength(4.5f, 3f)
                            .sound(SoundType.DEEPSLATE)
            );

    // Bauxite — aluminum ore, processed into Alumina Solution then Aluminum Ingots
    public static final DeferredBlock<Block> BAUXITE_ORE =
            BLOCKS.registerBlock("bauxite_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.TERRACOTTA_RED)
                            .requiresCorrectToolForDrops()
                            .strength(3f, 3f)
                            .sound(SoundType.STONE)
            );

    public static final DeferredBlock<Block> DEEPSLATE_BAUXITE_ORE =
            BLOCKS.registerBlock("deepslate_bauxite_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE)
                            .requiresCorrectToolForDrops()
                            .strength(4.5f, 3f)
                            .sound(SoundType.DEEPSLATE)
            );

    // Raw Quartz — used for Silica, Crystal Oscillators, and Quartz Crystal
    public static final DeferredBlock<Block> RAW_QUARTZ_ORE =
            BLOCKS.registerBlock("raw_quartz_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ)
                            .requiresCorrectToolForDrops()
                            .strength(3f, 3f)
                            .sound(SoundType.STONE)
            );

    public static final DeferredBlock<Block> DEEPSLATE_RAW_QUARTZ_ORE =
            BLOCKS.registerBlock("deepslate_raw_quartz_ore", Block::new, () ->
                     BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE)
                            .requiresCorrectToolForDrops()
                            .strength(4.5f, 3f)
                            .sound(SoundType.DEEPSLATE)
            );

    // Sulfur — explosive crafting ingredient
    public static final DeferredBlock<Block> SULFUR_ORE =
            BLOCKS.registerBlock("sulfur_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_YELLOW)
                            .requiresCorrectToolForDrops()
                            .strength(3f, 3f)
                            .sound(SoundType.STONE)
            );

    public static final DeferredBlock<Block> DEEPSLATE_SULFUR_ORE =
            BLOCKS.registerBlock("deepslate_sulfur_ore", Block::new, () ->
                     BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE)
                            .requiresCorrectToolForDrops()
                            .strength(4.5f, 3f)
                            .sound(SoundType.DEEPSLATE)
            );

    // SAM (Strange Alien Metal) — mysterious late-game resource
    public static final DeferredBlock<Block> SAM_ORE =
            BLOCKS.registerBlock("sam_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 6f)
                            .sound(SoundType.STONE)
            );

    public static final DeferredBlock<Block> DEEPSLATE_SAM_ORE =
            BLOCKS.registerBlock("deepslate_sam_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE)
                            .requiresCorrectToolForDrops()
                            .strength(6f, 6f)
                            .sound(SoundType.DEEPSLATE)
            );

    // -------------------------------------------------------------------------
    // RESOURCE NODES — infinite, machine-only, purity blockstate
    // Dropping nothing (noLootTable). Require a Miner to extract resources.
    // -------------------------------------------------------------------------

    // Iron resource node (produces Iron Ore / Raw Iron)
    public static final DeferredBlock<ResourceNodeBlock> IRON_RESOURCE_NODE =
            BLOCKS.registerBlock("iron_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.RAW_IRON)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
            );

    // Copper resource node (produces Raw Copper)
    public static final DeferredBlock<ResourceNodeBlock> COPPER_RESOURCE_NODE =
            BLOCKS.registerBlock("copper_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_ORANGE)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
            );

    // Limestone resource node (produces Limestone for Concrete)
    public static final DeferredBlock<ResourceNodeBlock> LIMESTONE_RESOURCE_NODE =
            BLOCKS.registerBlock("limestone_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.SAND)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
            );

    // Coal resource node (produces Coal)
    public static final DeferredBlock<ResourceNodeBlock> COAL_RESOURCE_NODE =
            BLOCKS.registerBlock("coal_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_BLACK)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
            );

    // Caterium resource node
    public static final DeferredBlock<ResourceNodeBlock> CATERIUM_RESOURCE_NODE =
            BLOCKS.registerBlock("caterium_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.GOLD)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
            );

    // Bauxite resource node
    public static final DeferredBlock<ResourceNodeBlock> BAUXITE_RESOURCE_NODE =
            BLOCKS.registerBlock("bauxite_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.TERRACOTTA_RED)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
            );

    // Raw Quartz resource node
    public static final DeferredBlock<ResourceNodeBlock> RAW_QUARTZ_RESOURCE_NODE =
            BLOCKS.registerBlock("raw_quartz_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
            );

    // Sulfur resource node
    public static final DeferredBlock<ResourceNodeBlock> SULFUR_RESOURCE_NODE =
            BLOCKS.registerBlock("sulfur_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_YELLOW)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
            );

    // SAM resource node — ultra rare
    public static final DeferredBlock<ResourceNodeBlock> SAM_RESOURCE_NODE =
            BLOCKS.registerBlock("sam_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
            );

    // -------------------------------------------------------------------------
    // MACHINES
    // -------------------------------------------------------------------------

    public static final DeferredBlock<MinerBlock> MINER_MK1 =
            BLOCKS.registerBlock("miner_mk1", MinerBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
            );

    // -------------------------------------------------------------------------
    // CONVEYORS
    // -------------------------------------------------------------------------

    public static final DeferredBlock<ConveyorBlock> CONVEYOR_MK1 =
            BLOCKS.registerBlock("conveyor_mk1",
                    props -> new ConveyorBlock(props, ConveyorBlock.Tier.MK1), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<ConveyorBlock> CONVEYOR_MK2 =
            BLOCKS.registerBlock("conveyor_mk2",
                    props -> new ConveyorBlock(props, ConveyorBlock.Tier.MK2), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );
}
