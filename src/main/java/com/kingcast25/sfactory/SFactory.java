package com.kingcast25.sfactory;

import com.kingcast25.sfactory.item.ExperienceCharmItem;
import net.minecraft.core.registries.BuiltInRegistries;
import com.kingcast25.sfactory.item.ChainsawItem;
import com.kingcast25.sfactory.item.Undo;
import com.kingcast25.sfactory.item.LinkedStorage;
import com.kingcast25.sfactory.network.MarkPayload;
import com.kingcast25.sfactory.network.ToolBeltPayload;
import com.kingcast25.sfactory.network.ToolLengthPayload;
import com.kingcast25.sfactory.network.UndoPayload;
import com.kingcast25.sfactory.network.LauncherPayload;
import com.kingcast25.sfactory.network.TruckRoutePayload;
import com.kingcast25.sfactory.network.VehiclesPayload;
import guideme.Guides;
import com.kingcast25.sfactory.network.OverviewRequestPayload;
import com.kingcast25.sfactory.network.OverviewPayload;
import com.kingcast25.sfactory.block.entity.FactoryBeaconBlockEntity;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import com.kingcast25.sfactory.init.ModSounds;
import java.util.List;
import net.minecraft.world.item.Item;
import com.kingcast25.sfactory.item.PoweredArmorItem;
import com.kingcast25.sfactory.world.AlienTrade;
import com.kingcast25.sfactory.world.DimensionalStorage;
import com.kingcast25.sfactory.network.StorageClickPayload;
import com.kingcast25.sfactory.network.StoragePayload;
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.world.item.ItemStack;
import com.kingcast25.sfactory.item.PoleCharging;
import com.kingcast25.sfactory.item.PowerDrillItem;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.init.ModWorld;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler;
import com.kingcast25.sfactory.item.JetpackItem;
import com.kingcast25.sfactory.item.CanisterItem;
import com.kingcast25.sfactory.block.PackagerBlock;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import com.kingcast25.sfactory.init.ModDataMaps;
import com.kingcast25.sfactory.init.ModFluids;
import com.kingcast25.sfactory.fluid.PipeNetworks;
import com.kingcast25.sfactory.item.MarkUpgrade;
import com.kingcast25.sfactory.item.Painting;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import com.kingcast25.sfactory.gametest.ModGameTests;
import com.kingcast25.sfactory.init.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.kingcast25.sfactory.network.BlueprintPayload;
import com.kingcast25.sfactory.network.CopyMachinePayload;
import com.kingcast25.sfactory.network.DismantlePayload;
import com.kingcast25.sfactory.network.SelectRecipePayload;
import com.kingcast25.sfactory.network.SelectMachinePayload;
import com.kingcast25.sfactory.network.CyclePlannerTierPayload;
import com.kingcast25.sfactory.item.PlacementRotation;
import com.kingcast25.sfactory.network.RotatePlacementPayload;
import com.kingcast25.sfactory.network.TogglePlannerModePayload;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.Map;

@Mod(SFactory.MODID)
public class SFactory {

