package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.block.entity.PoweredBookshelfBlockEntity;
import com.kingcast25.sfactory.block.entity.NuclearPowerPlantBlockEntity;
import com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity;
import com.kingcast25.sfactory.block.entity.BreakerBlockEntity;
import com.kingcast25.sfactory.block.entity.DronePortBlockEntity;
import com.kingcast25.sfactory.block.entity.BlockCutterBlockEntity;
import com.kingcast25.sfactory.block.entity.BulkBinBlockEntity;
import com.kingcast25.sfactory.block.entity.TruckStationBlockEntity;
import com.kingcast25.sfactory.block.entity.SlidingDoorBlockEntity;
import com.kingcast25.sfactory.block.entity.StorageContainerBlockEntity;
import com.kingcast25.sfactory.block.entity.BlenderBlockEntity;
import com.kingcast25.sfactory.block.entity.GreenhouseBlockEntity;
import com.kingcast25.sfactory.block.entity.MarketBlockEntity;
import com.kingcast25.sfactory.block.entity.CreeperRepellerBlockEntity;
import com.kingcast25.sfactory.block.entity.LauncherBlockEntity;
import com.kingcast25.sfactory.block.entity.FactoryBeaconBlockEntity;
import com.kingcast25.sfactory.block.entity.HypertubeGateBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerInterfaceBlockEntity;
import com.kingcast25.sfactory.block.entity.TransformerBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.PersonalPowerLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.PipeLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.BeltLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.DimensionalInterfaceBlockEntity;
import com.kingcast25.sfactory.block.entity.DimensionalStorageBlockEntity;
import com.kingcast25.sfactory.block.entity.PackagerBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerAugmenterBlockEntity;
import com.kingcast25.sfactory.block.entity.XeniumMachineBlockEntity;
import com.kingcast25.sfactory.block.entity.ResearchBenchBlockEntity;
import com.kingcast25.sfactory.block.entity.FuelGeneratorBlockEntity;
import com.kingcast25.sfactory.block.entity.SteamTurbineBlockEntity;
import com.kingcast25.sfactory.block.entity.OilExtractorBlockEntity;
import com.kingcast25.sfactory.block.entity.RefineryBlockEntity;
import com.kingcast25.sfactory.block.entity.FluidBufferBlockEntity;
import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import com.kingcast25.sfactory.block.entity.PumpBlockEntity;
import com.kingcast25.sfactory.block.entity.ValveBlockEntity;
import com.kingcast25.sfactory.block.entity.PipeMeterBlockEntity;
import com.kingcast25.sfactory.block.entity.DataConnectorBlockEntity;
import com.kingcast25.sfactory.block.entity.DisplayBlockEntity;
import com.kingcast25.sfactory.block.entity.BeltMeterBlockEntity;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.entity.AssemblerBlockEntity;
import com.kingcast25.sfactory.block.entity.FilterSplitterBlockEntity;
import com.kingcast25.sfactory.block.entity.FoundryBlockEntity;
import com.kingcast25.sfactory.block.entity.ManufacturerBlockEntity;
import com.kingcast25.sfactory.block.entity.BiomassBurnerBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerStorageBlockEntity;
import com.kingcast25.sfactory.block.entity.CoalGeneratorBlockEntity;
import com.kingcast25.sfactory.block.entity.ConstructorBlockEntity;
import com.kingcast25.sfactory.block.entity.ConveyorBlockEntity;
import com.kingcast25.sfactory.block.entity.FluidExtractorBlockEntity;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.MergerBlockEntity;
import com.kingcast25.sfactory.block.entity.LiftBlockEntity;
import com.kingcast25.sfactory.block.entity.MinerBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.block.entity.SmelterBlockEntity;
import com.kingcast25.sfactory.block.entity.SolarPanelBlockEntity;
import com.kingcast25.sfactory.block.entity.SplitterBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SFactory.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PoweredBookshelfBlockEntity>> POWERED_BOOKSHELF =
            BLOCK_ENTITY_TYPES.register("powered_bookshelf", () ->
                    new BlockEntityType<>(PoweredBookshelfBlockEntity::new, Set.of(ModBlocks.POWERED_BOOKSHELF.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BreakerBlockEntity>> BREAKER =
            BLOCK_ENTITY_TYPES.register("breaker", () ->
                    new BlockEntityType<>(BreakerBlockEntity::new, Set.of(ModBlocks.BREAKER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineFrameBlockEntity>> MACHINE_FRAME =
            BLOCK_ENTITY_TYPES.register("machine_frame", () ->
                    new BlockEntityType<>(MachineFrameBlockEntity::new,
                            Set.of(ModBlocks.MACHINE_FRAME.get(),
                                   ModBlocks.MACHINE_FRAME_REINFORCED.get(),
                                   ModBlocks.MACHINE_FRAME_STEEL.get(),
                                   ModBlocks.MACHINE_FRAME_ALUMINUM.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmelterBlockEntity>> SMELTER =
            BLOCK_ENTITY_TYPES.register("smelter", () ->
                    new BlockEntityType<>(SmelterBlockEntity::new, Set.of(ModBlocks.SMELTER_MK1.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConstructorBlockEntity>> CONSTRUCTOR =
            BLOCK_ENTITY_TYPES.register("constructor", () ->
                    new BlockEntityType<>(ConstructorBlockEntity::new, Set.of(ModBlocks.CONSTRUCTOR_MK1.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblerBlockEntity>> ASSEMBLER =
            BLOCK_ENTITY_TYPES.register("assembler", () ->
                    new BlockEntityType<>(AssemblerBlockEntity::new, Set.of(ModBlocks.ASSEMBLER_MK1.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoundryBlockEntity>> FOUNDRY =
            BLOCK_ENTITY_TYPES.register("foundry", () ->
                    new BlockEntityType<>(FoundryBlockEntity::new, Set.of(ModBlocks.FOUNDRY.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ManufacturerBlockEntity>> MANUFACTURER =
            BLOCK_ENTITY_TYPES.register("manufacturer", () ->
                    new BlockEntityType<>(ManufacturerBlockEntity::new, Set.of(ModBlocks.MANUFACTURER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MinerBlockEntity>> MINER =
            BLOCK_ENTITY_TYPES.register("miner", () ->
                    new BlockEntityType<>(MinerBlockEntity::new, Set.of(ModBlocks.MINER_MK1.get(), ModBlocks.MINER_MK2.get(), ModBlocks.MINER_MK3.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SplitterBlockEntity>> SPLITTER =
            BLOCK_ENTITY_TYPES.register("splitter", () ->
                    new BlockEntityType<>(SplitterBlockEntity::new, Set.of(ModBlocks.SPLITTER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FilterSplitterBlockEntity>> FILTER_SPLITTER =
            BLOCK_ENTITY_TYPES.register("filter_splitter", () ->
                    new BlockEntityType<>(FilterSplitterBlockEntity::new, Set.of(ModBlocks.FILTER_SPLITTER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MergerBlockEntity>> MERGER =
            BLOCK_ENTITY_TYPES.register("merger", () ->
                    new BlockEntityType<>(MergerBlockEntity::new, Set.of(ModBlocks.MERGER.get(), ModBlocks.PRIORITY_MERGER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConveyorBlockEntity>> CONVEYOR =
            BLOCK_ENTITY_TYPES.register("conveyor", () ->
                    new BlockEntityType<ConveyorBlockEntity>((pos, state) -> state.is(ModBlocks.BELT_METER) ? new BeltMeterBlockEntity(pos, state) : new ConveyorBlockEntity(pos, state),
                            Stream.concat(Stream.of(ModBlocks.CONVEYOR_MK1.get(), ModBlocks.CONVEYOR_MK2.get(), ModBlocks.CONVEYOR_MK3.get(), ModBlocks.CONVEYOR_MK4.get(), ModBlocks.CONVEYOR_MK5.get(), ModBlocks.BELT_METER.get()),
                                    ModBuilding.beltWalls()).collect(Collectors.toSet())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LiftBlockEntity>> CONVEYOR_LIFT =
            BLOCK_ENTITY_TYPES.register("conveyor_lift", () ->
                    new BlockEntityType<>(LiftBlockEntity::new,
                            Set.of(ModBlocks.CONVEYOR_LIFT.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerPoleBlockEntity>> POWER_POLE =
            BLOCK_ENTITY_TYPES.register("power_pole", () ->
                    new BlockEntityType<>(PowerPoleBlockEntity::new, Set.of(ModBlocks.POWER_POLE.get(), ModBlocks.POWER_POLE_MK2.get(), ModBlocks.POWER_POLE_MK3.get(), ModBlocks.TRANSMISSION_TOWER.get(), ModBlocks.HV_TRANSMISSION_TOWER.get(),
                            ModBlocks.POWER_CONNECTOR.get(), ModBlocks.POWER_CONNECTOR_MK2.get(), ModBlocks.POWER_CONNECTOR_MK3.get(), ModBlocks.POWER_PASS_THROUGH.get(), ModBlocks.POWER_PASS_THROUGH_MK2.get(), ModBlocks.POWER_PASS_THROUGH_MK3.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BiomassBurnerBlockEntity>> BIOMASS_BURNER =
            BLOCK_ENTITY_TYPES.register("biomass_burner", () ->
                    new BlockEntityType<>(BiomassBurnerBlockEntity::new, Set.of(ModBlocks.BIOMASS_BURNER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerStorageBlockEntity>> POWER_STORAGE =
            BLOCK_ENTITY_TYPES.register("power_storage", () ->
                    new BlockEntityType<>(PowerStorageBlockEntity::new, Set.of(ModBlocks.POWER_STORAGE.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL =
            BLOCK_ENTITY_TYPES.register("solar_panel", () ->
                    new BlockEntityType<>(SolarPanelBlockEntity::new, Set.of(ModBlocks.SOLAR_PANEL.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidExtractorBlockEntity>> FLUID_EXTRACTOR =
            BLOCK_ENTITY_TYPES.register("fluid_extractor", () ->
                    new BlockEntityType<>(FluidExtractorBlockEntity::new, Set.of(ModBlocks.FLUID_EXTRACTOR.get(), ModBlocks.FLUID_EXTRACTOR_MK2.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RefineryBlockEntity>> REFINERY =
            BLOCK_ENTITY_TYPES.register("refinery", () ->
                    new BlockEntityType<>(RefineryBlockEntity::new, Set.of(ModBlocks.REFINERY.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GreenhouseBlockEntity>> GREENHOUSE =
            BLOCK_ENTITY_TYPES.register("greenhouse", () ->
                    new BlockEntityType<>(GreenhouseBlockEntity::new, Set.of(ModBlocks.GREENHOUSE.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockCutterBlockEntity>> BLOCK_CUTTER =
            BLOCK_ENTITY_TYPES.register("block_cutter", () ->
                    new BlockEntityType<>(BlockCutterBlockEntity::new, Set.of(ModBlocks.BLOCK_CUTTER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlenderBlockEntity>> BLENDER =
            BLOCK_ENTITY_TYPES.register("blender", () ->
                    new BlockEntityType<>(BlenderBlockEntity::new, Set.of(ModBlocks.BLENDER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FactoryBeaconBlockEntity>> FACTORY_BEACON =
            BLOCK_ENTITY_TYPES.register("factory_beacon", () ->
                    new BlockEntityType<>(FactoryBeaconBlockEntity::new, Set.of(ModBlocks.FACTORY_BEACON.get(), ModBlocks.FACTORY_BEACON_MK2.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LauncherBlockEntity>> LAUNCHER =
            BLOCK_ENTITY_TYPES.register("launcher", () ->
                    new BlockEntityType<>(LauncherBlockEntity::new, Set.of(ModBlocks.LAUNCHER.get(), ModBlocks.LAUNCHER_MK2.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CreeperRepellerBlockEntity>> CREEPER_REPELLER =
            BLOCK_ENTITY_TYPES.register("creeper_repeller", () ->
                    new BlockEntityType<>(CreeperRepellerBlockEntity::new, Set.of(ModBlocks.CREEPER_REPELLER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MarketBlockEntity>> MARKET =
            BLOCK_ENTITY_TYPES.register("market", () ->
                    new BlockEntityType<>(MarketBlockEntity::new, Set.of(ModBlocks.MARKET.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<XeniumMachineBlockEntity>> XENIUM_MACHINE =
            BLOCK_ENTITY_TYPES.register("xenium_machine", () ->
                    new BlockEntityType<>(XeniumMachineBlockEntity::new, Set.of(ModBlocks.XENIUM_INFUSER.get(), ModBlocks.MATTER_DUPLICATOR.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerAugmenterBlockEntity>> POWER_AUGMENTER =
            BLOCK_ENTITY_TYPES.register("power_augmenter", () ->
                    new BlockEntityType<>(PowerAugmenterBlockEntity::new, Set.of(ModBlocks.POWER_AUGMENTER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackagerBlockEntity>> PACKAGER =
            BLOCK_ENTITY_TYPES.register("packager", () ->
                    new BlockEntityType<>(PackagerBlockEntity::new, Set.of(ModBlocks.PACKAGER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResearchBenchBlockEntity>> RESEARCH_BENCH =
            BLOCK_ENTITY_TYPES.register("research_bench", () ->
                    new BlockEntityType<>(ResearchBenchBlockEntity::new, Set.of(ModBlocks.RESEARCH_BENCH.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OilExtractorBlockEntity>> OIL_EXTRACTOR =
            BLOCK_ENTITY_TYPES.register("oil_extractor", () ->
                    new BlockEntityType<>(OilExtractorBlockEntity::new, Set.of(ModBlocks.OIL_EXTRACTOR.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuelGeneratorBlockEntity>> FUEL_GENERATOR =
            BLOCK_ENTITY_TYPES.register("fuel_generator", () ->
                    new BlockEntityType<>(FuelGeneratorBlockEntity::new, Set.of(ModBlocks.FUEL_GENERATOR.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NuclearPowerPlantBlockEntity>> NUCLEAR_POWER_PLANT =
            BLOCK_ENTITY_TYPES.register("nuclear_power_plant", () ->
                    new BlockEntityType<>(NuclearPowerPlantBlockEntity::new, Set.of(ModBlocks.NUCLEAR_POWER_PLANT.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamTurbineBlockEntity>> STEAM_TURBINE =
            BLOCK_ENTITY_TYPES.register("steam_turbine", () ->
                    new BlockEntityType<>(SteamTurbineBlockEntity::new, Set.of(ModBlocks.STEAM_TURBINE.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaunchPadBlockEntity>> LAUNCH_PAD =
            BLOCK_ENTITY_TYPES.register("launch_pad", () ->
                    new BlockEntityType<>(LaunchPadBlockEntity::new, Set.of(ModBlocks.LAUNCH_PAD.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalGeneratorBlockEntity>> COAL_GENERATOR =
            BLOCK_ENTITY_TYPES.register("coal_generator", () ->
                    new BlockEntityType<>(CoalGeneratorBlockEntity::new, Set.of(ModBlocks.COAL_GENERATOR.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PipeBlockEntity>> PIPE =
            BLOCK_ENTITY_TYPES.register("pipe", () ->
                    new BlockEntityType<>(PipeBlockEntity::new, Set.of(ModBlocks.PIPE.get(), ModBlocks.PIPE_MK2.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpBlockEntity>> PUMP =
            BLOCK_ENTITY_TYPES.register("pump", () ->
                    new BlockEntityType<>(PumpBlockEntity::new, Set.of(ModBlocks.PUMP.get(), ModBlocks.PUMP_MK2.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ValveBlockEntity>> VALVE =
            BLOCK_ENTITY_TYPES.register("valve", () ->
                    new BlockEntityType<>(ValveBlockEntity::new, Set.of(ModBlocks.VALVE.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DataConnectorBlockEntity>> DATA_CONNECTOR =
            BLOCK_ENTITY_TYPES.register("data_connector", () ->
                    new BlockEntityType<>(DataConnectorBlockEntity::new, Set.of(ModBlocks.DATA_CONNECTOR.get(), ModBlocks.DATA_PASS_THROUGH.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DisplayBlockEntity>> DISPLAY =
            BLOCK_ENTITY_TYPES.register("display", () ->
                    new BlockEntityType<>(DisplayBlockEntity::new, Set.of(ModBlocks.DISPLAY.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PipeMeterBlockEntity>> PIPE_METER =
            BLOCK_ENTITY_TYPES.register("pipe_meter", () ->
                    new BlockEntityType<>(PipeMeterBlockEntity::new, Set.of(ModBlocks.PIPE_METER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageContainerBlockEntity>> STORAGE_CONTAINER =
            BLOCK_ENTITY_TYPES.register("storage_container", () ->
                    new BlockEntityType<>(StorageContainerBlockEntity::new, Set.of(ModBlocks.STORAGE_CONTAINER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SlidingDoorBlockEntity>> SLIDING_DOOR =
            BLOCK_ENTITY_TYPES.register("sliding_door", () ->
                    new BlockEntityType<>(SlidingDoorBlockEntity::new, Set.of(ModBuilding.FACTORY_DOOR.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TruckStationBlockEntity>> TRUCK_STATION =
            BLOCK_ENTITY_TYPES.register("truck_station", () ->
                    new BlockEntityType<>(TruckStationBlockEntity::new, Set.of(ModBlocks.TRUCK_STATION.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BulkBinBlockEntity>> BULK_BIN =
            BLOCK_ENTITY_TYPES.register("bulk_bin", () ->
                    new BlockEntityType<>(BulkBinBlockEntity::new, Set.of(ModBlocks.BULK_BIN.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidBufferBlockEntity>> FLUID_BUFFER =
            BLOCK_ENTITY_TYPES.register("fluid_buffer", () ->
                    new BlockEntityType<>(FluidBufferBlockEntity::new, Set.of(ModBlocks.FLUID_BUFFER.get(), ModBlocks.LARGE_FLUID_BUFFER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DimensionalStorageBlockEntity>> DIMENSIONAL_STORAGE =
            BLOCK_ENTITY_TYPES.register("dimensional_storage", () ->
                    new BlockEntityType<>(DimensionalStorageBlockEntity::new, Set.of(ModBlocks.DIMENSIONAL_STORAGE.get(), ModBlocks.DIMENSIONAL_STORAGE_MK2.get(), ModBlocks.DIMENSIONAL_STORAGE_MK3.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DimensionalInterfaceBlockEntity>> DIMENSIONAL_INTERFACE =
            BLOCK_ENTITY_TYPES.register("dimensional_interface", () ->
                    new BlockEntityType<>(DimensionalInterfaceBlockEntity::new, Set.of(ModBlocks.DIMENSIONAL_INTERFACE.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DronePortBlockEntity>> DRONE_PORT =
            BLOCK_ENTITY_TYPES.register("drone_port", () ->
                    new BlockEntityType<>(DronePortBlockEntity::new, Set.of(ModBlocks.DRONE_PORT.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeltLinkBlockEntity>> BELT_LINK =
            BLOCK_ENTITY_TYPES.register("belt_link", () ->
                    new BlockEntityType<>(BeltLinkBlockEntity::new, Set.of(ModBlocks.BELT_LINK.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PipeLinkBlockEntity>> PIPE_LINK =
            BLOCK_ENTITY_TYPES.register("pipe_link", () ->
                    new BlockEntityType<>(PipeLinkBlockEntity::new, Set.of(ModBlocks.PIPE_LINK.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransformerBlockEntity>> TRANSFORMER =
            BLOCK_ENTITY_TYPES.register("transformer", () ->
                    new BlockEntityType<>(TransformerBlockEntity::new, Set.of(ModBlocks.TRANSFORMER.get(), ModBlocks.HV_TRANSFORMER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerInterfaceBlockEntity>> POWER_INTERFACE =
            BLOCK_ENTITY_TYPES.register("power_interface", () ->
                    new BlockEntityType<>(PowerInterfaceBlockEntity::new, Set.of(ModBlocks.POWER_INTERFACE.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PersonalPowerLinkBlockEntity>> PERSONAL_POWER_LINK =
            BLOCK_ENTITY_TYPES.register("personal_power_link", () ->
                    new BlockEntityType<>(PersonalPowerLinkBlockEntity::new, Set.of(ModBlocks.PERSONAL_POWER_LINK.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerLinkBlockEntity>> POWER_LINK =
            BLOCK_ENTITY_TYPES.register("power_link", () ->
                    new BlockEntityType<>(PowerLinkBlockEntity::new, Set.of(ModBlocks.POWER_LINK.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HypertubeGateBlockEntity>> HYPERTUBE_GATE =
            BLOCK_ENTITY_TYPES.register("hypertube_gate", () ->
                    new BlockEntityType<>(HypertubeGateBlockEntity::new, Set.of(ModBlocks.HYPERTUBE_GATE.get())));
}
