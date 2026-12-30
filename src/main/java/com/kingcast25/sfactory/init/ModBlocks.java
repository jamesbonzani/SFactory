package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.block.PoweredBookshelfBlock;
import com.kingcast25.sfactory.block.entity.NuclearPowerPlantBlockEntity;
import com.kingcast25.sfactory.block.BreakerBlock;
import com.kingcast25.sfactory.block.PriorityMergerBlock;
import com.kingcast25.sfactory.block.DronePortBlock;
import com.kingcast25.sfactory.block.PipeMeterBlock;
import com.kingcast25.sfactory.block.PowerConnectorBlock;
import com.kingcast25.sfactory.block.DataConnectorBlock;
import com.kingcast25.sfactory.block.DisplayBlock;
import com.kingcast25.sfactory.block.BeltMeterBlock;
import com.kingcast25.sfactory.block.BlockCutterBlock;
import com.kingcast25.sfactory.block.BlenderBlock;
import com.kingcast25.sfactory.block.GreenhouseBlock;
import com.kingcast25.sfactory.block.MarketBlock;
import com.kingcast25.sfactory.block.CatcherBlock;
import com.kingcast25.sfactory.block.CreeperRepellerBlock;
import com.kingcast25.sfactory.block.LauncherBlock;
import com.kingcast25.sfactory.block.FactoryBeaconBlock;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.block.entity.PowerLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.PipeLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.BeltLinkBlockEntity;
import com.kingcast25.sfactory.block.HypertubeGateBlock;
import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.block.PersonalPowerLinkBlock;
import com.kingcast25.sfactory.block.DimensionalInterfaceBlock;
import com.kingcast25.sfactory.block.DimensionalStorageBlock;
import com.kingcast25.sfactory.block.RelicAltarBlock;
import com.kingcast25.sfactory.block.MultiblockTemplates;
import com.kingcast25.sfactory.block.multiblock.GeneratorBlock;
import com.kingcast25.sfactory.block.entity.BiomassBurnerBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerStorageBlockEntity;
import com.kingcast25.sfactory.block.entity.CoalGeneratorBlockEntity;
import com.kingcast25.sfactory.block.entity.FuelGeneratorBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.block.entity.SteamTurbineBlockEntity;
import com.kingcast25.sfactory.block.PackagerBlock;
import com.kingcast25.sfactory.block.PowerAugmenterBlock;
import com.kingcast25.sfactory.block.XeniumMachineBlock;
import com.kingcast25.sfactory.block.ResearchBenchBlock;
import com.kingcast25.sfactory.block.OilExtractorBlock;
import com.kingcast25.sfactory.block.RefineryBlock;
import com.kingcast25.sfactory.block.FluidBufferBlock;
import com.kingcast25.sfactory.block.StorageContainerBlock;
import com.kingcast25.sfactory.block.BulkBinBlock;
import com.kingcast25.sfactory.block.TruckStationBlock;
import com.kingcast25.sfactory.block.ValveBlock;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.AssemblerBlock;
import com.kingcast25.sfactory.block.FilterSplitterBlock;
import com.kingcast25.sfactory.block.FoundryBlock;
import com.kingcast25.sfactory.block.ManufacturerBlock;
import com.kingcast25.sfactory.block.LaunchPadBlock;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.ConstructorBlock;
import com.kingcast25.sfactory.block.FluidExtractorBlock;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.MergerBlock;
import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.PipeBlock;
import com.kingcast25.sfactory.block.PowerInterfaceBlock;
import com.kingcast25.sfactory.block.TransformerBlock;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.PumpBlock;
import com.kingcast25.sfactory.block.ResourceNodeBlock;
import com.kingcast25.sfactory.block.SmelterBlock;
import com.kingcast25.sfactory.block.SolarPanelBlock;
import com.kingcast25.sfactory.block.SplitterBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(SFactory.MODID);

    // -------------------------------------------------------------------------
    // ORE BLOCKS — finite, hand-mineable, drop raw resources with fortune
    // -------------------------------------------------------------------------

    // Aurite — golden rare-earth metal used for aurite wire
    public static final DeferredBlock<Block> AURITE_ORE =
            BLOCKS.registerBlock(
                    "aurite_ore",
                    Block::new,
                    () -> BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
            );

    public static final DeferredBlock<Block> DEEPSLATE_AURITE_ORE =
            BLOCKS.registerBlock("deepslate_aurite_ore",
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

    // Umbrite — mysterious late-game resource
    public static final DeferredBlock<Block> UMBRITE_ORE =
            BLOCKS.registerBlock("umbrite_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 6f)
                            .sound(SoundType.STONE)
            );

    public static final DeferredBlock<Block> DEEPSLATE_UMBRITE_ORE =
            BLOCKS.registerBlock("deepslate_umbrite_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE)
                            .requiresCorrectToolForDrops()
                            .strength(6f, 6f)
                            .sound(SoundType.DEEPSLATE)
            );

    // These lie only around the nodes of their dimension
    public static final DeferredBlock<Block> NETHER_SULFUR_ORE =
            BLOCKS.registerBlock("nether_sulfur_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.NETHER)
                            .requiresCorrectToolForDrops()
                            .strength(3f, 3f)
                            .sound(SoundType.NETHER_ORE)
            );

    public static final DeferredBlock<Block> NETHER_AURITE_ORE =
            BLOCKS.registerBlock("nether_aurite_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.NETHER)
                            .requiresCorrectToolForDrops()
                            .strength(3f, 3f)
                            .sound(SoundType.NETHER_ORE)
            );

    public static final DeferredBlock<Block> END_UMBRITE_ORE =
            BLOCKS.registerBlock("end_umbrite_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.SAND)
                            .requiresCorrectToolForDrops()
                            .strength(3f, 9f)
                            .sound(SoundType.STONE)
            );

    /** Lies only in the deepslate around umbrite nodes. */
    public static final DeferredBlock<Block> POWER_SHARD_ORE =
            BLOCKS.registerBlock("power_shard_ore", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE)
                            .requiresCorrectToolForDrops()
                            .strength(6f, 6f)
                            .sound(SoundType.DEEPSLATE)
                            .lightLevel(s -> 7)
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

    // Aurite resource node
    public static final DeferredBlock<ResourceNodeBlock> AURITE_RESOURCE_NODE =
            BLOCKS.registerBlock("aurite_resource_node", ResourceNodeBlock::new, () ->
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

    // Oil: needs an Oil Extractor instead of a Miner
    public static final DeferredBlock<ResourceNodeBlock> OIL_RESOURCE_NODE =
            BLOCKS.registerBlock("oil_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_BLACK)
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

    // Umbrite resource node — ultra rare
    public static final DeferredBlock<ResourceNodeBlock> UMBRITE_RESOURCE_NODE =
            BLOCKS.registerBlock("umbrite_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .noLootTable()
                            .randomTicks()
            );

    // Uranium resource node — rare, deep in caves, glows
    public static final DeferredBlock<ResourceNodeBlock> URANIUM_RESOURCE_NODE =
            BLOCKS.registerBlock("uranium_resource_node", ResourceNodeBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_LIGHT_GREEN)
                            .requiresCorrectToolForDrops()
                            .strength(50f, 1200f)
                            .sound(SoundType.STONE)
                            .lightLevel(state -> 7)
                            .noLootTable()
                            .randomTicks()
            );

    // -------------------------------------------------------------------------
    // MULTIBLOCK MACHINES
    // -------------------------------------------------------------------------

    public static final DeferredBlock<MachineFrameBlock> MACHINE_FRAME =
            BLOCKS.registerBlock("machine_frame",
                    props -> new MachineFrameBlock(props, MachineTier.BASIC), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
            );

    public static final DeferredBlock<MachineFrameBlock> MACHINE_FRAME_REINFORCED =
            BLOCKS.registerBlock("machine_frame_reinforced",
                    props -> new MachineFrameBlock(props, MachineTier.REINFORCED), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
            );

    public static final DeferredBlock<MachineFrameBlock> MACHINE_FRAME_STEEL =
            BLOCKS.registerBlock("machine_frame_steel",
                    props -> new MachineFrameBlock(props, MachineTier.STEEL), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
            );

    public static final DeferredBlock<MachineFrameBlock> MACHINE_FRAME_ALUMINUM =
            BLOCKS.registerBlock("machine_frame_aluminum",
                    props -> new MachineFrameBlock(props, MachineTier.ALUMINUM), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
            );

    public static Block frameBlockForTier(MachineTier tier) {
        return switch (tier) {
            case BASIC      -> MACHINE_FRAME.get();
            case REINFORCED -> MACHINE_FRAME_REINFORCED.get();
            case STEEL      -> MACHINE_FRAME_STEEL.get();
            case ALUMINUM   -> MACHINE_FRAME_ALUMINUM.get();
        };
    }

    public static final DeferredBlock<SmelterBlock> SMELTER_MK1 =
            BLOCKS.registerBlock("smelter", SmelterBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 10 : 0)
            );

    public static final DeferredBlock<ConstructorBlock> CONSTRUCTOR_MK1 =
            BLOCKS.registerBlock("constructor", ConstructorBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<AssemblerBlock> ASSEMBLER_MK1 =
            BLOCKS.registerBlock("assembler", AssemblerBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<FoundryBlock> FOUNDRY =
            BLOCKS.registerBlock("foundry", FoundryBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 10 : 0)
            );

    public static final DeferredBlock<ManufacturerBlock> MANUFACTURER =
            BLOCKS.registerBlock("manufacturer", ManufacturerBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<RefineryBlock> REFINERY =
            BLOCKS.registerBlock("refinery", RefineryBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 6 : 0)
            );

    public static final DeferredBlock<GreenhouseBlock> GREENHOUSE =
            BLOCKS.registerBlock("greenhouse", GreenhouseBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 6 : 0)
            );

    public static final DeferredBlock<BlockCutterBlock> BLOCK_CUTTER =
            BLOCKS.registerBlock("block_cutter", BlockCutterBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 6 : 0)
            );

    public static final DeferredBlock<BlenderBlock> BLENDER =
            BLOCKS.registerBlock("blender", BlenderBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 6 : 0)
            );

    public static final DeferredBlock<Block> LIMESTONE_BLOCK =
            BLOCKS.registerBlock("limestone_block", Block::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.SAND)
                            .requiresCorrectToolForDrops()
                            .strength(1.5f, 6f)
                            .sound(SoundType.STONE)
            );

    // -------------------------------------------------------------------------
    // MACHINES
    // -------------------------------------------------------------------------

    public static final DeferredBlock<MinerBlock> MINER_MK1 =
            BLOCKS.registerBlock("miner_mk1", props -> new MinerBlock(props, 1, 25), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<MinerBlock> MINER_MK2 =
            BLOCKS.registerBlock("miner_mk2", props -> new MinerBlock(props, 2, 75), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<MinerBlock> MINER_MK3 =
            BLOCKS.registerBlock("miner_mk3", props -> new MinerBlock(props, 4, 225), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(5f, 10f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    // -------------------------------------------------------------------------
    // POWER
    // -------------------------------------------------------------------------

    public static final DeferredBlock<PowerPoleBlock> POWER_POLE =
            BLOCKS.registerBlock("power_pole", props -> new PowerPoleBlock(props, 4, 1_000), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .requiresCorrectToolForDrops()
                            .strength(1f)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
            );

    public static final DeferredBlock<PowerPoleBlock> POWER_POLE_MK2 =
            BLOCKS.registerBlock("power_pole_mk2", props -> new PowerPoleBlock(props, 8, 5_000), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .requiresCorrectToolForDrops()
                            .strength(1f)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
            );

    public static final DeferredBlock<PowerPoleBlock> POWER_POLE_MK3 =
            BLOCKS.registerBlock("power_pole_mk3", props -> new PowerPoleBlock(props, 12, 20_000), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(1f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PowerPoleBlock> TRANSMISSION_TOWER =
            BLOCKS.registerBlock("transmission_tower", props -> new PowerPoleBlock(props, 2, 20_000, PowerPoleBlockEntity.MV_RANGE), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<TransformerBlock> TRANSFORMER =
            BLOCKS.registerBlock("transformer", props -> new TransformerBlock(props, 5, 20_000, PowerPoleBlockEntity.MV_RANGE), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PowerPoleBlock> HV_TRANSMISSION_TOWER =
            BLOCKS.registerBlock("hv_transmission_tower", props -> new PowerPoleBlock(props, 2, PowerPoleBlockEntity.HV_CAPACITY, PowerPoleBlockEntity.HV_RANGE), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<TransformerBlock> HV_TRANSFORMER =
            BLOCKS.registerBlock("hv_transformer", props -> new TransformerBlock(props, 9, PowerPoleBlockEntity.HV_CAPACITY, PowerPoleBlockEntity.HV_RANGE), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<BreakerBlock> BREAKER =
            BLOCKS.registerBlock("breaker", BreakerBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<GeneratorBlock> BIOMASS_BURNER =
            BLOCKS.registerBlock("biomass_burner", props -> new GeneratorBlock(props, MultiblockTemplates.BIOMASS_BURNER, MachineTier.BASIC, BiomassBurnerBlockEntity::new), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f, 8f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 11 : 0)
            );

    public static final DeferredBlock<SolarPanelBlock> SOLAR_PANEL =
            BLOCKS.registerBlock("solar_panel", SolarPanelBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_BLUE)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    // -------------------------------------------------------------------------
    // FLUID
    // -------------------------------------------------------------------------

    public static final DeferredBlock<PipeBlock> PIPE =
            BLOCKS.registerBlock("pipe", props -> new PipeBlock(props, 300), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(1f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PipeBlock> PIPE_MK2 =
            BLOCKS.registerBlock("pipe_mk2", props -> new PipeBlock(props, 600), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(1f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PumpBlock> PUMP =
            BLOCKS.registerBlock("pump", props -> new PumpBlock(props, 600, 20, 20), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(2f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PumpBlock> PUMP_MK2 =
            BLOCKS.registerBlock("pump_mk2", props -> new PumpBlock(props, 600, 50, 40), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(2f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<ValveBlock> VALVE =
            BLOCKS.registerBlock("valve", props -> new ValveBlock(props, 600), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(2f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PipeMeterBlock> PIPE_METER =
            BLOCKS.registerBlock("pipe_meter", props -> new PipeMeterBlock(props, 600), () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<BeltMeterBlock> BELT_METER =
            BLOCKS.registerBlock("belt_meter", BeltMeterBlock::new, () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<StorageContainerBlock> STORAGE_CONTAINER =
            BLOCKS.registerBlock("storage_container", StorageContainerBlock::new, () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<TruckStationBlock> TRUCK_STATION =
            BLOCKS.registerBlock("truck_station", TruckStationBlock::new, () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<BulkBinBlock> BULK_BIN =
            BLOCKS.registerBlock("bulk_bin", BulkBinBlock::new, () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<FluidBufferBlock> FLUID_BUFFER =
            BLOCKS.registerBlock("fluid_buffer", props -> new FluidBufferBlock(props, 400), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(2f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<FluidBufferBlock> LARGE_FLUID_BUFFER =
            BLOCKS.registerBlock("large_fluid_buffer", props -> new FluidBufferBlock(props, 2_400), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<FluidExtractorBlock> FLUID_EXTRACTOR =
            BLOCKS.registerBlock("fluid_extractor", props -> new FluidExtractorBlock(props, 100, 100), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<FluidExtractorBlock> FLUID_EXTRACTOR_MK2 =
            BLOCKS.registerBlock("fluid_extractor_mk2", props -> new FluidExtractorBlock(props, 400, 500), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PackagerBlock> PACKAGER =
            BLOCKS.registerBlock("packager", PackagerBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<FactoryBeaconBlock> FACTORY_BEACON =
            BLOCKS.registerBlock("factory_beacon", props -> new FactoryBeaconBlock(props, 1), () ->
                    BlockBehaviour.Properties.of()
                            .lightLevel(state -> state.getValue(Running.LIT) ? 12 : 0)
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<FactoryBeaconBlock> FACTORY_BEACON_MK2 =
            BLOCKS.registerBlock("factory_beacon_mk2", props -> new FactoryBeaconBlock(props, 3), () ->
                    BlockBehaviour.Properties.of()
                            .lightLevel(state -> state.getValue(Running.LIT) ? 12 : 0)
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<XeniumMachineBlock> XENIUM_INFUSER =
            BLOCKS.registerBlock("xenium_infuser", props -> new XeniumMachineBlock(props, false), () ->
                    BlockBehaviour.Properties.of()
                            .lightLevel(state -> state.getValue(Running.LIT) ? 10 : 0)
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<XeniumMachineBlock> MATTER_DUPLICATOR =
            BLOCKS.registerBlock("matter_duplicator", props -> new XeniumMachineBlock(props, true), () ->
                    BlockBehaviour.Properties.of()
                            .lightLevel(state -> state.getValue(Running.LIT) ? 10 : 0)
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PowerAugmenterBlock> POWER_AUGMENTER =
            BLOCKS.registerBlock("power_augmenter", props -> new PowerAugmenterBlock(props), () ->
                    BlockBehaviour.Properties.of()
                            .lightLevel(state -> state.getValue(Running.LIT) ? 10 : 0)
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<LauncherBlock> LAUNCHER =
            BLOCKS.registerBlock("launcher", props -> new LauncherBlock(props, 256, 60, false), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<LauncherBlock> LAUNCHER_MK2 =
            BLOCKS.registerBlock("launcher_mk2", props -> new LauncherBlock(props, 1024, 150, true), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<CatcherBlock> CATCHER =
            BLOCKS.registerBlock("catcher", CatcherBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<CreeperRepellerBlock> CREEPER_REPELLER =
            BLOCKS.registerBlock("creeper_repeller", CreeperRepellerBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .lightLevel(state -> state.getValue(Running.LIT) ? 8 : 0)
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PoweredBookshelfBlock> POWERED_BOOKSHELF =
            BLOCKS.registerBlock("powered_bookshelf", PoweredBookshelfBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f)
                            .lightLevel(s -> s.getValue(Running.LIT) ? 7 : 0)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<MarketBlock> MARKET =
            BLOCKS.registerBlock("market", MarketBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<ResearchBenchBlock> RESEARCH_BENCH =
            BLOCKS.registerBlock("research_bench", ResearchBenchBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<OilExtractorBlock> OIL_EXTRACTOR =
            BLOCKS.registerBlock("oil_extractor", OilExtractorBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<GeneratorBlock> FUEL_GENERATOR =
            BLOCKS.registerBlock("fuel_generator", props -> new GeneratorBlock(props, MultiblockTemplates.FUEL_GENERATOR, MachineTier.STEEL, FuelGeneratorBlockEntity::new), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 10 : 0)
            );

    public static final DeferredBlock<GeneratorBlock> NUCLEAR_POWER_PLANT =
            BLOCKS.registerBlock("nuclear_power_plant", props -> new GeneratorBlock(props, MultiblockTemplates.NUCLEAR_POWER_PLANT, MachineTier.ALUMINUM, NuclearPowerPlantBlockEntity::new), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 10 : 0)
            );

    public static final DeferredBlock<GeneratorBlock> STEAM_TURBINE =
            BLOCKS.registerBlock("steam_turbine", props -> new GeneratorBlock(props, MultiblockTemplates.STEAM_TURBINE, MachineTier.ALUMINUM, SteamTurbineBlockEntity::new), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<LaunchPadBlock> LAUNCH_PAD =
            BLOCKS.registerBlock("launch_pad", LaunchPadBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 15 : 0)
            );

    public static final DeferredBlock<GeneratorBlock> COAL_GENERATOR =
            BLOCKS.registerBlock("coal_generator", props -> new GeneratorBlock(props, MultiblockTemplates.COAL_GENERATOR, MachineTier.REINFORCED, CoalGeneratorBlockEntity::new), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 13 : 0)
            );

    public static final DeferredBlock<GeneratorBlock> POWER_STORAGE =
            BLOCKS.registerBlock("power_storage", props -> new GeneratorBlock(props, MultiblockTemplates.POWER_STORAGE, MachineTier.REINFORCED, PowerStorageBlockEntity::new), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(Running.LIT) ? 7 : 0)
            );

    // -------------------------------------------------------------------------
    // CONVEYORS
    // -------------------------------------------------------------------------

    public static final DeferredBlock<SplitterBlock> SPLITTER =
            BLOCKS.registerBlock("splitter", SplitterBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<FilterSplitterBlock> FILTER_SPLITTER =
            BLOCKS.registerBlock("filter_splitter", FilterSplitterBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<MergerBlock> MERGER =
            BLOCKS.registerBlock("merger", MergerBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PriorityMergerBlock> PRIORITY_MERGER =
            BLOCKS.registerBlock("priority_merger", PriorityMergerBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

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

    public static final DeferredBlock<ConveyorBlock> CONVEYOR_MK3 =
            BLOCKS.registerBlock("conveyor_mk3",
                    props -> new ConveyorBlock(props, ConveyorBlock.Tier.MK3), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<ConveyorBlock> CONVEYOR_MK4 =
            BLOCKS.registerBlock("conveyor_mk4",
                    props -> new ConveyorBlock(props, ConveyorBlock.Tier.MK4), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<ConveyorBlock> CONVEYOR_MK5 =
            BLOCKS.registerBlock("conveyor_mk5",
                    props -> new ConveyorBlock(props, ConveyorBlock.Tier.MK5), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<LiftBlock> CONVEYOR_LIFT =
            BLOCKS.registerBlock("conveyor_lift", LiftBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<DimensionalStorageBlock> DIMENSIONAL_STORAGE =
            BLOCKS.registerBlock("dimensional_storage", p -> new DimensionalStorageBlock(p, 120, 100), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<DimensionalInterfaceBlock> DIMENSIONAL_INTERFACE =
            BLOCKS.registerBlock("dimensional_interface", DimensionalInterfaceBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    /** Too tough for explosions, so that no creeper takes the relic. */
    public static final DeferredBlock<RelicAltarBlock> RELIC_ALTAR =
            BLOCKS.registerBlock("relic_altar", RelicAltarBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE)
                            .strength(5f, 1200f)
                            .sound(SoundType.DEEPSLATE_BRICKS)
                            .lightLevel(state -> state.getValue(RelicAltarBlock.RELIC) ? 10 : 0)
                            .noOcclusion()
            );

    public static final DeferredBlock<DimensionalStorageBlock> DIMENSIONAL_STORAGE_MK2 =
            BLOCKS.registerBlock("dimensional_storage_mk2", p -> new DimensionalStorageBlock(p, 480, 250), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<DimensionalStorageBlock> DIMENSIONAL_STORAGE_MK3 =
            BLOCKS.registerBlock("dimensional_storage_mk3", p -> new DimensionalStorageBlock(p, 1200, 500), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<DronePortBlock> DRONE_PORT =
            BLOCKS.registerBlock("drone_port", DronePortBlock::new, () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<LinkBlock> BELT_LINK =
            BLOCKS.registerBlock("belt_link", props -> new LinkBlock(props, BeltLinkBlockEntity::new), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<LinkBlock> PIPE_LINK =
            BLOCKS.registerBlock("pipe_link", props -> new LinkBlock(props, PipeLinkBlockEntity::new), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PowerConnectorBlock> POWER_CONNECTOR =
            BLOCKS.registerBlock("power_connector", props -> new PowerConnectorBlock(props, 4, 1_000, false), () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<PowerConnectorBlock> POWER_CONNECTOR_MK2 =
            BLOCKS.registerBlock("power_connector_mk2", props -> new PowerConnectorBlock(props, 8, 5_000, false), () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<PowerConnectorBlock> POWER_CONNECTOR_MK3 =
            BLOCKS.registerBlock("power_connector_mk3", props -> new PowerConnectorBlock(props, 12, 20_000, false), () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<PowerConnectorBlock> POWER_PASS_THROUGH =
            BLOCKS.registerBlock("power_pass_through", props -> new PowerConnectorBlock(props, 4, 1_000, true), () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<PowerConnectorBlock> POWER_PASS_THROUGH_MK2 =
            BLOCKS.registerBlock("power_pass_through_mk2", props -> new PowerConnectorBlock(props, 8, 5_000, true), () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<PowerConnectorBlock> POWER_PASS_THROUGH_MK3 =
            BLOCKS.registerBlock("power_pass_through_mk3", props -> new PowerConnectorBlock(props, 12, 20_000, true), () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<DataConnectorBlock> DATA_CONNECTOR =
            BLOCKS.registerBlock("data_connector", props -> new DataConnectorBlock(props, false), () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<DataConnectorBlock> DATA_PASS_THROUGH =
            BLOCKS.registerBlock("data_pass_through", props -> new DataConnectorBlock(props, true), () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<DisplayBlock> DISPLAY =
            BLOCKS.registerBlock("display", DisplayBlock::new, () ->
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1f).sound(SoundType.METAL).noOcclusion().lightLevel(state -> 4));

    public static final DeferredBlock<PowerInterfaceBlock> POWER_INTERFACE =
            BLOCKS.registerBlock("power_interface", PowerInterfaceBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(1f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<PersonalPowerLinkBlock> PERSONAL_POWER_LINK =
            BLOCKS.registerBlock("personal_power_link", PersonalPowerLinkBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<LinkBlock> POWER_LINK =
            BLOCKS.registerBlock("power_link", props -> new LinkBlock(props, PowerLinkBlockEntity::new), () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<HypertubeGateBlock> HYPERTUBE_GATE =
            BLOCKS.registerBlock("hypertube_gate", HypertubeGateBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    /** The belt of a tier, 0 for Mk.1. */
    public static ConveyorBlock conveyor(int tier) {
        return List.of(CONVEYOR_MK1, CONVEYOR_MK2, CONVEYOR_MK3, CONVEYOR_MK4, CONVEYOR_MK5).get(tier).get();
    }
}