    public static final String MODID = "sfactory";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SFACTORY_TAB =
            CREATIVE_MODE_TABS.register("sfactory_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.sfactory"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> ModItems.AURITE_INGOT.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(Guides.createGuideItem(id("guide")));
                        // --- Ore Blocks ---
                        output.accept(ModItems.AURITE_ORE.get());
                        output.accept(ModItems.DEEPSLATE_AURITE_ORE.get());
                        output.accept(ModItems.BAUXITE_ORE.get());
                        output.accept(ModItems.DEEPSLATE_BAUXITE_ORE.get());
                        output.accept(ModItems.RAW_QUARTZ_ORE.get());
                        output.accept(ModItems.DEEPSLATE_RAW_QUARTZ_ORE.get());
                        output.accept(ModItems.SULFUR_ORE.get());
                        output.accept(ModItems.DEEPSLATE_SULFUR_ORE.get());
                        output.accept(ModItems.UMBRITE_ORE.get());
                        output.accept(ModItems.DEEPSLATE_UMBRITE_ORE.get());
                        output.accept(ModItems.NETHER_SULFUR_ORE.get());
                        output.accept(ModItems.NETHER_AURITE_ORE.get());
                        output.accept(ModItems.END_UMBRITE_ORE.get());
                        output.accept(ModItems.POWER_SHARD_ORE.get());
                        // --- Resource Nodes ---
                        output.accept(ModItems.IRON_RESOURCE_NODE.get());
                        output.accept(ModItems.COPPER_RESOURCE_NODE.get());
                        output.accept(ModItems.LIMESTONE_RESOURCE_NODE.get());
                        output.accept(ModItems.LIMESTONE_BLOCK.get());
                        output.accept(ModItems.COAL_RESOURCE_NODE.get());
                        output.accept(ModItems.AURITE_RESOURCE_NODE.get());
                        output.accept(ModItems.BAUXITE_RESOURCE_NODE.get());
                        output.accept(ModItems.RAW_QUARTZ_RESOURCE_NODE.get());
                        output.accept(ModItems.OIL_RESOURCE_NODE.get());
                        output.accept(ModItems.SULFUR_RESOURCE_NODE.get());
                        output.accept(ModItems.UMBRITE_RESOURCE_NODE.get());
                        output.accept(ModItems.URANIUM_RESOURCE_NODE.get());
                        // --- Raw Resources ---
                        output.accept(ModItems.LIMESTONE.get());
                        output.accept(ModItems.RAW_AURITE.get());
                        output.accept(ModItems.RAW_BAUXITE.get());
                        output.accept(ModItems.RAW_QUARTZ.get());
                        output.accept(ModItems.SULFUR_CRYSTAL.get());
                        output.accept(ModItems.UMBRITE_FRAGMENT.get());
                        output.accept(ModItems.RAW_URANIUM.get());
                        output.accept(ModItems.ENCASED_URANIUM_CELL.get());
                        output.accept(ModItems.ELECTROMAGNETIC_CONTROL_ROD.get());
                        output.accept(ModItems.URANIUM_FUEL_ROD.get());
                        output.accept(ModItems.URANIUM_WASTE.get());
                        output.accept(ModItems.DEPLETED_URANIUM.get());
                        output.accept(ModItems.PLUTONIUM_PELLET.get());
                        output.accept(ModItems.ENCASED_PLUTONIUM_CELL.get());
                        output.accept(ModItems.PLUTONIUM_FUEL_ROD.get());
                        output.accept(ModItems.PLUTONIUM_WASTE.get());
                        // --- Concrete ---
                        output.accept(ModItems.CONCRETE.get());
                        // --- Iron Chain ---
                        output.accept(ModItems.IRON_PLATE.get());
                        output.accept(ModItems.IRON_ROD.get());
                        output.accept(ModItems.SCREW.get());
                        output.accept(ModItems.REINFORCED_IRON_PLATE.get());
                        output.accept(ModItems.MODULAR_FRAME.get());
                        // --- Copper Chain ---
                        output.accept(ModItems.WIRE.get());
                        output.accept(ModItems.CABLE.get());
                        output.accept(ModItems.COPPER_SHEET.get());
                        output.accept(ModItems.ROTOR.get());
                        output.accept(ModItems.STATOR.get());
                        output.accept(ModItems.MOTOR.get());
                        // --- Steel Chain ---
                        output.accept(ModItems.STEEL_INGOT.get());
                        output.accept(ModItems.STEEL_BEAM.get());
                        output.accept(ModItems.STEEL_PIPE.get());
                        output.accept(ModItems.STEEL_FRAMEWORK.get());
                        output.accept(ModItems.ENCASED_INDUSTRIAL_BEAM.get());
                        output.accept(ModItems.HEAVY_MODULAR_FRAME.get());
                        // --- Aurite Chain ---
                        output.accept(ModItems.AURITE_INGOT.get());
                        output.accept(ModItems.AURITE_WIRE.get());
                        output.accept(ModItems.GOLD_WIRE.get());
                        output.accept(ModItems.AI_LIMITER.get());
                        // --- Quartz Chain ---
                        output.accept(ModItems.QUARTZ_CRYSTAL.get());
                        output.accept(ModItems.SILICA.get());
                        output.accept(ModItems.PLASTIC.get());
                        output.accept(ModItems.RUBBER.get());
                        output.accept(ModItems.POLYMER_RESIN.get());
                        output.accept(ModItems.BIOMASS.get());
                        output.accept(ModItems.SOLID_BIOFUEL.get());
                        output.accept(ModItems.COMPACTED_COAL.get());
                        output.accept(ModItems.BLACK_POWDER.get());
                        output.accept(ModItems.CRYSTAL_OSCILLATOR.get());
                        // --- Electronics ---
                        output.accept(ModItems.CIRCUIT_BOARD.get());
                        output.accept(ModItems.HIGH_SPEED_CONNECTOR.get());
                        output.accept(ModItems.COMPUTER.get());
                        output.accept(ModItems.COOLING_SYSTEM.get());
                        output.accept(ModItems.SUPERCOMPUTER.get());
                        output.accept(ModItems.TURBO_MOTOR.get());
                        output.accept(ModItems.FUSED_MODULAR_FRAME.get());
                        output.accept(ModItems.SATELLITE.get());
                        output.accept(ModItems.XENIUM.get());
                        // --- Aluminum Chain ---
                        output.accept(ModItems.ALUMINUM_SCRAP.get());
                        output.accept(ModItems.ALUMINUM_INGOT.get());
                        output.accept(ModItems.ALCLAD_ALUMINUM_SHEET.get());
                        output.accept(ModItems.ALUMINUM_CASING.get());
                        // --- Umbrite Chain ---
                        output.accept(ModItems.POWER_SHARD.get());
                        output.accept(ModItems.UMBRITE_FLUCTUATOR.get());
                        output.accept(ModItems.ANCIENT_RELIC.get());
                        output.accept(ModItems.UMBRITE_AMPLIFIER.get());
                        // --- Dimensional ---
                        output.accept(ModItems.DIMENSIONAL_STORAGE.get());
                        output.accept(ModItems.DIMENSIONAL_STORAGE_MK2.get());
                        output.accept(ModItems.DIMENSIONAL_STORAGE_MK3.get());
                        output.accept(ModItems.DIMENSIONAL_INTERFACE.get());
                        output.accept(ModItems.DIMENSIONAL_EXPANSION.get());
                        output.accept(ModItems.DIMENSIONAL_COMPRESSOR.get());
                        output.accept(ModItems.DIMENSIONAL_NEXUS.get());
                        output.accept(ModItems.DIMENSIONAL_WRENCH.get());
                        output.accept(ModItems.DIMENSIONAL_BAG.get());
                        output.accept(ModItems.BELT_LINK.get());
                        output.accept(ModItems.PIPE_LINK.get());
                        output.accept(ModItems.POWER_LINK.get());
                        output.accept(ModItems.PERSONAL_POWER_LINK.get());
                        output.accept(ModItems.HYPERTUBE_GATE.get());
                        for (Item gear : List.of(ModItems.BLADE_RUNNERS.get(), ModItems.HOVER_PACK.get(), ModItems.HOVER_PACK_MK2.get())) {
                            output.accept(gear);
                            ItemStack full = new ItemStack(gear);
                            full.set(ModDataComponents.ENERGY.get(), PoweredArmorItem.CAPACITY);
                            output.accept(full);
                        }
                        // --- Multiblock Machines ---
                        output.accept(ModItems.MACHINE_FRAME.get());
                        output.accept(ModItems.MACHINE_FRAME_REINFORCED.get());
                        output.accept(ModItems.MACHINE_FRAME_STEEL.get());
                        output.accept(ModItems.MACHINE_FRAME_ALUMINUM.get());
                        output.accept(ModItems.SMELTER_MK1.get());
                        output.accept(ModItems.CONSTRUCTOR_MK1.get());
                        output.accept(ModItems.ASSEMBLER_MK1.get());
                        output.accept(ModItems.FOUNDRY.get());
                        output.accept(ModItems.MANUFACTURER.get());
                        output.accept(ModItems.REFINERY.get());
                        output.accept(ModItems.GREENHOUSE.get());
                        output.accept(ModItems.BLOCK_CUTTER.get());
                        output.accept(ModItems.BLENDER.get());
                        output.accept(ModItems.BUILD_GUN.get());
                        output.accept(ModItems.BLUEPRINT.get());
                        output.accept(ModItems.BLUEPRINT_CACHE.get());
                        output.accept(ModItems.NODE_SCANNER.get());
                        output.accept(ModItems.NODE_SCANNER_MK2.get());
                        output.accept(ModItems.ITEM_MAGNET.get());
                        output.accept(ModItems.ALIEN_MEAT.get());
                        output.accept(ModItems.COOKED_ALIEN_MEAT.get());
                        output.accept(ModItems.EXPERIENCE_CHARM.get());
                        ItemStack chargedCharm = new ItemStack(ModItems.EXPERIENCE_CHARM.get());
                        chargedCharm.set(ModDataComponents.ENERGY.get(), ExperienceCharmItem.CAPACITY);
                        output.accept(chargedCharm);
                        output.accept(ModItems.TOOL_BELT.get());
                        output.accept(ModItems.JETPACK.get());
                        output.accept(ModItems.POWER_DRILL.get());
                        output.accept(ModItems.CHAINSAW.get());
                        output.accept(ModItems.BLAST_CHARGE.get());
                        output.accept(ModItems.DETONATOR.get());
                        ItemStack charged = new ItemStack(ModItems.POWER_DRILL.get());
                        charged.set(ModDataComponents.ENERGY.get(), PowerDrillItem.CAPACITY);
                        output.accept(charged);
                        output.accept(ModItems.POWER_DRILL_MK2.get());
                        ItemStack chargedMk2 = new ItemStack(ModItems.POWER_DRILL_MK2.get());
                        chargedMk2.set(ModDataComponents.ENERGY.get(), PowerDrillItem.CAPACITY);
                        output.accept(chargedMk2);
                        output.accept(ModItems.POWER_DRILL_MK3.get());
                        ItemStack chargedMk3 = new ItemStack(ModItems.POWER_DRILL_MK3.get());
                        chargedMk3.set(ModDataComponents.ENERGY.get(), ModItems.POWER_DRILL_MK3.get().capacity);
                        output.accept(chargedMk3);
                        output.accept(ModItems.REINFORCEMENT_KIT.get());
                        for (String metal : List.of("steel", "alclad", "reinforced_alclad")) for (String part : List.of("sword", "pickaxe", "axe", "shovel", "hoe", "helmet", "chestplate", "leggings", "boots"))
                            output.accept(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(MODID, metal + "_" + part)));
                        output.accept(ModItems.REBAR_GUN.get());
                        output.accept(ModItems.REBAR_CASE.get());
                        output.accept(ModItems.REBAR_CASE_MK2.get());
                        output.accept(ModItems.REBAR_CASE_MK3.get());
                        output.accept(ModItems.STEEL_REBAR.get());
                        output.accept(ModItems.EXPLOSIVE_REBAR.get());
                        output.accept(ModItems.DEPLETED_URANIUM_REBAR.get());
                        output.accept(ModItems.PACKAGER.get());
                        output.accept(ModItems.FACTORY_BEACON.get());
                        output.accept(ModItems.FACTORY_BEACON_MK2.get());
                        output.accept(ModItems.XENIUM_INFUSER.get());
                        output.accept(ModItems.MATTER_DUPLICATOR.get());
                        output.accept(ModItems.POWER_AUGMENTER.get());
                        output.accept(ModItems.CREEPER_REPELLER.get());
                        output.accept(ModItems.ZIPLINE.get());
                        output.accept(ModItems.LAUNCHER.get());
                        output.accept(ModItems.LAUNCHER_MK2.get());
                        output.accept(ModItems.CATCHER.get());
                        output.accept(ModItems.POWERED_BOOKSHELF.get());
                        output.accept(ModItems.MARKET.get());
                        output.accept(ModItems.RESEARCH_BENCH.get());
                        output.accept(ModItems.HARD_DRIVE.get());
                        output.accept(ModItems.FLUID_CANISTER.get());
                        // --- Machines ---
                        output.accept(ModItems.MINER_MK1.get());
                        output.accept(ModItems.MINER_MK2.get());
                        output.accept(ModItems.MINER_MK3.get());
                        // --- Conveyors & Logistics ---
                        output.accept(ModItems.SPLITTER.get());
                        output.accept(ModItems.FILTER_SPLITTER.get());
                        output.accept(ModItems.MERGER.get());
                        output.accept(ModItems.PRIORITY_MERGER.get());
                        output.accept(ModItems.CONVEYOR_MK1.get());
                        output.accept(ModItems.CONVEYOR_MK2.get());
                        output.accept(ModItems.CONVEYOR_MK3.get());
                        output.accept(ModItems.CONVEYOR_MK4.get());
                        output.accept(ModItems.CONVEYOR_MK5.get());
                        output.accept(ModItems.CONVEYOR_LIFT.get());
                        output.accept(ModItems.CONVEYOR_PLANNER.get());
                        output.accept(ModItems.CONSTRUCTION_TOOL.get());
                        output.accept(ModItems.PIPE_PLANNER.get());
                        // --- Power ---
                        output.accept(ModItems.POWER_POLE.get());
                        output.accept(ModItems.POWER_POLE_MK2.get());
                        output.accept(ModItems.POWER_POLE_MK3.get());
                        output.accept(ModItems.TRANSMISSION_TOWER.get());
                        output.accept(ModItems.TRANSFORMER.get());
                        output.accept(ModItems.HV_TRANSMISSION_TOWER.get());
                        output.accept(ModItems.HV_TRANSFORMER.get());
                        output.accept(ModItems.BREAKER.get());
                        output.accept(ModItems.POWER_CONNECTOR.get());
                        output.accept(ModItems.POWER_CONNECTOR_MK2.get());
                        output.accept(ModItems.POWER_CONNECTOR_MK3.get());
                        output.accept(ModItems.POWER_PASS_THROUGH.get());
                        output.accept(ModItems.POWER_PASS_THROUGH_MK2.get());
                        output.accept(ModItems.POWER_PASS_THROUGH_MK3.get());
                        output.accept(ModItems.POWER_INTERFACE.get());
                        output.accept(ModItems.BIOMASS_BURNER.get());
                        output.accept(ModItems.POWER_STORAGE.get());
                        output.accept(ModItems.SOLAR_PANEL.get());
                        output.accept(ModItems.POWER_WIRE.get());
                        // --- Fluid ---
                        output.accept(ModItems.PIPE.get());
                        output.accept(ModItems.PIPE_MK2.get());
                        output.accept(ModItems.PUMP.get());
                        output.accept(ModItems.PUMP_MK2.get());
                        output.accept(ModItems.VALVE.get());
                        output.accept(ModItems.PIPE_METER.get());
                        output.accept(ModItems.BELT_METER.get());
                        output.accept(ModItems.DATA_CABLE.get());
                        output.accept(ModItems.DATA_CONNECTOR.get());
                        output.accept(ModItems.DATA_PASS_THROUGH.get());
                        output.accept(ModItems.DISPLAY.get());
                        output.accept(ModItems.TRUCK.get());
                        output.accept(ModItems.ROUTE_COPIER.get());
                        output.accept(ModItems.TRUCK_STATION.get());
                        output.accept(ModItems.DRONE.get());
                        output.accept(ModItems.DRONE_PORT.get());
                        output.accept(ModItems.STORAGE_CONTAINER.get());
                        output.accept(ModItems.BULK_BIN.get());
                        output.accept(ModItems.FLUID_BUFFER.get());
                        output.accept(ModItems.LARGE_FLUID_BUFFER.get());
                        output.accept(ModItems.FLUID_EXTRACTOR.get());
                        output.accept(ModItems.FLUID_EXTRACTOR_MK2.get());
                        output.accept(ModItems.COAL_GENERATOR.get());
                        output.accept(ModItems.OIL_EXTRACTOR.get());
                        output.accept(ModItems.FUEL_GENERATOR.get());
                        output.accept(ModItems.NUCLEAR_POWER_PLANT.get());
                        output.accept(ModItems.STEAM_TURBINE.get());
                        output.accept(ModItems.LAUNCH_PAD.get());
                        ModFluids.ALL.forEach(fluid -> output.accept(fluid.bucket().get()));
                    })
                    .build());

    static {
        CREATIVE_MODE_TABS.register("building_tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.sfactory.building"))
                .withTabsBefore(SFACTORY_TAB.getKey())
                .icon(() -> ModBuilding.ITEMS.getFirst().toStack())
                .displayItems((parameters, output) -> ModBuilding.ITEMS.forEach(output::accept))
                .build());
    }

    /** Worlds saved before these were renamed still hold the old names. */
    private static void keepOldNames() {
        Map<String, String> blocks = Map.of(
                "caterium_ore", "aurite_ore", "deepslate_caterium_ore", "deepslate_aurite_ore", "caterium_resource_node", "aurite_resource_node",
                "sam_ore", "umbrite_ore", "deepslate_sam_ore", "deepslate_umbrite_ore", "sam_resource_node", "umbrite_resource_node");
        Map<String, String> items = Map.of(
                "raw_caterium", "raw_aurite", "caterium_ingot", "aurite_ingot", "quickwire", "aurite_wire",
                "versatile_framework", "steel_framework", "sam_fragment", "umbrite_fragment", "sam_fluctuator", "umbrite_fluctuator");
        blocks.forEach((from, to) -> ModBlocks.BLOCKS.addAlias(id(from), id(to)));
        blocks.forEach((from, to) -> ModItems.ITEMS.addAlias(id(from), id(to)));
        items.forEach((from, to) -> ModItems.ITEMS.addAlias(id(from), id(to)));
    }

    private static Identifier id(String name) { return Identifier.fromNamespaceAndPath(MODID, name); }

    public SFactory(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SYNCED, Config.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, Config.CLIENT_SPEC);
        ModSounds.SOUNDS.register(modEventBus);
        keepOldNames();
        ModBuilding.init();
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModFluids.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        modEventBus.addListener((RegisterDataMapTypesEvent event) -> event.register(ModDataMaps.GENERATOR_FUEL));
        modEventBus.addListener((RegisterDataMapTypesEvent event) -> event.register(ModDataMaps.MARKET_VALUE));
        modEventBus.addListener((RegisterDataMapTypesEvent event) -> event.register(ModDataMaps.DUPLICATOR_VALUE));
        modEventBus.addListener((net.neoforged.neoforge.registries.NewDatapackRegistryEvent event) -> event.worldRegistry(AlienTrade.KEY, AlienTrade.CODEC, AlienTrade.CODEC));
        AlienTrade.ATTACHMENTS.register(modEventBus);
        modEventBus.addListener((RegisterTicketControllersEvent event) -> event.register(FactoryBeaconBlockEntity.TICKETS));
        ModDataComponents.DATA_COMPONENT_TYPES.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITY_TYPES.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModWorld.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        ModRecipeTypes.RECIPE_TYPES.register(modEventBus);
        ModRecipeSerializers.RECIPE_SERIALIZERS.register(modEventBus);
        ModRecipeBookCategories.CATEGORIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        PlacementRotation.ATTACHMENTS.register(modEventBus);
        Undo.ATTACHMENTS.register(modEventBus);
        LinkedStorage.ATTACHMENTS.register(modEventBus);
        ModGameTests.register(modEventBus);
        modEventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) -> event.put(ModEntities.HOG.get(), com.kingcast25.sfactory.entity.Hog.createAttributes().build()));
        modEventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) -> event.put(ModEntities.MOSSBACK.get(), com.kingcast25.sfactory.entity.Mossback.createAttributes().build()));
        modEventBus.addListener((net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) -> event.register(ModEntities.MOSSBACK.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, net.minecraft.world.entity.animal.Animal::checkAnimalSpawnRules, net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modEventBus.addListener((net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) -> event.register(ModEntities.HOG.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, com.kingcast25.sfactory.entity.Hog::canSpawn, net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modEventBus.addListener(SFactory::onRegisterPayloads);
        modEventBus.addListener(SFactory::onRegisterCapabilities);
        NeoForge.EVENT_BUS.addListener(MarkUpgrade::onClickBlock);
        NeoForge.EVENT_BUS.addListener(Painting::onClickBlock);
        NeoForge.EVENT_BUS.addListener(JetpackItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(PoleCharging::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ExperienceCharmItem::onPickup); // after whoever may forbid it
        NeoForge.EVENT_BUS.addListener(com.kingcast25.sfactory.world.Radiation::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(PoweredArmorItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(DimensionalStorage::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(LinkedStorage::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, PowerDrillItem::onBreakBlock); // after whoever may forbid it
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ChainsawItem::onBreakBlock);
        NeoForge.EVENT_BUS.addListener(PipeNetworks::onLevelTick);
        NeoForge.EVENT_BUS.addListener(com.kingcast25.sfactory.entity.TruckTransit::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ModWorld::addHouses);
        NeoForge.EVENT_BUS.addListener(ModWorld::fixRain);
        NeoForge.EVENT_BUS.addListener(com.kingcast25.sfactory.block.entity.CreeperRepellerBlockEntity::onSpawn);
        NeoForge.EVENT_BUS.addListener(com.kingcast25.sfactory.block.entity.CreeperRepellerBlockEntity::onTarget);
        NeoForge.EVENT_BUS.addListener(com.kingcast25.sfactory.block.entity.CreeperRepellerBlockEntity::onExplosion);
        // only JEI needs these, the machines' menus bring their own
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> event.sendRecipes(
                ModRecipeTypes.RECIPE_TYPES.getEntries().stream().<RecipeType<?>>map(DeferredHolder::get).toList()));
        NeoForge.EVENT_BUS.addListener(PipeNetworks::onLevelUnload);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.SMELTER.get(),        (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.CONSTRUCTOR.get(),    (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.ASSEMBLER.get(),      (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.FOUNDRY.get(),        (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.MANUFACTURER.get(),        (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.REFINERY.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.GREENHOUSE.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.BLOCK_CUTTER.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.BLENDER.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.OIL_EXTRACTOR.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.FUEL_GENERATOR.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.NUCLEAR_POWER_PLANT.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.STEAM_TURBINE.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.OIL_EXTRACTOR.get(), (be, side) -> be.fluidCap);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.MACHINE_FRAME.get(), (be, side) -> be.tank());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.MINER.get(),          (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.POWER_POLE.get(),     (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.BIOMASS_BURNER.get(),    (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.SOLAR_PANEL.get(),       (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.POWER_STORAGE.get(),     (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.FLUID_EXTRACTOR.get(),   (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.COAL_GENERATOR.get(),    (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK,  ModBlockEntities.FLUID_EXTRACTOR.get(),  (be, side) -> be.fluidCap);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK,  ModBlockEntities.FLUID_BUFFER.get(),     (be, side) -> be.tank);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.PIPE.get(),              (be, side) -> be.inlet(side));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.PUMP.get(),              (be, side) -> be.inlet(side));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.VALVE.get(),             (be, side) -> be.inlet(side));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.PIPE_METER.get(),        (be, side) -> be.inlet(side));
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.FACTORY_BEACON.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.XENIUM_MACHINE.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.POWER_AUGMENTER.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.CREEPER_REPELLER.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.LAUNCHER.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.MARKET.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.PACKAGER.get(),         (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.RESEARCH_BENCH.get(),   (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK,  ModBlockEntities.PACKAGER.get(),         (be, side) ->
                side != null && side.getAxis() == be.getBlockState().getValue(PackagerBlock.FACING).getAxis() ? null : be.tank);
        for (var drill : List.of(ModItems.POWER_DRILL, ModItems.POWER_DRILL_MK2, ModItems.POWER_DRILL_MK3))
            event.registerItem(Capabilities.Energy.ITEM, (stack, access) -> new ItemAccessEnergyHandler(access, ModDataComponents.ENERGY.get(), drill.get().capacity), drill.get());
        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new ItemAccessFluidHandler(access, ModDataComponents.FLUID.get(), CanisterItem.CAPACITY), ModItems.FLUID_CANISTER.get());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.PUMP.get(),             (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.DIMENSIONAL_STORAGE.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.DIMENSIONAL_INTERFACE.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.DIMENSIONAL_INTERFACE.get(), (be, side) -> be);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.BELT_LINK.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.DRONE_PORT.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.PIPE_LINK.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.POWER_LINK.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.PERSONAL_POWER_LINK.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.TRANSFORMER.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.POWERED_BOOKSHELF.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.BREAKER.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.POWER_INTERFACE.get(), (be, side) -> be.energy(side));
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.HYPERTUBE_GATE.get(), (be, side) -> be.energyCap);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.PIPE_LINK.get(), (be, side) -> be.tank(side));
        event.registerItem(Capabilities.Energy.ITEM, (stack, access) -> new ItemAccessEnergyHandler(access, ModDataComponents.ENERGY.get(), ExperienceCharmItem.CAPACITY), ModItems.EXPERIENCE_CHARM.get());
        event.registerItem(Capabilities.Energy.ITEM, (stack, access) -> new ItemAccessEnergyHandler(access, ModDataComponents.ENERGY.get(), PoweredArmorItem.CAPACITY),
                ModItems.BLADE_RUNNERS.get(), ModItems.HOVER_PACK.get(), ModItems.HOVER_PACK_MK2.get());
        // Machine frames delegate to their controller's energy handler, so a pole placed
        // against any frame block (including the top of the machine) can deliver power.
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.MACHINE_FRAME.get(), (be, side) -> {
            if (be.controllerPos.equals(net.minecraft.core.BlockPos.ZERO) || be.getLevel() == null) return null;
            BlockEntity ctrl = be.getLevel().getBlockEntity(be.controllerPos);
            return ctrl instanceof MultiblockBE building ? building.energy() : null;
        });
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MODID);
        registrar.playToClient(
                StoragePayload.TYPE,
                StoragePayload.CODEC,
                StoragePayload::handle);
        registrar.playToClient(
                LinkedStorage.Payload.TYPE,
                LinkedStorage.Payload.CODEC,
                LinkedStorage.Payload::handle);
        registrar.playToClient(
                OverviewPayload.TYPE,
                OverviewPayload.CODEC,
                OverviewPayload::handle);
        registrar.playToServer(
                OverviewRequestPayload.TYPE,
                OverviewRequestPayload.CODEC,
                OverviewRequestPayload::handle);
        registrar.playToServer(
                StorageClickPayload.TYPE,
                StorageClickPayload.CODEC,
                StorageClickPayload::handle);
        registrar.playToServer(
                BlueprintPayload.TYPE,
                BlueprintPayload.CODEC,
                BlueprintPayload::handle);
        registrar.playToServer(
                CopyMachinePayload.TYPE,
                CopyMachinePayload.CODEC,
                CopyMachinePayload::handle);
        registrar.playToServer(
                DismantlePayload.TYPE,
                DismantlePayload.CODEC,
                DismantlePayload::handle);
        registrar.playToServer(
                SelectMachinePayload.TYPE,
                SelectMachinePayload.CODEC,
                SelectMachinePayload::handle);
        registrar.playToServer(
                SelectRecipePayload.TYPE,
                SelectRecipePayload.CODEC,
                SelectRecipePayload::handle);
        registrar.playToServer(
                CyclePlannerTierPayload.TYPE,
                CyclePlannerTierPayload.CODEC,
                CyclePlannerTierPayload::handle);
        registrar.playToServer(
                RotatePlacementPayload.TYPE,
                RotatePlacementPayload.CODEC,
                RotatePlacementPayload::handle);
        registrar.playToServer(
                TogglePlannerModePayload.TYPE,
                TogglePlannerModePayload.CODEC,
                TogglePlannerModePayload::handle);
        registrar.playToServer(
                ToolBeltPayload.TYPE,
                ToolBeltPayload.CODEC,
                ToolBeltPayload::handle);
        registrar.playToServer(
                ToolLengthPayload.TYPE,
                ToolLengthPayload.CODEC,
                ToolLengthPayload::handle);
        registrar.playToServer(
                UndoPayload.TYPE,
                UndoPayload.CODEC,
                UndoPayload::handle);
        registrar.playToServer(
                LauncherPayload.TYPE,
                LauncherPayload.CODEC,
                LauncherPayload::handle);
        registrar.playToServer(
                TruckRoutePayload.TYPE,
                TruckRoutePayload.CODEC,
                TruckRoutePayload::handle);
        registrar.playToServer(
                VehiclesPayload.Request.TYPE,
                VehiclesPayload.Request.CODEC,
                VehiclesPayload.Request::handle);
        registrar.playToClient(
                VehiclesPayload.TYPE,
                VehiclesPayload.CODEC,
                VehiclesPayload::handle);
        registrar.playToClient(
                MarkPayload.TYPE,
                MarkPayload.CODEC,
                MarkPayload::handle);
    }
}
