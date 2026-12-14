package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.block.PackagerBlock;
import com.kingcast25.sfactory.block.FuelGeneratorBlock;
import com.kingcast25.sfactory.block.OilExtractorBlock;
import com.kingcast25.sfactory.block.RefineryBlock;
import com.kingcast25.sfactory.block.FluidBufferBlock;
import com.kingcast25.sfactory.block.ValveBlock;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.AssemblerBlock;
import com.kingcast25.sfactory.block.FilterSplitterBlock;
import com.kingcast25.sfactory.block.FoundryBlock;
import com.kingcast25.sfactory.block.ManufacturerBlock;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.block.BiomassBurnerBlock;
import com.kingcast25.sfactory.block.CoalGeneratorBlock;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.ConstructorBlock;
import com.kingcast25.sfactory.block.FluidExtractorBlock;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.MergerBlock;
import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.PipeBlock;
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
            BLOCKS.registerBlock("power_pole", PowerPoleBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .requiresCorrectToolForDrops()
                            .strength(1f)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
            );

    public static final DeferredBlock<BiomassBurnerBlock> BIOMASS_BURNER =
            BLOCKS.registerBlock("biomass_burner", BiomassBurnerBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f, 8f)
                            .sound(SoundType.METAL)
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
            BLOCKS.registerBlock("fluid_extractor", FluidExtractorBlock::new, () ->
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

    public static final DeferredBlock<OilExtractorBlock> OIL_EXTRACTOR =
            BLOCKS.registerBlock("oil_extractor", OilExtractorBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    public static final DeferredBlock<FuelGeneratorBlock> FUEL_GENERATOR =
            BLOCKS.registerBlock("fuel_generator", FuelGeneratorBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(FuelGeneratorBlock.LIT) ? 10 : 0)
            );

    public static final DeferredBlock<CoalGeneratorBlock> COAL_GENERATOR =
            BLOCKS.registerBlock("coal_generator", CoalGeneratorBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(s -> s.getValue(CoalGeneratorBlock.LIT) ? 13 : 0)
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

    public static final DeferredBlock<LiftBlock> CONVEYOR_LIFT =
            BLOCKS.registerBlock("conveyor_lift", LiftBlock::new, () ->
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(2f, 6f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            );

    /** The belt of a tier, 0 for Mk.1. */
    public static ConveyorBlock conveyor(int tier) {
        return List.of(CONVEYOR_MK1, CONVEYOR_MK2, CONVEYOR_MK3).get(tier).get();
    }
}
