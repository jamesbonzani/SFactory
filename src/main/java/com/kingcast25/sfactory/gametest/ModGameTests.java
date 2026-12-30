package com.kingcast25.sfactory.gametest;

import net.minecraft.world.item.crafting.RecipeType;
import com.kingcast25.sfactory.network.VehiclesPayload;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import com.kingcast25.sfactory.world.Radiation;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.PoweredBookshelfBlockEntity;
import com.kingcast25.sfactory.block.entity.NuclearPowerPlantBlockEntity;
import com.kingcast25.sfactory.block.entity.SteamTurbineBlockEntity;
import com.kingcast25.sfactory.screen.FluidExtractorMenu;
import com.kingcast25.sfactory.block.entity.MergerBlockEntity;
import com.kingcast25.sfactory.block.entity.BreakerBlockEntity;
import com.kingcast25.sfactory.block.BreakerBlock;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.Mob;
import com.kingcast25.sfactory.block.entity.CreeperRepellerBlockEntity;
import com.kingcast25.sfactory.block.entity.PersonalPowerLinkBlockEntity;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import com.kingcast25.sfactory.block.entity.SplitterBlockEntity;
import com.kingcast25.sfactory.block.ConveyorShape;
import com.kingcast25.sfactory.entity.Drone;
import com.kingcast25.sfactory.block.entity.DronePortBlockEntity;
import com.kingcast25.sfactory.screen.DronePortMenu;
import com.kingcast25.sfactory.item.ToolBeltItem;

import com.kingcast25.sfactory.block.entity.GreenhouseBlockEntity;
import com.kingcast25.sfactory.init.ModEntities;
import com.kingcast25.sfactory.block.LauncherBlock;
import com.kingcast25.sfactory.block.entity.LauncherBlockEntity;
import com.kingcast25.sfactory.entity.ZiplineRide;
import net.minecraft.world.effect.MobEffects;
import com.kingcast25.sfactory.entity.Truck;
import com.kingcast25.sfactory.entity.TruckRoute;
import com.kingcast25.sfactory.item.WireItem;
import com.kingcast25.sfactory.block.entity.TruckStationBlockEntity;
import com.kingcast25.sfactory.block.TruckStationBlock;
import net.minecraft.world.item.component.ItemContainerContents;
import com.kingcast25.sfactory.block.entity.StorageContainerBlockEntity;
import com.kingcast25.sfactory.block.entity.BulkBinBlockEntity;
import com.kingcast25.sfactory.block.StorageContainerBlock;
import com.kingcast25.sfactory.block.BulkBinBlock;
import com.kingcast25.sfactory.entity.BlastCharge;
import net.minecraft.world.level.block.LeavesBlock;
import com.kingcast25.sfactory.item.ChainsawItem;
import java.util.Comparator;
import com.kingcast25.sfactory.item.Undo;
import com.kingcast25.sfactory.block.entity.BlockCutterBlockEntity;
import com.kingcast25.sfactory.screen.BlockCutterMenu;
import com.kingcast25.sfactory.recipe.VanillaRecipe;
import com.kingcast25.sfactory.item.ConstructionToolItem;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.item.BucketItem;
import java.util.stream.Stream;
import java.util.regex.Pattern;
import java.nio.file.Path;
import java.nio.file.Files;
import java.net.URISyntaxException;
import java.io.IOException;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import java.util.HashMap;
import com.kingcast25.sfactory.block.entity.PowerInterfaceBlockEntity;
import com.kingcast25.sfactory.block.PowerInterfaceBlock;
import com.kingcast25.sfactory.block.entity.Monitored;
import com.kingcast25.sfactory.block.entity.Average;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.world.level.ChunkPos;
import java.util.OptionalInt;
import com.kingcast25.sfactory.screen.MarketMenu;
import com.kingcast25.sfactory.world.Market;
import com.kingcast25.sfactory.block.entity.MarketBlockEntity;
import com.kingcast25.sfactory.block.entity.FactoryBeaconBlockEntity;
import com.kingcast25.sfactory.block.entity.Running;
import net.minecraft.world.Container;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.kingcast25.sfactory.item.PoweredArmorItem;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.GlobalPos;
import com.kingcast25.sfactory.world.Links;
import com.kingcast25.sfactory.block.entity.HypertubeGateBlockEntity;
import com.kingcast25.sfactory.block.entity.LinkBlockEntity;
import com.kingcast25.sfactory.block.entity.BeltLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.PipeLinkBlockEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.scores.PlayerTeam;
import com.kingcast25.sfactory.network.StorageClickPayload;
import com.kingcast25.sfactory.screen.StorageMenu;
import com.kingcast25.sfactory.item.BuildingStock;
import net.neoforged.neoforge.transfer.item.ItemResource;
import com.kingcast25.sfactory.world.DimensionalStorage;
import com.kingcast25.sfactory.world.AlienTrade;
import com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity;
import com.kingcast25.sfactory.block.entity.DimensionalStorageBlockEntity;
import com.kingcast25.sfactory.block.LinkBlock;
import net.minecraft.server.level.ServerLevel;
import java.util.UUID;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import com.kingcast25.sfactory.init.ModBuilding;
import com.kingcast25.sfactory.item.Painting;
import com.kingcast25.sfactory.block.SplitterBlock;
import net.minecraft.world.item.DyeColor;
import com.kingcast25.sfactory.block.building.RailingBlock;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.EquipmentSlot;
import com.kingcast25.sfactory.item.JetpackItem;
import com.kingcast25.sfactory.item.CanisterItem;
import com.kingcast25.sfactory.block.entity.PackagerBlockEntity;
import com.kingcast25.sfactory.block.entity.XeniumMachineBlockEntity;
import com.kingcast25.sfactory.init.ModDataMaps;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.LiquidBlock;
import com.kingcast25.sfactory.block.entity.FuelGeneratorBlockEntity;
import com.kingcast25.sfactory.block.entity.RefineryBlockEntity;
import com.kingcast25.sfactory.recipe.RefineryRecipe;
import com.kingcast25.sfactory.init.ModFluids;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.InlinePipeBlock;
import com.kingcast25.sfactory.block.PipeBlock;
import com.kingcast25.sfactory.block.entity.CoalGeneratorBlockEntity;
import com.kingcast25.sfactory.block.entity.FluidBufferBlockEntity;
import com.kingcast25.sfactory.block.entity.FluidExtractorBlockEntity;
import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import com.kingcast25.sfactory.block.entity.PumpBlockEntity;
import com.kingcast25.sfactory.block.entity.ValveBlockEntity;
import com.kingcast25.sfactory.block.entity.PipeMeterBlockEntity;
import com.kingcast25.sfactory.block.BeltWallBlock;
import com.kingcast25.sfactory.block.PowerConnectorBlock;
import com.kingcast25.sfactory.block.entity.DisplayBlockEntity;
import com.kingcast25.sfactory.block.DisplayBlock;
import com.kingcast25.sfactory.block.entity.BeltMeterBlockEntity;
import com.kingcast25.sfactory.fluid.PipeNetworks;
import com.kingcast25.sfactory.init.ModDataComponents;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import com.kingcast25.sfactory.world.Purity;
import com.kingcast25.sfactory.recipe.FoundryRecipe;
import com.kingcast25.sfactory.recipe.ManufacturerRecipe;
import com.kingcast25.sfactory.block.entity.FilterSplitterBlockEntity;
import com.kingcast25.sfactory.block.entity.FoundryBlockEntity;
import com.kingcast25.sfactory.block.entity.ManufacturerBlockEntity;
import com.kingcast25.sfactory.block.entity.BeltBlockEntity;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.block.entity.ConveyorBlockEntity;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.BeltJunctionBlock;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.MultiblockTemplates;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.ResourceNodeBlock;
import com.kingcast25.sfactory.block.entity.AssemblerBlockEntity;
import com.kingcast25.sfactory.block.entity.BiomassBurnerBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerStorageBlockEntity;
import com.kingcast25.sfactory.block.entity.ConstructorBlockEntity;
import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.block.entity.MinerBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.block.entity.SmelterBlockEntity;
import com.kingcast25.sfactory.block.entity.BlenderBlockEntity;
import com.kingcast25.sfactory.recipe.BlenderRecipe;
import com.kingcast25.sfactory.block.entity.Transfer;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.block.multiblock.GeneratorBlock;
import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.init.ModRecipeTypes;
import com.kingcast25.sfactory.item.BlueprintCacheItem;
import com.kingcast25.sfactory.block.building.BundleCornerBlock;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.kingcast25.sfactory.block.entity.DimensionalInterfaceBlockEntity;
import com.kingcast25.sfactory.item.Blueprint;
import com.kingcast25.sfactory.item.BlueprintItem;
import com.kingcast25.sfactory.item.BuildGunItem;
import com.kingcast25.sfactory.item.ConveyorPlannerItem;
import com.kingcast25.sfactory.item.RebarCaseItem;
import com.kingcast25.sfactory.item.MarkUpgrade;
import com.kingcast25.sfactory.item.NodeScannerItem;
import com.kingcast25.sfactory.item.PlacementRotation;
import com.kingcast25.sfactory.item.PoleCharging;
import com.kingcast25.sfactory.item.PowerDrillItem;
import com.kingcast25.sfactory.block.entity.ResearchBenchBlockEntity;
import com.kingcast25.sfactory.init.ModWorld;
import com.kingcast25.sfactory.recipe.Alternates;
import com.kingcast25.sfactory.recipe.ConstructorRecipe;
import com.kingcast25.sfactory.world.PoleWires;
import com.kingcast25.sfactory.world.PowerFlow;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.recipe.MinerRecipe;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.recipe.SmelterRecipe;
import com.kingcast25.sfactory.routing.ConveyorRoute;
import com.kingcast25.sfactory.routing.RouteMode;
import com.kingcast25.sfactory.screen.ConstructorMenu;
import com.kingcast25.sfactory.screen.ResearchBenchMenu;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import net.minecraft.advancements.AdvancementHolder;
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
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Vec3i;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Supplier;
import java.util.Map;
import java.util.function.Function;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.IntStream;

/** In-game tests. Run with: ./gradlew runGameTestServer */
public class ModGameTests {

    private static final Identifier IRON_PLATE_RECIPE =
            Identifier.fromNamespaceAndPath(SFactory.MODID, "construct_iron_plate");

    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, SFactory.MODID);

    static {
        FUNCTIONS.register("smelter_smelts_iron", () -> ModGameTests::smelterSmeltsIron);
        FUNCTIONS.register("long_line_carries_power", () -> ModGameTests::longLineCarriesPower);
        FUNCTIONS.register("burner_makes_power", () -> ModGameTests::burnerMakesPower);
        FUNCTIONS.register("survival_reaches_everything", () -> ModGameTests::survivalReachesEverything);
        FUNCTIONS.register("wires_cost_and_refund", () -> ModGameTests::wiresCostAndRefund);
        FUNCTIONS.register("wires_suggest_free_ends", () -> ModGameTests::wiresSuggestFreeEnds);
        FUNCTIONS.register("tiers_keep_exact_time", () -> ModGameTests::tiersKeepExactTime);
        FUNCTIONS.register("gold_wire_replaces_aurite", () -> ModGameTests::goldWireReplacesAurite);
        FUNCTIONS.register("trucks_carry_riders", () -> ModGameTests::trucksCarryRiders);
        FUNCTIONS.register("wires_carry_power", () -> ModGameTests::wiresCarryPower);
        FUNCTIONS.register("power_storage_evens_out", () -> ModGameTests::powerStorageEvensOut);
        FUNCTIONS.register("drones_carry_both_ways", () -> ModGameTests::dronesCarryBothWays);
        FUNCTIONS.register("drones_follow_routes", () -> ModGameTests::dronesFollowRoutes);
        FUNCTIONS.register("drones_do_what_stops_say", () -> ModGameTests::dronesDoWhatStopsSay);
        FUNCTIONS.register("splitter_at_machine_outlet", () -> ModGameTests::splitterAtMachineOutlet);
        FUNCTIONS.register("planner_turns_out_of_splitters", () -> ModGameTests::plannerTurnsOutOfSplitters);
        FUNCTIONS.register("tools_use_linked_storage", () -> ModGameTests::toolsUseLinkedStorage);
        if (ModList.get().isLoaded("ae2")) FUNCTIONS.register("ae2_uses_dimensional_storage", () -> Ae2GameTests::ae2UsesDimensionalStorage);
        if (ModList.get().isLoaded("ae2")) FUNCTIONS.register("tools_use_ae2_network", () -> Ae2GameTests::toolsUseAe2Network);
        FUNCTIONS.register("wire_places_poles", () -> ModGameTests::wirePlacesPoles);
        FUNCTIONS.register("rotate_before_placing", () -> ModGameTests::rotateBeforePlacing);
        FUNCTIONS.register("slopes_get_feet", () -> ModGameTests::slopesGetFeet);
        FUNCTIONS.register("planner_joins_ports_beside", () -> ModGameTests::plannerJoinsPortsBeside);
        FUNCTIONS.register("junctions_fit_belts", () -> ModGameTests::junctionsFitBelts);
        FUNCTIONS.register("planned_belts_deliver", () -> ModGameTests::plannedBeltsDeliver);
        FUNCTIONS.register("planner_finds_ports", () -> ModGameTests::plannerFindsPorts);
        FUNCTIONS.register("planner_modes", () -> ModGameTests::plannerModes);
        FUNCTIONS.register("pipes_carry_their_rate", () -> ModGameTests::pipesCarryTheirRate);
        FUNCTIONS.register("pumps_lift_fluid", () -> ModGameTests::pumpsLiftFluid);
        FUNCTIONS.register("buffers_add_no_lift", () -> ModGameTests::buffersAddNoLift);
        FUNCTIONS.register("poles_upgrade", () -> ModGameTests::polesUpgrade);
        FUNCTIONS.register("transmission_lines", () -> ModGameTests::transmissionLines);
        FUNCTIONS.register("construction_tool_places", () -> ModGameTests::constructionToolPlaces);
        FUNCTIONS.register("block_cutter_cuts", () -> ModGameTests::blockCutterCuts);
        FUNCTIONS.register("blender_mixes_and_brews", () -> ModGameTests::blenderMixesAndBrews);
        FUNCTIONS.register("smelter_smelts_like_a_furnace", () -> ModGameTests::smelterSmeltsLikeAFurnace);
        FUNCTIONS.register("gun_builds_generators", () -> ModGameTests::gunBuildsGenerators);
        FUNCTIONS.register("valves_limit_and_point", () -> ModGameTests::valvesLimitAndPoint);
        FUNCTIONS.register("two_fluids_stop_the_line", () -> ModGameTests::twoFluidsStopTheLine);
        FUNCTIONS.register("buffers_level_out_and_keep_contents", () -> ModGameTests::buffersLevelOutAndKeepContents);
        FUNCTIONS.register("water_reaches_generator", () -> ModGameTests::waterReachesGenerator);
        FUNCTIONS.register("old_pipes_wake_up", () -> ModGameTests::oldPipesWakeUp);
        FUNCTIONS.register("planned_pipes_stay_apart", () -> ModGameTests::plannedPipesStayApart);
        FUNCTIONS.register("higher_marks_replace_lower", () -> ModGameTests::higherMarksReplaceLower);
        FUNCTIONS.register("miner_mines_node", () -> ModGameTests::minerMinesNode);
        FUNCTIONS.register("miner_recipes_take_any_block", () -> ModGameTests::minerRecipesTakeAnyBlock);
        FUNCTIONS.register("lifts_carry_both_ways", () -> ModGameTests::liftsCarryBothWays);
        FUNCTIONS.register("lifts_touch_junctions", () -> ModGameTests::liftsTouchJunctions);
        FUNCTIONS.register("lifts_and_junctions_line_up", () -> ModGameTests::liftsAndJunctionsLineUp);
        FUNCTIONS.register("lifts_form_columns", () -> ModGameTests::liftsFormColumns);
        FUNCTIONS.register("lifts_fill_between_ends", () -> ModGameTests::liftsFillBetweenEnds);
        FUNCTIONS.register("lifts_turn_to_belts", () -> ModGameTests::liftsTurnToBelts);
        FUNCTIONS.register("planner_uses_lifts", () -> ModGameTests::plannerUsesLifts);
        FUNCTIONS.register("manufacturer_takes_three_parts", () -> ModGameTests::manufacturerTakesThreeParts);
        FUNCTIONS.register("filter_splitter_sorts", () -> ModGameTests::filterSplitterSorts);
        FUNCTIONS.register("magnet_pulls_items", () -> ModGameTests::magnetPullsItems);
        FUNCTIONS.register("tool_belt_swaps", () -> ModGameTests::toolBeltSwaps);
        FUNCTIONS.register("foundry_makes_steel", () -> ModGameTests::foundryMakesSteel);
        FUNCTIONS.register("miners_dig_at_their_rate", () -> ModGameTests::minersDigAtTheirRate);
        FUNCTIONS.register("hand_crafting_is_never_cheaper", () -> ModGameTests::handCraftingIsNeverCheaper);
        FUNCTIONS.register("machines_use_full_amounts", () -> ModGameTests::machinesUseFullAmounts);
        FUNCTIONS.register("belts_carry_their_rate", () -> ModGameTests::beltsCarryTheirRate);
        FUNCTIONS.register("iron_plate_line", () -> ModGameTests::ironPlateLine);
        FUNCTIONS.register("constructor_filters_and_saves", () -> ModGameTests::constructorFiltersAndSaves);
        FUNCTIONS.register("constructor_menu_and_recipe_change", () -> ModGameTests::constructorMenuAndRecipeChange);
        FUNCTIONS.register("oil_becomes_power", () -> ModGameTests::oilBecomesPower);
        FUNCTIONS.register("bauxite_becomes_casing", () -> ModGameTests::bauxiteBecomesCasing);
        FUNCTIONS.register("byproduct_blocks_refinery", () -> ModGameTests::byproductBlocksRefinery);
        FUNCTIONS.register("advancements_unlock_tiers", () -> ModGameTests::advancementsUnlockTiers);
        FUNCTIONS.register("pipes_accept_pushes", () -> ModGameTests::pipesAcceptPushes);
        FUNCTIONS.register("clock_sets_speed", () -> ModGameTests::clockSetsSpeed);
        FUNCTIONS.register("packager_fills_and_empties", () -> ModGameTests::packagerFillsAndEmpties);
        FUNCTIONS.register("jetpack_flies_on_fuel", () -> ModGameTests::jetpackFliesOnFuel);
        FUNCTIONS.register("power_drill_digs_around", () -> ModGameTests::powerDrillDigsAround);
        FUNCTIONS.register("gear_digs_by_tier", () -> ModGameTests::gearDigsByTier);
        FUNCTIONS.register("power_crosses_unloaded_poles", () -> ModGameTests::powerCrossesUnloadedPoles);
        FUNCTIONS.register("poles_charge_items", () -> ModGameTests::polesChargeItems);
        FUNCTIONS.register("rebar_gun_shoots", () -> ModGameTests::rebarGunShoots);
        FUNCTIONS.register("building_blocks_have_data", () -> ModGameTests::buildingBlocksHaveData);
        FUNCTIONS.register("painting_and_railings", () -> ModGameTests::paintingAndRailings);
        FUNCTIONS.register("planned_pipes_find_ports", () -> ModGameTests::plannedPipesFindPorts);
        FUNCTIONS.register("planned_pipes_join_ends", () -> ModGameTests::plannedPipesJoinEnds);
        FUNCTIONS.register("dyes_colour_belt_lines", () -> ModGameTests::dyesColourBeltLines);
        FUNCTIONS.register("belts_run_through_walls", () -> ModGameTests::beltsRunThroughWalls);
        FUNCTIONS.register("research_teaches_recipes", () -> ModGameTests::researchTeachesRecipes);
        FUNCTIONS.register("engineer_works_and_trades", () -> ModGameTests::engineerWorksAndTrades);
        FUNCTIONS.register("crash_sites_hold_drives", () -> ModGameTests::crashSitesHoldDrives);
        FUNCTIONS.register("hogs_stay_hogs", () -> ModGameTests::hogsStayHogs);
        FUNCTIONS.register("miners_dig_their_rate", () -> ModGameTests::minersDigTheirRate);
        FUNCTIONS.register("nodes_bring_cave_spiders", () -> ModGameTests::nodesBringCaveSpiders);
        FUNCTIONS.register("assembler_line", () -> ModGameTests::assemblerLine);
        FUNCTIONS.register("build_gun_copies_machine", () -> ModGameTests::buildGunCopiesMachine);
        FUNCTIONS.register("build_gun_refunds", () -> ModGameTests::buildGunRefunds);
        FUNCTIONS.register("dismantling_refunds", () -> ModGameTests::dismantlingRefunds);
        FUNCTIONS.register("dismantling_takes_line", () -> ModGameTests::dismantlingTakesLine);
        FUNCTIONS.register("steel_smelter_is_faster", () -> ModGameTests::steelSmelterIsFaster);
        FUNCTIONS.register("broken_burner_drops_fuel", () -> ModGameTests::brokenBurnerDropsFuel);
        FUNCTIONS.register("scanner_finds_free_nodes", () -> ModGameTests::scannerFindsFreeNodes);
        FUNCTIONS.register("old_names_still_load", () -> ModGameTests::oldNamesStillLoad);
        FUNCTIONS.register("blueprints_build_copies", () -> ModGameTests::blueprintsBuildCopies);
        FUNCTIONS.register("amplifier_doubles", () -> ModGameTests::amplifierDoubles);
        FUNCTIONS.register("old_amplifier_stays", () -> ModGameTests::oldAmplifierStays);
        FUNCTIONS.register("amplifiers_add_up", () -> ModGameTests::amplifiersAddUp);
        FUNCTIONS.register("zipline_follows_power", () -> ModGameTests::ziplineFollowsPower);
        FUNCTIONS.register("launcher_throws_to_catcher", () -> ModGameTests::launcherThrowsToCatcher);
        FUNCTIONS.register("launcher_aims_in_range", () -> ModGameTests::launcherAimsInRange);
        FUNCTIONS.register("big_water_extractor", () -> ModGameTests::bigWaterExtractor);
        FUNCTIONS.register("altars_give_relics", () -> ModGameTests::altarsGiveRelics);
        FUNCTIONS.register("interface_opens_storage", () -> ModGameTests::interfaceOpensStorage);
        FUNCTIONS.register("blueprints_leave_out", () -> ModGameTests::blueprintsLeaveOut);
        FUNCTIONS.register("blueprints_mirror_lines", () -> ModGameTests::blueprintsMirrorLines);
        FUNCTIONS.register("blueprints_mirror_machines", () -> ModGameTests::blueprintsMirrorMachines);
        FUNCTIONS.register("blueprint_cache_builds", () -> ModGameTests::blueprintCacheBuilds);
        FUNCTIONS.register("blocks_drop_themselves", () -> ModGameTests::blocksDropThemselves);
        FUNCTIONS.register("blueprints_link_what_they_build", () -> ModGameTests::blueprintsLinkWhatTheyBuild);
        FUNCTIONS.register("running_buildings_show_it", () -> ModGameTests::runningBuildingsShowIt);
        FUNCTIONS.register("storage_is_shared", () -> ModGameTests::storageIsShared);
        FUNCTIONS.register("storage_survives_saving", () -> ModGameTests::storageSurvivesSaving);
        FUNCTIONS.register("links_reach_other_dimensions", () -> ModGameTests::linksReachOtherDimensions);
        FUNCTIONS.register("wrench_relinks", () -> ModGameTests::wrenchRelinks);
        FUNCTIONS.register("drone_ports_have_names", () -> ModGameTests::dronePortsHaveNames);
        FUNCTIONS.register("branches_show_true_flow", () -> ModGameTests::branchesShowTrueFlow);
        FUNCTIONS.register("redstone_opens_valves_partly", () -> ModGameTests::redstoneOpensValvesPartly);
        FUNCTIONS.register("pipe_meter_shows_flow", () -> ModGameTests::pipeMeterShowsFlow);
        FUNCTIONS.register("belt_meter_counts", () -> ModGameTests::beltMeterCounts);
        FUNCTIONS.register("slow_generators_make_less", () -> ModGameTests::slowGeneratorsMakeLess);
        FUNCTIONS.register("power_goes_through_walls", () -> ModGameTests::powerGoesThroughWalls);
        FUNCTIONS.register("display_lists_meters", () -> ModGameTests::displayListsMeters);
        FUNCTIONS.register("personal_link_charges_anywhere", () -> ModGameTests::personalLinkChargesAnywhere);
        FUNCTIONS.register("gates_send_players", () -> ModGameTests::gatesSendPlayers);
        FUNCTIONS.register("powered_gear_works", () -> ModGameTests::poweredGearWorks);
        FUNCTIONS.register("gun_upgrades_machines", () -> ModGameTests::gunUpgradesMachines);
        FUNCTIONS.register("beacons_hold_chunks", () -> ModGameTests::beaconsHoldChunks);
        FUNCTIONS.register("market_trades", () -> ModGameTests::marketTrades);
        FUNCTIONS.register("market_prices_add_up", () -> ModGameTests::marketPricesAddUp);
        FUNCTIONS.register("averages_forget", () -> ModGameTests::averagesForget);
        FUNCTIONS.register("overview_adds_up", () -> ModGameTests::overviewAddsUp);
        FUNCTIONS.register("buildings_say_why_they_stop", () -> ModGameTests::buildingsSayWhyTheyStop);
        FUNCTIONS.register("other_mods_join_the_line", () -> ModGameTests::otherModsJoinTheLine);
        FUNCTIONS.register("redstone_stops_buildings", () -> ModGameTests::redstoneStopsBuildings);
        FUNCTIONS.register("comparators_read_buildings", () -> ModGameTests::comparatorsReadBuildings);
        FUNCTIONS.register("machines_collide_like_their_model", () -> ModGameTests::machinesCollideLikeTheirModel);
        FUNCTIONS.register("storage_keeps_and_gives", () -> ModGameTests::storageKeepsAndGives);
        FUNCTIONS.register("trucks_load_and_unload", () -> ModGameTests::trucksLoadAndUnload);
        FUNCTIONS.register("truck_routes_can_be_copied", () -> ModGameTests::truckRoutesCanBeCopied);
        FUNCTIONS.register("trucks_queue", () -> ModGameTests::trucksQueue);
        FUNCTIONS.register("stations_refuel_trucks", () -> ModGameTests::stationsRefuelTrucks);
        FUNCTIONS.register("stations_refuel_unloaded_trucks", () -> ModGameTests::stationsRefuelUnloadedTrucks);
        FUNCTIONS.register("stations_serve_beside_loaded_land", () -> ModGameTests::stationsServeBesideLoadedLand);
        FUNCTIONS.register("powered_stations_hold_trucks", () -> ModGameTests::poweredStationsHoldTrucks);
        FUNCTIONS.register("trucks_drive_their_route", () -> ModGameTests::trucksDriveTheirRoute);
        FUNCTIONS.register("undo_takes_down_builds", () -> ModGameTests::undoTakesDownBuilds);
        FUNCTIONS.register("chainsaw_fells_trees", () -> ModGameTests::chainsawFellsTrees);
        FUNCTIONS.register("blast_charges_mine", () -> ModGameTests::blastChargesMine);
        FUNCTIONS.register("greenhouse_grows", () -> ModGameTests::greenhouseGrows);
        FUNCTIONS.register("guide_is_complete", () -> ModGameTests::guideIsComplete);
        FUNCTIONS.register("blocks_stop_rain", () -> ModGameTests::blocksStopRain);
        FUNCTIONS.register("rebar_case_feeds_gun", () -> ModGameTests::rebarCaseFeedsGun);
        FUNCTIONS.register("wire_places_connectors", () -> ModGameTests::wirePlacesConnectors);
        FUNCTIONS.register("planner_builds_lines", () -> ModGameTests::plannerBuildsLines);
        FUNCTIONS.register("repeller_stops_creepers", () -> ModGameTests::repellerStopsCreepers);
        FUNCTIONS.register("priority_merger_waits", () -> ModGameTests::priorityMergerWaits);
        FUNCTIONS.register("breakers_trip_in_order", () -> ModGameTests::breakersTripInOrder);
        FUNCTIONS.register("nuclear_power", () -> ModGameTests::nuclearPower);
        FUNCTIONS.register("plutonium_burns", () -> ModGameTests::plutoniumBurns);
        FUNCTIONS.register("steam_turns_turbines", () -> ModGameTests::steamTurnsTurbines);
        FUNCTIONS.register("weak_poles_limit_lines", () -> ModGameTests::weakPolesLimitLines);
        FUNCTIONS.register("power_flow_adds_up", () -> ModGameTests::powerFlowAddsUp);
        FUNCTIONS.register("storage_behind_weak_pole", () -> ModGameTests::storageBehindWeakPole);
        FUNCTIONS.register("hv_line_carries_more", () -> ModGameTests::hvLineCarriesMore);
        FUNCTIONS.register("alien_trades_are_fair", () -> ModGameTests::alienTradesAreFair);
        FUNCTIONS.register("rocket_flies", () -> ModGameTests::rocketFlies);
        FUNCTIONS.register("xenium_infuses", () -> ModGameTests::xeniumInfuses);
        FUNCTIONS.register("duplicator_copies", () -> ModGameTests::duplicatorCopies);
        FUNCTIONS.register("augmenter_adds_power", () -> ModGameTests::augmenterAddsPower);
        FUNCTIONS.register("mossbacks_are_neutral", () -> ModGameTests::mossbacksAreNeutral);
        FUNCTIONS.register("belts_carry_mobs", () -> ModGameTests::beltsCarryMobs);
        FUNCTIONS.register("trucks_and_drones_are_told_apart", () -> ModGameTests::trucksAndDronesAreToldApart);
        FUNCTIONS.register("beacons_follow_line", () -> ModGameTests::beaconsFollowLine);
        FUNCTIONS.register("radiation_hurts", () -> ModGameTests::radiationHurts);
        FUNCTIONS.register("powered_bookshelf", () -> ModGameTests::poweredBookshelf);
        FUNCTIONS.register("charm_doubles_experience", () -> ModGameTests::charmDoublesExperience);
        FUNCTIONS.register("planner_leaves_line_mode", () -> ModGameTests::plannerLeavesLineMode);
        FUNCTIONS.register("cave_nodes_are_rich", () -> ModGameTests::caveNodesAreRich);
    }

    public static void register(IEventBus modBus) {
        FUNCTIONS.register(modBus);
        modBus.addListener(ModGameTests::registerTests);
        if (GameTestHooks.isGametestEnabled()) modBus.addListener(ModGameTests::registerOtherMod);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(
                Identifier.fromNamespaceAndPath(SFactory.MODID, "default"));
        for (DeferredHolder<Consumer<GameTestHelper>, ? extends Consumer<GameTestHelper>> fn : FUNCTIONS.getEntries()) {
            event.registerTest(fn.getId(), new FunctionGameTestInstance(fn.getKey(), new TestData<>(
                    env, Level.OVERWORLD, Identifier.withDefaultNamespace("empty"),
                    1200, 0, true, Rotation.NONE, false, 1, 1, false, 16)));
        }
    }

    /** Only the chunk of the test's corner ticks entities by itself, and a test can lie across a chunk border. */
    private static void tickEntities(GameTestHelper helper) {
        BlockPos from = helper.absolutePos(BlockPos.ZERO), to = helper.absolutePos(new BlockPos(8, 0, 8));
        for (int x = from.getX() >> 4; x <= to.getX() >> 4; x++) {
            for (int z = from.getZ() >> 4; z <= to.getZ() >> 4; z++) helper.getLevel().setChunkForced(x, z, true);
        }
    }

    /** Places frames and controller the way the Build Gun does, then forms the machine. Faces north. */
    private static <T extends MultiblockBE> T build(
            GameTestHelper helper, AbstractMultiblockControllerBlock block, MachineTier tier, BlockPos controller, Class<T> type) {
        return build(helper, block, tier, controller, Direction.NORTH, type);
    }

    private static <T extends MultiblockBE> T build(
            GameTestHelper helper, AbstractMultiblockControllerBlock block, MachineTier tier, BlockPos controller,
            Direction facing, Class<T> type) {
        for (MultiblockTemplate.WorldEntry entry : block.getTemplate().getWorldEntries(controller, facing)) {
            helper.setBlock(entry.pos(), entry.role() == MultiblockTemplate.BlockRole.CONTROLLER
                    ? block.defaultBlockState().setValue(AbstractMultiblockControllerBlock.FACING, facing)
                    : ModBlocks.frameBlockForTier(tier).defaultBlockState());
        }
        T machine = helper.getBlockEntity(controller, type);
        helper.assertTrue(block.tryForm(helper.getLevel(), helper.absolutePos(controller), facing, machine),
                "machine did not form");
        return machine;
    }

    private static BiomassBurnerBlockEntity burner(GameTestHelper helper, BlockPos pos) {
        return build(helper, ModBlocks.BIOMASS_BURNER.get(), MachineTier.BASIC, pos, BiomassBurnerBlockEntity.class);
    }

    /** Burner → connector on a wall → pass-through in the next wall → miner. */
    private static void powerGoesThroughWalls(GameTestHelper helper) {
        BlockPos source = new BlockPos(0, 1, 0), connector = new BlockPos(3, 2, 0), through = new BlockPos(5, 2, 0), minerPos = new BlockPos(7, 1, 0);
        BiomassBurnerBlockEntity burner = burner(helper, source);
        helper.setBlock(connector.south(), Blocks.STONE);
        helper.setBlock(connector, ModBlocks.POWER_CONNECTOR.get().defaultBlockState().setValue(PowerConnectorBlock.FACING, Direction.SOUTH));
        for (int y = 1; y <= 3; y++) helper.setBlock(new BlockPos(5, y, 0), Blocks.STONE);
        helper.setBlock(through, ModBlocks.POWER_PASS_THROUGH.get().defaultBlockState().setValue(PowerConnectorBlock.FACING, Direction.EAST));
        helper.setBlock(minerPos, ModBlocks.MINER_MK1.get());
        MinerBlockEntity miner = helper.getBlockEntity(minerPos, MinerBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 16));
        wire(helper, player, source, connector, connector, through, through, minerPos);
        helper.assertTrue(helper.getBlockEntity(through, PowerPoleBlockEntity.class).connections.size() == 2, "the pass-through has "
                + helper.getBlockEntity(through, PowerPoleBlockEntity.class).connections.size() + " wires");
        burner.energyCap.set(10_000);
        helper.succeedWhen(() -> helper.assertTrue(miner.energyCap.getAmountAsInt() > 0, "no power reached the miner"));
    }

    /** At half speed a burner makes half the power, and so burns half the fuel. */
    private static void slowGeneratorsMakeLess(GameTestHelper helper) {
        BiomassBurnerBlockEntity normal = burner(helper, new BlockPos(0, 1, 0)), slow = burner(helper, new BlockPos(6, 1, 0));
        slow.clock().set(Clock.NORMAL / 2);
        for (BiomassBurnerBlockEntity burner : List.of(normal, slow)) burner.inventory.setItem(0, new ItemStack(Items.COAL, 64));
        helper.runAfterDelay(41, () -> {
            int full = normal.energyCap.getAmountAsInt(), half = slow.energyCap.getAmountAsInt();
            helper.assertTrue(full > 0 && Math.abs(2 * half - full) <= 2 * BiomassBurnerBlockEntity.FE_PER_TICK, "made " + full + " and " + half);
            helper.succeed();
        });
    }

    /** Burner → pole → pole → miner and smelter, wired by clicking. */
    private static void wiresCarryPower(GameTestHelper helper) {
        BlockPos source = new BlockPos(0, 1, 0), poleA = new BlockPos(2, 1, 0), poleB = new BlockPos(8, 1, 0);
        BlockPos minerPos = new BlockPos(11, 1, 0), smelterPos = new BlockPos(8, 1, 4);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 11, 3, 5)) helper.setBlock(pos, Blocks.AIR);
        BiomassBurnerBlockEntity burner = burner(helper, source);
        helper.setBlock(poleA, ModBlocks.POWER_POLE.get());
        helper.setBlock(poleB, ModBlocks.POWER_POLE.get());
        helper.setBlock(minerPos, ModBlocks.MINER_MK1.get());
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, smelterPos, SmelterBlockEntity.class);
        MinerBlockEntity miner = helper.getBlockEntity(minerPos, MinerBlockEntity.class);
        PowerPoleBlockEntity pole = helper.getBlockEntity(poleB, PowerPoleBlockEntity.class);

        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 16));
        wire(helper, player, minerPos, poleB.above(2));
        wire(helper, player, source, poleA, poleA.above(), poleB);
        wire(helper, player, poleB, smelterPos.above()); // a frame, not the controller
        helper.assertTrue(pole.connections.size() == 3, "expected 3 wires, got " + pole.connections.size());
        wire(helper, player, poleB, minerPos);
        helper.assertTrue(pole.connections.size() == 2, "wiring the same pair again should remove the wire");
        wire(helper, player, poleB, minerPos);

        burner.energyCap.set(10_000);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(miner.energyCap.getAmountAsInt() > 0
                        && smelter.energyCap.getAmountAsInt() > 0, "no power yet"))
                .thenExecute(() -> helper.setBlock(minerPos, Blocks.AIR))
                .thenWaitUntil(() -> helper.assertTrue(pole.connections.size() == 2, "wire to the broken miner is still there"))
                .thenExecute(() -> {
                    player.setShiftKeyDown(true);
                    wire(helper, player, smelterPos);
                    helper.assertTrue(pole.connections.size() == 1, "sneak-click did not remove the smelter's wire");
                })
                .thenSucceed();
    }

    /** A burner with nothing to do charges the storage; without the burner, the storage runs the smelter. */
    /** Sneaking and using the Build Gun on a storage block links it, and building tools take parts from it. */
    private static void toolsUseLinkedStorage(GameTestHelper helper) {
        ServerPlayer player = builder(helper);
        BlockPos chest = new BlockPos(1, 1, 1), container = new BlockPos(3, 1, 1);
        Item belt = ModItems.CONVEYOR_MK1.get();
        helper.setBlock(chest, Blocks.CHEST);
        helper.getBlockEntity(chest, ChestBlockEntity.class).setItem(0, new ItemStack(belt, 10));
        player.setShiftKeyDown(true);
        place(helper, player, new ItemStack(ModItems.BUILD_GUN.get()), chest, Direction.UP);
        helper.assertTrue(BuildingStock.count(player, belt) == 10, "the chest isn't linked");
        BuildingStock.take(player, belt, 4);
        helper.assertTrue(helper.getBlockEntity(chest, ChestBlockEntity.class).getItem(0).getCount() == 6, "nothing taken from the chest");
        helper.setBlock(container, ModBlocks.STORAGE_CONTAINER.get());
        helper.getBlockEntity(container, StorageContainerBlockEntity.class).setItem(0, new ItemStack(belt, 5));
        place(helper, player, player.getMainHandItem(), container, Direction.UP);
        helper.assertTrue(BuildingStock.count(player, belt) == 5, "the Storage Container isn't linked");
        place(helper, player, player.getMainHandItem(), container, Direction.UP);
        helper.assertTrue(BuildingStock.count(player, belt) == 0, "clicking it again doesn't unlink it");
        helper.succeed();
    }

    /** The planner may turn the first belt right at a splitter's side, as that belt turns by itself. */
    private static void plannerTurnsOutOfSplitters(GameTestHelper helper) {
        BlockPos splitter = new BlockPos(3, 1, 3), chest = new BlockPos(0, 1, 4);
        helper.setBlock(splitter, ModBlocks.SPLITTER.get().defaultBlockState().setValue(BeltJunctionBlock.FACING, Direction.EAST));
        helper.setBlock(chest, Blocks.CHEST);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
        place(helper, player, planner, splitter, Direction.SOUTH);
        ConveyorRoute route = ConveyorPlannerItem.plan(player, planner, helper.absolutePos(chest), Direction.EAST);
        helper.assertTrue(route != null && route.length() == 3, "no short route: " + (route == null ? null : route.positions()));
        place(helper, player, planner, chest, Direction.EAST);
        helper.assertTrue(helper.getBlockState(splitter.south()).getValue(ConveyorBlock.SHAPE) == ConveyorShape.CORNER_RIGHT, "the first belt doesn't turn");
        helper.getBlockEntity(splitter, SplitterBlockEntity.class).setItem(0, new ItemStack(Items.IRON_INGOT));
        helper.succeedWhen(() -> helper.assertContainerContains(chest, Items.IRON_INGOT));
    }

    /** A splitter right at a machine's output port, and a belt that turns to take what leaves its side. */
    private static void splitterAtMachineOutlet(GameTestHelper helper) {
        int y = 2, z = 1;
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, new BlockPos(0, y, z), Direction.SOUTH, SmelterBlockEntity.class);
        helper.setBlock(new BlockPos(2, y, z), ModBlocks.SPLITTER.get().defaultBlockState().setValue(BeltJunctionBlock.FACING, Direction.EAST));
        BlockPos side = new BlockPos(2, y, z + 1), chest = new BlockPos(3, y, z + 1);
        belt(helper, side, Direction.EAST);
        helper.setBlock(chest, Blocks.CHEST);
        helper.assertTrue(helper.getBlockState(side).getValue(ConveyorBlock.SHAPE) == ConveyorShape.CORNER_LEFT, "the belt doesn't turn to the splitter");
        smelter.inventory.setItem(1, new ItemStack(Items.IRON_INGOT, 2));
        helper.succeedWhen(() -> helper.assertContainerContains(chest, Items.IRON_INGOT));
    }

    private static void dronesCarryBothWays(GameTestHelper helper) {
        tickEntities(helper);
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        BlockPos home = new BlockPos(1, 1, 1), away = new BlockPos(7, 1, 7);
        placeAs(helper, helper.getLevel(), helper.absolutePos(home), ModBlocks.DRONE_PORT.get(), Direction.NORTH, player);
        placeAs(helper, helper.getLevel(), helper.absolutePos(away), ModBlocks.DRONE_PORT.get(), Direction.NORTH, player);
        DronePortBlockEntity a = helper.getBlockEntity(home, DronePortBlockEntity.class), b = helper.getBlockEntity(away, DronePortBlockEntity.class);
        a.setItem(DronePortBlockEntity.DRONE, new ItemStack(ModItems.DRONE.get()));
        a.setItem(0, new ItemStack(ModItems.IRON_PLATE.get(), 64));
        b.setItem(0, new ItemStack(ModItems.COPPER_SHEET.get(), 32));
        helper.onEachTick(() -> { a.energyCap.set(10_000); b.energyCap.set(10_000); });
        boolean[] seen = {false, false};
        helper.onEachTick(() -> {
            seen[0] |= !helper.getLevel().getEntitiesOfClass(Drone.class, new AABB(helper.absolutePos(home)).inflate(10)).isEmpty();
            seen[1] |= !a.isHome();
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(b.getItem(DronePortBlockEntity.RECEIVED).is(ModItems.IRON_PLATE.get()) && b.getItem(DronePortBlockEntity.RECEIVED).getCount() == 64, "nothing delivered");
            helper.assertTrue(a.getItem(DronePortBlockEntity.RECEIVED).getCount() == 32 && a.isHome() && b.getItem(0).isEmpty(), "nothing brought back");
            helper.assertTrue(seen[0] && seen[1], "no drone seen");
        });
    }

    /** Home → first stop (takes only plates) → second stop (takes the rest, sends rotors) → home, set in the menu. */
    private static void dronesFollowRoutes(GameTestHelper helper) {
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        BlockPos home = new BlockPos(1, 1, 1), first = new BlockPos(7, 1, 7), second = new BlockPos(1, 1, 7);
        for (BlockPos pos : List.of(home, first, second)) placeAs(helper, helper.getLevel(), helper.absolutePos(pos), ModBlocks.DRONE_PORT.get(), Direction.NORTH, player);
        DronePortBlockEntity a = helper.getBlockEntity(home, DronePortBlockEntity.class), b = helper.getBlockEntity(first, DronePortBlockEntity.class),
                c = helper.getBlockEntity(second, DronePortBlockEntity.class);
        DronePortMenu menu = (DronePortMenu) a.createMenu(0, player.getInventory(), player);
        helper.assertTrue(menu.ports.equals(List.of(helper.absolutePos(first), helper.absolutePos(second))), "wrong ports to pick from: " + menu.ports);
        menu.clickMenuButton(player, 0);
        menu.clickMenuButton(player, 1);
        menu.clickMenuButton(player, 1);
        helper.assertTrue(helper.absolutePos(second).equals(menu.stop(1)), "the second stop was not picked");
        a.filters.setItem(0, new ItemStack(ModItems.IRON_PLATE.get()));
        a.setItem(DronePortBlockEntity.DRONE, new ItemStack(ModItems.DRONE.get()));
        a.setItem(0, new ItemStack(ModItems.IRON_PLATE.get(), 64));
        a.setItem(1, new ItemStack(ModItems.COPPER_SHEET.get(), 16));
        c.setItem(0, new ItemStack(ModItems.ROTOR.get(), 8));
        helper.onEachTick(() -> a.energyCap.set(10_000));
        helper.succeedWhen(() -> {
            helper.assertTrue(a.getItem(DronePortBlockEntity.RECEIVED).is(ModItems.ROTOR.get()) && a.isHome(), "nothing brought home");
            helper.assertTrue(b.getItem(DronePortBlockEntity.RECEIVED).getCount() == 64 && b.getItem(DronePortBlockEntity.RECEIVED + 1).isEmpty(), "the first stop got the wrong items");
            helper.assertTrue(c.getItem(DronePortBlockEntity.RECEIVED).is(ModItems.COPPER_SHEET.get()), "the second stop got nothing");
        });
    }

    /** A stop that only drops and one that only picks up; a redstone signal and a wait for a full load keep the drone home. */
    private static void dronesDoWhatStopsSay(GameTestHelper helper) {
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        BlockPos home = new BlockPos(1, 1, 1), first = new BlockPos(7, 1, 7), second = new BlockPos(1, 1, 7), signal = new BlockPos(0, 1, 1);
        for (BlockPos pos : List.of(home, first, second)) placeAs(helper, helper.getLevel(), helper.absolutePos(pos), ModBlocks.DRONE_PORT.get(), Direction.NORTH, player);
        DronePortBlockEntity a = helper.getBlockEntity(home, DronePortBlockEntity.class), b = helper.getBlockEntity(first, DronePortBlockEntity.class),
                c = helper.getBlockEntity(second, DronePortBlockEntity.class);
        DronePortMenu menu = (DronePortMenu) a.createMenu(0, player.getInventory(), player);
        menu.clickMenuButton(player, 0);
        menu.clickMenuButton(player, 1);
        menu.clickMenuButton(player, 1);
        menu.clickMenuButton(player, DronePortMenu.ACTION_BUTTON);
        menu.clickMenuButton(player, DronePortMenu.ACTION_BUTTON + 1);
        menu.clickMenuButton(player, DronePortMenu.ACTION_BUTTON + 1);
        helper.assertTrue(menu.action(0) == DronePortBlockEntity.DROP && menu.action(1) == DronePortBlockEntity.PICK_UP, "stop actions not set");
        a.setItem(DronePortBlockEntity.DRONE, new ItemStack(ModItems.DRONE.get()));
        a.setItem(0, new ItemStack(ModItems.IRON_PLATE.get(), 32));
        b.setItem(0, new ItemStack(ModItems.ROTOR.get(), 8));
        c.setItem(0, new ItemStack(ModItems.IRON_ROD.get(), 8));
        helper.setBlock(signal, Blocks.REDSTONE_BLOCK);
        helper.onEachTick(() -> a.energyCap.set(10_000));
        helper.startSequence()
                .thenIdle(5)
                .thenExecute(() -> {
                    helper.assertTrue(a.isHome() && DronePortBlockEntity.PROBLEMS.get(11).equals(a.problem()), "flew with a redstone signal: " + a.problem());
                    helper.setBlock(signal, Blocks.AIR);
                    for (int i = 0; i < 4; i++) menu.clickMenuButton(player, DronePortMenu.WAIT_BUTTON);
                    helper.assertTrue(menu.waitSeconds() == DronePortBlockEntity.FULL, "no full load wait");
                })
                .thenIdle(5)
                .thenExecute(() -> {
                    helper.assertTrue(a.isHome() && DronePortBlockEntity.PROBLEMS.get(10).equals(a.problem()), "left without a full load: " + a.problem());
                    menu.clickMenuButton(player, DronePortMenu.WAIT_BUTTON);
                })
                .thenWaitUntil(() -> {
                    helper.assertTrue(a.getItem(DronePortBlockEntity.RECEIVED).is(ModItems.IRON_ROD.get()) && a.isHome(), "nothing picked up");
                    helper.assertTrue(b.getItem(DronePortBlockEntity.RECEIVED).getCount() == 32, "the first stop got nothing");
                })
                .thenExecute(() -> {
                    helper.assertTrue(b.getItem(0).is(ModItems.ROTOR.get()), "picked up at a stop that only drops");
                    helper.assertTrue(c.getItem(DronePortBlockEntity.RECEIVED).isEmpty(), "dropped at a stop that only picks up");
                })
                .thenSucceed();
    }

    private static void powerStorageEvensOut(GameTestHelper helper) {
        BlockPos source = new BlockPos(0, 1, 0), polePos = new BlockPos(4, 1, 3), storagePos = new BlockPos(0, 1, 5), smelterPos = new BlockPos(8, 1, 4);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 11, 3, 8)) helper.setBlock(pos, Blocks.AIR);
        BiomassBurnerBlockEntity burner = burner(helper, source);
        PowerStorageBlockEntity storage = build(helper, ModBlocks.POWER_STORAGE.get(), MachineTier.REINFORCED, storagePos, PowerStorageBlockEntity.class);
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, smelterPos, SmelterBlockEntity.class);
        helper.setBlock(polePos, ModBlocks.POWER_POLE.get());
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        for (BlockPos end : List.of(source, storagePos, smelterPos.above())) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 16));
            wire(helper, player, polePos, end);
        }
        helper.assertTrue(helper.getBlockEntity(polePos, PowerPoleBlockEntity.class).connections.size() == 3, "expected 3 wires");
        burner.inventory.setItem(0, new ItemStack(Items.COAL, 64));
        int[] charged = new int[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(storage.energyCap.getAmountAsInt() > 20_000, "storage not charging"))
                .thenExecute(() -> {
                    helper.assertTrue(storage.flow() > 0, "charging but no flow shown");
                    helper.setBlock(source, Blocks.AIR); // the burner comes apart
                    smelter.energyCap.set(0);
                    charged[0] = storage.energyCap.getAmountAsInt();
                })
                .thenWaitUntil(() -> helper.assertTrue(smelter.energyCap.getAmountAsInt() > 0
                        && storage.energyCap.getAmountAsInt() < charged[0], "storage did not power the smelter"))
                .thenSucceed();
    }

    /** From vanilla items alone, every building must be craftable, and no crafting recipe may hide behind another. */
    private static void survivalReachesEverything(GameTestHelper helper) {
        // without alternate recipes, because nobody can count on learning a certain one
        var recipes = helper.getLevel().recipeAccess().recipeMap().values().stream().filter(r -> !Alternates.is(r.id().identifier())).toList();
        Set<Item> have = new HashSet<>();
        for (Item item : BuiltInRegistries.ITEM) if (!isOurs(item)) have.add(item);
        have.addAll(List.of(ModItems.XENIUM.get(), ModItems.ANCIENT_RELIC.get())); // from the rocket, and from ruins
        Set<Fluid> fluids = new HashSet<>(Set.of(Fluids.WATER));
        for (int before = 0; before != have.size() + fluids.size(); ) {
            before = have.size() + fluids.size();
            if (have.contains(ModItems.OIL_EXTRACTOR.get())) fluids.add(ModFluids.CRUDE_OIL.get());
            for (RecipeHolder<?> holder : recipes) {
                List<Ingredient> needs;
                Item result;
                if (holder.value() instanceof MinerRecipe recipe) {
                    needs = List.of(Ingredient.of(ModItems.MINER_MK1.get()));
                    result = recipe.result().create().getItem();
                } else if (holder.value() instanceof RefineryRecipe recipe) {
                    boolean piped = recipe.fluidIngredient().map(i -> i.ingredient().fluids().stream().anyMatch(f -> fluids.contains(f.value()))).orElse(true);
                    boolean machine = recipe.grows() ? have.contains(ModItems.GREENHOUSE.get()) && have.contains(ModItems.MACHINE_FRAME.get())
                            : have.contains(ModItems.REFINERY.get()) && have.contains(ModItems.MACHINE_FRAME_STEEL.get());
                    if (!piped || !machine) continue;
                    needs = recipe.ingredients().stream().map(SizedIngredient::ingredient).toList();
                    if (recipe.fluidResult().isPresent() && needs.stream().allMatch(i -> i.items().anyMatch(o -> have.contains(o.value())))) {
                        fluids.add(recipe.fluidResult().get().fluid().value());
                    }
                    if (recipe.result() == null) continue;
                    result = recipe.result().create().getItem();
                } else if (holder.value() instanceof MachineRecipe recipe) {
                    boolean machine = switch (recipe) {
                        case SmelterRecipe r -> have.contains(ModItems.SMELTER_MK1.get()) && have.contains(ModItems.MACHINE_FRAME.get());
                        case ConstructorRecipe r -> have.contains(ModItems.CONSTRUCTOR_MK1.get()) && have.contains(ModItems.MACHINE_FRAME.get());
                        case FoundryRecipe r -> have.contains(ModItems.FOUNDRY.get()) && have.contains(ModItems.MACHINE_FRAME_REINFORCED.get());
                        case ManufacturerRecipe r -> have.contains(ModItems.MANUFACTURER.get()) && have.contains(ModItems.MACHINE_FRAME_STEEL.get());
                        default -> have.contains(ModItems.ASSEMBLER_MK1.get()) && have.contains(ModItems.MACHINE_FRAME_REINFORCED.get());
                    };
                    if (!machine) continue;
                    needs = recipe.ingredients().stream().map(SizedIngredient::ingredient).toList();
                    result = recipe.result().create().getItem();
                } else if (holder.value() instanceof ShapedRecipe recipe && holder.id().identifier().getNamespace().equals(SFactory.MODID)) {
                    needs = recipe.getIngredients().stream().flatMap(Optional::stream).toList();
                    CraftingInput grid = CraftingInput.of(recipe.getWidth(), recipe.getHeight(), recipe.getIngredients().stream()
                            .map(i -> i.map(o -> new ItemStack(o.items().findFirst().orElseThrow())).orElse(ItemStack.EMPTY)).toList());
                    result = recipe.assemble(grid).getItem();
                    long matches = recipes.stream().filter(r -> r.value() instanceof CraftingRecipe c && c.matches(grid, helper.getLevel())).count();
                    helper.assertTrue(matches == 1, holder.id().identifier() + " shares its pattern with another recipe");
                } else if (holder.value() instanceof StonecutterRecipe recipe) {
                    needs = List.of(recipe.input());
                    result = recipe.assemble(new SingleRecipeInput(ItemStack.EMPTY)).getItem();
                } else {
                    continue;
                }
                if (needs.stream().allMatch(i -> i.items().anyMatch(o -> have.contains(o.value())))) have.add(result);
            }
        }
        for (Item item : BuiltInRegistries.ITEM) {
            Block block = Block.byItem(item);
            boolean building = isOurs(item) && block != Blocks.AIR && block.getClass() != Block.class && !(block instanceof ResourceNodeBlock);
            if (building) helper.assertTrue(have.contains(item), "no way to get " + item);
        }
        for (ModFluids.Oil oil : ModFluids.ALL) helper.assertTrue(fluids.contains(oil.get()), "no way to get " + oil.still().getId());
        for (Item tool : List.of(ModItems.JETPACK.get(), ModItems.BUILD_GUN.get(), ModItems.CONVEYOR_PLANNER.get(), ModItems.PIPE_PLANNER.get(), ModItems.POWER_WIRE.get(), ModItems.NODE_SCANNER.get(), ModItems.ITEM_MAGNET.get(), ModItems.POWER_DRILL.get(), ModItems.REBAR_GUN.get())) {
            helper.assertTrue(have.contains(tool), "no way to get " + tool);
        }

        // no dead ends: every part that can be made goes into something else, or is shot, thrown or burned, or strung as wire
        Set<Item> used = new HashSet<>(Set.of(ModItems.EXPLOSIVE_REBAR.get(), ModItems.DEPLETED_URANIUM_REBAR.get(), ModItems.URANIUM_FUEL_ROD.get(), ModItems.PLUTONIUM_FUEL_ROD.get(), ModItems.BLAST_CHARGE.get(), ModItems.SOLID_BIOFUEL.get(), ModItems.ENCASED_URANIUM_CELL.get(), ModItems.POWER_WIRE.get(), ModItems.SATELLITE.get()));
        for (RecipeHolder<?> holder : recipes) {
            List<Ingredient> needs = holder.value() instanceof MachineRecipe recipe ? recipe.ingredients().stream().map(SizedIngredient::ingredient).toList()
                    : holder.value() instanceof ShapedRecipe recipe ? recipe.getIngredients().stream().flatMap(Optional::stream).toList() : List.of();
            needs.forEach(i -> i.items().forEach(o -> used.add(o.value())));
        }
        for (RecipeHolder<?> holder : recipes) {
            if (!(holder.value() instanceof MachineRecipe recipe) || recipe.result() == null) continue;
            Item part = recipe.result().create().getItem();
            helper.assertTrue(!isOurs(part) || Block.byItem(part) != Blocks.AIR || used.contains(part), "nothing uses " + part);
        }

        // the advancements hand out recipes by name, and a wrong name only shows up in the log
        Set<ResourceKey<Recipe<?>>> unlocked = new HashSet<>();
        for (AdvancementHolder advancement : helper.getLevel().getServer().getAdvancements().getAllAdvancements()) {
            if (advancement.id().getNamespace().equals(SFactory.MODID)) unlocked.addAll(advancement.value().rewards().recipes());
        }
        for (RecipeHolder<?> holder : recipes) {
            if ((holder.value() instanceof ShapedRecipe || holder.value() instanceof StonecutterRecipe || holder.value() instanceof net.minecraft.world.item.crafting.TransmuteRecipe) && holder.id().identifier().getNamespace().equals(SFactory.MODID)) {
                helper.assertTrue(unlocked.remove(holder.id()), "no advancement unlocks " + holder.id().identifier());
            }
        }
        helper.assertTrue(unlocked.isEmpty(), "advancements unlock unknown recipes " + unlocked);
        helper.succeed();
    }

    /** Parts that a machine and a crafting table can both make take the same ingredients, at least as many by hand. */
    private static void handCraftingIsNeverCheaper(GameTestHelper helper) {
        var recipes = helper.getLevel().recipeAccess().recipeMap().values();
        int compared = 0;
        for (RecipeHolder<?> machine : recipes) {
            if (!(machine.value() instanceof MachineRecipe made) || made.result() == null || Alternates.is(machine.id().identifier())) continue;
            Item part = made.result().create().getItem();
            for (RecipeHolder<?> hand : recipes) {
                if (!hand.id().identifier().equals(Identifier.fromNamespaceAndPath(SFactory.MODID,
                        "craft_" + BuiltInRegistries.ITEM.getKey(part).getPath())) || !(hand.value() instanceof ShapedRecipe crafted)) continue;
                int yield = crafted.assemble(CraftingInput.EMPTY).getCount();
                for (SizedIngredient needed : made.ingredients()) {
                    long byHand = crafted.getIngredients().stream().flatMap(Optional::stream).filter(needed.ingredient()::equals).count();
                    helper.assertTrue(byHand * made.result().create().getCount() >= needed.count() * yield, part + " is cheaper by hand");
                }
                compared++;
            }
        }
        helper.assertTrue(compared >= 6, "compared only " + compared + " parts");
        helper.succeed();
    }

    /**
     * The Block Cutter knows every Stonecutter recipe, vanilla and ours. Until one is picked it does nothing and belts can't fill it;
     * then it takes only what that recipe cuts.
     */
    private static void blockCutterCuts(GameTestHelper helper) {
        BlockCutterBlockEntity cutter = build(helper, ModBlocks.BLOCK_CUTTER.get(), MachineTier.BASIC, new BlockPos(0, 1, 0), BlockCutterBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertTrue(cutter.currentRecipe() == null && !cutter.inventory.canPlaceItem(0, new ItemStack(Items.STONE)), "works before a recipe is picked");

        RegistryFriendlyByteBuf data = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        cutter.writeMenuData(data, player);
        List<RecipeInfo> recipes = new BlockCutterMenu(0, player.getInventory(), data).recipes;
        int bricks = -1, polished = -1;
        for (int i = 0; i < recipes.size(); i++) {
            ItemStack in = recipes.get(i).shownIngredient(0), out = recipes.get(i).resultStack();
            if (in.is(Items.STONE) && out.is(Items.STONE_BRICKS)) bricks = i;
            if (in.is(BuiltInRegistries.ITEM.getValue(Identifier.parse("sfactory:concrete_foundation"))) && out.is(BuiltInRegistries.ITEM.getValue(Identifier.parse("sfactory:polished_concrete")))) polished = i;
        }
        helper.assertTrue(bricks >= 0 && polished >= 0, "missing Stonecutter recipes: stone bricks " + bricks + ", polished concrete " + polished);

        cutter.pickRecipe(bricks, player);
        helper.assertTrue(cutter.inventory.canPlaceItem(0, new ItemStack(Items.STONE)) && !cutter.inventory.canPlaceItem(0, new ItemStack(Items.DIRT)), "takes what the recipe doesn't cut");
        cutter.inventory.setItem(0, new ItemStack(Items.STONE, 3));
        helper.onEachTick(() -> cutter.energyCap.set(2000));
        helper.startSequence()
                .thenIdle(VanillaRecipe.CUT_TICKS * 3 + 20)
                .thenExecute(() -> helper.assertTrue(cutter.inventory.getItem(1).is(Items.STONE_BRICKS) && cutter.inventory.getItem(1).getCount() == 3,
                        "cut " + cutter.inventory.getItem(1)))
                .thenSucceed();
    }

    /**
     * The Blender makes whatever its inputs fit: concrete from powder and water, and potions by the game's brewing
     * recipes, with stacks of potions in its slots.
     */
    private static void blenderMixesAndBrews(GameTestHelper helper) {
        BlenderBlockEntity concrete = build(helper, ModBlocks.BLENDER.get(), MachineTier.BASIC, new BlockPos(2, 2, 2), BlenderBlockEntity.class);
        BlenderBlockEntity brewer = build(helper, ModBlocks.BLENDER.get(), MachineTier.BASIC, new BlockPos(8, 2, 2), BlenderBlockEntity.class);
        helper.assertTrue(concrete.currentRecipe() == null, "has a recipe while empty");
        helper.assertTrue(concrete.inventory.canPlaceItem(0, new ItemStack(Items.CONCRETE_POWDER.red())) && !concrete.inventory.canPlaceItem(0, new ItemStack(Items.STONE)), "takes the wrong items");
        concrete.inventory.setItem(0, new ItemStack(Items.CONCRETE_POWDER.red(), 3));
        concrete.tank(false).set(0, FluidResource.of(Fluids.WATER), 1000);

        ItemStack water = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        helper.assertTrue(brewer.inventory.canPlaceItem(1, new ItemStack(Items.NETHER_WART)), "doesn't take nether wart");
        brewer.inventory.setItem(0, water.copyWithCount(6));
        helper.assertTrue(brewer.inventory.canPlaceItem(1, new ItemStack(Items.NETHER_WART)) && !brewer.inventory.canPlaceItem(1, new ItemStack(Items.DIRT)), "takes the wrong reagent");
        helper.assertTrue(brewer.inventory.getMaxStackSize(water) == 64, "potions don't stack in it");
        brewer.inventory.setItem(1, new ItemStack(Items.NETHER_WART, 2));
        helper.onEachTick(() -> { concrete.energyCap.set(2000); brewer.energyCap.set(2000); });
        helper.startSequence()
                .thenIdle(2 * BlenderRecipe.BREW_TICKS + 20)
                .thenExecute(() -> {
                    helper.assertTrue(concrete.inventory.getItem(2).is(Items.CONCRETE.red()) && concrete.inventory.getItem(2).getCount() == 3, "made " + concrete.inventory.getItem(2));
                    helper.assertTrue(concrete.tank(false).getAmountAsInt(0) == 850, "used " + (1000 - concrete.tank(false).getAmountAsInt(0)) + " mB");
                    ItemStack made = brewer.inventory.getItem(2);
                    helper.assertTrue(made.getCount() == 6 && made.get(DataComponents.POTION_CONTENTS).is(Potions.AWKWARD), "brewed " + made);
                    helper.assertTrue(brewer.inventory.getItem(0).isEmpty() && brewer.inventory.getItem(1).isEmpty(), "left " + brewer.inventory.getItem(0) + brewer.inventory.getItem(1));
                })
                .thenSucceed();
    }

    /** The Smelter also smelts everything a furnace does, five times as fast, and takes nothing a furnace can't smelt. */
    private static void smelterSmeltsLikeAFurnace(GameTestHelper helper) {
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, new BlockPos(0, 1, 0), SmelterBlockEntity.class);
        helper.assertTrue(smelter.inventory.canPlaceItem(0, new ItemStack(Items.SAND)) && !smelter.inventory.canPlaceItem(0, new ItemStack(Items.DIRT)), "takes what it can't smelt");
        smelter.inventory.setItem(0, new ItemStack(Items.SAND, 2));
        helper.onEachTick(() -> smelter.energyCap.set(2000));
        helper.startSequence()
                .thenIdle(2 * 200 / VanillaRecipe.FURNACE_SPEED + 20)
                .thenExecute(() -> helper.assertTrue(smelter.inventory.getItem(1).is(Items.GLASS) && smelter.inventory.getItem(1).getCount() == 2, "smelted " + smelter.inventory.getItem(1)))
                .thenSucceed();
    }

    /** Three ingots make one plate: two are not enough, and a craft takes exactly three. */
    private static void machinesUseFullAmounts(GameTestHelper helper) {
        ConstructorBlockEntity constructor = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC,
                new BlockPos(0, 1, 0), ConstructorBlockEntity.class);
        constructor.selectRecipe(IRON_PLATE_RECIPE);
        constructor.inventory.setItem(0, new ItemStack(Items.IRON_INGOT, 2));
        helper.onEachTick(() -> constructor.energyCap.set(2000));
        helper.startSequence()
                .thenIdle(150)
                .thenExecute(() -> {
                    helper.assertTrue(constructor.inventory.getItem(1).isEmpty(), "made a plate from two ingots");
                    constructor.inventory.setItem(0, new ItemStack(Items.IRON_INGOT, 5));
                })
                .thenIdle(150)
                .thenExecute(() -> helper.assertTrue(constructor.inventory.getItem(1).getCount() == 1
                        && constructor.inventory.getItem(0).getCount() == 2, "did not turn exactly 3 ingots into 1 plate"))
                .thenSucceed();
    }

    /** From chest to chest, a belt carries close to the rate its tier promises. */
    private static void beltsCarryTheirRate(GameTestHelper helper) {
        int z = 0;
        for (Block belt : List.of(ModBlocks.CONVEYOR_MK1.get(), ModBlocks.CONVEYOR_MK2.get(), ModBlocks.CONVEYOR_MK3.get(), ModBlocks.CONVEYOR_MK4.get(), ModBlocks.CONVEYOR_MK5.get())) {
            helper.setBlock(new BlockPos(0, 1, z), Blocks.CHEST);
            for (int x = 1; x <= 4; x++) helper.setBlock(new BlockPos(x, 1, z), belt.defaultBlockState()
                    .setValue(ConveyorBlock.FACING, Direction.EAST).setValue(ConveyorBlock.IMPORTING, x == 1));
            helper.setBlock(new BlockPos(5, 1, z), Blocks.CHEST);
            ChestBlockEntity from = helper.getBlockEntity(new BlockPos(0, 1, z), ChestBlockEntity.class);
            for (int i = 0; i < 27; i++) from.setItem(i, new ItemStack(Items.COAL, 64));
            z += 2;
        }
        int[] before = new int[5], promises = {120, 240, 400, 600, 1200};
        helper.startSequence()
                .thenIdle(120)
                .thenExecute(() -> { for (int i = 0; i < 5; i++) before[i] = coal(helper, i); })
                .thenIdle(600)
                .thenExecute(() -> {
                    for (int i = 0; i < 5; i++) {
                        int perMinute = (coal(helper, i) - before[i]) * 2, promised = promises[i];
                        helper.assertTrue(Math.abs(perMinute - promised) <= promised / 20, "carries " + perMinute + " a minute, not " + promised);
                    }
                })
                .thenSucceed();
    }

    private static BlockState lift(Direction facing, boolean up) {
        return ModBlocks.CONVEYOR_LIFT.get().defaultBlockState().setValue(LiftBlock.FACING, facing).setValue(LiftBlock.IN, facing.getOpposite()).setValue(LiftBlock.UP, up);
    }

    /** A chest, a fast belt, five lifts, a fast belt and a chest: once up and once down. Neither may slow the belt. */
    private static void liftsCarryBothWays(GameTestHelper helper) {
        for (int i = 0; i < 2; i++) {
            int in = i == 0 ? 20 : 24, out = 44 - in, z = i * 3;
            for (int x = 0; x <= 1; x++) helper.setBlock(new BlockPos(x * 4, x == 0 ? in : out, z), Blocks.CHEST);
            for (int y = 20; y <= 24; y++) helper.setBlock(new BlockPos(2, y, z), lift(Direction.EAST, i == 0));
            helper.setBlock(new BlockPos(1, in, z), ModBlocks.CONVEYOR_MK3.get().defaultBlockState()
                    .setValue(ConveyorBlock.FACING, Direction.EAST).setValue(ConveyorBlock.IMPORTING, true));
            helper.setBlock(new BlockPos(3, out, z), ModBlocks.CONVEYOR_MK3.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST));
            ChestBlockEntity from = helper.getBlockEntity(new BlockPos(0, in, z), ChestBlockEntity.class);
            for (int slot = 0; slot < 8; slot++) from.setItem(slot, new ItemStack(Items.COAL, 64));
            if (i == 1) helper.getBlockEntity(new BlockPos(1, in, z), BeltBlockEntity.class).items.add(new BeltBlockEntity.BeltItem(new ItemStack(Items.IRON_INGOT), 0.5f));
            int line = helper.getBlockEntity(new BlockPos(1, in, z), BeltBlockEntity.class).line().size();
            helper.assertTrue(line == 7, "line has " + line + " parts");
        }
        BlockPos[] ends = {new BlockPos(4, 24, 0), new BlockPos(4, 20, 3)};
        int[] before = new int[2];
        helper.startSequence()
                .thenIdle(120)
                .thenExecute(() -> { for (int i = 0; i < 2; i++) before[i] = helper.getBlockEntity(ends[i], ChestBlockEntity.class).countItem(Items.COAL); })
                .thenIdle(600)
                .thenExecute(() -> {
                    for (int i = 0; i < 2; i++) {
                        int perMinute = (helper.getBlockEntity(ends[i], ChestBlockEntity.class).countItem(Items.COAL) - before[i]) * 2;
                        if (i == 1) helper.assertContainerContains(ends[i], Items.IRON_INGOT); // the odd one out shares a tray
                        helper.assertTrue(Math.abs(perMinute - 400) <= 20, "lift " + i + " carries " + perMinute + " a minute");
                    }
                })
                .thenSucceed();
    }

    /** No belts in between: lift, splitter, a lift on each output, and a merger behind each of those. */
    private static void liftsTouchJunctions(GameTestHelper helper) {
        BlockPos splitter = new BlockPos(2, 22, 4);
        helper.setBlock(splitter, ModBlocks.SPLITTER.get().defaultBlockState().setValue(BeltJunctionBlock.FACING, Direction.EAST));
        for (int y = 20; y <= 22; y++) helper.setBlock(new BlockPos(1, y, 4), lift(Direction.EAST, true));
        for (Direction side : new Direction[]{Direction.EAST, Direction.NORTH, Direction.SOUTH}) {
            for (int y = 22; y <= 24; y++) helper.setBlock(splitter.relative(side).atY(y), lift(side, true));
            helper.setBlock(splitter.relative(side, 2).above(2), ModBlocks.MERGER.get().defaultBlockState().setValue(BeltJunctionBlock.FACING, side));
            helper.setBlock(splitter.relative(side, 3).above(2), Blocks.CHEST);
        }
        for (int i = 0; i < 6; i++) helper.runAfterDelay(1 + 10 * i, () -> helper.assertTrue(Transfer.pushItem(helper.getLevel(),
                helper.absolutePos(new BlockPos(1, 20, 4)), Direction.EAST, new ItemStack(Items.COAL)), "lift refused the coal"));
        helper.succeedWhen(() -> {
            for (Direction side : new Direction[]{Direction.EAST, Direction.NORTH, Direction.SOUTH}) {
                int coal = helper.getBlockEntity(splitter.relative(side, 3).above(2), ChestBlockEntity.class).countItem(Items.COAL);
                helper.assertTrue(coal == 2, side + " got " + coal);
            }
        });
    }

    /** Nobody presses the rotate key here, and the player looks south. */
    private static void liftsAndJunctionsLineUp(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 4, 6)) helper.setBlock(pos, Blocks.AIR);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        // a splitter in front of a lift takes its items in
        for (int y = 1; y <= 2; y++) helper.setBlock(new BlockPos(1, y, 2), lift(Direction.EAST, false));
        BlockPos splitter = new BlockPos(2, 1, 2);
        helper.setBlock(splitter.below(), Blocks.STONE);
        place(helper, player, new ItemStack(ModItems.SPLITTER.get()), splitter.below(), Direction.UP);
        helper.assertTrue(helper.getBlockState(splitter).getValue(BeltJunctionBlock.FACING) == Direction.EAST, "splitter ignores the lift");

        // lifts lead away from its outputs, whether placed against it or on the ground beside it
        BlockPos beside = splitter.north();
        helper.setBlock(beside.below(), Blocks.STONE);
        place(helper, player, new ItemStack(ModItems.CONVEYOR_LIFT.get()), beside.below(), Direction.UP);
        helper.assertTrue(helper.getBlockState(beside).getValue(LiftBlock.FACING) == Direction.NORTH, "lift on the ground doesn't lead out");
        place(helper, player, new ItemStack(ModItems.CONVEYOR_LIFT.get()), splitter, Direction.EAST);
        helper.assertTrue(helper.getBlockState(splitter.east()).getValue(LiftBlock.FACING) == Direction.EAST, "lift doesn't lead out");

        // and into a merger
        BlockPos merger = new BlockPos(6, 1, 2);
        helper.setBlock(merger, ModBlocks.MERGER.get().defaultBlockState().setValue(BeltJunctionBlock.FACING, Direction.SOUTH));
        place(helper, player, new ItemStack(ModItems.CONVEYOR_LIFT.get()), merger, Direction.EAST);
        helper.assertTrue(helper.getBlockState(merger.east()).getValue(LiftBlock.FACING) == Direction.WEST, "lift doesn't lead in");
        helper.succeed();
    }

    /** Using a lift on a column extends it for free, an empty hand turns all of it around, and its sides with it. */
    private static void liftsFormColumns(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos bottom = new BlockPos(0, 20, 0);
        helper.setBlock(bottom, lift(Direction.EAST, true));
        helper.setBlock(bottom.above(), lift(Direction.EAST, true));
        ItemStack lifts = new ItemStack(ModItems.CONVEYOR_LIFT.get(), 2);
        place(helper, player, lifts, bottom, Direction.NORTH);
        helper.assertTrue(lifts.getCount() == 2, "making a column higher costs " + (2 - lifts.getCount()));
        for (int i = 0; i < 2; i++) { // up, then down
            for (int y = 0; y < 3; y++) {
                BlockState lift = helper.getBlockState(bottom.above(y));
                helper.assertTrue(lift.is(ModBlocks.CONVEYOR_LIFT.get()) && lift.getValue(LiftBlock.UP) == (i == 0) && lift.getValue(LiftBlock.FACING) == (i == 0 ? Direction.EAST : Direction.WEST)
                        && lift.getValue(LiftBlock.BOTTOM) == (y == 0) && lift.getValue(LiftBlock.TOP) == (y == 2), "wrong lift at " + y + ": " + lift);
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            helper.useBlock(bottom.above(), player);
        }
        helper.succeed();
    }

    /** Two ends make a column; the blocks between fill in. Breaking any block breaks all of it and gives back both ends. */
    private static void liftsFillBetweenEnds(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos bottom = new BlockPos(1, 2, 1), top = bottom.above(5);
        helper.setBlock(top.above(), Blocks.STONE);
        ItemStack lifts = new ItemStack(ModItems.CONVEYOR_LIFT.get(), 3);
        place(helper, player, lifts, bottom.below(), Direction.UP);
        place(helper, player, lifts, top.above(), Direction.DOWN);
        for (int y = 0; y <= 5; y++) {
            BlockState lift = helper.getBlockState(bottom.above(y));
            helper.assertTrue(lift.is(ModBlocks.CONVEYOR_LIFT.get()) && lift.getValue(LiftBlock.BOTTOM) == (y == 0) && lift.getValue(LiftBlock.TOP) == (y == 5),
                    "wrong lift at " + y + ": " + lift);
        }
        helper.assertTrue(lifts.getCount() == 1, "a column cost " + (3 - lifts.getCount()) + " lifts");
        helper.getLevel().destroyBlock(helper.absolutePos(bottom.above(2)), true);
        for (int y = 0; y <= 5; y++) helper.assertBlockNotPresent(ModBlocks.CONVEYOR_LIFT.get(), bottom.above(y));
        int dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(bottom)).inflate(8))
                .stream().filter(e -> e.getItem().is(ModItems.CONVEYOR_LIFT.get())).mapToInt(e -> e.getItem().getCount()).sum();
        helper.assertTrue(dropped == 2, "a broken column dropped " + dropped + " lifts");
        helper.succeed();
    }

    /**
     * Each end turns to its belt: items come in from a Mk.2 belt on the north and leave east into a belt that turns right.
     * The column runs as fast as the belt that feeds it.
     */
    private static void liftsTurnToBelts(GameTestHelper helper) {
        for (int y = 20; y <= 22; y++) helper.setBlock(new BlockPos(2, y, 2), lift(Direction.WEST, true));
        helper.setBlock(new BlockPos(2, 20, 0), Blocks.CHEST);
        helper.setBlock(new BlockPos(2, 20, 1), ModBlocks.CONVEYOR_MK2.get().defaultBlockState()
                .setValue(ConveyorBlock.FACING, Direction.SOUTH).setValue(ConveyorBlock.IMPORTING, true));
        helper.setBlock(new BlockPos(3, 22, 2), ModBlocks.CONVEYOR_MK1.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.SOUTH));
        helper.setBlock(new BlockPos(3, 22, 3), Blocks.CHEST);
        helper.assertTrue(helper.getBlockState(new BlockPos(2, 20, 2)).getValue(LiftBlock.IN) == Direction.NORTH, "the entry doesn't face the belt");
        helper.assertTrue(helper.getBlockState(new BlockPos(2, 22, 2)).getValue(LiftBlock.FACING) == Direction.EAST, "the exit doesn't face the belt");
        helper.assertTrue(helper.getBlockState(new BlockPos(3, 22, 2)).getValue(ConveyorBlock.SHAPE) == ConveyorShape.CORNER_RIGHT, "the belt doesn't turn out of the lift");
        for (int y = 20; y <= 22; y++) {
            helper.assertTrue(helper.getBlockState(new BlockPos(2, y, 2)).getValue(LiftBlock.SPEED) == 2, "lift at " + y + " doesn't run at Mk.2");
        }
        helper.getBlockEntity(new BlockPos(2, 20, 0), ChestBlockEntity.class).setItem(0, new ItemStack(Items.COAL, 4));
        helper.succeedWhen(() -> helper.assertContainerContains(new BlockPos(3, 22, 3), Items.COAL));
    }

    /** Where a ramp has no room the planner takes a lift, if the player carries enough of them. */
    private static void plannerUsesLifts(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Item belt = ModItems.CONVEYOR_MK1.get(), lift = ModItems.CONVEYOR_LIFT.get();
        List<BlockPos> targets = new ArrayList<>();
        for (int height : new int[]{8, -8}) {
            BlockPos from = new BlockPos(0, 40 + height, 0), to = from.offset(4, height, 0);
            helper.setBlock(from, Blocks.CHEST);
            helper.setBlock(to, Blocks.CHEST);
            helper.getBlockEntity(from, ChestBlockEntity.class).setItem(0, new ItemStack(Items.IRON_INGOT));
            ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
            player.getInventory().clearContent();
            player.getInventory().setItem(10, new ItemStack(belt, 64));
            player.getInventory().setItem(11, new ItemStack(lift, 1));
            place(helper, player, planner, from, Direction.EAST);
            ConveyorRoute without = ConveyorPlannerItem.plan(player, planner, helper.absolutePos(to), Direction.WEST);
            helper.assertTrue(without == null || without.liftCount() == 0, "route needs lifts the player doesn't have");
            player.getInventory().setItem(11, new ItemStack(lift, 3)); // a column of 9 costs its two ends
            ConveyorRoute route = ConveyorPlannerItem.plan(player, planner, helper.absolutePos(to), Direction.WEST);
            helper.assertTrue(route != null && route.liftCount() == 9 && route.liftItems() == 2 && route.beltCount() == 2, "expected 9 lifts and 2 belts, got " + route);
            place(helper, player, planner, to, Direction.WEST);
            assertHas(helper, player, lift, 1);
            assertHas(helper, player, belt, 62);
            targets.add(to);
        }
        helper.succeedWhen(() -> targets.forEach(to -> helper.assertContainerContains(to, Items.IRON_INGOT)));
    }

    /** Belts bring ore and coal to both inputs; steel comes out. */
    private static void foundryMakesSteel(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        FoundryBlockEntity foundry = build(helper, ModBlocks.FOUNDRY.get(), MachineTier.REINFORCED, pos, FoundryBlockEntity.class);
        foundry.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, "found_steel_ingot"));
        BlockPos front = pos.offset(2, 0, 0), back = pos.offset(2, 0, 1);
        belt(helper, front, Direction.WEST);
        belt(helper, back, Direction.WEST);
        belt(helper, pos.west(2), Direction.WEST);
        helper.setBlock(pos.west(3), Blocks.CHEST);
        helper.onEachTick(() -> foundry.energyCap.set(2000));
        for (int i = 0; i < 3; i++) helper.runAfterDelay(1 + 20 * i, () -> {
            Transfer.pushItem(helper.getLevel(), helper.absolutePos(front), Direction.WEST, new ItemStack(Items.COAL));
            Transfer.pushItem(helper.getLevel(), helper.absolutePos(back), Direction.WEST, new ItemStack(Items.RAW_IRON));
        });
        helper.succeedWhen(() -> helper.assertContainerContains(pos.west(3), ModItems.STEEL_INGOT.get()));
    }

    /** One kind of part on each of the three belts, and computers come out. */
    private static void manufacturerTakesThreeParts(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 1);
        ManufacturerBlockEntity machine = build(helper, ModBlocks.MANUFACTURER.get(), MachineTier.STEEL, pos, ManufacturerBlockEntity.class);
        machine.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, "manufacture_computer_aurite"));
        belt(helper, pos.west(2), Direction.WEST);
        helper.setBlock(pos.west(3), Blocks.CHEST);
        List<Item> parts = List.of(ModItems.CIRCUIT_BOARD.get(), ModItems.CABLE.get(), ModItems.AURITE_WIRE.get());
        for (int i = 0; i < 3; i++) {
            BlockPos end = pos.offset(2, 0, i - 1);
            Item part = parts.get(i);
            belt(helper, end, Direction.WEST);
            for (int n = 0; n < i + 2; n++) helper.runAfterDelay(1 + 20 * n,
                    () -> Transfer.pushItem(helper.getLevel(), helper.absolutePos(end), Direction.WEST, new ItemStack(part)));
        }
        helper.onEachTick(() -> machine.energyCap.set(2000));
        helper.succeedWhen(() -> helper.assertContainerContains(pos.west(3), ModItems.COMPUTER.get()));
    }

    /**
     * Iron goes ahead and coal to the right; gold takes the side without a filter.
     * The upper splitter has nowhere to put coal, so that goes with the gold once the splitter is full.
     */
    private static void filterSplitterSorts(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 1, 3), upper = pos.above(3);
        for (BlockPos at : List.of(pos, upper)) {
            helper.setBlock(at, ModBlocks.FILTER_SPLITTER.get().defaultBlockState().setValue(BeltJunctionBlock.FACING, Direction.EAST));
            FilterSplitterBlockEntity splitter = helper.getBlockEntity(at, FilterSplitterBlockEntity.class);
            splitter.filters.setItem(0, new ItemStack(Items.IRON_INGOT));
            splitter.filters.setItem(1, new ItemStack(Items.COAL));
            // the filters are saved
            var registries = helper.getLevel().registryAccess();
            var tag = splitter.saveWithoutMetadata(registries);
            splitter.filters.clearContent();
            splitter.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
            for (Direction side : List.of(Direction.EAST, Direction.SOUTH, Direction.NORTH)) {
                if (at == pos || side != Direction.SOUTH) helper.setBlock(at.relative(side), Blocks.CHEST);
            }
            List<Item> waiting = new ArrayList<>(List.of(Items.COAL, Items.IRON_INGOT, Items.GOLD_INGOT, Items.COAL, Items.IRON_INGOT, Items.GOLD_INGOT));
            helper.onEachTick(() -> {
                if (!waiting.isEmpty() && Transfer.pushItem(helper.getLevel(), helper.absolutePos(at), Direction.EAST, new ItemStack(waiting.getFirst()))) waiting.removeFirst();
            });
        }
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(count(helper, pos.east(), Items.IRON_INGOT) == 2 && count(helper, pos.south(), Items.COAL) == 2
                    && count(helper, pos.north(), Items.GOLD_INGOT) == 2, "wrong sides");
            helper.assertTrue(count(helper, upper.north(), Items.COAL) >= 1 && count(helper, upper.north(), Items.IRON_INGOT) == 0, "no overflow");
            helper.succeed();
        });
    }

    /** Oil Extractor, Refinery and Fuel Generator in a row. The pipes are there before the Refinery, and must join it once it is built. */
    private static void oilBecomesPower(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 3, 2), in = new BlockPos(5, 2, 3), out = new BlockPos(1, 2, 3), power = new BlockPos(-1, 3, 3);
        helper.setBlock(in.east().below(), ModBlocks.OIL_RESOURCE_NODE.get());
        helper.setBlock(in.east(), ModBlocks.OIL_EXTRACTOR.get());
        pipe(helper, in, ModBlocks.PIPE.get(), Direction.EAST);
        pipe(helper, out, ModBlocks.PIPE.get(), Direction.EAST);
        RefineryBlockEntity refinery = build(helper, ModBlocks.REFINERY.get(), MachineTier.STEEL, pos, RefineryBlockEntity.class);
        refinery.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, "refine_fuel"));
        FluidExtractorBlockEntity extractor = helper.getBlockEntity(in.east(), FluidExtractorBlockEntity.class);
        FuelGeneratorBlockEntity generator = build(helper, ModBlocks.FUEL_GENERATOR.get(), MachineTier.STEEL, power, FuelGeneratorBlockEntity.class);
        helper.onEachTick(() -> {
            extractor.energyCap.set(2000);
            refinery.energyCap.set(2000);
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(generator.energyCap.getAmountAsInt() >= 10 * FuelGeneratorBlockEntity.FE_PER_TICK, "no fuel power");
            helper.assertTrue(refinery.inventory.getItem(1).is(ModItems.POLYMER_RESIN.get()), "no resin");
            helper.assertBlockProperty(power, Running.LIT, true);
        });
    }

    /** The first Refinery pipes its solution into the second, and what comes out is enough for the other machines. */
    private static void bauxiteBecomesCasing(GameTestHelper helper) {
        RefineryBlockEntity solution = build(helper, ModBlocks.REFINERY.get(), MachineTier.STEEL, new BlockPos(3, 3, 2), RefineryBlockEntity.class);
        pipe(helper, new BlockPos(1, 2, 3), ModBlocks.PIPE.get(), Direction.EAST);
        RefineryBlockEntity scrap = build(helper, ModBlocks.REFINERY.get(), MachineTier.STEEL, new BlockPos(-1, 3, 2), RefineryBlockEntity.class);
        FoundryBlockEntity foundry = build(helper, ModBlocks.FOUNDRY.get(), MachineTier.STEEL, new BlockPos(8, 2, 2), FoundryBlockEntity.class);
        ConstructorBlockEntity constructor = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.STEEL, new BlockPos(12, 2, 2), ConstructorBlockEntity.class);
        var machines = Map.of(solution, "refine_alumina_solution", scrap, "refine_aluminum_scrap", foundry, "found_aluminum_ingot", constructor, "construct_aluminum_casing");
        machines.forEach((machine, recipe) -> machine.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, recipe)));
        solution.inventory.setItem(0, new ItemStack(ModItems.RAW_BAUXITE.get(), 10));
        solution.tank(false).set(0, FluidResource.of(Fluids.WATER), 15_000);
        scrap.inventory.setItem(0, new ItemStack(Items.COAL, 4));
        foundry.inventory.setItem(1, new ItemStack(ModItems.SILICA.get(), 5));
        helper.onEachTick(() -> {
            machines.keySet().forEach(machine -> machine.energyCap.set(2000));
            if (scrap.inventory.getItem(1).getCount() == 6) foundry.inventory.setItem(0, scrap.inventory.removeItemNoUpdate(1));
            if (foundry.inventory.getItem(2).getCount() == 8) constructor.inventory.setItem(0, foundry.inventory.removeItemNoUpdate(2));
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(constructor.inventory.getItem(1).is(ModItems.ALUMINUM_CASING.get()) && constructor.inventory.getItem(1).getCount() == 2, "no casings");
            helper.assertTrue(solution.inventory.getItem(1).is(ModItems.SILICA.get()), "no silica");
            helper.assertTrue(scrap.tank(true).getResource(0).is(Fluids.WATER) && scrap.tank(true).getAmountAsInt(0) == 4_000, "gave no water back");
        });
    }

    /** A full residue tank stops Plastic, unless the config says to throw the residue away. Another recipe empties the tanks. */
    private static void byproductBlocksRefinery(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        RefineryBlockEntity refinery = build(helper, ModBlocks.REFINERY.get(), MachineTier.STEEL, pos, RefineryBlockEntity.class);
        refinery.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, "refine_plastic"));
        refinery.tank(false).set(0, FluidResource.of(ModFluids.CRUDE_OIL.get()), 10_000);
        refinery.tank(true).set(0, FluidResource.of(ModFluids.HEAVY_OIL_RESIDUE.get()), 18_500);
        Runnable craftTwice = () -> {
            for (int i = 0; i < 250; i++) {
                refinery.energyCap.set(2000);
                AbstractMultiblockControllerBE.serverTick(helper.getLevel(), refinery.getBlockPos(), refinery.getBlockState(), refinery);
            }
        };
        craftTwice.run();
        helper.assertTrue(refinery.inventory.getItem(1).getCount() == 1 && refinery.tank(true).getAmountAsInt(0) == 19_500
                && refinery.tank(false).getAmountAsInt(0) == 7_000, "did not stop after one");
        Config.BYPRODUCTS_BLOCK.set(false);
        try {
            craftTwice.run();
        } finally {
            Config.BYPRODUCTS_BLOCK.set(true);
        }
        helper.assertTrue(refinery.inventory.getItem(1).getCount() == 3 && refinery.tank(true).getAmountAsInt(0) == 19_500, "stopped with byproducts off");

        refinery.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, "refine_rubber")); // uses the same fluids
        helper.assertTrue(refinery.tank(false).getAmountAsInt(0) == 1_000 && refinery.tank(true).getAmountAsInt(0) == 19_500, "emptied a tank it can use");
        refinery.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, "refine_residual_rubber"));
        helper.assertTrue(refinery.tank(false).getAmountAsInt(0) == 0 && refinery.tank(true).getAmountAsInt(0) == 0, "kept fluids it can't use");
        helper.succeed();
    }

    /** Steel can be built only after the advancement, even with the parts for it. */
    private static void advancementsUnlockTiers(GameTestHelper helper) {
        ServerPlayer connected = helper.makeMockServerPlayerInLevel(); // always creative, but has the connection that messages need
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.connection = connected.connection;
        BlockPos floor = new BlockPos(0, 1, 0);
        helper.setBlock(floor, Blocks.STONE);
        ItemStack gun = new ItemStack(ModItems.BUILD_GUN.get());
        BuildGunItem.select(gun, MultiblockTemplates.ALL.indexOf(MultiblockTemplates.SMELTER), MachineTier.STEEL.ordinal());
        player.getInventory().setItem(10, new ItemStack(ModItems.SMELTER_MK1.get()));
        player.getInventory().setItem(11, new ItemStack(ModItems.MACHINE_FRAME_STEEL.get(), 64));
        place(helper, player, gun, floor, Direction.UP);
        BlockPos controller = MultiblockTemplates.SMELTER.controllerPosFor(floor.above(), player.getDirection().getOpposite());
        helper.assertBlockPresent(Blocks.AIR, controller);
        for (MachineTier tier : List.of(MachineTier.REINFORCED, MachineTier.STEEL)) {
            AdvancementHolder needed = helper.getLevel().getServer().getAdvancements().get(tier.advancement());
            helper.assertTrue(needed != null, "no advancement for " + tier);
            player.getAdvancements().award(needed, "done");
        }
        place(helper, player, gun, floor, Direction.UP);
        helper.assertBlockPresent(ModBlocks.SMELTER_MK1.get(), controller);
        helper.getLevel().getServer().getPlayerList().remove(connected);
        helper.succeed();
    }

    /** What another mod does that pushes into the end of a pipe: it fits as much as the pipe carries, and trying it out changes nothing. */
    private static void pipesAcceptPushes(GameTestHelper helper) {
        buffer(helper, new BlockPos(0, 1, 0), Fluids.WATER, 0); // stands in for the other mod's block
        for (int x = 1; x < 4; x++) pipe(helper, new BlockPos(x, 1, 0), ModBlocks.PIPE.get(), Direction.EAST);
        FluidBufferBlockEntity target = buffer(helper, new BlockPos(4, 1, 0), Fluids.WATER, 0);
        pipe(helper, new BlockPos(3, 1, 0), ModBlocks.PIPE.get(), Direction.EAST);
        BlockPos first = helper.absolutePos(new BlockPos(1, 1, 0));
        helper.runAfterDelay(7, () -> {
            var inlet = helper.getLevel().getCapability(Capabilities.Fluid.BLOCK, first, Direction.WEST);
            FluidResource water = FluidResource.of(Fluids.WATER);
            int perPass = 300 * 1000 / (1200 / PipeNetworks.INTERVAL);
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertTrue(inlet.insert(water, 5000, tx) == perPass, "took a different amount");
            }
            helper.assertTrue(stored(target) == 0, "kept what was only tried out");
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertTrue(inlet.insert(water, 5000, tx) == perPass && inlet.insert(water, 5000, tx) == 0, "wrong limit");
                helper.assertTrue(inlet.insert(FluidResource.of(Fluids.LAVA), 5, tx) == 0, "mixed two fluids");
                tx.commit();
            }
            helper.assertTrue(stored(target) == perPass, "water did not arrive");
            helper.succeed();
        });
    }

    /** Shards raise the limit, speed costs power, and everything survives saving and breaking. */
    private static void clockSetsSpeed(GameTestHelper helper) {
        BlockPos node = new BlockPos(0, 1, 0);
        helper.setBlock(node, ModBlocks.IRON_RESOURCE_NODE.get());
        helper.setBlock(node.above(), ModBlocks.MINER_MK1.get());
        MinerBlockEntity miner = helper.getBlockEntity(node.above(), MinerBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(0, new ItemStack(ModItems.POWER_SHARD.get(), 5));
        AbstractContainerMenu menu = miner.createMenu(1, player.getInventory(), player);
        menu.clickMenuButton(player, 2 * Clock.NORMAL);
        helper.assertTrue(miner.clock().speed() == Clock.NORMAL, "faster without shards");
        menu.quickMoveStack(player, MinerBlockEntity.OUTPUT_SLOTS + 27); // first slot of the hotbar
        helper.assertTrue(player.getInventory().countItem(ModItems.POWER_SHARD.get()) == 3, "should take 2 shards");
        Runnable tick = () -> {
            miner.energyCap.set(2000);
            MinerBlockEntity.serverTick(helper.getLevel(), miner.getBlockPos(), miner.getBlockState(), miner);
        };
        tick.run();
        int power = 2000 - miner.energyCap.getAmountAsInt();
        menu.clickMenuButton(player, 2 * Clock.NORMAL);
        tick.run();
        helper.assertTrue(miner.clock().work(1) == 2, "not twice as fast");
        helper.assertTrue(2000 - miner.energyCap.getAmountAsInt() == (int) Math.ceil(power * 2.5), "wrong power: " + (2000 - miner.energyCap.getAmountAsInt()));
        Clock exact = new Clock(() -> {});
        exact.set(6667); // 10 per minute of something that makes 15
        int done = 0;
        for (int i = 0; i < 12_000; i++) done += exact.work(1);
        helper.assertTrue(done / 80 == 100, "a typed rate is not exact: " + done);

        ItemStack mk2 = new ItemStack(ModBlocks.MINER_MK2.get());
        helper.assertTrue(MarkUpgrade.tryUpgrade(player, mk2, helper.getLevel(), miner.getBlockPos()), "not upgraded");
        helper.assertTrue(helper.getBlockEntity(node.above(), MinerBlockEntity.class).clock().speed() == 2 * Clock.NORMAL, "lost its speed");
        helper.setBlock(node.above(), Blocks.AIR);
        helper.assertItemEntityCountIs(ModItems.POWER_SHARD.get(), node.above(), 2, 2);
        helper.succeed();
    }

    /** Fills canisters through a pipe, then empties them through the same pipe. */
    private static void packagerFillsAndEmpties(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 1);
        FluidBufferBlockEntity buffer = buffer(helper, pos.west(2), Fluids.LAVA, 10);
        helper.setBlock(pos, ModBlocks.PACKAGER.get());
        pipe(helper, pos.west(), ModBlocks.PIPE.get(), Direction.EAST);
        PackagerBlockEntity packager = helper.getBlockEntity(pos, PackagerBlockEntity.class);
        helper.onEachTick(() -> packager.energyCap.set(2000));
        helper.assertTrue(Transfer.pushItem(helper.getLevel(), packager.getBlockPos(), Direction.NORTH, new ItemStack(ModItems.FLUID_CANISTER.get())), "belt can't put in canisters");
        helper.assertTrue(!packager.canPlaceItem(0, new ItemStack(Items.COAL)), "takes coal");
        packager.getItem(0).setCount(3);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(packager.getItem(1).getCount() == 3 && CanisterItem.fluid(packager.getItem(1)).getAmount() == 1000, "not filled"))
                .thenExecute(() -> {
                    helper.assertTrue(stored(buffer) + packager.tank.getAmountAsInt(0) == 7_000, "lava got lost or made");
                    packager.setItem(0, packager.removeItemNoUpdate(1));
                })
                .thenWaitUntil(() -> helper.assertTrue(packager.getItem(1).getCount() == 3 && CanisterItem.fluid(packager.getItem(1)).isEmpty() && stored(buffer) == 10_000, "not emptied"))
                .thenExecute(() -> { // buckets work too, and what can't be emptied stays where it is
                    packager.removeItemNoUpdate(1);
                    packager.setItem(0, new ItemStack(Items.LAVA_BUCKET));
                })
                .thenWaitUntil(() -> helper.assertTrue(packager.getItem(1).is(Items.BUCKET) && stored(buffer) == 11_000, "bucket not emptied"))
                .thenSucceed();
    }

    /** It refuels from a canister, lifts while jump is held, and uses the fuel up. */
    private static void jetpackFliesOnFuel(GameTestHelper helper) {
        ServerPlayer connected = helper.makeMockServerPlayerInLevel(); // has the connection that the jetpack needs
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.connection = connected.connection;
        ItemStack canister = new ItemStack(ModItems.FLUID_CANISTER.get());
        canister.set(ModDataComponents.FLUID.get(), SimpleFluidContent.copyOf(new FluidStack(ModFluids.FUEL.get(), 1000)));
        player.getInventory().setItem(0, canister);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.JETPACK.get()));
        player.setPos(helper.absoluteVec(new Vec3(1, 3, 1)));
        player.setOnGround(false);
        Consumer<Boolean> tenTicks = jump -> {
            player.setDeltaMovement(Vec3.ZERO);
            player.setLastClientInput(new Input(false, false, false, false, jump, false, false));
            for (int i = 0; i < 10; i++) {
                player.tickCount = i;
                JetpackItem.tick(player);
            }
        };
        tenTicks.accept(false);
        ItemStack pack = player.getItemBySlot(EquipmentSlot.CHEST);
        helper.assertTrue(JetpackItem.fuel(pack) == 300 && player.getDeltaMovement().y == 0, "not refuelled, or flies by itself");
        helper.assertTrue(CanisterItem.fluid(player.getInventory().getItem(0)).isEmpty() && player.getInventory().countItem(ModItems.FLUID_CANISTER.get()) == 1, "no empty canister back");
        tenTicks.accept(true);
        helper.assertTrue(JetpackItem.fuel(pack) == 290 && player.getDeltaMovement().y > 0.3, "does not fly");
        pack.set(ModDataComponents.JETPACK_FUEL.get(), 0);
        tenTicks.accept(true);
        helper.assertTrue(player.getDeltaMovement().y == 0, "flies without fuel");
        helper.getLevel().getServer().getPlayerList().remove(connected);
        helper.succeed();
    }

    /** It takes the wall around the block, but not what is far harder or holds something, and only with power. */
    private static void powerDrillDigsAround(GameTestHelper helper) {
        ServerPlayer connected = helper.makeMockServerPlayerInLevel();
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.connection = connected.connection;
        player.setPos(helper.absoluteVec(new Vec3(2.5, 2, 0.5)));
        player.setXRot(0);
        player.setYRot(0); // south, at a wall from (1, 2, 3) to (3, 4, 4)
        BlockPos middle = new BlockPos(2, 3, 3);
        ItemStack drill = new ItemStack(ModItems.POWER_DRILL.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, drill);
        // a charger of any mod fills a drill through the item energy capability
        for (var tier : List.of(ModItems.POWER_DRILL, ModItems.POWER_DRILL_MK2, ModItems.POWER_DRILL_MK3)) {
            var access = net.neoforged.neoforge.transfer.access.ItemAccess.forStack(new ItemStack(tier.get()));
            try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                helper.assertTrue(access.getCapability(Capabilities.Energy.ITEM).insert(1000, tx) == 1000, "a charger can fill " + tier.getId());
            }
        }
        java.util.function.IntSupplier dig = () -> {
            for (BlockPos pos : BlockPos.betweenClosed(1, 2, 3, 3, 4, 4)) helper.setBlock(pos, Blocks.STONE);
            helper.setBlock(new BlockPos(1, 2, 3), Blocks.OBSIDIAN);
            helper.setBlock(new BlockPos(3, 2, 3), Blocks.FURNACE);
            helper.setBlock(new BlockPos(1, 4, 3), Blocks.DEEPSLATE_IRON_ORE);
            player.gameMode.destroyBlock(helper.absolutePos(middle));
            int left = 0;
            for (BlockPos pos : BlockPos.betweenClosed(1, 2, 3, 3, 4, 4)) if (!helper.getBlockState(pos).isAir()) left++;
            return left;
        };
        helper.assertTrue(dig.getAsInt() == 17, "digs more than one block without power");
        drill.set(ModDataComponents.ENERGY.get(), 1_000);
        int left = dig.getAsInt();
        helper.assertTrue(left == 11 && helper.getBlockState(new BlockPos(1, 2, 3)).is(Blocks.OBSIDIAN) && helper.getBlockState(new BlockPos(3, 2, 3)).is(Blocks.FURNACE),
                "expected 11 blocks left, got " + left);
        helper.assertTrue(PowerDrillItem.energy(player.getMainHandItem()) == 300, "has " + PowerDrillItem.energy(player.getMainHandItem()) + " FE left");
        player.setShiftKeyDown(true);
        helper.assertTrue(dig.getAsInt() == 17, "digs more than one block while sneaking");
        player.setShiftKeyDown(false);
        ItemStack mk3 = new ItemStack(ModItems.POWER_DRILL_MK3.get());
        mk3.set(ModDataComponents.ENERGY.get(), 10_000);
        player.setItemInHand(InteractionHand.MAIN_HAND, mk3);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 3, 4, 5, 3)) helper.setBlock(pos, Blocks.STONE);
        helper.assertTrue(PowerDrillItem.around(player, helper.absolutePos(middle)).size() == 24, "the Mk.3 does not dig 5 by 5");
        helper.getLevel().getServer().getPlayerList().remove(connected);
        helper.succeed();
    }

    /** Steel digs like diamond, alclad and the Mk.2 drill like netherite, and nether quartz goes where raw quartz does. */
    private static void gearDigsByTier(GameTestHelper helper) {
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        helper.assertFalse(new ItemStack(ModItems.POWER_DRILL.get()).isCorrectToolForDrops(obsidian), "the Mk.1 drill gets obsidian");
        for (Item tool : List.of(ModItems.POWER_DRILL_MK2.get(), ModItems.STEEL_PICKAXE.get(), ModItems.ALCLAD_PICKAXE.get())) {
            helper.assertTrue(new ItemStack(tool).isCorrectToolForDrops(obsidian), tool + " does not get obsidian");
        }
        helper.assertTrue(new ItemStack(ModItems.REINFORCED_ALCLAD_PICKAXE.get()).getDestroySpeed(obsidian) > new ItemStack(Items.NETHERITE_PICKAXE).getDestroySpeed(obsidian)
                && new ItemStack(ModItems.ALCLAD_PICKAXE.get()).getDestroySpeed(obsidian) < new ItemStack(Items.NETHERITE_PICKAXE).getDestroySpeed(obsidian), "alclad tiers are in the wrong order");
        var loot = helper.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("sfactory", "chests/crash_site")));
        java.util.function.Function<ServerLevel, Boolean> kits = level -> loot.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                .create(LootContextParamSets.CHEST)).stream().anyMatch(stack -> stack.is(ModItems.REINFORCEMENT_KIT.get()));
        helper.assertTrue(kits.apply(helper.getLevel().getServer().getLevel(Level.NETHER)) && !kits.apply(helper.getLevel()), "Reinforcement Kits are not only in Nether crash sites");
        helper.assertTrue(new ItemStack(ModItems.STEEL_AXE.get()).has(DataComponents.BLOCK_TRANSFORMER), "the steel axe does not strip logs");
        helper.assertTrue(ModItems.ALCLAD_CHESTPLATE.get().getDefaultInstance().has(DataComponents.EQUIPPABLE), "the alclad chestplate cannot be worn");
        var crystal = helper.getLevel().recipeAccess().recipeMap().values().stream()
                .filter(r -> r.value() instanceof ConstructorRecipe c && c.result().create().is(ModItems.QUARTZ_CRYSTAL.get())).findFirst().orElseThrow();
        helper.assertTrue(((ConstructorRecipe) crystal.value()).matches(new SingleRecipeInput(new ItemStack(Items.QUARTZ, 10)), helper.getLevel()), "nether quartz makes no quartz crystal");
        helper.succeed();
    }

    /** Two poles wired only through a pole whose chunk isn't loaded still share their power. */
    private static void powerCrossesUnloadedPoles(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), ModBlocks.POWER_POLE.get());
        helper.setBlock(new BlockPos(5, 1, 1), ModBlocks.POWER_POLE.get());
        PowerPoleBlockEntity a = helper.getBlockEntity(new BlockPos(1, 1, 1), PowerPoleBlockEntity.class), b = helper.getBlockEntity(new BlockPos(5, 1, 1), PowerPoleBlockEntity.class);
        BlockPos far = helper.absolutePos(new BlockPos(1, 1, 1)).offset(0, 0, 100_000);
        helper.assertFalse(helper.getLevel().isLoaded(far), "the far pole is loaded");
        a.addConnection(far);
        b.addConnection(far);
        PoleWires.set(helper.getLevel(), far, List.of(a.getBlockPos(), b.getBlockPos()), 1_000);
        helper.onEachTick(() -> a.energyCap.set(1_000));
        helper.succeedWhen(() -> {
            helper.assertTrue(b.energyCap.getAmountAsInt() > 0, "no power came through the unloaded pole");
            helper.assertTrue(a.connections.contains(far), "the wire to the unloaded pole was dropped");
            PoleWires.remove(helper.getLevel(), far);
        });
    }

    private static void polesChargeItems(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(5, new ItemStack(ModItems.POWER_DRILL.get()));
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.POWER_POLE_MK3.get());
        PowerPoleBlockEntity pole = helper.getBlockEntity(pos, PowerPoleBlockEntity.class);
        pole.energyCap.set(3_000);
        player.setPos(helper.absoluteVec(new Vec3(2, 11, 2)));
        PoleCharging.charge(player);
        helper.assertTrue(pole.energyCap.getAmountAsInt() == 3_000, "charges from too far away");
        player.setPos(helper.absoluteVec(new Vec3(2, 4, 2)));
        PoleCharging.charge(player);
        helper.assertTrue(pole.energyCap.getAmountAsInt() == 1_000 && PowerDrillItem.energy(player.getInventory().getItem(5)) == 2_000, "wrong charge");
        PoleCharging.charge(player);
        helper.assertTrue(pole.energyCap.getAmountAsInt() == 0 && PowerDrillItem.energy(player.getInventory().getItem(5)) == 3_000, "power was made or lost");
        helper.succeed();
    }

    /** ModBuilding and generate_building_blocks.py list the same blocks, and each can be made. */
    private static void buildingBlocksHaveData(GameTestHelper helper) {
        TagKey<Block> tag = TagKey.create(Registries.BLOCK, Identifier.parse("sfactory:building"));
        Set<Item> made = new HashSet<>();
        for (RecipeHolder<?> recipe : helper.getLevel().getServer().getRecipeManager().getRecipes()) {
            if (!recipe.id().identifier().getPath().startsWith("building/")) continue;
            recipe.value().display().forEach(display -> display.result().resolveForStacks(SlotDisplayContext.fromLevel(helper.getLevel())).forEach(s -> made.add(s.getItem())));
        }
        for (var item : ModBuilding.ITEMS) {
            helper.assertTrue(Block.byItem(item.get()).defaultBlockState().is(tag), item + " is not in the generator");
            helper.assertTrue(made.contains(item.get()), item + " has no recipe");
        }
        long tagged = BuiltInRegistries.BLOCK.stream().filter(block -> block.defaultBlockState().is(tag)).count();
        helper.assertTrue(tagged == ModBuilding.ITEMS.size(), tagged + " blocks in the generator, " + ModBuilding.ITEMS.size() + " in the code");
        helper.succeed();
    }

    /** Dye changes the colour and nothing else. A block with two railings costs and gives back two, also when it is turned. */
    private static void paintingAndRailings(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos stairs = new BlockPos(1, 1, 1), rails = new BlockPos(3, 1, 1);
        for (Direction side : Direction.Plane.HORIZONTAL) { // ramps are walked on like stairs
            var ramp = block("orange_foundation_ramp").defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, side);
            var stair = Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, side);
            helper.assertTrue(!net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(ramp.getCollisionShape(helper.getLevel(), BlockPos.ZERO), stair.getCollisionShape(helper.getLevel(), BlockPos.ZERO),
                    net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME), "a ramp to the " + side + " is not like a stair");
        }
        helper.setBlock(stairs, block("orange_foundation_stairs").defaultBlockState().setValue(StairBlock.FACING, Direction.WEST).setValue(StairBlock.HALF, Half.TOP));
        ItemStack dye = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("minecraft:blue_dye")));
        helper.assertTrue(Painting.tryPaint(player, dye, helper.getLevel(), helper.absolutePos(stairs)), "not painted");
        BlockState painted = helper.getBlockState(stairs);
        helper.assertTrue(painted.is(block("blue_foundation_stairs")) && painted.getValue(StairBlock.FACING) == Direction.WEST
                && painted.getValue(StairBlock.HALF) == Half.TOP && dye.getCount() == 1, "painted to " + painted);
        helper.assertTrue(!Painting.tryPaint(player, dye, helper.getLevel(), helper.absolutePos(stairs)), "painted twice");

        Item railing = block("railing").asItem();
        helper.setBlock(rails.below(), Blocks.STONE);
        for (double[] at : new double[][]{{0.5, 0.1}, {0.9, 0.5}}) {
            BlockPos floor = helper.absolutePos(rails.below());
            ItemStack stack = new ItemStack(railing);
            BlockHitResult hit = new BlockHitResult(Vec3.atLowerCornerOf(floor).add(at[0], 1, at[1]), Direction.UP, floor, false);
            ((BlockItem) railing).place(new BlockPlaceContext(helper.getLevel(), null, InteractionHand.MAIN_HAND, stack, hit));
        }
        BlockState both = helper.getBlockState(rails);
        helper.assertTrue(both.is(block("railing")) && both.getValue(BlockStateProperties.NORTH) && both.getValue(BlockStateProperties.EAST) && RailingBlock.count(both) == 2, "placed " + both);
        int dropped = Block.getDrops(both, helper.getLevel(), helper.absolutePos(rails), null).stream().mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(dropped == 2, "dropped " + dropped);
        Blueprint saved = Blueprint.scan(helper.getLevel(), BoundingBox.fromCorners(helper.absolutePos(rails), helper.absolutePos(rails)), Direction.NORTH).blueprint();
        helper.assertTrue(saved.parts().get(railing) == 2, "a blueprint takes " + saved.parts());
        saved.forEachBlock(new Blueprint.Placement(BlockPos.ZERO, Rotation.CLOCKWISE_90), (pos, state) ->
                helper.assertTrue(state.getValue(BlockStateProperties.EAST) && state.getValue(BlockStateProperties.SOUTH) && !state.getValue(BlockStateProperties.NORTH), "turned to " + state));
        helper.succeed();
    }

    private static Block block(String name) { return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(SFactory.MODID, name)); }

    /** One click colours a line of belts and lifts up to a splitter; Mk. upgrades and Blueprints keep it, and a wet sponge takes it off. */
    private static void dyesColourBeltLines(GameTestHelper helper) {
        BlockState east = ModBlocks.CONVEYOR_MK1.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST);
        BlockState lift = ModBlocks.CONVEYOR_LIFT.get().defaultBlockState().setValue(LiftBlock.IN, Direction.WEST).setValue(LiftBlock.FACING, Direction.EAST);
        helper.setBlock(new BlockPos(0, 1, 1), east);
        helper.setBlock(new BlockPos(1, 1, 1), east);
        helper.setBlock(new BlockPos(2, 1, 1), lift.setValue(LiftBlock.BOTTOM, true).setValue(LiftBlock.TOP, false));
        helper.setBlock(new BlockPos(2, 2, 1), lift.setValue(LiftBlock.BOTTOM, false).setValue(LiftBlock.TOP, true));
        helper.setBlock(new BlockPos(3, 2, 1), east);
        helper.setBlock(new BlockPos(4, 2, 1), ModBlocks.SPLITTER.get().defaultBlockState().setValue(SplitterBlock.FACING, Direction.EAST));
        helper.setBlock(new BlockPos(5, 2, 1), east);
        List<BlockPos> line = List.of(new BlockPos(0, 1, 1), new BlockPos(1, 1, 1), new BlockPos(2, 1, 1), new BlockPos(2, 2, 1), new BlockPos(3, 2, 1));
        Function<BlockPos, DyeColor> colour = pos -> helper.getBlockEntity(pos, BeltBlockEntity.class).colour();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack dye = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("minecraft:red_dye")));
        BlockPos first = helper.absolutePos(line.getFirst());
        helper.assertTrue(Painting.tryPaint(player, dye, helper.getLevel(), first) && dye.getCount() == 1, "not painted, or used up the dye");
        for (BlockPos pos : line) helper.assertTrue(colour.apply(pos) == DyeColor.RED, pos + " is " + colour.apply(pos));
        helper.assertTrue(colour.apply(new BlockPos(5, 2, 1)) == null, "painted beyond the splitter");
        helper.assertTrue(!Painting.tryPaint(player, dye, helper.getLevel(), first), "painted twice");

        ItemStack mk2 = new ItemStack(ModItems.CONVEYOR_MK2.get());
        helper.assertTrue(MarkUpgrade.tryUpgrade(player, mk2, helper.getLevel(), first) && colour.apply(line.getFirst()) == DyeColor.RED, "an upgrade lost the colour");
        Blueprint saved = Blueprint.scan(helper.getLevel(), BoundingBox.fromCorners(first, first), Direction.NORTH).blueprint();
        BlockPos copy = new BlockPos(0, 1, 4);
        saved.build(helper.getLevel(), new Blueprint.Placement(helper.absolutePos(copy), Rotation.NONE), true);
        helper.assertTrue(colour.apply(copy) == DyeColor.RED, "a Blueprint lost the colour");

        helper.assertTrue(Painting.tryPaint(player, new ItemStack(Items.WET_SPONGE), helper.getLevel(), first), "not cleaned");
        for (BlockPos pos : line) helper.assertTrue(colour.apply(pos) == null, pos + " is still " + colour.apply(pos));
        helper.succeed();
    }

    /** A wall goes into a belt, also right before a ramp, and can be painted while something is on it. */
    private static void beltsRunThroughWalls(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos wall = new BlockPos(2, 2, 1);
        for (int x = 1; x <= 4; x++) {
            helper.setBlock(new BlockPos(x, x == 4 ? 1 : 2, 1), ModBlocks.CONVEYOR_MK3.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST));
        }
        helper.setBlock(new BlockPos(5, 1, 1), Blocks.CHEST);

        Item item = block("orange_belt_wall").asItem();
        BlockPos belt = helper.absolutePos(wall);
        ItemStack stack = new ItemStack(item);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(belt), Direction.UP, belt, false);
        ((BlockItem) item).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit));
        helper.assertTrue(helper.getBlockState(wall).is(block("orange_belt_wall")) && helper.getBlockState(wall).getValue(ConveyorBlock.FACING) == Direction.EAST,
                "placed " + helper.getBlockState(wall));
        helper.assertTrue(player.getInventory().countItem(ModItems.CONVEYOR_MK3.get()) == 1, "the belt was not given back");
        for (BlockPos pos : List.of(wall.west(), wall)) {
            helper.getBlockEntity(pos, ConveyorBlockEntity.class).items.add(new ConveyorBlockEntity.BeltItem(new ItemStack(Items.COAL), 0));
        }
        Painting.tryPaint(player, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("minecraft:red_dye"))), helper.getLevel(), belt);
        helper.assertTrue(helper.getBlockState(wall).is(block("red_belt_wall")), "not painted");
        helper.succeedWhen(() -> helper.assertTrue(helper.getBlockEntity(new BlockPos(5, 1, 1), ChestBlockEntity.class).countItem(Items.COAL) == 2, "coal did not arrive"));
    }

    /** A drive takes time and power, and teaches one of three recipes. Only then can the player pick it, and the menu hides it until then. */
    private static void researchTeachesRecipes(GameTestHelper helper) {
        ServerPlayer connected = helper.makeMockServerPlayerInLevel(); // has the connection that messages need
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.connection = connected.connection;
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.RESEARCH_BENCH.get());
        ResearchBenchBlockEntity bench = helper.getBlockEntity(pos, ResearchBenchBlockEntity.class);
        bench.setItem(0, new ItemStack(ModItems.HARD_DRIVE.get(), 2));
        bench.energyCap.set(1000);
        for (int i = 0; i < ResearchBenchBlockEntity.TICKS; i++) ResearchBenchBlockEntity.serverTick(helper.getLevel(), bench.getBlockPos(), bench.getBlockState(), bench);
        helper.assertTrue(bench.progress() == 10 && !bench.isDone(), "1000 FE gave " + bench.progress() + " ticks");
        for (int i = 0; i < ResearchBenchBlockEntity.TICKS; i++) {
            bench.energyCap.set(1000);
            ResearchBenchBlockEntity.serverTick(helper.getLevel(), bench.getBlockPos(), bench.getBlockState(), bench);
        }
        ResearchBenchMenu menu = new ResearchBenchMenu(0, player.getInventory(), bench);
        List<Identifier> choices = bench.choices();
        helper.assertTrue(bench.isDone() && Set.copyOf(choices).size() == 3, "offers " + choices);

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        bench.writeMenuData(buf, helper.getLevel());
        new ResearchBenchMenu(0, player.getInventory(), buf);
        helper.assertTrue(buf.readableBytes() == 0, "menu data mismatch");

        helper.assertTrue(menu.clickMenuButton(player, 1) && bench.getItem(0).getCount() == 1 && bench.progress() == 0, "did not use up the drive");
        for (RecipeHolder<?> recipe : Alternates.all(helper.getLevel())) {
            helper.assertTrue(Alternates.learned(player, recipe) == recipe.id().identifier().equals(choices.get(1)), "wrong recipe learned: " + recipe.id().identifier());
        }
        helper.assertTrue(!menu.clickMenuButton(player, 1), "learned without a drive that was read");

        ConstructorBlockEntity constructor = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC, new BlockPos(1, 1, 4), ConstructorBlockEntity.class);
        RecipeHolder<?> castScrew = Alternates.all(helper.getLevel()).stream().filter(r -> r.id().identifier().getPath().equals("alternate/cast_screw")).findFirst().orElseThrow();
        player.resetRecipes(List.of(castScrew));
        helper.assertTrue(!Alternates.is(constructor.currentRecipe() == null ? castScrew.id().identifier() : constructor.getSelectedRecipe()), "starts with an alternate recipe");
        for (boolean knows : new boolean[]{false, true}) {
            if (knows) player.awardRecipes(List.of(castScrew));
            RegistryFriendlyByteBuf data = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            constructor.writeMenuData(data, player);
            ConstructorMenu shown = new ConstructorMenu(0, player.getInventory(), data);
            int place = 0;
            while (!shown.recipes.get(place).name().equals(Optional.of(Alternates.name(castScrew.id().identifier())))) place++;
            constructor.pickRecipe(place, player);
            helper.assertTrue(shown.locked.get(place) != knows && constructor.getSelectedRecipe().equals(castScrew.id().identifier()) == knows, "picking it while knowing it: " + knows);
        }
        helper.getLevel().getServer().getPlayerList().remove(connected);
        helper.setBlock(pos, Blocks.AIR); // or the villager of another test wants to work at it
        helper.succeed();
    }

    /** A villager without a job takes the one at the bench. It has trades at every level and never sells Power Shards, because nobody should be able to make them. */
    private static void engineerWorksAndTrades(GameTestHelper helper) {
        tickEntities(helper);
        var level = helper.getLevel();
        for (int rank = 1; rank <= 5; rank++) {
            Villager trader = new Villager(EntityTypes.VILLAGER, level);
            trader.setVillagerData(trader.getVillagerData().withProfession(ModWorld.ENGINEER).withLevel(rank));
            // there are no crash sites in the flat world of the tests, so no map either
            helper.assertTrue(rank == 2 || trader.getOffers().size() == 2, "level " + rank + " has " + trader.getOffers().size() + " trades");
            helper.assertTrue(trader.getOffers().stream().noneMatch(o -> o.getResult().is(ModItems.POWER_SHARD.get()) || o.getResult().is(ModItems.HARD_DRIVE.get())), "sells what has to be found");
        }
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 4, 4, 4)) {
            boolean inside = pos.getY() > 1 && pos.getX() % 4 != 0 && pos.getZ() % 4 != 0;
            helper.setBlock(pos, inside ? Blocks.AIR : Blocks.GLASS);
        }
        helper.setBlock(new BlockPos(1, 2, 1), ModBlocks.RESEARCH_BENCH.get());
        Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(3, 2, 3));
        helper.succeedWhen(() -> helper.assertTrue(villager.getVillagerData().profession().is(ModWorld.ENGINEER), "has no job yet"));
    }

    /** Ignores who is near until it is hit; then others of the herd fight too. Drops Alien Meat, as Hogs do, which can be cooked. */
    private static void mossbacksAreNeutral(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        tickEntities(helper);
        for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        var one = helper.spawn(ModEntities.MOSSBACK.get(), new BlockPos(2, 1, 2));
        var two = helper.spawn(ModEntities.MOSSBACK.get(), new BlockPos(5, 1, 5));
        var cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(4, 1, 2));
        helper.startSequence()
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(one.getTarget() == null && two.getTarget() == null, "attacks without a reason");
                    one.hurtServer(level, level.damageSources().mobAttack(cow), 1);
                })
                .thenWaitUntil(() -> helper.assertTrue(one.getTarget() == cow && two.getTarget() == cow && cow.getHealth() < cow.getMaxHealth(), "the herd does not fight back"))
                .thenExecute(() -> {
                    helper.assertTrue(one.isFood(new ItemStack(Items.SWEET_BERRIES)) && one.getBreedOffspring(level, two) != null, "can't be bred");
                    var hog = helper.spawn(ModEntities.HOG.get(), new BlockPos(6, 1, 1));
                    for (var mob : List.of(one, two, hog)) mob.kill(level);
                })
                .thenExecuteAfter(2, () -> {
                    int meat = level.getEntitiesOfClass(ItemEntity.class, AABB.encapsulatingFullBlocks(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(7, 3, 7))).inflate(4), item -> item.getItem().is(ModItems.ALIEN_MEAT.get())).stream().mapToInt(item -> item.getItem().getCount()).sum();
                    helper.assertTrue(meat >= 6, "dropped only " + meat + " Alien Meat");
                    var recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(new ItemStack(ModItems.ALIEN_MEAT.get())), level);
                    helper.assertTrue(recipe.isPresent(), "can't be cooked");
                    cow.discard();
                })
                .thenSucceed();
    }

    /** Along a belt, up a slope, around a corner and down again, but not while redstone stops it. */
    private static void beltsCarryMobs(GameTestHelper helper) {
        tickEntities(helper);
        Block belt = ModBlocks.CONVEYOR_MK5.get();
        BlockState east = belt.defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST), south = belt.defaultBlockState().setValue(ConveyorBlock.FACING, Direction.SOUTH);
        for (int x = 0; x < 4; x++) helper.setBlock(new BlockPos(x, 1, 1), east);
        for (int x = 4; x < 6; x++) helper.setBlock(new BlockPos(x, 2, 1), east);
        for (int z = 1; z < 4; z++) helper.setBlock(new BlockPos(6, 2, z), south);
        for (int z = 4; z < 7; z++) helper.setBlock(new BlockPos(6, 1, z), south);
        helper.assertBlockProperty(new BlockPos(3, 1, 1), ConveyorBlock.SHAPE, ConveyorShape.ASCENDING);
        helper.assertBlockProperty(new BlockPos(6, 2, 1), ConveyorBlock.SHAPE, ConveyorShape.CORNER_RIGHT);
        helper.assertBlockProperty(new BlockPos(6, 1, 4), ConveyorBlock.SHAPE, ConveyorShape.DESCENDING);
        var sheep = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, new Vec3(0.5, 1.4, 1.5));
        helper.setBlock(new BlockPos(1, 1, 6), east);
        helper.setBlock(new BlockPos(1, 1, 7), Blocks.REDSTONE_BLOCK);
        var chicken = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, new Vec3(1.5, 1.4, 6.5));
        Vec3 stood = chicken.position();
        long start = helper.getTick();
        helper.succeedWhen(() -> {
            Vec3 at = helper.relativeVec(sheep.position());
            helper.assertTrue(at.x > 6 && at.x < 7 && at.z > 6, "the sheep only got to " + at);
            // 12 blocks at 1/6 of a block a tick
            helper.assertTrue(helper.getTick() - start > 55, "it was faster than the items");
            helper.assertTrue(chicken.position().subtract(stood).horizontalDistance() < 0.1, "a stopped belt carries");
        });
    }

    /** A truck keeps its colour and name as an item, a drone its name in its port, and maps get all of them. */
    private static void trucksAndDronesAreToldApart(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        AABB area = AABB.encapsulatingFullBlocks(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(7, 3, 7)));
        tickEntities(helper);
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        Truck truck = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(2, 1, 2));
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        tag.set(DataComponents.CUSTOM_NAME, Component.literal("Big Red"));
        for (ItemStack stack : List.of(tag, new ItemStack(Items.DYE.pick(DyeColor.RED)))) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            truck.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
            helper.assertTrue(stack.getCount() == 1, stack + " was used up");
        }
        int red = DyeColor.RED.getTextureDiffuseColor() & 0xFFFFFF;
        helper.assertTrue(truck.colour() == red && truck.isCustomNameVisible() && !player.isPassenger(), "was not painted and named");
        BlockPos home = new BlockPos(6, 1, 6);
        placeAs(helper, level, helper.absolutePos(home), ModBlocks.DRONE_PORT.get(), Direction.NORTH, player);
        DronePortBlockEntity port = helper.getBlockEntity(home, DronePortBlockEntity.class);
        port.setItem(DronePortBlockEntity.DRONE, new ItemStack(ModItems.DRONE.get()));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(!level.getEntitiesOfClass(Drone.class, area).isEmpty(), "no drone"))
                .thenExecuteAfter(2, () -> {
                    ItemStack name = new ItemStack(Items.NAME_TAG);
                    name.set(DataComponents.CUSTOM_NAME, Component.literal("Buzz"));
                    player.setItemInHand(InteractionHand.MAIN_HAND, name);
                    level.getEntitiesOfClass(Drone.class, area).getFirst().interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
                })
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(level.getEntitiesOfClass(Drone.class, area).getFirst().getCustomName().getString().equals("Buzz"), "the drone was not named");
                    helper.assertTrue(port.getItem(DronePortBlockEntity.DRONE).getHoverName().getString().equals("Buzz"), "its item was not named");
                    var shown = VehiclesPayload.in(level).stream().filter(v -> area.contains(Vec3.atCenterOf(v.pos()))).toList();
                    helper.assertTrue(shown.size() == 2 && shown.getFirst().colour() == red && shown.getFirst().name().get().getString().equals("Big Red")
                            && shown.getLast().drone() && shown.getLast().name().get().getString().equals("Buzz"), "maps get " + shown);
                    truck.destroy(level, level.damageSources().generic());
                    ItemStack dropped = level.getEntitiesOfClass(ItemEntity.class, area, item -> item.getItem().is(ModItems.TRUCK.get())).getFirst().getItem();
                    helper.assertTrue(dropped.getHoverName().getString().equals("Big Red") && dropped.get(DataComponents.DYED_COLOR).rgb() == red, "the item forgot its name or colour");
                })
                .thenSucceed();
    }

    /** Every wreck has a chest with a drive in it, and villages know the Engineer's house. */
    /** A Hoglin turns into a Zoglin outside the Nether after 15 seconds; a Hog never does, and it goes for players. */
    private static void hogsStayHogs(GameTestHelper helper) {
        var hog = helper.spawn(ModEntities.HOG.get(), new BlockPos(2, 1, 2));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(5, 1, 5)));
        helper.startSequence().thenIdle(400).thenExecute(() -> {
            helper.assertTrue(hog.isAlive() && !hog.isConverting(), "the Hog turned into something else");
            hog.discard(); // or it wanders into other tests
        }).thenSucceed();
    }

    /** In a minute: what the guide's table says, also where the time an item takes is not a whole number of ticks. */
    private static void minersDigTheirRate(GameTestHelper helper) {
        record Case(Block miner, com.kingcast25.sfactory.world.Purity purity, int perMinute) {}
        int x = 0;
        for (Case c : List.of(new Case(ModBlocks.MINER_MK3.get(), com.kingcast25.sfactory.world.Purity.PURE, 480), new Case(ModBlocks.MINER_MK1.get(), com.kingcast25.sfactory.world.Purity.IMPURE, 30))) {
            BlockPos node = new BlockPos(x, 1, 1);
            helper.setBlock(node, ModBlocks.IRON_RESOURCE_NODE.get().defaultBlockState().setValue(com.kingcast25.sfactory.block.ResourceNodeBlock.PURITY, c.purity()));
            helper.setBlock(node.above(), c.miner());
            MinerBlockEntity miner = helper.getBlockEntity(node.above(), MinerBlockEntity.class);
            for (int t = 0; t < 1200; t++) {
                miner.energyCap.set(miner.energyCap.getCapacityAsInt());
                MinerBlockEntity.serverTick(helper.getLevel(), miner.getBlockPos(), miner.getBlockState(), miner);
            }
            int dug = miner.inventory.countItem(Items.RAW_IRON);
            helper.assertTrue(Math.abs(dug - c.perMinute()) <= 1, c.miner() + " on a " + c.purity() + " node dug " + dug + " in a minute, not " + c.perMinute());
            x += 3;
        }
        helper.succeed();
    }

    /** A uranium node in the dark brings cave spiders while a player is near, never more than three. */
    private static void nodesBringCaveSpiders(GameTestHelper helper) {
        BlockPos node = new BlockPos(3, 1, 3);
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(1, 1, 1), new BlockPos(5, 4, 5))) helper.setBlock(pos, Blocks.STONE);
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(2, 2, 2), new BlockPos(4, 3, 4))) helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(node, ModBlocks.URANIUM_RESOURCE_NODE.get());
        BlockPos at = helper.absolutePos(node);
        java.util.function.IntSupplier spiders = () -> helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.spider.CaveSpider.class, new net.minecraft.world.phys.AABB(at).inflate(8)).size();
        Runnable ticks = () -> { for (int i = 0; i < 10; i++) helper.getBlockState(node).randomTick(helper.getLevel(), at, helper.getLevel().getRandom()); };
        helper.startSequence().thenIdle(20).thenExecute(() -> { // until the light inside is known
            ticks.run();
            helper.assertTrue(spiders.getAsInt() == 0, "spiders come with nobody near");
            ServerPlayer near = helper.makeMockServerPlayerInLevel();
            near.setPos(helper.absoluteVec(new Vec3(3, 6, 3)));
            ticks.run();
            int count = spiders.getAsInt();
            helper.getLevel().getServer().getPlayerList().remove(near);
            helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.spider.CaveSpider.class, new net.minecraft.world.phys.AABB(at).inflate(8)).forEach(spider -> spider.discard());
            helper.assertTrue(count == 3, count + " spiders came, not 3");
        }).thenSucceed();
    }

    private static void crashSitesHoldDrives(GameTestHelper helper) {
        var level = helper.getLevel();
        for (String name : List.of("pod", "broken", "capsule")) {
            var wreck = level.getServer().getStructureTemplateManager().get(Identifier.fromNamespaceAndPath(SFactory.MODID, "crash_site/" + name)).orElseThrow();
            BlockPos corner = helper.absolutePos(new BlockPos(0, 1, 0));
            wreck.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS);
            int chests = 0;
            for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(wreck.getSize()))) {
                if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) continue;
                chests++;
                helper.assertTrue(chest.countItem(ModItems.HARD_DRIVE.get()) == 0 || chest.getLootTable() == null, "filled too early");
                chest.unpackLootTable(null);
                helper.assertTrue(chest.countItem(ModItems.HARD_DRIVE.get()) == 1, name + " has no drive");
                helper.assertTrue(!chest.isEmpty() && level.getBlockState(pos.above()).isAir(), name + ": the chest can't be opened");
            }
            helper.assertTrue(chests == 1, name + " has " + chests + " chests");
            var hogs = level.getEntitiesOfClass(com.kingcast25.sfactory.entity.Hog.class, net.minecraft.world.phys.AABB.encapsulatingFullBlocks(corner, corner.offset(wreck.getSize())).inflate(1));
            helper.assertTrue(hogs.size() == 1 && hogs.getFirst().isPersistenceRequired(), name + " has " + hogs.size() + " guards, or one that goes away");
            hogs.forEach(hog -> hog.discard());
            for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(wreck.getSize()))) level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
        }
        var pools = level.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
        for (String village : List.of("plains", "desert", "savanna", "snowy", "taiga")) {
            helper.assertTrue(level.getServer().getStructureTemplateManager().get(Identifier.fromNamespaceAndPath(SFactory.MODID, "village/" + village + "_engineer")).isPresent(), "no house for " + village);
            var houses = pools.getValueOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL, Identifier.withDefaultNamespace("village/" + village + "/houses")));
            helper.assertTrue(houses.getShuffledTemplates(level.getRandom()).stream().filter(h -> h.toString().contains("sfactory")).count() == 3, "no Engineer in a village of " + village);
        }
        helper.succeed();
    }

    /** Uses up a rod, hurts as much as it says, and explosive rebar leaves the blocks alone. */
    private static void rebarGunShoots(GameTestHelper helper) {
        tickEntities(helper);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 2, 1, 8)) helper.setBlock(pos, Blocks.DIRT);
        for (BlockPos pos : BlockPos.betweenClosed(0, 2, 8, 2, 4, 8)) helper.setBlock(pos, Blocks.DIRT);
        var golem = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.IRON_GOLEM, new BlockPos(1, 2, 6));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
        player.setYRot(0);
        ItemStack gun = new ItemStack(ModItems.REBAR_GUN.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);
        float[] before = {0};
        Consumer<Item> shoot = rod -> {
            before[0] = golem.getHealth();
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(rod, 2));
            gun.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            helper.assertTrue(player.getOffhandItem().getCount() == 1, "no rod used");
        };
        helper.startSequence()
                .thenIdle(20) // the golem can't be hit right away
                .thenExecute(() -> shoot.accept(ModItems.IRON_ROD.get()))
                .thenIdle(40)
                .thenExecute(() -> helper.assertTrue(before[0] - golem.getHealth() == 8, "iron rod did " + (before[0] - golem.getHealth())))
                .thenExecute(() -> shoot.accept(ModItems.STEEL_REBAR.get()))
                .thenIdle(40)
                .thenExecute(() -> helper.assertTrue(before[0] - golem.getHealth() == 14, "steel rebar did " + (before[0] - golem.getHealth())))
                .thenExecute(() -> shoot.accept(ModItems.DEPLETED_URANIUM_REBAR.get()))
                .thenIdle(40)
                .thenExecute(() -> helper.assertTrue(before[0] - golem.getHealth() == 22, "depleted uranium rebar did " + (before[0] - golem.getHealth())))
                .thenExecute(() -> shoot.accept(ModItems.EXPLOSIVE_REBAR.get()))
                .thenIdle(40)
                .thenExecute(() -> {
                    helper.assertTrue(before[0] - golem.getHealth() > 14, "explosive rebar did " + (before[0] - golem.getHealth()));
                    for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 2, 1, 8)) helper.assertBlockPresent(Blocks.DIRT, pos);
                })
                .thenSucceed();
    }

    /** Places a pipe joined to everything around it, or a pump or valve that sends fluid towards {@code facing}. */
    private static void pipe(GameTestHelper helper, BlockPos pos, Block block, Direction facing) {
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(InlinePipeBlock.FACING)) state = state.setValue(InlinePipeBlock.FACING, facing);
        helper.setBlock(pos, state.getBlock() instanceof PipeBlock ? PipeBlock.joined(state, helper.getLevel(), helper.absolutePos(pos)) : state);
    }

    private static FluidBufferBlockEntity buffer(GameTestHelper helper, BlockPos pos, Fluid fluid, int buckets) {
        helper.setBlock(pos, ModBlocks.FLUID_BUFFER.get());
        FluidBufferBlockEntity buffer = helper.getBlockEntity(pos, FluidBufferBlockEntity.class);
        if (buckets > 0) buffer.tank.set(0, FluidResource.of(fluid), buckets * 1000);
        return buffer;
    }

    /** Gives water as a machine does, with lift. */
    private static void source(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, ModBlocks.FLUID_EXTRACTOR.get());
        FluidExtractorBlockEntity extractor = helper.getBlockEntity(pos, FluidExtractorBlockEntity.class);
        helper.onEachTick(() -> { if (!extractor.isRemoved()) extractor.fluidCap.set(0, FluidResource.of(Fluids.WATER), 1000); });
    }

    private static int stored(FluidBufferBlockEntity buffer) { return buffer.tank.getAmountAsInt(0); }

    private static void pipesCarryTheirRate(GameTestHelper helper) {
        List<FluidBufferBlockEntity> targets = new ArrayList<>();
        for (Block block : List.of(ModBlocks.PIPE.get(), ModBlocks.PIPE_MK2.get())) {
            int z = targets.size() * 2;
            buffer(helper, new BlockPos(0, 1, z), Fluids.WATER, 400);
            targets.add(buffer(helper, new BlockPos(4, 1, z), Fluids.WATER, 0));
            pipe(helper, new BlockPos(1, 1, z), block, Direction.EAST);
            pipe(helper, new BlockPos(2, 1, z), ModBlocks.VALVE.get(), Direction.EAST); // one way, so the buffers don't level out
            pipe(helper, new BlockPos(3, 1, z), block, Direction.EAST);
        }
        int[] before = new int[2];
        helper.runAfterDelay(10, () -> { for (int i = 0; i < 2; i++) before[i] = stored(targets.get(i)); });
        helper.runAfterDelay(210, () -> {
            for (int i = 0; i < 2; i++) { // 200 ticks are a sixth of a minute
                int moved = stored(targets.get(i)) - before[i];
                helper.assertTrue(moved == 50_000 << i, "pipe " + i + " carried " + moved + " mB");
            }
            helper.succeed();
        });
    }

    private static void pumpsLiftFluid(GameTestHelper helper) {
        // height, pump, powered, direction, arrives
        Object[][] lines = {{10, false, false, Direction.UP, true}, {11, false, false, Direction.UP, false},
                {15, true, true, Direction.UP, true}, {15, true, false, Direction.UP, false}, {5, true, true, Direction.DOWN, false}};
        List<FluidBufferBlockEntity> targets = new ArrayList<>();
        for (Object[] line : lines) {
            BlockPos bottom = new BlockPos(targets.size() * 2, 1, 0);
            int height = (int) line[0];
            source(helper, bottom);
            targets.add(buffer(helper, bottom.above(height), Fluids.WATER, 0));
            for (int y = 1; y < height; y++) {
                pipe(helper, bottom.above(y), y == 3 && (boolean) line[1] ? ModBlocks.PUMP.get() : ModBlocks.PIPE.get(), (Direction) line[3]);
            }
            if ((boolean) line[2]) helper.getBlockEntity(bottom.above(3), PumpBlockEntity.class).energyCap.set(1000);
        }
        helper.runAfterDelay(40, () -> {
            for (int i = 0; i < lines.length; i++) {
                helper.assertTrue(stored(targets.get(i)) > 0 == (boolean) lines[i][4], "line " + i + " has " + stored(targets.get(i)) + " mB");
            }
            PumpBlockEntity pump = helper.getBlockEntity(new BlockPos(4, 4, 0), PumpBlockEntity.class);
            helper.assertTrue(pump.energyCap.getAmountAsInt() < 1000, "pump is free");
            String problem = PipeNetworks.describe(helper.getBlockEntity(new BlockPos(2, 11, 0), PipeBlockEntity.class)).getString();
            helper.assertTrue(problem.contains("can rise 0 more"), problem);
            helper.succeed();
        });
    }

    /** Water rises 10 blocks from its source, however many buffers it goes through, and a pump behind a buffer still helps. */
    private static void buffersAddNoLift(GameTestHelper helper) {
        // height, pump, arrives
        Object[][] lines = {{10, false, true}, {11, false, false}, {14, true, true}};
        List<FluidBufferBlockEntity> targets = new ArrayList<>();
        for (Object[] line : lines) {
            BlockPos bottom = new BlockPos(targets.size() * 2, 1, 0);
            int height = (int) line[0];
            source(helper, bottom);
            for (int y = 1; y < height; y++) {
                if (y == 3 || y == 6) buffer(helper, bottom.above(y), Fluids.WATER, 0);
                else pipe(helper, bottom.above(y), y == 8 && (boolean) line[1] ? ModBlocks.PUMP.get() : ModBlocks.PIPE.get(), Direction.UP);
            }
            if ((boolean) line[1]) helper.getBlockEntity(bottom.above(8), PumpBlockEntity.class).energyCap.set(1000);
            targets.add(buffer(helper, bottom.above(height), Fluids.WATER, 0));
        }
        helper.runAfterDelay(100, () -> {
            for (int i = 0; i < lines.length; i++) {
                helper.assertTrue(stored(targets.get(i)) > 0 == (boolean) lines[i][2], "line " + i + " has " + stored(targets.get(i)) + " mB");
            }
            helper.setBlock(new BlockPos(2, 1, 0), Blocks.AIR);
        });
        helper.runAfterDelay(400, () -> { // what is left in the buffers doesn't rise by itself
            String text = PipeNetworks.describe(helper.getBlockEntity(new BlockPos(2, 8, 0), PipeBlockEntity.class)).getString();
            helper.assertTrue(text.contains("cannot rise this high"), text);
            helper.succeed();
        });
    }

    private static void valvesLimitAndPoint(GameTestHelper helper) {
        List<FluidBufferBlockEntity> targets = new ArrayList<>();
        for (Direction facing : List.of(Direction.EAST, Direction.WEST)) {
            int z = targets.size() * 2;
            buffer(helper, new BlockPos(0, 1, z), Fluids.LAVA, 400);
            pipe(helper, new BlockPos(1, 1, z), ModBlocks.VALVE.get(), facing);
            targets.add(buffer(helper, new BlockPos(2, 1, z), Fluids.WATER, 0));
            helper.getBlockEntity(new BlockPos(1, 1, z), ValveBlockEntity.class).setLimit(60);
        }
        helper.runAfterDelay(100, () -> {
            int moved = stored(targets.getFirst());
            helper.assertTrue(Math.abs(moved - 5000) <= 250, "valve let through " + moved + " mB");
            helper.assertTrue(stored(targets.getLast()) == 0, "valve works backwards");
            helper.succeed();
        });
    }

    private static void twoFluidsStopTheLine(GameTestHelper helper) {
        FluidBufferBlockEntity empty = buffer(helper, new BlockPos(1, 1, 1), Fluids.WATER, 0);
        buffer(helper, new BlockPos(0, 1, 0), Fluids.WATER, 10);
        buffer(helper, new BlockPos(2, 1, 0), Fluids.LAVA, 10);
        pipe(helper, new BlockPos(1, 1, 0), ModBlocks.PIPE.get(), Direction.EAST);
        helper.runAfterDelay(20, () -> {
            String text = PipeNetworks.describe(helper.getBlockEntity(new BlockPos(1, 1, 0), PipeBlockEntity.class)).getString();
            helper.assertTrue(text.contains("Two fluids") && stored(empty) == 0, text + ", moved " + stored(empty));
            helper.succeed();
        });
    }

    private static void buffersLevelOutAndKeepContents(GameTestHelper helper) {
        FluidBufferBlockEntity full = buffer(helper, new BlockPos(0, 1, 0), Fluids.WATER, 40);
        FluidBufferBlockEntity empty = buffer(helper, new BlockPos(2, 1, 0), Fluids.WATER, 0);
        pipe(helper, new BlockPos(1, 1, 0), ModBlocks.PIPE.get(), Direction.EAST);
        helper.runAfterDelay(200, () -> {
            helper.assertTrue(stored(full) + stored(empty) == 40_000 && Math.abs(stored(full) - stored(empty)) < 10, stored(full) + " and " + stored(empty));
            int kept = stored(empty);
            ItemStack item = Block.getDrops(empty.getBlockState(), helper.getLevel(), empty.getBlockPos(), empty).getFirst();
            helper.assertTrue(item.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).getAmount() == kept, "item lost the water");
            BlockPos again = new BlockPos(4, 1, 0);
            FluidBufferBlockEntity placed = buffer(helper, again, Fluids.WATER, 0);
            placed.applyComponentsFromItemStack(item);
            helper.assertTrue(stored(placed) == kept, "placed buffer lost the water");
            helper.succeed();
        });
    }

    private static void redstoneOpensValvesPartly(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        pipe(helper, at, ModBlocks.VALVE.get(), Direction.EAST);
        ValveBlockEntity valve = helper.getBlockEntity(at, ValveBlockEntity.class);
        valve.setLimit(60);
        valve.setScaled(true);
        helper.assertTrue(valve.flowPerMinute() == 0, "open without a signal");
        helper.setBlock(at.north(), Blocks.REDSTONE_BLOCK);
        helper.assertTrue(valve.flowPerMinute() == 60 && !valve.isClosed(), "a full signal does not open it to the limit");
        valve.setScaled(false);
        helper.assertTrue(valve.flowPerMinute() == 0, "redstone no longer closes it");
        helper.succeed();
    }

    /** An extractor makes 120 buckets a minute, and a buffer takes all of it. */
    private static void pipeMeterShowsFlow(GameTestHelper helper) {
        BlockPos extractor = new BlockPos(1, 2, 1), at = new BlockPos(3, 2, 1);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 2, 1, 2)) helper.setBlock(pos, Blocks.WATER);
        helper.setBlock(extractor, ModBlocks.FLUID_EXTRACTOR.get());
        FluidExtractorBlockEntity pump = helper.getBlockEntity(extractor, FluidExtractorBlockEntity.class);
        pipe(helper, new BlockPos(2, 2, 1), ModBlocks.PIPE.get(), Direction.EAST);
        pipe(helper, at, ModBlocks.PIPE_METER.get(), Direction.EAST);
        pipe(helper, new BlockPos(4, 2, 1), ModBlocks.PIPE.get(), Direction.EAST);
        buffer(helper, new BlockPos(5, 2, 1), Fluids.WATER, 0);
        helper.onEachTick(() -> pump.energyCap.set(2000));
        PipeMeterBlockEntity meter = helper.getBlockEntity(at, PipeMeterBlockEntity.class);
        helper.succeedWhen(() -> helper.assertTrue(meter.flow() >= 110 && meter.flow() <= 121, "shows " + meter.flow()));
    }

    /** A named Pipe Meter, cabled through a Data Connector to a Display, shows up on the screen that display is part of. A broken connector gives its cables back. */
    private static void displayListsMeters(GameTestHelper helper) {
        BlockPos extractor = new BlockPos(1, 2, 1), at = new BlockPos(3, 2, 1), connector = new BlockPos(3, 4, 4), spare = new BlockPos(5, 4, 4), screen = new BlockPos(7, 2, 4);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 2, 1, 2)) helper.setBlock(pos, Blocks.WATER);
        helper.setBlock(extractor, ModBlocks.FLUID_EXTRACTOR.get());
        FluidExtractorBlockEntity pump = helper.getBlockEntity(extractor, FluidExtractorBlockEntity.class);
        pipe(helper, new BlockPos(2, 2, 1), ModBlocks.PIPE.get(), Direction.EAST);
        pipe(helper, at, ModBlocks.PIPE_METER.get(), Direction.EAST);
        pipe(helper, new BlockPos(4, 2, 1), ModBlocks.PIPE.get(), Direction.EAST);
        buffer(helper, new BlockPos(5, 2, 1), Fluids.WATER, 0);
        helper.onEachTick(() -> pump.energyCap.set(2000));
        for (BlockPos pos : List.of(connector, spare)) {
            helper.setBlock(pos.above(), Blocks.STONE);
            helper.setBlock(pos, ModBlocks.DATA_CONNECTOR.get().defaultBlockState().setValue(PowerConnectorBlock.FACING, Direction.UP));
        }
        helper.setBlock(screen.south(), Blocks.STONE);
        helper.setBlock(screen, ModBlocks.DISPLAY.get().defaultBlockState().setValue(DisplayBlock.FACING, Direction.SOUTH));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        tag.set(DataComponents.CUSTOM_NAME, Component.literal("Water in"));
        helper.getBlockState(at).useItemOn(tag, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(helper.absoluteVec(Vec3.atCenterOf(at)), Direction.UP, helper.absolutePos(at), false));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.DATA_CABLE.get(), 3));
        wire(helper, player, at, connector, connector, screen, spare, screen);
        DisplayBlockEntity display = helper.getBlockEntity(screen, DisplayBlockEntity.class);
        helper.assertTrue(display.port().cables().size() == 2 && player.getMainHandItem().isEmpty(), "the display has " + display.port().cables().size() + " cables");
        helper.destroyBlock(spare);
        helper.assertTrue(display.port().cables().size() == 1, "the broken connector's cable stayed on the display");
        helper.assertItemEntityCountIs(ModItems.DATA_CABLE.get(), spare, 2, 1);
        // a display above and one to its left make a screen of 2 by 2, drawn by the top left one, which shows what the cabled one reaches
        for (BlockPos part : List.of(screen.above(), screen.east(), screen.east().above())) {
            helper.setBlock(part.south(), Blocks.STONE);
            helper.setBlock(part, ModBlocks.DISPLAY.get().defaultBlockState().setValue(DisplayBlock.FACING, Direction.SOUTH));
        }
        BlockPos origin = screen.east().above();
        helper.assertTrue(DisplayBlock.origin(helper.getLevel(), helper.absolutePos(screen)).equals(helper.absolutePos(origin))
                && DisplayBlock.screen(helper.getLevel(), helper.absolutePos(origin)).size() == 2, "the displays did not make one screen");
        DisplayBlockEntity top = helper.getBlockEntity(origin, DisplayBlockEntity.class);
        helper.succeedWhen(() -> helper.assertTrue(top.lines().size() == 1 && top.lines().getFirst().name().getString().equals("Water in")
                && top.lines().getFirst().perMinute() >= 110, "shows " + top.lines()));
    }

    /** Ten items pass a Belt Meter, which counts them once its 5 second step is over. */
    private static void beltMeterCounts(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1), fast = new BlockPos(1, 1, 3);
        helper.setBlock(fast, ModBlocks.CONVEYOR_MK5.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(ModItems.BELT_METER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos belt = helper.absolutePos(fast);
        ((BlockItem) stack.getItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, new BlockHitResult(Vec3.atCenterOf(belt), Direction.UP, belt, false)));
        helper.assertTrue(helper.getBlockState(fast).is(ModBlocks.BELT_METER) && helper.getBlockState(fast).getValue(BeltWallBlock.MK) == 5, "placed into a Mk.5 belt: " + helper.getBlockState(fast));
        ItemStack slower = new ItemStack(ModItems.CONVEYOR_MK2.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, slower);
        helper.getBlockState(fast).useItemOn(slower, helper.getLevel(), player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(belt), Direction.UP, belt, false));
        helper.assertTrue(helper.getBlockState(fast).getValue(BeltWallBlock.MK) == 2 && slower.isEmpty()
                && player.getInventory().countItem(ModItems.CONVEYOR_MK5.get()) == 1, "a Mk.2 belt did not swap in: " + helper.getBlockState(fast));
        helper.setBlock(at, ModBlocks.BELT_METER.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST));
        helper.setBlock(at.east(), Blocks.CHEST);
        BeltMeterBlockEntity meter = helper.getBlockEntity(at, BeltMeterBlockEntity.class);
        int[] sent = {0};
        helper.onEachTick(() -> {
            if (sent[0] < 10 && meter.canAcceptItem() && meter.items.stream().noneMatch(item -> item.progress < 0.5f)) {
                meter.items.add(new ConveyorBlockEntity.BeltItem(new ItemStack(Items.COAL), 0));
                sent[0]++;
            }
        });
        helper.succeedWhen(() -> helper.assertTrue(meter.perMinute() == 10, "shows " + meter.perMinute()));
    }

    /** An extractor makes 120 buckets a minute; no pipe after it may say that more goes through. */
    private static void branchesShowTrueFlow(GameTestHelper helper) {
        BlockPos extractor = new BlockPos(1, 2, 1);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 2, 1, 2)) helper.setBlock(pos, Blocks.WATER);
        helper.setBlock(extractor, ModBlocks.FLUID_EXTRACTOR.get());
        FluidExtractorBlockEntity pump = helper.getBlockEntity(extractor, FluidExtractorBlockEntity.class);
        for (int x = 2; x < 6; x++) pipe(helper, new BlockPos(x, 2, 1), ModBlocks.PIPE.get(), Direction.EAST);
        pipe(helper, new BlockPos(5, 2, 0), ModBlocks.PIPE.get(), Direction.NORTH);
        pipe(helper, new BlockPos(5, 2, 2), ModBlocks.PIPE.get(), Direction.SOUTH);
        buffer(helper, new BlockPos(5, 2, 3), Fluids.WATER, 0);
        buffer(helper, new BlockPos(6, 2, 1), Fluids.WATER, 0);
        helper.onEachTick(() -> pump.energyCap.set(2000));
        helper.runAfterDelay(200, () -> {
            for (BlockPos pos : List.of(new BlockPos(2, 2, 1), new BlockPos(5, 2, 1), new BlockPos(5, 2, 2))) {
                String said = PipeNetworks.describe(helper.getBlockEntity(pos, PipeBlockEntity.class)).getString();
                int flow = Integer.parseInt(said.replaceAll("^Water: (\\d+) of.*", "$1"));
                helper.assertTrue(flow <= 121, pos.toShortString() + " says " + said);
            }
            helper.succeed();
        });
    }

    /** Three extractors feed eight generators, as in Satisfactory; here one of each. */
    private static void waterReachesGenerator(GameTestHelper helper) {
        BlockPos extractor = new BlockPos(1, 2, 1);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 2, 1, 2)) helper.setBlock(pos, Blocks.WATER);
        helper.setBlock(extractor, ModBlocks.FLUID_EXTRACTOR.get());
        FluidExtractorBlockEntity pump = helper.getBlockEntity(extractor, FluidExtractorBlockEntity.class);
        CoalGeneratorBlockEntity generator = build(helper, ModBlocks.COAL_GENERATOR.get(), MachineTier.REINFORCED, new BlockPos(6, 2, 2),
                Direction.SOUTH, CoalGeneratorBlockEntity.class);
        BlockPos belt = new BlockPos(4, 2, 3);
        belt(helper, belt, Direction.EAST);
        Transfer.pushItem(helper.getLevel(), helper.absolutePos(belt), Direction.EAST, new ItemStack(Items.COAL));
        helper.assertFalse(Transfer.pushItem(helper.getLevel(), helper.absolutePos(belt.east()), Direction.EAST, new ItemStack(Items.COBBLESTONE)), "takes what doesn't burn");
        for (int x = 2; x < 5; x++) pipe(helper, new BlockPos(x, 2, 1), ModBlocks.PIPE.get(), Direction.EAST);
        helper.onEachTick(() -> pump.energyCap.set(2000));
        helper.succeedWhen(() -> helper.assertTrue(generator.energyCap.getAmountAsInt() >= 20 * CoalGeneratorBlockEntity.FE_PER_TICK, "no coal power"));
    }

    /** Two lines right beside each other, with different fluids, the second around a block. Parted pipes can be joined by hand. */
    private static void plannedPipesStayApart(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(10, new ItemStack(ModItems.PIPE.get(), 64));
        List<FluidBufferBlockEntity> targets = new ArrayList<>();
        for (int y = 2; y < 4; y++) helper.setBlock(new BlockPos(3, y, 1), Blocks.STONE); // not over it, a buffer has no lift
        for (int z = 0; z < 2; z++) {
            BlockPos from = new BlockPos(0, 2, z), to = new BlockPos(6, 2, z);
            buffer(helper, from, z == 0 ? Fluids.WATER : Fluids.LAVA, 40);
            targets.add(buffer(helper, to, Fluids.WATER, 0));
            ItemStack planner = new ItemStack(ModItems.PIPE_PLANNER.get());
            place(helper, player, planner, from, Direction.EAST);
            ConveyorPlannerItem.plan(player, planner, helper.absolutePos(from), Direction.EAST); // the preview, while still looking at the start
            place(helper, player, planner, to, Direction.WEST);
        }
        int left = player.getInventory().countItem(ModItems.PIPE.get());
        helper.assertTrue(left == 64 - 7 - 5, left + " pipes left");
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(stored(targets.get(0)) > 0 && targets.get(0).contents().is(Fluids.WATER), "no water");
            helper.assertTrue(stored(targets.get(1)) > 0 && targets.get(1).contents().is(Fluids.LAVA), "no lava");
            BlockPos pipe = helper.absolutePos(new BlockPos(1, 2, 0));
            player.setShiftKeyDown(true);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            helper.getLevel().getBlockState(pipe).useWithoutItem(helper.getLevel(), player,
                    new BlockHitResult(Vec3.atCenterOf(pipe).add(0, 0, 0.25), Direction.SOUTH, pipe, false));
            helper.assertBlockProperty(new BlockPos(1, 2, 1), PipeBlock.SIDES.get(Direction.NORTH), true);
            helper.succeed();
        });
    }

    /** Clicking a Refinery anywhere picks its port: to it the one that takes, from it the one that gives, also when the machine that only takes is clicked first. */
    private static void plannedPipesFindPorts(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        for (int i = 0; i < 3; i++) {
            BlockPos at = new BlockPos(4, 2 + i * 8, 4), tank = new BlockPos(4, 2 + i * 8, 12);
            build(helper, ModBlocks.REFINERY.get(), MachineTier.STEEL, at, RefineryBlockEntity.class);
            BlockPos other = tank;
            if (i == 2) build(helper, ModBlocks.FUEL_GENERATOR.get(), MachineTier.STEEL, tank, FuelGeneratorBlockEntity.class);
            else helper.setBlock(tank, ModBlocks.FLUID_BUFFER.get());
            ItemStack planner = new ItemStack(ModItems.PIPE_PLANNER.get());
            place(helper, player, planner, i == 1 ? at : other, i == 1 ? Direction.UP : Direction.NORTH);
            place(helper, player, planner, i == 1 ? other : at, i == 1 ? Direction.NORTH : Direction.UP);
            helper.assertTrue(!ConveyorPlannerItem.hasStart(planner), "no route " + i);
            MachineFrameBlock.PortType wanted = i == 0 ? MachineFrameBlock.PortType.FLUID_IN : MachineFrameBlock.PortType.FLUID_OUT;
            Set<MachineFrameBlock.PortType> joined = new HashSet<>();
            for (BlockPos pos : BlockPos.betweenClosed(-6, at.getY() - 3, -6, 14, at.getY() + 4, 20)) {
                BlockState pipe = helper.getBlockState(pos);
                if (!(pipe.getBlock() instanceof PipeBlock)) continue;
                for (Direction side : Direction.values()) {
                    BlockState beside = helper.getBlockState(pos.relative(side));
                    if (pipe.getValue(PipeBlock.SIDES.get(side)) && beside.getBlock() instanceof MachineFrameBlock) joined.add(beside.getValue(MachineFrameBlock.PORT_TYPE));
                }
            }
            helper.assertTrue(joined.equals(i == 2 ? Set.of(wanted, MachineFrameBlock.PortType.FLUID_IN) : Set.of(wanted)), "line " + i + " joined " + joined);
        }
        helper.succeed();
    }

    /** Straight lines join what they stop at, and a click on the ground beside a tank joins the tank. A pipe clicked on top goes on from its end. */
    private static void plannedPipesJoinEnds(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 1, 8)) helper.setBlock(pos, Blocks.STONE);
        for (int z = 0; z < 3; z += 2) { // a line east from a tank, up to a tank or a pipe
            helper.setBlock(new BlockPos(0, 2, z), ModBlocks.FLUID_BUFFER.get());
            helper.setBlock(new BlockPos(6, 2, z), z == 0 ? ModBlocks.FLUID_BUFFER.get() : ModBlocks.PIPE.get());
            ItemStack planner = new ItemStack(ModItems.PIPE_PLANNER.get());
            ConveyorPlannerItem.setMode(planner, RouteMode.ZOOP);
            place(helper, player, planner, new BlockPos(0, 2, z), Direction.EAST);
            player.snapTo(helper.absoluteVec(new Vec3(0.5, 3, z + 0.5)));
            player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(6.5, 2.5, z + 0.5)));
            place(helper, player, planner, new BlockPos(6, 2, z), Direction.WEST);
            helper.assertBlockProperty(new BlockPos(5, 2, z), PipeBlock.SIDES.get(Direction.EAST), true);
        }
        helper.assertBlockProperty(new BlockPos(6, 2, 2), PipeBlock.SIDES.get(Direction.WEST), true);

        helper.setBlock(new BlockPos(6, 2, 4), ModBlocks.FLUID_BUFFER.get());
        ItemStack planner = new ItemStack(ModItems.PIPE_PLANNER.get());
        place(helper, player, planner, new BlockPos(1, 1, 4), Direction.UP);
        place(helper, player, planner, new BlockPos(5, 1, 4), Direction.UP);
        helper.assertBlockProperty(new BlockPos(5, 2, 4), PipeBlock.SIDES.get(Direction.EAST), true);

        place(helper, player, planner, new BlockPos(1, 2, 4), Direction.UP);
        place(helper, player, planner, new BlockPos(1, 1, 8), Direction.UP);
        helper.assertBlockProperty(new BlockPos(1, 2, 4), PipeBlock.SIDES.get(Direction.SOUTH), true);
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(1, 3, 4));
        helper.succeed();
    }

    /** Direction and contents stay, the old block comes back, and lower marks don't replace higher ones. */
    private static void higherMarksReplaceLower(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Block[][] upgrades = {{ModBlocks.MINER_MK1.get(), ModBlocks.MINER_MK3.get()}, {ModBlocks.CONVEYOR_MK1.get(), ModBlocks.CONVEYOR_MK2.get()},
                {ModBlocks.PUMP.get(), ModBlocks.PUMP_MK2.get()}, {ModBlocks.PIPE.get(), ModBlocks.PIPE_MK2.get()}};
        for (int i = 0; i < upgrades.length; i++) {
            BlockPos pos = new BlockPos(0, 2, i * 2);
            Block from = upgrades[i][0], to = upgrades[i][1];
            BlockState state = from.defaultBlockState();
            if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
            if (state.hasProperty(BlockStateProperties.FACING)) state = state.setValue(BlockStateProperties.FACING, Direction.UP);
            helper.setBlock(pos, state);
            if (i == 0) helper.getBlockEntity(pos, MinerBlockEntity.class).inventory.setItem(0, new ItemStack(Items.RAW_IRON, 7));
            if (i == 1) helper.getBlockEntity(pos, BeltBlockEntity.class).setItem(0, new ItemStack(Items.COAL));
            if (i == 2) helper.getBlockEntity(pos, PumpBlockEntity.class).energyCap.set(500);
            ItemStack stack = new ItemStack(to, 2);
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            helper.assertTrue(MarkUpgrade.tryUpgrade(player, stack, helper.getLevel(), helper.absolutePos(pos)), from + " was not upgraded");
            helper.assertTrue(helper.getBlockState(pos) == to.withPropertiesOf(state), to + " is turned differently");
            helper.assertTrue(stack.getCount() == 1 && player.getInventory().countItem(from.asItem()) == 1, "wrong items for " + to);
            helper.assertTrue(!MarkUpgrade.tryUpgrade(player, new ItemStack(from), helper.getLevel(), helper.absolutePos(pos)), to + " was downgraded");
        }
        helper.assertTrue(helper.getBlockEntity(new BlockPos(0, 2, 0), MinerBlockEntity.class).inventory.countItem(Items.RAW_IRON) == 7, "miner lost its ore");
        helper.assertTrue(helper.getBlockEntity(new BlockPos(0, 2, 2), BeltBlockEntity.class).getItem(0).is(Items.COAL), "belt lost its item");
        helper.assertTrue(helper.getBlockEntity(new BlockPos(0, 2, 4), PumpBlockEntity.class).energyCap.getAmountAsInt() == 500, "pump lost its power");
        helper.assertItemEntityNotPresent(Items.RAW_IRON, new BlockPos(0, 2, 0), 5);
        helper.succeed();
    }

    /** Machines are only suggested while they have no wire, poles only with room, and after the first click only what is in reach and not joined to it. */
    private static void wiresSuggestFreeEnds(GameTestHelper helper) {
        Level level = helper.getLevel();
        BlockPos pole = new BlockPos(0, 120, 0), near = new BlockPos(16, 120, 0), far = new BlockPos(0, 120, 17), burner = new BlockPos(3, 120, 0), free = new BlockPos(3, 120, 3);
        for (BlockPos pos : List.of(pole, near, far)) helper.setBlock(pos, ModBlocks.POWER_POLE.get());
        for (BlockPos pos : List.of(burner, free)) helper.setBlock(pos, ModBlocks.SOLAR_PANEL.get());
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 16));
        wire(helper, player, pole, burner, pole, near);
        PowerPoleBlockEntity first = helper.getBlockEntity(pole, PowerPoleBlockEntity.class);
        helper.assertTrue(first.connections.size() == 2, "a wire of 16 blocks doesn't hold: " + first.connections);
        BlockPos a = helper.absolutePos(pole), b = helper.absolutePos(near), c = helper.absolutePos(far), used = helper.absolutePos(burner), unused = helper.absolutePos(free);
        Set<BlockPos> wired = Set.copyOf(first.connections);
        helper.assertTrue(!WireItem.suggests(level, used, null, wired) && WireItem.suggests(level, unused, null, wired) && WireItem.suggests(level, a, null, wired), "wrong before the first click");
        helper.assertTrue(!WireItem.suggests(level, used, a, wired) && WireItem.suggests(level, unused, a, wired) && !WireItem.suggests(level, b, a, wired)
                && !WireItem.suggests(level, c, a, wired), "wrong from the pole");
        helper.assertTrue(WireItem.suggests(level, a, unused, wired) && !WireItem.suggests(level, used, unused, wired), "wrong from a machine");
        first.connections.add(helper.absolutePos(new BlockPos(1, 121, 1)));
        first.connections.add(helper.absolutePos(new BlockPos(1, 121, 2)));
        helper.assertTrue(!WireItem.suggests(level, a, null, wired), "a full pole is suggested");
        for (BlockPos pos : List.of(pole, near, far, burner, free)) helper.setBlock(pos, Blocks.AIR);
        helper.succeed();
    }

    /** A craft that takes 26 2/3 ticks isn't cut to 26: the rate is the tier's speed times the recipe's, in the screen and in fact. */
    private static void tiersKeepExactTime(GameTestHelper helper) {
        FoundryBlockEntity foundry = build(helper, ModBlocks.FOUNDRY.get(), MachineTier.STEEL, new BlockPos(4, 1, 4), FoundryBlockEntity.class);
        foundry.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, "found_steel_ingot"));
        helper.assertTrue(foundry.making().rate(3).equals("135"), "shows " + foundry.making().rate(3) + " a minute");
        int[] made = {0};
        helper.onEachTick(() -> {
            foundry.energyCap.set(foundry.energyCap.getCapacityAsInt());
            foundry.inventory.setItem(0, new ItemStack(Items.RAW_IRON, 64));
            foundry.inventory.setItem(1, new ItemStack(Items.COAL, 64));
            made[0] += foundry.inventory.removeItemNoUpdate(foundry.outputSlot()).getCount();
        });
        helper.runAfterDelay(796, () -> { // 29.85 crafts; with 26 ticks each it would be 30.6
            helper.assertTrue(made[0] == 29 * 3, "made " + made[0]);
            helper.succeed();
        });
    }

    /** Every machine recipe and crafting recipe that takes aurite wire takes gold wire as well. */
    private static void goldWireReplacesAurite(GameTestHelper helper) {
        ItemStack aurite = new ItemStack(ModItems.AURITE_WIRE.get()), gold = new ItemStack(ModItems.GOLD_WIRE.get());
        int found = 0;
        for (RecipeHolder<?> holder : helper.getLevel().recipeAccess().getRecipes()) {
            if (!holder.id().identifier().getNamespace().equals(SFactory.MODID)) continue;
            List<net.minecraft.world.item.crafting.Ingredient> takes = holder.value() instanceof MachineRecipe machine
                    ? machine.ingredients().stream().map(net.neoforged.neoforge.common.crafting.SizedIngredient::ingredient).toList() : holder.value().placementInfo().ingredients();
            for (var ingredient : takes) {
                if (!ingredient.test(aurite)) continue;
                found++;
                helper.assertTrue(ingredient.test(gold), holder.id().identifier() + " takes no gold wire");
            }
        }
        helper.assertTrue(found >= 18, "only " + found + " take aurite wire");
        helper.succeed();
    }

    /** A destroyed truck's item keeps its route, and a Route Copier brings it to other trucks. Far from it, or in another dimension, they wait. */
    private static void truckRoutesCanBeCopied(GameTestHelper helper) {
        tickEntities(helper);
        List<Vec3> route = floorWithLoop(helper);
        ServerLevel level = helper.getLevel();
        AABB area = new AABB(helper.absolutePos(new BlockPos(4, 1, 4))).inflate(6);
        Truck truck = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(7, 1, 4));
        truck.setRoute(route);
        Player player = builder(helper);
        ItemStack copier = new ItemStack(ModItems.ROUTE_COPIER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, copier);
        truck.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        TruckRoute copied = copier.get(ModDataComponents.TRUCK_ROUTE);
        helper.assertTrue(copied != null && copied.points().equals(route), "not copied");

        truck.setFuel(5_000);
        truck.destroy(level, level.damageSources().generic());
        ItemEntity dropped = level.getEntitiesOfClass(ItemEntity.class, area, item -> item.getItem().is(ModItems.TRUCK.get())).getFirst();
        ItemStack item = dropped.getItem().copy();
        dropped.discard();
        helper.assertTrue(copied.equals(item.get(ModDataComponents.TRUCK_ROUTE)), "the item forgot the route");
        var ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        helper.assertTrue(ItemStack.matches(item, ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, item).getOrThrow()).getOrThrow()), "the route is not saved");

        player.setItemInHand(InteractionHand.MAIN_HAND, item);
        BlockPos floor = helper.absolutePos(new BlockPos(1, 0, 4)); // across from where the route starts
        item.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atBottomCenterOf(floor.above()), Direction.UP, floor, false)));
        Truck placed = level.getEntitiesOfClass(Truck.class, area, other -> !other.isRemoved()).getFirst();
        helper.assertTrue(placed.mode() == Truck.Mode.AUTOPILOT && placed.route().equals(route) && placed.fuel() == 5_000, "the placed truck does not go on");

        Truck far = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(4, 40, 4));
        player.setItemInHand(InteractionHand.MAIN_HAND, copier);
        far.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(far.mode() == Truck.Mode.PAUSED && far.route().equals(route), "drives though it is far away");
        helper.assertTrue(!far.follow(new TruckRoute(Level.NETHER, List.of(far.position()))) && far.savedRoute().dimension() == Level.NETHER, "follows a route of the Nether");
        far.discard();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(placed.next() > 13 && placed.next() < 20, "starts at point " + placed.next())) // the nearest one is 12
                .thenSucceed();
    }

    /** A truck behind one that a station holds waits, and does not jump past it. */
    private static void trucksQueue(GameTestHelper helper) {
        tickEntities(helper);
        floorWithLoop(helper);
        List<Vec3> route = new ArrayList<>();
        for (int z = 1; z < 8; z++) route.add(helper.absoluteVec(new Vec3(4.5, 1, z + 0.5)));
        Truck first = helper.spawn(ModEntities.TRUCK.get(), new Vec3(4.5, 1, 6)), second = helper.spawn(ModEntities.TRUCK.get(), new Vec3(4.5, 1, 1.5));
        for (Truck truck : List.of(first, second)) {
            truck.setYRot(0);
            truck.setFuel(5_000);
            truck.follow(new TruckRoute(helper.getLevel().dimension(), route));
        }
        helper.onEachTick(first::hold);
        helper.runAfterDelay(150, () -> {
            double gap = first.position().distanceTo(second.position());
            helper.assertTrue(second.position().z < first.position().z && gap > 1.5 && gap < 4.4 && second.isHeld(), "the second is " + gap + " away");
            helper.succeed();
        });
    }

    /** Clears the space of a test and returns a round route in it, which starts in the east. */
    private static List<Vec3> floorWithLoop(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 4, 8)) helper.setBlock(pos, Blocks.AIR);
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 8, 0, 8)) helper.setBlock(pos, Blocks.STONE);
        List<Vec3> route = new ArrayList<>();
        for (int i = 0; i < 24; i++) route.add(helper.absoluteVec(new Vec3(4.5 + 3 * Math.cos(i * Math.PI / 12), 1, 4.5 + 3 * Math.sin(i * Math.PI / 12))));
        return route;
    }

    /** With a rider the autopilot goes on until it is paused, then the rider drives; it stays paused, and goes on when it is told to. */
    private static void trucksCarryRiders(GameTestHelper helper) {
        tickEntities(helper);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 4, 8)) helper.setBlock(pos, Blocks.AIR);
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 8, 0, 8)) helper.setBlock(pos, Blocks.STONE);
        List<Vec3> route = new ArrayList<>();
        for (int i = 0; i < 24; i++) route.add(helper.absoluteVec(new Vec3(4.5 + 3 * Math.cos(i * Math.PI / 12), 1, 4.5 + 3 * Math.sin(i * Math.PI / 12))));
        Truck truck = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(7, 1, 4));
        truck.setRoute(route);
        truck.setFuel(10_000);
        ServerPlayer rider = builder(helper); // the other mock players count as local ones, which move what they ride
        helper.assertTrue(rider.startRiding(truck, true, false) && truck.getControllingPassenger() == null, "the rider drives");
        truck.toggleRecording(rider);
        helper.assertTrue(truck.route().size() == 24, "recording wiped the route of a truck on autopilot");
        int[] fuel = {0};
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(truck.next() > 2 && truck.hasPassenger(rider), "didn't drive with a rider: point " + truck.next())) // once the chunk ticks
                .thenExecute(() -> {
                    truck.togglePause(rider);
                    helper.assertTrue(truck.mode() == Truck.Mode.PAUSED && truck.getControllingPassenger() == rider, "the rider can't drive");
                })
                .thenIdle(5)
                .thenExecute(() -> {
                    rider.stopRiding();
                    fuel[0] = truck.fuel();
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertTrue(truck.fuel() >= fuel[0] - 1, "drives though it is paused: " + (fuel[0] - truck.fuel()));
                    Vec3 stopped = truck.position();
                    truck.setPos(stopped.add(0, 30, 0));
                    truck.togglePause(rider);
                    helper.assertTrue(truck.mode() == Truck.Mode.PAUSED, "goes on far from its route");
                    truck.setPos(stopped);
                    truck.togglePause(rider);
                })
                .thenIdle(20)
                .thenExecute(() -> helper.assertTrue(truck.mode() == Truck.Mode.AUTOPILOT && truck.fuel() < fuel[0] - 10, "didn't go on"))
                .thenSucceed();
    }

    /**
     * Towers wire 64 blocks, for a Power Wire every 8, but only to towers and to a Transformer, which takes one of their wires.
     * Power goes from a tower line through the Transformer to an ordinary pole. High up, because the line is longer than the space of a test.
     */
    private static void transmissionLines(GameTestHelper helper) {
        BlockPos a = new BlockPos(0, 120, 0), b = new BlockPos(30, 120, 0), transformer = new BlockPos(30, 120, 20), pole = new BlockPos(30, 120, 26);
        BlockPos near = new BlockPos(2, 120, 0), other = new BlockPos(30, 120, 60);
        for (BlockPos pos : List.of(a, b, other)) helper.setBlock(pos, ModBlocks.TRANSMISSION_TOWER.get());
        helper.setBlock(transformer, ModBlocks.TRANSFORMER.get());
        for (BlockPos pos : List.of(pole, near)) helper.setBlock(pos, ModBlocks.POWER_POLE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 20));
        wire(helper, player, a, b, b, transformer, transformer, pole);
        assertHas(helper, player, ModItems.POWER_WIRE.get(), 20 - 4 - 3 - 1);
        wire(helper, player, a, near, a, other, transformer);
        assertHas(helper, player, ModItems.POWER_WIRE.get(), 12);
        PowerPoleBlockEntity first = helper.getBlockEntity(a, PowerPoleBlockEntity.class), last = helper.getBlockEntity(pole, PowerPoleBlockEntity.class);
        helper.assertTrue(first.connections.size() == 1 && helper.getBlockEntity(transformer, PowerPoleBlockEntity.class).connections.size() == 2,
                "wrong wires: " + first.connections + " " + helper.getBlockEntity(transformer, PowerPoleBlockEntity.class).connections);
        helper.onEachTick(() -> first.energyCap.set(10_000));
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(last.energyCap.getAmountAsInt() > 0, "the pole got " + last.energyCap.getAmountAsInt() + " FE");
            player.setShiftKeyDown(true);
            wire(helper, player, b);
            assertHas(helper, player, ModItems.POWER_WIRE.get(), 12 + 4 + 3);
            helper.succeed();
        });
    }

    /**
     * Default grows a floor of foundations by a layer, only from building blocks; Zoop and Vertical place a line
     * from the first click to where the player looks. Blocks come from the off hand, and Undo takes them back.
     */
    private static void constructionToolPlaces(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 10, 8)) helper.setBlock(pos, Blocks.AIR);
        Block foundation = BuiltInRegistries.BLOCK.getValue(Identifier.parse("sfactory:orange_foundation"));
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 2, 1, 2)) helper.setBlock(pos, foundation);
        ServerPlayer player = builder(helper);
        ItemStack tool = new ItemStack(ModItems.CONSTRUCTION_TOOL.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(foundation, 64));
        Runnable click = () -> tool.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        java.util.function.Consumer<BlockPos> clickTop = pos -> tool.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(
                helper.absoluteVec(Vec3.atCenterOf(pos).add(0, 0.5, 0)), Direction.UP, helper.absolutePos(pos), false)));

        clickTop.accept(new BlockPos(1, 1, 1));
        for (BlockPos pos : BlockPos.betweenClosed(0, 2, 0, 2, 2, 2)) helper.assertBlockPresent(foundation, pos.immutable());
        helper.assertTrue(player.getOffhandItem().getCount() == 55, "used " + (64 - player.getOffhandItem().getCount()));
        clickTop.accept(new BlockPos(4, 0, 4)); // the floor of the test isn't a building block
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(4, 1, 4));

        ConstructionToolItem.nextMode(tool); // Zoop: a line to the east, seen from the side
        BlockPos start = new BlockPos(0, 3, 0);
        clickTop.accept(start.below());
        player.snapTo(helper.absoluteVec(new Vec3(0.5, 3.5 - player.getEyeHeight(), 4.5)));
        player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(5.5, 3.5, 0.5)));
        click.run();
        for (int x = 0; x <= 5; x++) helper.assertBlockPresent(foundation, new BlockPos(x, 3, 0));
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(6, 3, 0));

        ConstructionToolItem.nextMode(tool); // Vertical: up from the top of the line's end
        clickTop.accept(new BlockPos(5, 3, 0));
        player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(5.5, 7.5, 0.5)));
        click.run();
        for (int y = 4; y <= 7; y++) helper.assertBlockPresent(foundation, new BlockPos(5, y, 0));
        helper.assertTrue(player.getOffhandItem().getCount() == 64 - 9 - 6 - 4, "used " + (64 - player.getOffhandItem().getCount()));

        ConstructionToolItem.setLength(tool, 5); // a set length takes one click, and looking down turns it down
        player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(7.5, 1, 4.5)));
        tool.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(
                helper.absoluteVec(new Vec3(7, 9.5, 4.5)), Direction.WEST, helper.absolutePos(new BlockPos(7, 9, 4)), false)));
        for (int y = 5; y <= 9; y++) helper.assertBlockPresent(foundation, new BlockPos(7, y, 4));
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(7, 4, 4));
        ConstructionToolItem.setLength(tool, 0);

        Undo.press(player);
        Undo.press(player);
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(7, 9, 4));
        Undo.press(player);
        Undo.press(player);
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(5, 7, 0));
        helper.assertBlockPresent(foundation, new BlockPos(5, 3, 0));
        helper.succeed();
    }

    /** A Mk.1 pole takes four wires. A Mk.2 in its place keeps them and takes more. */
    private static void polesUpgrade(GameTestHelper helper) {
        BlockPos middle = new BlockPos(3, 1, 3);
        List<BlockPos> others = List.of(new BlockPos(0, 1, 0), new BlockPos(6, 1, 0), new BlockPos(0, 1, 6), new BlockPos(6, 1, 6), new BlockPos(3, 1, 0));
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 6, 3, 6)) helper.setBlock(pos, pos.getY() == 0 ? Blocks.STONE : Blocks.AIR);
        helper.setBlock(middle, ModBlocks.POWER_POLE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 9));
        for (BlockPos other : others) {
            helper.setBlock(other, ModBlocks.POWER_POLE.get());
            wire(helper, player, middle, other);
        }
        assertHas(helper, player, ModItems.POWER_WIRE.get(), 5); // the fifth didn't fit
        ItemStack better = new ItemStack(ModItems.POWER_POLE_MK2.get());
        helper.assertTrue(MarkUpgrade.tryUpgrade(player, better, helper.getLevel(), helper.absolutePos(middle.above(2))), "was not upgraded");
        for (int y = 0; y < 3; y++) helper.assertBlockPresent(ModBlocks.POWER_POLE_MK2.get(), middle.above(y));
        assertHas(helper, player, ModItems.POWER_POLE.get(), 1);
        wire(helper, player, middle, others.getLast());
        assertHas(helper, player, ModItems.POWER_WIRE.get(), 4);
        helper.assertTrue(helper.getBlockEntity(middle, PowerPoleBlockEntity.class).connections.size() == 5, "lost its wires");
        helper.assertTrue(helper.getBlockEntity(middle, PowerPoleBlockEntity.class).energyCap.getCapacityAsInt() == 5_000, "holds as much as a Mk.1");
        helper.assertTrue(helper.getBlockEntity(others.getFirst(), PowerPoleBlockEntity.class).connections.size() == 1, "the other end lost its wire");
        helper.succeed();
    }

    /** Each generator from its own tier of frames only. Building one counts as placing it, for the advancement. */
    private static void gunBuildsGenerators(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel(); // creative
        BlockPos floor = new BlockPos(2, 0, 2);
        helper.setBlock(floor, Blocks.STONE);
        for (MultiblockTemplate template : List.of(MultiblockTemplates.BIOMASS_BURNER, MultiblockTemplates.COAL_GENERATOR, MultiblockTemplates.FUEL_GENERATOR)) {
            BlockPos controller = template.controllerPosFor(floor.above(), player.getDirection().getOpposite());
            AbstractMultiblockControllerBlock block = BuildGunItem.machineBlock(template);
            ItemStack gun = new ItemStack(ModItems.BUILD_GUN.get());
            for (MachineTier tier : MachineTier.values()) {
                BuildGunItem.select(gun, MultiblockTemplates.ALL.indexOf(template), tier.ordinal());
                place(helper, player, gun, floor, Direction.UP);
                helper.assertTrue(helper.getBlockState(controller).is(block) == (tier == block.getMinTier()), template.name() + " and " + tier);
                if (tier != block.getMinTier()) continue;
                BuildGunItem.copy(player, helper.absolutePos(controller.above()));
                helper.assertTrue(BuildGunItem.describe(player.getMainHandItem()).getString().equals(template.name()), "copied something else");
                BuildGunItem.dismantle(player, helper.absolutePos(controller));
                helper.assertBlockPresent(Blocks.AIR, controller.above());
            }
        }
        AdvancementHolder power = helper.getLevel().getServer().getAdvancements().get(Identifier.fromNamespaceAndPath(SFactory.MODID, "power"));
        helper.assertTrue(player.getAdvancements().getOrStartProgress(power).isDone(), "no advancement for the burner");
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.succeed();
    }

    /** Worlds from before pipes had block entities don't have them saved, so a pipe must find the others. */
    private static void oldPipesWakeUp(GameTestHelper helper) {
        buffer(helper, new BlockPos(0, 1, 0), Fluids.WATER, 40);
        FluidBufferBlockEntity target = buffer(helper, new BlockPos(4, 1, 0), Fluids.WATER, 0);
        for (int x = 1; x < 4; x++) pipe(helper, new BlockPos(x, 1, 0), ModBlocks.PIPE.get(), Direction.EAST);
        for (int x = 1; x < 4; x++) helper.getLevel().removeBlockEntity(helper.absolutePos(new BlockPos(x, 1, 0)));
        helper.runAfterDelay(10, () -> helper.assertTrue(stored(target) == 0, "pipes work without block entities"));
        helper.runAfterDelay(12, () -> helper.getLevel().getBlockEntity(helper.absolutePos(new BlockPos(1, 1, 0))));
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(stored(target) > 0, "pipes stay asleep");
            helper.succeed();
        });
    }

    private static int count(GameTestHelper helper, BlockPos chest, Item item) {
        return helper.getBlockEntity(chest, ChestBlockEntity.class).countItem(item);
    }

    /** The belt swaps tools with the hand; what isn't a tool goes into the inventory instead. */
    private static void toolBeltSwaps(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack belt = new ItemStack(ModItems.TOOL_BELT.get());
        belt.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(ModItems.BUILD_GUN.get()))));
        player.getInventory().setItem(20, belt);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT, 10));
        ToolBeltItem.swap(player, 0);
        helper.assertTrue(player.getMainHandItem().is(ModItems.BUILD_GUN.get()), "the tool isn't in hand");
        helper.assertTrue(player.getInventory().countItem(Items.DIRT) == 10 && ToolBeltItem.tools(belt).get(0).isEmpty(), "the dirt went into the belt");
        ToolBeltItem.swap(player, 4);
        helper.assertTrue(player.getMainHandItem().isEmpty() && ToolBeltItem.tools(belt).get(0).is(ModItems.BUILD_GUN.get()), "the tool didn't go back to its slot");
        ToolBeltItem.swap(player, 0);
        ToolBeltItem.swap(player, 4); // nothing there: the gun goes home
        ToolBeltItem.swap(player, 0);
        helper.assertTrue(player.getMainHandItem().is(ModItems.BUILD_GUN.get()) && ToolBeltItem.tools(belt).stream().allMatch(ItemStack::isEmpty), "the gun moved");
        helper.assertFalse(ToolBeltItem.fits(belt) || ToolBeltItem.fits(new ItemStack(Items.SHULKER_BOX)), "holds containers");
        helper.succeed();
    }

    /** What the game counts as solid has to be in the tag that stops rain, and nothing else of ours. */
    private static void blocksStopRain(GameTestHelper helper) {
        List<String> missing = new ArrayList<>(), extra = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(SFactory.MODID) || block instanceof net.minecraft.world.level.block.LiquidBlock) continue;
            boolean solid = block.getStateDefinition().getPossibleStates().stream().anyMatch(BlockState::isSolid);
            boolean stops = block.defaultBlockState().is(net.minecraft.tags.BlockTags.BLOCKS_MOTION_IN_HEIGHTMAP);
            if (solid && !stops) missing.add(id.toString());
            if (stops && !solid) extra.add(id.toString());
        }
        helper.assertTrue(missing.isEmpty() && extra.isEmpty(), "blocks_motion_no_leaves.json lacks " + missing + " and has " + extra);
        helper.setBlock(new BlockPos(1, 6, 1), BuiltInRegistries.BLOCK.getValue(Identifier.parse("sfactory:orange_foundation")));
        BlockPos top = helper.absolutePos(new BlockPos(1, 7, 1));
        helper.assertTrue(helper.getLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, top.getX(), top.getZ()) >= top.getY(), "rain goes through");
        helper.succeed();
    }

    /** With power, creepers don't spawn, attack, stay or break blocks near it. Without, or for other mobs, nothing changes. */
    private static void repellerStopsCreepers(GameTestHelper helper) {
        tickEntities(helper);
        ServerLevel level = helper.getLevel();
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 8, 1, 8)) helper.setBlock(pos, Blocks.OBSIDIAN);
        BlockPos at = new BlockPos(0, 2, 0), dirt = new BlockPos(3, 2, 0);
        helper.setBlock(at, ModBlocks.CREEPER_REPELLER.get());
        Creeper creeper = helper.spawn(EntityTypes.CREEPER, new BlockPos(2, 2, 2));
        Mob zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(8, 2, 8));
        zombie.setNoAi(true);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        double[] start = new double[1];
        boolean[] left = new boolean[1];
        Runnable explode = () -> {
            helper.setBlock(dirt, Blocks.DIRT);
            Vec3 center = helper.absoluteVec(new Vec3(3.5, 3.5, 0.5));
            level.explode(creeper, center.x, center.y, center.z, 2, Level.ExplosionInteraction.MOB);
        };
        helper.runAfterDelay(2, () -> {
            helper.assertBlockProperty(at, Running.LIT, false);
            helper.assertTrue(maySpawn(level, creeper), "stops creepers without power");
            creeper.setTarget(player);
            helper.assertTrue(creeper.getTarget() == player, "creepers have no target without power");
            explode.run();
            helper.assertBlockPresent(Blocks.AIR, dirt);
            helper.setBlock(at, ModBlocks.CREEPER_REPELLER.get());
            helper.getBlockEntity(at, CreeperRepellerBlockEntity.class).energyCap.set(Config.powerUse(CreeperRepellerBlockEntity.POWER) * 2);
        });
        helper.onEachTick(() -> {
            if (helper.getTick() > 3 && !left[0]) helper.getBlockEntity(at, CreeperRepellerBlockEntity.class).energyCap.set(Config.powerUse(CreeperRepellerBlockEntity.POWER) * 2);
        });
        helper.runAfterDelay(30, () -> {
            helper.assertBlockProperty(at, Running.LIT, true);
            helper.assertTrue(!maySpawn(level, creeper) && maySpawn(level, zombie), "wrong mobs may spawn");
            creeper.setTarget(player);
            zombie.setTarget(player);
            helper.assertTrue(creeper.getTarget() == null && zombie.getTarget() == player, "wrong mobs attack");
            explode.run();
            helper.assertBlockPresent(Blocks.DIRT, dirt);
            Vec3 center = helper.absoluteVec(new Vec3(2.5, 2, 2.5));
            creeper.snapTo(center.x, center.y, center.z);
            start[0] = creeper.distanceToSqr(Vec3.atCenterOf(helper.absolutePos(at)));
        });
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(start[0] > 0 && creeper.distanceToSqr(Vec3.atCenterOf(helper.absolutePos(at))) > start[0] + 12, "the creeper does not walk away"))
                .thenExecute(() -> left[0] = true)
                .thenIdle(60)
                .thenExecute(() -> {
                    helper.assertBlockProperty(at, Running.LIT, false);
                    helper.assertTrue(maySpawn(level, creeper), "goes on without power");
                    zombie.discard();
                    creeper.discard();
                })
                .thenSucceed();
    }

    /** Whether the game would let this mob spawn where it stands, as far as events go. */
    private static boolean maySpawn(ServerLevel level, Mob mob) {
        return NeoForge.EVENT_BUS.post(new MobSpawnEvent.PositionCheck(mob, level, EntitySpawnReason.NATURAL, null)).getResult() != MobSpawnEvent.PositionCheck.Result.FAIL;
    }

    /** The sides leave room for what comes from behind, and the ordinary merger treats all alike. */
    private static void priorityMergerWaits(GameTestHelper helper) {
        for (boolean first : new boolean[]{true, false}) {
            BlockPos at = new BlockPos(first ? 1 : 3, 2, 1);
            helper.setBlock(at, (first ? ModBlocks.PRIORITY_MERGER : ModBlocks.MERGER).get().defaultBlockState().setValue(BeltJunctionBlock.FACING, Direction.NORTH));
            MergerBlockEntity merger = helper.getBlockEntity(at, MergerBlockEntity.class);
            ItemStack rod = new ItemStack(ModItems.IRON_ROD.get());
            for (int i = 0; i < 2; i++) {
                helper.assertTrue(merger.canPlaceItemThroughFace(i, rod, Direction.EAST), "the side may not put in number " + i);
                merger.setItem(i, rod);
            }
            helper.assertTrue(merger.canPlaceItemThroughFace(2, rod, Direction.WEST) != first && merger.canPlaceItemThroughFace(2, rod, Direction.SOUTH), "wrong side goes first");
            merger.clearContent();
        }
        helper.succeed();
    }

    /** A plant burns a rod with water, puts its waste out at its output port and stops when that is full. */
    /** Every trade fits into the rocket, and costs what the balance is made for. */
    private static void alienTradesAreFair(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Map<Item, Market.Offer> offers = Market.offers(level);
        int contracts = 0;
        for (var entry : AlienTrade.all(level).entrySet()) {
            AlienTrade trade = entry.getValue();
            String id = entry.getKey().identifier().toString();
            helper.assertTrue(!trade.isTooMuch(), id + " does not fit into one rocket");
            if (trade.wants().stream().allMatch(goods -> goods.item().value() == ModItems.PLUTONIUM_WASTE.get())) { // has no value, the trade is a way to get rid of it
                helper.assertTrue(trade.gives().stream().noneMatch(goods -> isOurs(goods.item().value())), id + " pays for waste");
                continue;
            }
            double value = 0;
            for (AlienTrade.Goods goods : trade.wants()) value += (double) offers.get(goods.item().value()).value() * goods.count();
            int xenium = trade.gives().stream().filter(goods -> goods.item().value() == ModItems.XENIUM.get()).mapToInt(AlienTrade.Goods::count).sum();
            if (trade.contract()) {
                contracts++;
                helper.assertTrue(value >= 60_000 && value <= 250_000, id + " is worth " + value);
                helper.assertTrue(trade.advancement().filter(a -> level.getServer().getAdvancements().get(a) != null).isPresent(), id + " has no advancement");
            } else helper.assertTrue(value / xenium >= 13_000, id + " costs only " + value / xenium + " for each Xenium");
        }
        helper.assertTrue(contracts >= 15, "only " + contracts + " contracts");
        helper.succeed();
    }

    /** Belts bring coal blocks and Xenium, diamonds come out, and what is left of the Xenium stays. */
    private static void xeniumInfuses(GameTestHelper helper) {
        BlockPos at = new BlockPos(2, 1, 2);
        helper.setBlock(at, ModBlocks.XENIUM_INFUSER.get());
        helper.setBlock(at.north(), Blocks.CHEST);
        belt(helper, at.south(), Direction.NORTH);
        belt(helper, at.east(), Direction.WEST);
        XeniumMachineBlockEntity infuser = helper.getBlockEntity(at, XeniumMachineBlockEntity.class);
        helper.assertTrue(infuser.canPlaceItem(XeniumMachineBlockEntity.IN, new ItemStack(Items.RAW_IRON)) && !infuser.canPlaceItem(XeniumMachineBlockEntity.IN, new ItemStack(Items.STICK))
                && !infuser.canPlaceItem(XeniumMachineBlockEntity.IN, new ItemStack(ModItems.XENIUM.get())), "takes the wrong items");
        infuser.setItem(XeniumMachineBlockEntity.IN, new ItemStack(Items.COAL_BLOCK));
        helper.getBlockEntity(at.south(), ConveyorBlockEntity.class).setItem(0, new ItemStack(Items.COAL_BLOCK));
        helper.onEachTick(() -> infuser.energyCap.set(infuser.energyCap.getCapacityAsInt()));
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(!infuser.getBlockState().getValue(Running.LIT), "works without Xenium");
            helper.getBlockEntity(at.east(), ConveyorBlockEntity.class).setItem(0, new ItemStack(ModItems.XENIUM.get()));
        });
        helper.runAfterDelay(100, () -> helper.assertTrue(infuser.getBlockState().getValue(Running.LIT) && !infuser.flows().isEmpty(), "does nothing"));
        helper.runAfterDelay(520, () -> {
            helper.assertTrue(helper.getBlockEntity(at.north(), ChestBlockEntity.class).countItem(Items.DIAMOND) == 2, "did not make two diamonds");
            helper.assertTrue(infuser.getItem(XeniumMachineBlockEntity.IN).isEmpty() && infuser.getItem(XeniumMachineBlockEntity.XENIUM).isEmpty(), "something is left");
            helper.assertTrue(infuser.saveWithoutMetadata(helper.getLevel().registryAccess()).getIntOr("units", 0) == 700, "used the wrong amount of Xenium");
            helper.succeed();
        });
    }

    /** One Xenium becomes as much as the balance says, the item stays, and what is hard to get can't be copied. */
    private static void duplicatorCopies(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Item item : List.of(ModItems.XENIUM.get(), ModItems.POWER_SHARD.get(), ModItems.ANCIENT_RELIC.get(), ModItems.UMBRITE_AMPLIFIER.get(), ModItems.HARD_DRIVE.get(),
                ModItems.MATTER_DUPLICATOR.get(), ModItems.URANIUM_WASTE.get(), Items.NETHER_STAR, Items.WITHER_SKELETON_SKULL, Items.ELYTRA, Items.TOTEM_OF_UNDYING, Items.DRAGON_EGG, Items.SHULKER_BOX, Items.WRITTEN_BOOK)) {
            helper.assertTrue(XeniumMachineBlockEntity.copyCost(level, new ItemStack(item)) == 0, item + " can be copied");
        }
        ItemStack named = new ItemStack(Items.DIAMOND);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Mine"));
        helper.assertTrue(XeniumMachineBlockEntity.copyCost(level, named) == 0, "a named item can be copied");
        List<Item> twice = BuiltInRegistries.ITEM.getDataMap(ModDataMaps.DUPLICATOR_VALUE).keySet().stream().map(BuiltInRegistries.ITEM::getValue).filter(Market.offers(level)::containsKey).toList();
        helper.assertTrue(twice.isEmpty(), "two values for " + twice);

        BlockPos at = new BlockPos(2, 1, 2), other = new BlockPos(6, 1, 2);
        Map<BlockPos, Item> copied = Map.of(at, Items.REDSTONE, other, Items.DIAMOND);
        copied.forEach((pos, item) -> {
            helper.setBlock(pos, ModBlocks.MATTER_DUPLICATOR.get());
            helper.setBlock(pos.north(), Blocks.CHEST);
            XeniumMachineBlockEntity machine = helper.getBlockEntity(pos, XeniumMachineBlockEntity.class);
            machine.setItem(XeniumMachineBlockEntity.IN, new ItemStack(item));
            machine.setItem(XeniumMachineBlockEntity.XENIUM, new ItemStack(ModItems.XENIUM.get()));
            machine.clock().shards.setItem(0, new ItemStack(ModItems.POWER_SHARD.get(), 2));
            machine.clock().set(2 * Clock.NORMAL);
            helper.assertTrue(!machine.canPlaceItemThroughFace(XeniumMachineBlockEntity.IN, new ItemStack(item), Direction.UP), "a belt can change what is copied");
            helper.onEachTick(() -> machine.energyCap.set(machine.energyCap.getCapacityAsInt()));
        });
        helper.runAfterDelay(720, () -> { // a minute at normal speed
            helper.assertTrue(helper.getBlockEntity(at.north(), ChestBlockEntity.class).countItem(Items.REDSTONE) == 300, "made " + helper.getBlockEntity(at.north(), ChestBlockEntity.class).countItem(Items.REDSTONE) + " redstone");
            helper.assertTrue(helper.getBlockEntity(other.north(), ChestBlockEntity.class).countItem(Items.DIAMOND) == 6, "made the wrong number of diamonds");
            copied.forEach((pos, item) -> helper.assertTrue(helper.getBlockEntity(pos, XeniumMachineBlockEntity.class).getItem(XeniumMachineBlockEntity.IN).getCount() == 1, "used up the item it copies"));
            helper.succeed();
        });
    }

    /** A burner with an augmenter on its line burns less for the same work, and a second augmenter adds nothing. */
    private static void augmenterAddsPower(GameTestHelper helper) {
        BlockPos source = new BlockPos(0, 1, 0), poleA = new BlockPos(2, 1, 0), poleB = new BlockPos(6, 1, 2), first = new BlockPos(3, 1, 2), second = new BlockPos(8, 1, 0);
        BiomassBurnerBlockEntity burner = burner(helper, source);
        burner.inventory.setItem(0, new ItemStack(Items.COAL, 64));
        for (BlockPos pole : List.of(poleA, poleB)) helper.setBlock(pole, ModBlocks.POWER_POLE.get());
        for (BlockPos pos : List.of(first, second)) helper.setBlock(pos, ModBlocks.POWER_AUGMENTER.get());
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, new BlockPos(5, 1, 5), SmelterBlockEntity.class);
        smelter.inventory.setItem(0, new ItemStack(Items.RAW_IRON, 64));
        smelter.energyCap.set(2_000);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 16));
        wire(helper, player, source, poleA, poleA, poleB, poleB, clickAt(helper, smelter), poleA, first, poleB, second);
        helper.runAfterDelay(600, () -> {
            double made = 0, added = 0;
            for (BlockPos pos : List.of(poleA, poleB)) {
                for (var meter : helper.getBlockEntity(pos, PowerPoleBlockEntity.class).meters.entrySet()) {
                    double power = meter.getValue().power.get();
                    if (meter.getKey().equals(helper.absolutePos(first)) || meter.getKey().equals(helper.absolutePos(second))) added += power;
                    else if (power > 0) made += power;
                }
            }
            helper.assertTrue(added > 0.12 * made && added <= 0.2 * made + 0.01, "adds " + added + " to " + made);
            helper.assertTrue(made < smelter.mostPower(), "the burner still makes all of it: " + made);
            helper.assertTrue(helper.getBlockState(first).getValue(Running.LIT) != helper.getBlockState(second).getValue(Running.LIT), "not one of the two works");
            helper.succeed();
        });
    }

    /** Beacons follow the wires through unloaded chunks up to their limit, share a line, and let go of it when it is cut or they are broken. */
    private static void beaconsFollowLine(GameTestHelper helper) {
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        ServerLevel level = helper.getLevel();
        BlockPos at = BlockPos.ZERO.above(), pos = helper.absolutePos(at), other = helper.absolutePos(at.above());
        int most = ModBlocks.FACTORY_BEACON.get().most();
        // one pole in each chunk of a far area, which no other run of this test uses, and something wired to the last one
        int row = 40 + 10 * (pos.getX() >> 4 & 15);
        List<BlockPos> poles = IntStream.range(0, most + 2).mapToObj(i -> pos.offset(16 * (40 + i % 10), 0, 16 * (row + i / 10))).toList();
        BlockPos machine = poles.getLast().offset(0, 0, 16);
        for (int i = 0; i < poles.size(); i++) {
            List<BlockPos> wires = new ArrayList<>(i == 0 ? List.of(pos, other) : List.of(poles.get(i - 1)));
            wires.add(i == poles.size() - 1 ? machine : poles.get(i + 1));
            PoleWires.set(level, poles.get(i), wires, 1_000);
        }
        // its own chunk and all but the last three of the line, and the machine
        ChunkPos first = ChunkPos.containing(poles.getFirst()), inside = ChunkPos.containing(poles.get(most - 2)), outside = ChunkPos.containing(poles.get(most - 1)), end = ChunkPos.containing(machine);
        beacon(helper, at, player, 2_000);
        helper.startSequence()
                .thenExecuteFor(most + 20, () -> helper.getBlockEntity(at, FactoryBeaconBlockEntity.class).energyCap.set(2_000))
                .thenExecute(() -> {
                    helper.assertTrue(holds(level, pos, ChunkPos.containing(pos)) && holds(level, pos, first) && holds(level, pos, inside), "does not hold its line");
                    helper.assertTrue(!holds(level, pos, outside) && !holds(level, pos, end), "holds more than it may");
                    helper.assertTrue(!holds(level, pos, ChunkPos.containing(pos.offset(16 * 20, 0, 16 * 20))), "holds a chunk that is not on its line");
                    beacon(helper, at.above(), player, 2_000);
                })
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(holds(level, other, outside) && holds(level, other, end) && !holds(level, other, first), "the second does not hold what the first leaves");
                    helper.destroyBlock(at.above());
                    helper.assertTrue(!holds(level, other, outside) && !holds(level, other, end), "still holds chunks although it was broken");
                    helper.assertTrue(MarkUpgrade.tryUpgrade(player, new ItemStack(ModBlocks.FACTORY_BEACON_MK2.get()), level, pos), "was not upgraded");
                })
                .thenExecuteFor(10, () -> helper.getBlockEntity(at, FactoryBeaconBlockEntity.class).energyCap.set(2_000))
                .thenExecute(() -> {
                    helper.assertTrue(holds(level, pos, first) && holds(level, pos, outside) && holds(level, pos, end), "the Mk.2 does not hold all of it");
                    PoleWires.remove(level, poles.get(1));
                })
                .thenExecuteFor(45, () -> helper.getBlockEntity(at, FactoryBeaconBlockEntity.class).energyCap.set(2_000))
                .thenExecute(() -> {
                    helper.assertTrue(holds(level, pos, first) && !holds(level, pos, inside) && !holds(level, pos, end), "still holds what is behind the cut");
                    helper.destroyBlock(at);
                    helper.assertTrue(!holds(level, pos, first), "still holds chunks although it was broken");
                    poles.forEach(pole -> PoleWires.remove(level, pole));
                })
                .thenSucceed();
    }

    /** The satellite first, then a trade by itself, then a contract. */
    private static void rocketFlies(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        LaunchPadBlockEntity pad = build(helper, ModBlocks.LAUNCH_PAD.get(), MachineTier.ALUMINUM, new BlockPos(3, 1, 3), LaunchPadBlockEntity.class);
        pad.createMenu(1, player.getInventory(), player);
        DimensionalStorage.Store store = pad.store();
        helper.assertTrue(store.contracts().isEmpty(), "asks for what was never made: " + store.contracts());
        for (String made : List.of("motor", "computer", "rubber", "turbo_motor", "modular_frame")) {
            AdvancementHolder advancement = level.getServer().getAdvancements().get(Identifier.parse("sfactory:" + made));
            for (String criterion : advancement.value().criteria().keySet()) player.getAdvancements().award(advancement, criterion);
        }
        pad.createMenu(1, player.getInventory(), player);
        helper.assertTrue(store.contracts().size() == 3 && Set.copyOf(store.contracts()).size() == 3, "offers " + store.contracts());
        List<Identifier> before = List.copyOf(store.contracts());
        store.swapContract(player, 0);
        store.swapContract(player, 1);
        helper.assertTrue(!store.contracts().get(0).equals(before.get(0)) && store.contracts().get(1).equals(before.get(1)), "swaps not once a day");

        Identifier motors = Identifier.parse("sfactory:motor");
        pad.order(player, motors);
        ItemStack motor = new ItemStack(ModItems.MOTOR.get(), 64);
        helper.assertTrue(!pad.inventory.canPlaceItem(0, motor), "takes cargo before the satellite");
        pad.inventory.setItem(0, new ItemStack(ModItems.SATELLITE.get()));
        helper.assertTrue(pad.problem() == LaunchPadBlockEntity.Problem.FUEL && !pad.launch(), "starts without fuel: " + pad.problem());
        Runnable fuel = () -> pad.fuel.set(0, FluidResource.of(ModFluids.TURBOFUEL.still().get()), LaunchPadBlockEntity.FUEL);
        fuel.run();
        helper.assertTrue(pad.launch() && pad.inventory.isEmpty() && !pad.isFueled(), "does not start: " + pad.problem());
        helper.startSequence()
                .thenIdle(LaunchPadBlockEntity.LIFTOFF + 5)
                .thenExecute(() -> {
                    helper.assertTrue(store.hasSatellite() && LaunchPadBlockEntity.height(pad.flight(0)) > 0, "no satellite");
                    skipFlight(helper, pad);
                })
                .thenIdle(3)
                .thenExecute(() -> {
                    helper.assertTrue(pad.problem() == LaunchPadBlockEntity.Problem.CARGO, "not back: " + pad.problem());
                    helper.assertTrue(pad.inventory.canPlaceItem(0, motor) && !pad.inventory.canPlaceItem(0, new ItemStack(ModItems.COMPUTER.get())), "takes the wrong cargo");
                    for (int slot = 0; slot < AlienTrade.CARGO; slot++) pad.inventory.setItem(slot, motor.copy());
                    fuel.run();
                    pad.setAuto(true);
                })
                .thenWaitUntil(() -> helper.assertTrue(pad.problem() == LaunchPadBlockEntity.Problem.FLYING, "does not leave by itself: " + pad.problem()))
                .thenExecute(() -> {
                    helper.assertTrue(count(pad, ModItems.MOTOR.get()) == 27 * 64 - 34 * 50, "left " + count(pad, ModItems.MOTOR.get()));
                    pad.setAuto(false);
                    skipFlight(helper, pad);
                })
                .thenIdle(3)
                .thenExecute(() -> {
                    helper.assertTrue(pad.inventory.getItem(27).is(ModItems.XENIUM.get()) && pad.inventory.getItem(27).getCount() == 34, "brings " + pad.inventory.getItem(27));
                    helper.assertTrue(pad.problem() == LaunchPadBlockEntity.Problem.UNLOADING, "leaves without unloading");
                    pad.inventory.clearContent();
                    Identifier contract = store.contracts().get(1);
                    pad.order(player, contract);
                    int slot = 0;
                    for (AlienTrade.Goods goods : pad.trade().wants()) {
                        for (int left = goods.count(); left > 0; left -= 64) {
                            ItemStack stack = goods.stack();
                            stack.setCount(Math.min(left, 64));
                            pad.inventory.setItem(slot++, stack);
                        }
                    }
                    fuel.run();
                })
                .thenIdle(3)
                .thenExecute(() -> {
                    Identifier contract = store.contracts().get(1);
                    helper.assertTrue(pad.launch() && pad.inventory.isEmpty(), "does not fly the contract: " + pad.problem());
                    helper.assertTrue(!store.contracts().contains(contract) && store.contracts().size() == 2, "the contract is still open");
                    skipFlight(helper, pad);
                })
                .thenIdle(3)
                .thenExecute(() -> helper.assertTrue(pad.inventory.getItem(27).is(ModItems.XENIUM.get()) && pad.inventory.getItem(27).getCount() > 10, "brings " + pad.inventory.getItem(27)))
                .thenSucceed();
    }

    private static int count(LaunchPadBlockEntity pad, Item item) { return pad.inventory.countItem(item); }

    /** Saves the pad and loads it with an earlier launch, as if the time had passed. */
    private static void skipFlight(GameTestHelper helper, LaunchPadBlockEntity pad) {
        CompoundTag saved = pad.saveWithFullMetadata(helper.getLevel().registryAccess());
        saved.putLong("launched", helper.getLevel().getGameTime() - LaunchPadBlockEntity.END);
        pad.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        helper.assertTrue(pad.problem() == LaunchPadBlockEntity.Problem.FLYING, "forgets its flight: " + pad.problem());
    }

    private static void nuclearPower(GameTestHelper helper) {
        NuclearPowerPlantBlockEntity plant = build(helper, ModBlocks.NUCLEAR_POWER_PLANT.get(), MachineTier.ALUMINUM, new BlockPos(3, 2, 3), NuclearPowerPlantBlockEntity.class);
        helper.assertTrue(!plant.inventory.canPlaceItem(0, new ItemStack(ModItems.ENCASED_URANIUM_CELL.get())) && !plant.inventory.canPlaceItem(1, new ItemStack(ModItems.URANIUM_FUEL_ROD.get())), "takes what it should not");
        plant.inventory.setItem(0, new ItemStack(ModItems.URANIUM_FUEL_ROD.get(), 2));
        List<MachineFrameBlockEntity> outputs = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(2, 1, 2, 4, 3, 4)) {
            BlockState state = helper.getBlockState(pos);
            if (state.hasProperty(MachineFrameBlock.PORT_TYPE) && state.getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.OUTPUT) outputs.add(helper.getBlockEntity(pos.immutable(), MachineFrameBlockEntity.class));
        }
        helper.assertTrue(outputs.size() == 1, "has " + outputs.size() + " outputs");
        boolean[] dry = {true};
        helper.onEachTick(() -> {
            if (!dry[0]) plant.fluidCap.set(0, FluidResource.of(Fluids.WATER), 4_000);
            plant.energyCap.set(0);
        });
        helper.startSequence()
                .thenIdle(10)
                .thenExecute(() -> {
                    helper.assertTrue(plant.inventory.getItem(0).getCount() == 2, "burns without water");
                    dry[0] = false;
                })
                .thenIdle(5)
                .thenExecute(() -> helper.assertTrue(plant.inventory.getItem(0).getCount() == 1 && helper.getBlockState(new BlockPos(3, 2, 3)).getValue(Running.LIT), "does not burn"))
                .thenWaitUntil(() -> helper.assertTrue(plant.inventory.getItem(1).is(ModItems.URANIUM_WASTE.get()), "no waste"))
                .thenExecute(() -> {
                    int ticks = NuclearPowerPlantBlockEntity.ROD_TICKS / NuclearPowerPlantBlockEntity.WASTE_PER_ROD;
                    helper.assertTrue(helper.getTick() > ticks && helper.getTick() < ticks + 40, "waste after " + helper.getTick());
                    MachineFrameBlockEntity output = outputs.getFirst();
                    helper.assertTrue(output.getSlotsForFace(Direction.UP).length == 1 && output.canTakeItemThroughFace(output.getSlotsForFace(Direction.UP)[0], output.getItem(1), Direction.UP), "the waste can not be taken out");
                    plant.inventory.setItem(1, new ItemStack(ModItems.URANIUM_WASTE.get(), 64));
                })
                .thenIdle(60)
                .thenExecute(() -> {
                    helper.assertTrue(plant.energyCap.getAmountAsInt() == 0 && plant.inventory.getItem(1).getCount() == 64, "goes on although it is full");
                    helper.assertTrue(plant.running().stop() == Running.Stop.NO_ROOM, "does not say that it is full");
                    plant.inventory.setItem(1, ItemStack.EMPTY);
                })
                .thenSucceed();
    }

    /** A plutonium rod waits until the uranium waste is gone, burns twice as long, and survives saving. */
    private static void plutoniumBurns(GameTestHelper helper) {
        NuclearPowerPlantBlockEntity plant = build(helper, ModBlocks.NUCLEAR_POWER_PLANT.get(), MachineTier.ALUMINUM, new BlockPos(3, 2, 3), NuclearPowerPlantBlockEntity.class);
        plant.inventory.setItem(0, new ItemStack(ModItems.PLUTONIUM_FUEL_ROD.get()));
        plant.inventory.setItem(1, new ItemStack(ModItems.URANIUM_WASTE.get()));
        helper.onEachTick(() -> {
            plant.fluidCap.set(0, FluidResource.of(Fluids.WATER), 4_000);
            plant.energyCap.set(0);
        });
        long[] start = {0};
        helper.startSequence()
                .thenIdle(10)
                .thenExecute(() -> {
                    helper.assertTrue(!plant.inventory.getItem(0).isEmpty() && plant.running().stop() == Running.Stop.NO_ROOM, "mixes the waste");
                    plant.inventory.setItem(1, ItemStack.EMPTY);
                })
                .thenIdle(5)
                .thenExecute(() -> {
                    helper.assertTrue(plant.inventory.getItem(0).isEmpty() && plant.containerData.get(5) == 2 * NuclearPowerPlantBlockEntity.ROD_TICKS, "does not burn plutonium");
                    CompoundTag saved = plant.saveWithFullMetadata(helper.getLevel().registryAccess());
                    plant.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
                    helper.assertTrue(plant.containerData.get(5) == 2 * NuclearPowerPlantBlockEntity.ROD_TICKS && plant.containerData.get(0) > NuclearPowerPlantBlockEntity.ROD_TICKS, "forgets its rod");
                    int perWaste = 2 * NuclearPowerPlantBlockEntity.ROD_TICKS / NuclearPowerPlantBlockEntity.WASTE_PER_ROD;
                    helper.assertTrue(perWaste == 1_200, "waste every " + perWaste);
                    saved.putInt("burn_time", 9 * perWaste + 20); // so that the test does not take a minute
                    plant.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
                    start[0] = helper.getTick();
                })
                .thenWaitUntil(() -> helper.assertTrue(plant.inventory.getItem(1).is(ModItems.PLUTONIUM_WASTE.get()), "no plutonium waste"))
                .thenExecute(() -> {
                    helper.assertTrue(Math.abs(helper.getTick() - start[0] - 20) < 5, "waste after " + (helper.getTick() - start[0]));
                })
                .thenSucceed();
    }

    /**
     * A plant switched to steam makes no power but steam, which comes out of its port, also of a plant from before it had one.
     * A pipe takes it to a turbine, which makes three times the power that plant would have, and gives 80% of the water back.
     */
    private static void steamTurnsTurbines(GameTestHelper helper) {
        BlockPos plantAt = new BlockPos(9, 2, 3), turbineAt = new BlockPos(3, 2, 3);
        NuclearPowerPlantBlockEntity plant = build(helper, ModBlocks.NUCLEAR_POWER_PLANT.get(), MachineTier.ALUMINUM, plantAt, NuclearPowerPlantBlockEntity.class);
        SteamTurbineBlockEntity turbine = build(helper, ModBlocks.STEAM_TURBINE.get(), MachineTier.ALUMINUM, turbineAt, SteamTurbineBlockEntity.class);
        BlockPos out = port(helper, plantAt, MachineFrameBlock.PortType.FLUID_OUT), in = port(helper, turbineAt, MachineFrameBlock.PortType.FLUID_IN), water = port(helper, turbineAt, MachineFrameBlock.PortType.FLUID_OUT);
        helper.setBlock(out, helper.getBlockState(out).setValue(MachineFrameBlock.PORT_TYPE, MachineFrameBlock.PortType.NONE)); // as older plants are
        plant.toggleSteam();
        helper.assertTrue(helper.getBlockState(out).getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.FLUID_OUT, "an old plant gets no steam port");
        helper.assertTrue(out.getZ() == in.getZ() && Math.abs(out.getX() - in.getX()) > 1, "ports at " + out + " and " + in);
        for (int x = Math.min(out.getX(), in.getX()) + 1; x < Math.max(out.getX(), in.getX()); x++) {
            helper.setBlock(new BlockPos(x, out.getY(), out.getZ()), ModBlocks.PIPE_MK2.get().defaultBlockState().setValue(BlockStateProperties.EAST, true).setValue(BlockStateProperties.WEST, true));
        }
        plant.inventory.setItem(0, new ItemStack(ModItems.URANIUM_FUEL_ROD.get()));
        long[] made = {0}, back = {0};
        boolean[] count = {false};
        helper.onEachTick(() -> {
            plant.fluidCap.set(0, FluidResource.of(Fluids.WATER), 4_000);
            helper.assertTrue(plant.energyCap.getAmountAsInt() == 0, "makes power and steam");
            if (count[0]) {
                made[0] += turbine.energyCap.getAmountAsInt();
                back[0] += turbine.waterCap.getAmountAsInt(0);
            }
            turbine.energyCap.set(0);
            turbine.waterCap.set(0, FluidResource.EMPTY, 0);
        });
        helper.startSequence()
                .thenIdle(60)
                .thenExecute(() -> count[0] = true)
                .thenIdle(200)
                .thenExecute(() -> {
                    long perTick = made[0] / 200, whole = Config.powerMade(SteamTurbineBlockEntity.FE_PER_TICK);
                    helper.assertTrue(Math.abs(perTick - whole / 2) < whole / 20, "the steam of one plant makes " + perTick + " FE/t");
                    helper.assertTrue(Math.abs(back[0] / 200 - 160) < 16, "gives back " + back[0] / 200 + " mB/t");
                    helper.assertTrue(helper.getBlockEntity(water, MachineFrameBlockEntity.class).tank() == turbine.waterCap, "the water port is something else");
                    helper.assertTrue(plant.mostPower() == 0 && plant.flows().stream().anyMatch(f -> f.thing().isFluid() && f.perMinute() > 0), "the overview does not know about the steam");
                    FluidExtractorMenu menu = (FluidExtractorMenu) turbine.createMenu(0, helper.makeMockPlayer(GameType.SURVIVAL).getInventory(), helper.makeMockPlayer(GameType.SURVIVAL));
                    helper.assertTrue(menu.getEnergyCapacity() == turbine.energyCap.getCapacityAsInt(), "the menu shows " + menu.getEnergyCapacity());
                })
                .thenSucceed();
    }

    /** The one port of this type of the building around a block, three blocks wide. */
    private static BlockPos port(GameTestHelper helper, BlockPos centre, MachineFrameBlock.PortType type) {
        return BlockPos.betweenClosedStream(centre.offset(-1, -1, -1), centre.offset(1, 1, 1)).map(BlockPos::immutable)
                .filter(p -> helper.getBlockState(p).getValueOrElse(MachineFrameBlock.PORT_TYPE, MachineFrameBlock.PortType.NONE) == type).findFirst().orElseThrow(() -> helper.assertionException("no " + type));
    }

    /** Places poles and wires them as {@code wires} says, two numbers of poles for each. */
    private static List<PowerPoleBlockEntity> poles(GameTestHelper helper, List<? extends Block> blocks, int... wires) {
        List<PowerPoleBlockEntity> poles = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i++) {
            BlockPos pos = new BlockPos(2 * i, 1, 3);
            helper.setBlock(pos, blocks.get(i));
            poles.add(helper.getBlockEntity(pos, PowerPoleBlockEntity.class));
        }
        for (int i = 0; i < wires.length; i += 2) {
            poles.get(wires[i]).addConnection(poles.get(wires[i + 1]).getBlockPos());
            poles.get(wires[i + 1]).addConnection(poles.get(wires[i]).getBlockPos());
        }
        return poles;
    }

    /** A Mk.1 pole between Mk.2 ones lets 1,000 FE/t through and says so. A stronger way around it is used, and so is any without limits. */
    private static void weakPolesLimitLines(GameTestHelper helper) {
        List<PowerPoleBlockEntity> poles = poles(helper, List.of(ModBlocks.POWER_POLE_MK2.get(), ModBlocks.POWER_POLE.get(), ModBlocks.POWER_POLE_MK2.get(), ModBlocks.POWER_POLE_MK3.get()), 0, 1, 1, 2);
        PowerPoleBlockEntity from = poles.get(0), weak = poles.get(1), to = poles.get(2), strong = poles.get(3);
        long[] got = {0};
        helper.onEachTick(() -> {
            from.energyCap.set(5_000);
            try (Transaction tx = Transaction.openRoot()) {
                got[0] += to.energyCap.extract(5_000, tx);
                tx.commit();
            }
        });
        helper.startSequence()
                .thenIdle(100)
                .thenExecute(() -> got[0] = 0)
                .thenIdle(40)
                .thenExecute(() -> {
                    long limit = 40L * Config.poleCapacity(1_000);
                    helper.assertTrue(got[0] <= limit * 1.03 && got[0] >= limit * 0.95, got[0] / 40 + " FE/t through a Mk.1 pole");
                    helper.assertTrue(weak.isOverloaded() && !from.isOverloaded() && !to.isOverloaded(), "the wrong pole is overloaded");
                    helper.assertTrue(Overview.of(to).groups().getFirst().positions().equals(List.of(weak.getBlockPos())), "the overview does not show the weak pole");
                    boolean limits = Config.POLE_LIMITS.get();
                    try {
                        Config.POLE_LIMITS.set(false);
                        helper.assertTrue(Config.poleCapacity(1_000) > 100_000_000, "limited though that is off");
                    } finally {
                        Config.POLE_LIMITS.set(limits);
                    }
                    for (PowerPoleBlockEntity end : List.of(from, to)) {
                        end.addConnection(strong.getBlockPos());
                        strong.addConnection(end.getBlockPos());
                    }
                })
                .thenIdle(100)
                .thenExecute(() -> got[0] = 0)
                .thenIdle(40)
                .thenExecute(() -> {
                    helper.assertTrue(got[0] >= 40L * Config.poleCapacity(5_000) * 0.95, got[0] / 40 + " FE/t with a Mk.3 pole beside it");
                    helper.assertTrue(!weak.isOverloaded(), "still overloaded");
                })
                .thenSucceed();
    }

    /** In random lines nothing appears or gets lost, nobody gets more than they lack, and no pole passes on more than it can. */
    private static void powerFlowAddsUp(GameTestHelper helper) {
        java.util.Random random = new java.util.Random(4);
        for (int round = 0; round < 2_000; round++) {
            int n = 1 + random.nextInt(12);
            List<Integer> parents = new ArrayList<>();
            List<Long> capacities = new ArrayList<>();
            long[] spare = new long[n], lacking = new long[n];
            for (int i = 0; i < n; i++) {
                parents.add(i == 0 ? 0 : random.nextInt(i));
                capacities.add(round % 2 == 0 ? 100_000L : (long) random.nextInt(1_000));
                if (random.nextBoolean()) spare[i] = random.nextInt(3_000);
                if (random.nextInt(3) == 0) lacking[i] = random.nextInt(3_000);
            }
            PowerFlow.Moved moved = new PowerFlow(parents, capacities).move(spare, lacking);
            long given = 0, got = 0;
            long[] behind = new long[n]; // what each and those behind it gave more than they got
            for (int i = n - 1; i >= 0; i--) {
                helper.assertTrue(moved.given()[i] >= 0 && moved.given()[i] <= spare[i] && moved.got()[i] >= 0 && moved.got()[i] <= lacking[i], "round " + round + ": wrong amount at " + i);
                helper.assertTrue(Math.max(moved.given()[i], moved.got()[i]) <= capacities.get(i), "round " + round + ": too much at " + i);
                given += moved.given()[i];
                got += moved.got()[i];
                behind[i] += moved.given()[i] - moved.got()[i];
                helper.assertTrue(i == 0 || Math.abs(behind[i]) <= Math.min(capacities.get(i), capacities.get(parents.get(i))), "round " + round + ": too much through " + i);
                if (i > 0) behind[parents.get(i)] += behind[i];
            }
            helper.assertTrue(given == got, "round " + round + ": gave " + given + ", got " + got);
            long most = Math.min(java.util.stream.LongStream.of(spare).sum(), java.util.stream.LongStream.of(lacking).sum());
            helper.assertTrue(round % 2 == 1 || got == most, "round " + round + ": moved " + got + " of " + most);
        }
        helper.succeed();
    }

    /** Power Storage pays for exactly what machines get from it, also at its own pole, and not faster than a weak pole lets it through. */
    private static void storageBehindWeakPole(GameTestHelper helper) {
        PowerStorageBlockEntity storage = build(helper, ModBlocks.POWER_STORAGE.get(), MachineTier.REINFORCED, new BlockPos(3, 5, 5), PowerStorageBlockEntity.class);
        List<PowerPoleBlockEntity> poles = poles(helper, List.of(ModBlocks.POWER_POLE_MK2.get(), ModBlocks.POWER_POLE.get(), ModBlocks.POWER_POLE_MK2.get()), 0, 1, 1, 2);
        poles.getFirst().addConnection(storage.getBlockPos());
        storage.energyCap.set(3_000_000);
        long[] got = {0, 0};
        helper.onEachTick(() -> {
            for (int end = 0; end < 2; end++) {
                try (Transaction tx = Transaction.openRoot()) {
                    got[end] += poles.get(2 * end).energyCap.extract(end == 0 ? 700 : 5_000, tx);
                    tx.commit();
                }
            }
        });
        helper.runAfterDelay(200, () -> {
            long held = poles.stream().mapToLong(pole -> pole.energyCap.getAmountAsInt()).sum(), gave = 3_000_000 - storage.energyCap.getAmountAsInt();
            helper.assertTrue(got[0] > 100_000 && got[1] > 100_000 && got[1] <= 200L * Config.poleCapacity(1_000), "got " + got[0] + " and " + got[1]);
            helper.assertTrue(gave == got[0] + got[1] + held, "gave " + gave + ", but " + (got[0] + got[1]) + " were used and " + held + " are left");
            helper.succeed();
        });
    }

    /** An HV Transformer takes all that a turbine makes, which a Mk.3 pole can't, and its towers wire 128 blocks, but not to MV ones. */
    private static void hvLineCarriesMore(GameTestHelper helper) {
        BlockPos turbineAt = new BlockPos(3, 122, 3), near = new BlockPos(8, 121, 4), a = new BlockPos(8, 121, 10), b = new BlockPos(8, 121, 100), mv = new BlockPos(12, 121, 10), far = new BlockPos(8, 121, 106);
        SteamTurbineBlockEntity turbine = build(helper, ModBlocks.STEAM_TURBINE.get(), MachineTier.ALUMINUM, turbineAt, SteamTurbineBlockEntity.class);
        for (BlockPos pos : List.of(near, far)) helper.setBlock(pos, ModBlocks.HV_TRANSFORMER.get());
        for (BlockPos pos : List.of(a, b)) helper.setBlock(pos, ModBlocks.HV_TRANSMISSION_TOWER.get());
        helper.setBlock(mv, ModBlocks.TRANSMISSION_TOWER.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 64));
        wire(helper, player, turbineAt, near, near, a, a, b, b, far);
        PowerPoleBlockEntity first = helper.getBlockEntity(near, PowerPoleBlockEntity.class), last = helper.getBlockEntity(far, PowerPoleBlockEntity.class);
        helper.assertTrue(first.connections.size() == 2 && last.connections.size() == 1 && helper.getBlockEntity(a, PowerPoleBlockEntity.class).connections.size() == 2, "wrong wires");
        Level level = helper.getLevel();
        helper.assertTrue(!WireItem.canConnect(level, helper.absolutePos(mv), helper.absolutePos(b)) && WireItem.reach(level, helper.absolutePos(mv), helper.absolutePos(a)) == 0
                && WireItem.reach(level, helper.absolutePos(mv), helper.absolutePos(near)) == 0, "MV and HV join");
        long[] got = {0};
        helper.onEachTick(() -> {
            turbine.steamCap.set(0, FluidResource.of(ModFluids.STEAM.get()), 8_000);
            try (Transaction tx = Transaction.openRoot()) { // a very hungry machine at the far end
                int taken = last.energyCap.extract(Integer.MAX_VALUE, tx);
                if (helper.getTick() > 100) got[0] += taken;
                tx.commit();
            }
        });
        helper.runAfterDelay(200, () -> {
            long perTick = got[0] / (helper.getTick() - 100);
            helper.assertTrue(perTick > Config.powerMade(SteamTurbineBlockEntity.FE_PER_TICK) * 0.95, "only " + perTick + " FE/t arrive");
            helper.succeed();
        });
    }

    /** Waste hurts whoever carries it or stands near a chest of it, but not in a full suit. */
    private static void radiationHurts(GameTestHelper helper) {
        BlockPos chest = new BlockPos(1, 1, 1);
        helper.setBlock(chest, Blocks.CHEST);
        helper.assertTrue(radiation(helper) == 0, "hurt by nothing");
        helper.assertTrue(radiation(helper, ModItems.URANIUM_WASTE.get()) == 2, "carried waste does not hurt");
        helper.getBlockEntity(chest, ChestBlockEntity.class).setItem(3, new ItemStack(ModItems.URANIUM_WASTE.get(), 32));
        helper.assertTrue(radiation(helper) == 4, "waste in a chest does not hurt more, but " + radiation(helper));
        helper.assertTrue(radiation(helper, ModItems.ALCLAD_HELMET.get(), ModItems.REINFORCED_ALCLAD_CHESTPLATE.get(), ModItems.ALCLAD_LEGGINGS.get()) == 4, "three parts protect");
        helper.assertTrue(radiation(helper, ModItems.ALCLAD_HELMET.get(), ModItems.REINFORCED_ALCLAD_CHESTPLATE.get(), ModItems.ALCLAD_LEGGINGS.get(), ModItems.ALCLAD_BOOTS.get()) == 0, "a full suit does not protect");
        helper.succeed();
    }

    /** What a new player with these items loses at once. Armor is worn, the rest carried. */
    private static float radiation(GameTestHelper helper, Item... items) {
        ServerPlayer player = builder(helper);
        Vec3 at = helper.absoluteVec(new Vec3(4.5, 1, 1.5));
        player.snapTo(at.x, at.y, at.z);
        player.tickCount = 400;
        player.connection.markClientLoaded(); // nothing hurts a player who is still loading
        for (Item item : items) {
            ItemStack stack = new ItemStack(item);
            EquipmentSlot slot = player.getEquipmentSlotForItem(stack);
            if (slot.isArmor()) player.setItemSlot(slot, stack);
            else player.getInventory().setItem(5, stack);
        }
        Radiation.onPlayerTick(new PlayerTickEvent.Post(player));
        return player.getMaxHealth() - player.getHealth();
    }

    /** Orbs give twice as much while a charm has power for it, two charms do no more than one, and other experience stays as it is. */
    private static void charmDoublesExperience(GameTestHelper helper) {
        ItemStack charm = new ItemStack(ModItems.EXPERIENCE_CHARM.get()), full = charm.copy();
        helper.assertTrue(gained(helper, 10, charm) == 10, "works without power");
        int cost = Config.powerUse(100);
        full.set(ModDataComponents.ENERGY.get(), 10 * cost);
        helper.assertTrue(gained(helper, 10, full.copy(), full.copy()) == 20, "two charms give " + gained(helper, 10, full.copy(), full.copy()));
        charm.set(ModDataComponents.ENERGY.get(), 4 * cost);
        helper.assertTrue(gained(helper, 10, charm) == 14 && charm.get(ModDataComponents.ENERGY.get()) == 0, "wrong use of the last power");
        ServerPlayer player = builder(helper);
        player.getInventory().setItem(9, full);
        player.giveExperiencePoints(10);
        helper.assertTrue(player.totalExperience == 10, "multiplies experience that is not from an orb");
        try (Transaction tx = Transaction.openRoot()) {
            helper.assertTrue(ItemAccess.forPlayerSlot(player, 9).getCapability(Capabilities.Energy.ITEM).insert(1000, tx) == 1000, "can not be charged");
        }
        helper.succeed();
    }

    /** What a new player with these in the inventory gets from an orb. */
    private static int gained(GameTestHelper helper, int value, ItemStack... carried) {
        ServerPlayer player = builder(helper);
        for (int i = 0; i < carried.length; i++) player.getInventory().setItem(9 + i, carried[i]);
        new ExperienceOrb(helper.getLevel(), player.getX(), player.getY(), player.getZ(), value).playerTouch(player);
        return player.totalExperience;
    }

    /** Worth 5 bookshelves with power and 5 more per shard, and it gives its shards back. */
    private static void poweredBookshelf(GameTestHelper helper) {
        BlockPos at = new BlockPos(3, 1, 3);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_SHARD.get(), 3));
        helper.setBlock(at, ModBlocks.POWERED_BOOKSHELF.get());
        helper.setBlock(at.west(2), Blocks.ENCHANTING_TABLE);
        for (int i = 0; i < 3; i++) helper.useBlock(at, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "took " + (3 - player.getMainHandItem().getCount()) + " shards");
        java.util.function.IntSupplier worth = () -> (int) helper.getBlockState(at).getEnchantPowerBonus(helper.getLevel(), helper.absolutePos(at));
        helper.assertTrue(worth.getAsInt() == 0, "works without power");
        helper.getBlockEntity(at, PoweredBookshelfBlockEntity.class).energyCap.set(Config.powerUse(PoweredBookshelfBlockEntity.POWER));
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(worth.getAsInt() == 15, "worth " + worth.getAsInt());
            helper.assertTrue(EnchantingTableBlock.isValidBookShelf(helper.getLevel(), helper.absolutePos(at.west(2)), new BlockPos(2, 0, 0)), "the table does not see it");
            helper.getLevel().destroyBlock(helper.absolutePos(at), true);
            helper.assertItemEntityCountIs(ModItems.POWER_SHARD.get(), at, 3, 2);
            helper.succeed();
        });
    }

    /** About four of five blocks around a cave node are ore. */
    private static void caveNodesAreRich(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos node = new BlockPos(4, 2, 4);
        for (String name : List.of("aurite", "raw_quartz", "bauxite", "umbrite")) {
            Feature feature = level.registryAccess().lookupOrThrow(Registries.FEATURE).getValueOrThrow(ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(SFactory.MODID, name + "_resource_node")));
            Block ground = name.equals("umbrite") ? Blocks.DEEPSLATE : Blocks.ANDESITE; // what the ore replaces
            int ore = 0, all = 0;
            for (int run = 0; run < 40; run++) {
                BlockPos.betweenClosed(1, 0, 1, 7, 2, 7).forEach(pos -> helper.setBlock(pos, ground));
                feature.place(level, level.getChunkSource().getGenerator(), level.getRandom(), helper.absolutePos(node));
                for (BlockPos pos : BlockPos.betweenClosed(2, 1, 2, 6, 2, 6)) {
                    if (pos.equals(node) || Math.abs(pos.getX() - 4) * Math.abs(pos.getZ() - 4) > 1) continue; // not in the disk
                    all++;
                    BlockState state = helper.getBlockState(pos);
                    if (!state.is(ground) && !state.is(Blocks.STONE) && !state.is(Blocks.DEEPSLATE)) ore++;
                }
            }
            helper.assertTrue(all == 1000 && ore > 0.74 * all && ore < 0.86 * all, name + ": " + ore + " of " + all + " are ore");
        }
        helper.succeed();
    }

    /** One burner can't run both lines, so the breaker with the lower priority trips, and comes back once there is enough again. */
    private static void breakersTripInOrder(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BiomassBurnerBlockEntity burner = burner(helper, new BlockPos(1, 1, 1));
        burner.inventory.setItem(0, new ItemStack(Items.COAL_BLOCK, 64));
        BlockPos source = new BlockPos(5, 1, 1), low = new BlockPos(5, 1, 4), high = new BlockPos(8, 1, 1), lowEnd = new BlockPos(5, 1, 8), highEnd = new BlockPos(8, 1, 4);
        for (BlockPos pole : List.of(source, lowEnd, highEnd)) helper.setBlock(pole, ModBlocks.POWER_POLE_MK2.get());
        for (BlockPos breaker : List.of(low, high)) helper.setBlock(breaker, ModBlocks.BREAKER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 64));
        wire(helper, player, new BlockPos(1, 1, 1), source, source, low, low, lowEnd, source, high, high, highEnd);
        BreakerBlockEntity first = helper.getBlockEntity(low, BreakerBlockEntity.class), last = helper.getBlockEntity(high, BreakerBlockEntity.class);
        helper.assertTrue(first.connections.size() == 2 && last.connections.size() == 2, "not wired");
        first.setPriority(8);
        last.setPriority(9);
        first.setResets(true);
        int made = Config.powerMade(BiomassBurnerBlockEntity.FE_PER_TICK);
        int[] uses = {made * 4 / 10, made * 8 / 10};
        long[] got = new long[2];
        helper.onEachTick(() -> {
            for (int i = 0; i < 2; i++) {
                PowerPoleBlockEntity end = helper.getBlockEntity(i == 0 ? lowEnd : highEnd, PowerPoleBlockEntity.class);
                int take = Math.min(uses[i], end.energyCap.getAmountAsInt());
                end.energyCap.set(end.energyCap.getAmountAsInt() - take);
                got[i] = take;
            }
        });
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(first.position() == BreakerBlock.Position.TRIPPED, "nothing trips"))
                .thenExecute(() -> helper.assertTrue(last.position() == BreakerBlock.Position.ON && helper.getTick() >= BreakerBlockEntity.PATIENCE, "wrong one trips, or too soon"))
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertTrue(got[0] == 0 && got[1] == uses[1], "the other line does not get all it needs, but " + got[1] + " of " + uses[1]);
                    uses[1] = made / 10;
                })
                .thenWaitUntil(() -> helper.assertTrue(first.position() == BreakerBlock.Position.ON, "does not reset"))
                .thenIdle(150)
                .thenExecute(() -> {
                    helper.assertTrue(first.position() == BreakerBlock.Position.ON && got[0] == uses[0] && got[1] == uses[1], "not enough for both");
                    helper.setBlock(low.above(), Blocks.REDSTONE_BLOCK);
                    helper.assertTrue(first.position() == BreakerBlock.Position.OFF, "redstone does not switch it off");
                    helper.setBlock(low.above(), Blocks.AIR);
                    helper.assertTrue(first.position() == BreakerBlock.Position.ON, "redstone does not switch it on");
                })
                .thenSucceed();
    }

    /** The gun takes rods out of a case before loose ones, and an upgrade keeps what is in it. */
    private static void rebarCaseFeedsGun(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(1.5, 3, 1.5)));
        ItemStack gun = new ItemStack(ModItems.REBAR_GUN.get()), box = new ItemStack(ModItems.REBAR_CASE.get());
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(ItemStack.EMPTY, new ItemStack(ModItems.STEEL_REBAR.get(), 2))));
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);
        player.getInventory().setItem(10, new ItemStack(ModItems.IRON_ROD.get(), 5));
        player.getInventory().setItem(20, box);
        gun.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(RebarCaseItem.contents(box).get(1).getCount() == 1 && player.getInventory().countItem(ModItems.IRON_ROD.get()) == 5, "not shot from the case");

        ItemStack beam = new ItemStack(ModItems.STEEL_BEAM.get());
        var grid = net.minecraft.world.item.crafting.CraftingInput.of(3, 2, List.of(box, beam, beam, beam, beam, ItemStack.EMPTY));
        ItemStack better = helper.getLevel().recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, grid, helper.getLevel()).orElseThrow().value().assemble(grid);
        helper.assertTrue(better.is(ModItems.REBAR_CASE_MK2.get()) && RebarCaseItem.contents(better).size() == 27 && RebarCaseItem.contents(better).get(1).is(ModItems.STEEL_REBAR.get()), "the upgrade lost the rebar");

        gun.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        gun.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(RebarCaseItem.contents(box).stream().allMatch(ItemStack::isEmpty) && player.getInventory().countItem(ModItems.IRON_ROD.get()) == 4, "loose rods not used after the case");
        helper.succeed();
    }

    /** Power Wire puts connectors on walls, on the ground what comes first in the inventory, and wires them. */
    private static void wirePlacesConnectors(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 2, 0, 6, 6, 3)) helper.setBlock(pos, Blocks.AIR);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 6, 1, 3)) helper.setBlock(pos, Blocks.STONE);
        helper.setBlock(new BlockPos(5, 3, 1), Blocks.STONE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack wire = new ItemStack(ModItems.POWER_WIRE.get(), 10);
        player.setItemInHand(InteractionHand.MAIN_HAND, wire);
        player.getInventory().setItem(10, new ItemStack(ModItems.POWER_POLE.get(), 5));
        player.getInventory().setItem(11, new ItemStack(ModItems.POWER_CONNECTOR.get(), 5));
        java.util.function.BiConsumer<BlockPos, Direction> click = (pos, face) -> wire.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(helper.absoluteVec(Vec3.atCenterOf(pos)), face, helper.absolutePos(pos), false)));
        click.accept(new BlockPos(1, 1, 1), Direction.UP);
        helper.assertBlockPresent(ModBlocks.POWER_POLE.get(), new BlockPos(1, 2, 1));
        click.accept(new BlockPos(5, 3, 1), Direction.WEST);
        BlockPos connector = new BlockPos(4, 3, 1);
        helper.assertBlockPresent(ModBlocks.POWER_CONNECTOR.get(), connector);
        helper.assertTrue(helper.getBlockState(connector).getValue(com.kingcast25.sfactory.block.PowerConnectorBlock.FACING) == Direction.EAST, "faces away from its wall");
        helper.assertTrue(helper.getBlockEntity(connector, PowerPoleBlockEntity.class).connections.contains(helper.absolutePos(new BlockPos(1, 2, 1))), "not wired");
        helper.assertTrue(wire.getCount() == 9, "used " + (10 - wire.getCount()) + " wires");
        player.getInventory().setItem(9, new ItemStack(ModItems.POWER_CONNECTOR.get(), 1)); // now before the poles
        click.accept(new BlockPos(3, 1, 3), Direction.UP);
        helper.assertBlockPresent(ModBlocks.POWER_CONNECTOR.get(), new BlockPos(3, 2, 3));
        helper.succeed();
    }

    /** A belt, a lift and a belt that turns, all in the air and each from the end of the last; then a line that runs into a chest. */
    private static void plannerBuildsLines(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 2, 0, 8, 9, 8)) helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(new BlockPos(0, 1, 1), Blocks.STONE);
        ServerPlayer player = builder(helper);
        player.getInventory().setItem(10, new ItemStack(ModItems.CONVEYOR_MK1.get(), 64));
        player.getInventory().setItem(11, new ItemStack(ModItems.CONVEYOR_LIFT.get(), 2));
        ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, planner);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 5, 7.5)));
        Consumer<BlockPos> clickAt = pos -> {
            player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(Vec3.atCenterOf(pos)));
            planner.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        };
        ConveyorPlannerItem.setMode(planner, RouteMode.ZOOP);
        planner.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(helper.absoluteVec(new Vec3(0.5, 2, 1.5)), Direction.UP, helper.absolutePos(new BlockPos(0, 1, 1)), false)));
        clickAt.accept(new BlockPos(3, 2, 1));
        for (int x = 0; x <= 3; x++) helper.assertTrue(helper.getBlockState(new BlockPos(x, 2, 1)).getBlock() instanceof ConveyorBlock
                && helper.getBlockState(new BlockPos(x, 2, 1)).getValue(ConveyorBlock.FACING) == Direction.EAST, "no belt at " + x);
        helper.assertTrue(helper.getBlockState(new BlockPos(4, 2, 1)).isAir(), "belt too long");

        ConveyorPlannerItem.setMode(planner, RouteMode.VERTICAL);
        clickAt.accept(new BlockPos(4, 6, 1));
        for (int y = 2; y <= 6; y++) helper.assertBlockPresent(ModBlocks.CONVEYOR_LIFT.get(), new BlockPos(4, y, 1));
        helper.assertTrue(player.getInventory().countItem(ModItems.CONVEYOR_LIFT.get()) == 0, "a column costs two lifts");

        ConveyorPlannerItem.setMode(planner, RouteMode.ZOOP);
        clickAt.accept(new BlockPos(5, 6, 4));
        for (int z = 1; z <= 4; z++) helper.assertTrue(helper.getBlockState(new BlockPos(5, 6, z)).getBlock() instanceof ConveyorBlock
                && helper.getBlockState(new BlockPos(5, 6, z)).getValue(ConveyorBlock.FACING) == Direction.SOUTH, "no belt at z " + z);
        helper.assertTrue(player.getInventory().countItem(ModItems.CONVEYOR_MK1.get()) == 64 - 8, "used " + (64 - player.getInventory().countItem(ModItems.CONVEYOR_MK1.get())));

        BlockPos end = new BlockPos(5, 6, 5);
        helper.setBlock(end, Blocks.CHEST);
        Transfer.pushItem(helper.getLevel(), helper.absolutePos(new BlockPos(0, 2, 1)), Direction.EAST, new ItemStack(Items.COAL));
        helper.succeedWhen(() -> helper.assertTrue(helper.getBlockEntity(end, ChestBlockEntity.class).countItem(Items.COAL) == 1, "the item did not arrive"));
    }

    /** While a line goes on from its end, the mode key still gets back to Default, and sneak-clicking its last belt stops it. */
    private static void plannerLeavesLineMode(GameTestHelper helper) {
        ServerPlayer player = builder(helper);
        ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, planner);
        BlockPos belt = new BlockPos(1, 2, 1);
        helper.setBlock(belt, ModBlocks.CONVEYOR_MK2.get());
        Runnable click = () -> planner.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(helper.absoluteVec(Vec3.atCenterOf(belt)), Direction.UP, helper.absolutePos(belt), false)));

        ConveyorPlannerItem.setMode(planner, RouteMode.ZOOP);
        click.run();
        helper.assertTrue(ConveyorPlannerItem.nextMode(planner, false) == RouteMode.VERTICAL && ConveyorPlannerItem.hasStart(planner), "turning up stops the line");
        helper.assertTrue(ConveyorPlannerItem.nextMode(planner, true) == RouteMode.ZOOP && ConveyorPlannerItem.hasStart(planner), "turning back stops the line");
        ConveyorPlannerItem.nextMode(planner, false);
        helper.assertTrue(ConveyorPlannerItem.nextMode(planner, false) == RouteMode.DEFAULT && !ConveyorPlannerItem.hasStart(planner), "does not get back to Default");

        click.run();
        player.setShiftKeyDown(true);
        click.run();
        helper.assertTrue(!ConveyorPlannerItem.hasStart(planner) && ConveyorPlannerItem.getTier(planner) == 0, "sneak-clicking a belt does not stop");
        click.run();
        helper.assertTrue(ConveyorPlannerItem.getTier(planner) == 1, "does not copy the belt's Mk.");
        helper.succeed();
    }

    private static void magnetPullsItems(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(5, 2, 0))));
        ItemStack magnet = new ItemStack(ModItems.ITEM_MAGNET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, magnet);
        ItemEntity item = helper.spawnItem(Items.COAL, 0, 2, 0); // only the first block is sure to be in a chunk where items move
        item.setNoPickUpDelay();
        double start = item.distanceTo(player);
        item.setDeltaMovement(Vec3.ZERO);
        magnet.getItem().inventoryTick(magnet, helper.getLevel(), player, null);
        helper.assertTrue(item.getDeltaMovement().equals(Vec3.ZERO), "pulls while off");
        magnet.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.onEachTick(() -> { if (item.distanceTo(player) > 1) magnet.getItem().inventoryTick(magnet, helper.getLevel(), player, null); });
        helper.succeedWhen(() -> helper.assertTrue(item.distanceTo(player) < start - 0.4, "still " + item.distanceTo(player) + " away"));
    }

    /** On the same node each miner digs twice as much as the one before. */
    private static void minersDigAtTheirRate(GameTestHelper helper) {
        List<MinerBlockEntity> miners = new ArrayList<>();
        for (Block block : List.of(ModBlocks.MINER_MK1.get(), ModBlocks.MINER_MK2.get(), ModBlocks.MINER_MK3.get())) {
            BlockPos pos = new BlockPos(miners.size() * 2, 2, 0);
            helper.setBlock(pos.below(), ModBlocks.IRON_RESOURCE_NODE.get().defaultBlockState().setValue(ResourceNodeBlock.PURITY, Purity.NORMAL));
            helper.setBlock(pos, block);
            miners.add(helper.getBlockEntity(pos, MinerBlockEntity.class));
        }
        helper.onEachTick(() -> miners.forEach(miner -> miner.energyCap.set(2000)));
        helper.runAfterDelay(205, () -> {
            for (int i = 0; i < 3; i++) {
                int dug = miners.get(i).inventory.countItem(Items.RAW_IRON);
                helper.assertTrue(Math.abs(dug - (10 << i)) <= 1, "miner " + i + " dug " + dug);
            }
            helper.succeed();
        });
    }

    private static int coal(GameTestHelper helper, int line) {
        return helper.getBlockEntity(new BlockPos(5, 1, line * 2), ChestBlockEntity.class).countItem(Items.COAL);
    }

    private static boolean isOurs(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(SFactory.MODID);
    }

    /** However a wire goes away, exactly one item comes back for it. */
    private static void wiresCostAndRefund(GameTestHelper helper) {
        Item wire = ModItems.POWER_WIRE.get();
        BlockPos poleA = new BlockPos(0, 1, 0), poleB = new BlockPos(4, 1, 0), burner = new BlockPos(4, 1, 4);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 5, 3, 5)) helper.setBlock(pos, Blocks.AIR);
        for (BlockPos pos : List.of(poleA, poleB, burner)) helper.setBlock(pos.below(), Blocks.STONE);
        helper.setBlock(poleA, ModBlocks.POWER_POLE.get());
        helper.setBlock(poleB, ModBlocks.POWER_POLE.get());
        burner(helper, burner);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(wire, 5));

        wire(helper, player, poleA, poleB, poleB, burner);
        assertHas(helper, player, wire, 3);
        wire(helper, player, poleA, poleB); // the same pair again removes it
        assertHas(helper, player, wire, 4);
        wire(helper, player, poleA, poleB);
        player.setShiftKeyDown(true);
        wire(helper, player, poleB);
        player.setShiftKeyDown(false);
        assertHas(helper, player, wire, 5);

        // dismantling puts them in the inventory, also when the end taken down is not a pole
        wire(helper, player, poleA, poleB, poleB, burner);
        player.getInventory().setItem(10, player.getMainHandItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BUILD_GUN.get()));
        BuildGunItem.dismantle(player, helper.absolutePos(burner));
        assertHas(helper, player, wire, 4);
        BuildGunItem.dismantle(player, helper.absolutePos(poleA));
        assertHas(helper, player, wire, 5);

        // breaking drops them on the ground
        helper.setBlock(poleA, ModBlocks.POWER_POLE.get());
        burner(helper, burner);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(wire, 2));
        wire(helper, player, poleA, poleB, poleB, burner);
        helper.setBlock(burner, Blocks.AIR);
        helper.startSequence()
                .thenIdle(5)
                .thenExecute(() -> helper.assertItemEntityCountIs(wire, burner, 2, 1))
                .thenExecute(() -> helper.setBlock(poleA, Blocks.AIR))
                .thenIdle(5)
                .thenExecute(() -> helper.assertItemEntityCountIs(wire, new BlockPos(2, 1, 2), 5, 2))
                .thenSucceed();
    }

    /** Wire used on the ground: places poles along the way and wires them up. */
    private static void wirePlacesPoles(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 18, 5, 0)) helper.setBlock(pos, pos.getY() == 0 ? Blocks.STONE : Blocks.AIR);
        BlockPos burner = new BlockPos(0, 1, 0), poleA = new BlockPos(4, 1, 0), poleB = new BlockPos(10, 1, 0);
        burner(helper, burner);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 3));
        ItemStack wires = player.getMainHandItem();

        wire(helper, player, burner);
        place(helper, player, wires, poleA.below(), Direction.UP);
        helper.assertBlockPresent(Blocks.AIR, poleA); // no poles in the inventory
        player.getInventory().setItem(10, new ItemStack(ModItems.POWER_POLE.get(), 2));
        place(helper, player, wires, new BlockPos(18, 0, 0), Direction.UP);
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(18, 1, 0)); // too far
        place(helper, player, wires, poleA.below(), Direction.UP);
        place(helper, player, wires, poleB.below(), Direction.UP);
        assertHas(helper, player, ModItems.POWER_POLE.get(), 0);
        assertHas(helper, player, ModItems.POWER_WIRE.get(), 1);
        helper.assertTrue(helper.getBlockEntity(poleA, PowerPoleBlockEntity.class).connections.equals(
                List.of(helper.absolutePos(burner.offset(0, 1, 1)), helper.absolutePos(poleB))), "first pole is not wired to the burner and the second pole");
        helper.succeed();
    }

    private static void rotateBeforePlacing(GameTestHelper helper) {
        BlockPos floor = new BlockPos(4, 20, 4);
        Player player = helper.makeMockPlayer(GameType.CREATIVE); // looks south
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            PlacementRotation.choose(player, facing);
            for (BlockPos pos : BlockPos.betweenClosed(0, 21, 0, 8, 24, 8)) helper.setBlock(pos, Blocks.AIR);
            helper.setBlock(floor, Blocks.STONE);
            belt(helper, floor.above().north(), Direction.SOUTH); // a splitter would line up with this by itself
            for (Item item : List.of(ModItems.SPLITTER.get(), ModItems.MINER_MK1.get(), ModItems.CONVEYOR_MK1.get())) {
                helper.setBlock(floor.above(), Blocks.AIR);
                place(helper, player, new ItemStack(item), floor, Direction.UP);
                helper.assertTrue(helper.getBlockState(floor.above()).getValue(BlockStateProperties.HORIZONTAL_FACING) == facing, item + " ignored the rotation");
            }
            helper.setBlock(floor.above(), Blocks.AIR);
            helper.setBlock(floor.above().north(), Blocks.AIR);
            place(helper, player, new ItemStack(ModItems.BUILD_GUN.get()), floor, Direction.UP);
            BlockState machine = helper.getBlockState(MultiblockTemplates.SMELTER.controllerPosFor(floor.above(), facing));
            helper.assertTrue(machine.is(ModBlocks.SMELTER_MK1.get()) && machine.getValue(AbstractMultiblockControllerBlock.FACING) == facing, "smelter ignored the rotation");
        }
        helper.succeed();
    }

    private static void slopesGetFeet(GameTestHelper helper) {
        BlockPos low = new BlockPos(1, 20, 0);
        helper.setBlock(low.below(), Blocks.STONE);
        for (int i = 0; i < 3; i++) belt(helper, low.offset(i, i, 0), Direction.EAST);
        helper.assertTrue(helper.getBlockState(low).getValue(ConveyorBlock.FEET), "slope on the ground has no feet");
        helper.assertFalse(helper.getBlockState(low.offset(1, 1, 0)).getValue(ConveyorBlock.FEET), "slope in the air has feet");
        helper.setBlock(low.east(), Blocks.STONE);
        helper.assertTrue(helper.getBlockState(low.offset(1, 1, 0)).getValue(ConveyorBlock.FEET), "slope did not grow feet");
        helper.setBlock(low.east(), Blocks.AIR);
        helper.assertFalse(helper.getBlockState(low.offset(1, 1, 0)).getValue(ConveyorBlock.FEET), "slope kept its feet");
        helper.succeed();
    }

    /** Clicking the ground beside a port must connect to it, whichever end is clicked first. */
    private static void plannerJoinsPortsBeside(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 14, 4, 14)) helper.setBlock(pos, pos.getY() == 0 ? Blocks.STONE : Blocks.AIR);
        BlockPos controller = new BlockPos(7, 1, 7), far = new BlockPos(7, 0, 1);
        build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, controller, SmelterBlockEntity.class);
        for (boolean output : new boolean[]{true, false}) {
            MultiblockTemplate.Entry port = MultiblockTemplates.SMELTER.entries().stream()
                    .filter(e -> e.role() == (output ? MultiblockTemplate.BlockRole.OUTPUT : MultiblockTemplate.BlockRole.INPUT)).findFirst().orElseThrow();
            BlockPos at = controller.offset(MultiblockTemplate.rotateOffset(port.offset(), Direction.NORTH));
            Direction away = at.getX() > controller.getX() ? Direction.EAST : Direction.WEST;
            BlockPos beside = at.relative(away);
            for (boolean portFirst : new boolean[]{true, false}) {
                ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
                Player player = helper.makeMockPlayer(GameType.CREATIVE);
                BlockPos first = portFirst ? beside.below() : far, second = portFirst ? far : beside.below();
                place(helper, player, planner, first, Direction.UP);
                ConveyorRoute route = ConveyorPlannerItem.plan(player, planner, helper.absolutePos(second), Direction.UP);
                helper.assertTrue(route != null, "no route");
                int end = output ? 0 : route.length() - 1;
                helper.assertTrue(route.positions().get(end).equals(helper.absolutePos(beside))
                        && (output ? route.facings().get(end) != away.getOpposite() : route.facings().get(end) == away.getOpposite()), // an output's first belt may turn at once
                        (output ? "output" : "input") + " not connected, clicked " + (portFirst ? "first" : "second"));
            }
        }
        helper.succeed();
    }

    private static void junctionsFitBelts(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 2, 4)) helper.setBlock(pos, Blocks.AIR);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL); // looks south

        // into a running belt: keeps its direction and gives the belt back
        BlockPos middle = new BlockPos(1, 1, 2);
        for (int x = 0; x <= 2; x++) belt(helper, new BlockPos(x, 1, 2), Direction.EAST);
        place(helper, player, new ItemStack(ModItems.SPLITTER.get()), middle, Direction.UP);
        helper.assertTrue(helper.getBlockState(middle).is(ModBlocks.SPLITTER.get()), "splitter did not replace the belt");
        helper.assertTrue(helper.getBlockState(middle).getValue(BeltJunctionBlock.FACING) == Direction.EAST, "splitter faces the wrong way");
        helper.assertTrue(player.getInventory().countItem(ModItems.CONVEYOR_MK1.get()) == 1, "belt was not given back");

        // a belt placed against an output leads away from it
        place(helper, player, new ItemStack(ModItems.CONVEYOR_MK1.get()), middle, Direction.SOUTH);
        helper.assertTrue(helper.getBlockState(middle.south()).getValue(ConveyorBlock.FACING) == Direction.SOUTH, "belt should lead out");

        // a merger takes the only output that no belt runs in from
        BlockPos merger = new BlockPos(6, 1, 2), floor = merger.below();
        helper.setBlock(floor, Blocks.STONE);
        belt(helper, merger.west(), Direction.EAST);
        belt(helper, merger.east(), Direction.WEST);
        belt(helper, merger.north(), Direction.SOUTH);
        place(helper, player, new ItemStack(ModItems.MERGER.get()), floor, Direction.UP);
        helper.assertTrue(helper.getBlockState(merger).getValue(BeltJunctionBlock.FACING) == Direction.SOUTH, "merger faces the wrong way");
        helper.setBlock(merger.south(), Blocks.AIR);
        helper.setBlock(merger.north(), Blocks.AIR);
        place(helper, player, new ItemStack(ModItems.CONVEYOR_MK1.get()), merger, Direction.NORTH);
        helper.assertTrue(helper.getBlockState(merger.north()).getValue(ConveyorBlock.FACING) == Direction.SOUTH, "belt should lead in");
        helper.succeed();
    }

    /**
     * The Mk.1 only offers what was picked up, and sneaking chooses among that; a node with a miner on it is taken.
     * The Mk.2 knows everything (its reading of saved chunks runs too, but every chunk here is loaded).
     */
    private static void scannerFindsFreeNodes(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(0, 1, 0))));
        ItemStack scanner = new ItemStack(ModItems.NODE_SCANNER.get()), mk2 = new ItemStack(ModItems.NODE_SCANNER_MK2.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, scanner);
        BlockPos taken = new BlockPos(1, 1, 1), free = new BlockPos(4, 1, 1), iron = new BlockPos(1, 1, 0);
        helper.setBlock(taken, ModBlocks.BAUXITE_RESOURCE_NODE.get());
        helper.setBlock(taken.above(), ModBlocks.MINER_MK1.get());
        helper.setBlock(free, ModBlocks.BAUXITE_RESOURCE_NODE.get());
        helper.setBlock(iron, ModBlocks.IRON_RESOURCE_NODE.get());
        scanner.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        player.getInventory().add(new ItemStack(ModItems.RAW_BAUXITE.get()));
        player.setShiftKeyDown(true);
        scanner.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        scanner.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        player.setItemInHand(InteractionHand.MAIN_HAND, mk2);
        mk2.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.absolutePos(free).equals(NodeScannerItem.target(scanner)), "Mk.1 found " + NodeScannerItem.target(scanner));
            helper.assertTrue(helper.absolutePos(iron).equals(NodeScannerItem.target(mk2)), "Mk.2 found " + NodeScannerItem.target(mk2));
        });
    }

    /** Worlds from before the renames keep their items and blocks. */
    private static void oldNamesStillLoad(GameTestHelper helper) {
        CompoundTag item = new CompoundTag();
        item.putString("id", "sfactory:versatile_framework");
        item.putInt("count", 3);
        ItemStack stack = ItemStack.CODEC.parse(helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE), item).getOrThrow();
        helper.assertTrue(stack.is(ModItems.STEEL_FRAMEWORK.get()) && stack.getCount() == 3, "old item became " + stack);
        // chunks save a default state as just its name
        BlockState state = BlockState.CODEC.parse(NbtOps.INSTANCE, StringTag.valueOf("sfactory:caterium_resource_node")).getOrThrow();
        helper.assertTrue(state.is(ModBlocks.AURITE_RESOURCE_NODE.get()), "old block became " + state);
        helper.succeed();
    }

    /** Uses {@code stack} on one side of a block. */
    static void place(GameTestHelper helper, Player player, ItemStack stack, BlockPos clicked, Direction side) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(
                helper.absoluteVec(Vec3.atCenterOf(clicked)), side, helper.absolutePos(clicked), false)));
    }

    /** Clicks each block with the held wire. */
    private static void wire(GameTestHelper helper, Player player, BlockPos... clicks) {
        for (BlockPos pos : clicks) {
            player.getMainHandItem().onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(
                    helper.absoluteVec(Vec3.atCenterOf(pos)), Direction.UP, helper.absolutePos(pos), false)));
        }
    }

    /** Plans belts between chests in open air, at all kinds of offsets. Every one must carry its item to the other end. */
    private static void plannedBeltsDeliver(GameTestHelper helper) {
        int[][] offsets = {{10, 0, 8}, {12, 0, 5}, {9, 3, 6}, {8, 3, 0}, {8, 4, 5}, {7, -3, 5}, {3, 2, -1}, {-4, 0, 3}};
        List<BlockPos> targets = new ArrayList<>();
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        for (int i = 0; i < offsets.length; i++) {
            BlockPos from = new BlockPos(0, 20 + 10 * i, 0), to = from.offset(offsets[i][0], offsets[i][1], offsets[i][2]);
            helper.setBlock(from, Blocks.CHEST);
            helper.setBlock(to, Blocks.CHEST);
            helper.getBlockEntity(from, ChestBlockEntity.class).setItem(0, new ItemStack(Items.IRON_INGOT));
            ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
            place(helper, player, planner, from, Direction.EAST);
            ConveyorRoute route = ConveyorPlannerItem.plan(player, planner, helper.absolutePos(to), Direction.WEST);
            helper.assertTrue(route != null, "no route " + i);
            long turns = IntStream.range(1, route.length()).filter(b -> route.facings().get(b) != route.facings().get(b - 1)).count();
            // the last two are cramped or behind the start, so they have to double back
            helper.assertTrue(turns <= 2 || offsets[i][0] < 5, "route " + i + " has " + turns + " turns");
            place(helper, player, planner, to, Direction.WEST);
            targets.add(to);
        }
        helper.succeedWhen(() -> {
            for (BlockPos to : targets) helper.assertContainerContains(to, Items.IRON_INGOT);
        });
    }

    /** Clicking anywhere on a machine uses its ports, and the order of the clicks doesn't matter if only one makes sense. */
    private static void plannerFindsPorts(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(-2, 1, 0, 8, 3, 4)) helper.setBlock(pos, Blocks.AIR);
        BlockPos minerPos = new BlockPos(0, 1, 1), controller = new BlockPos(6, 1, 1);
        helper.setBlock(minerPos, ModBlocks.MINER_MK1.get().defaultBlockState().setValue(MinerBlock.FACING, Direction.EAST));
        build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, controller, Direction.SOUTH, SmelterBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, planner);
        player.getInventory().add(new ItemStack(ModItems.CONVEYOR_MK1.get(), 10));
        place(helper, player, planner, controller.above(), Direction.UP); // machine first, then what feeds it
        place(helper, player, planner, minerPos, Direction.UP);
        for (int x = 1; x <= 4; x++) {
            BlockState belt = helper.getBlockState(new BlockPos(x, 1, 1));
            helper.assertTrue(belt.is(ModBlocks.CONVEYOR_MK1.get()) && belt.getValue(ConveyorBlock.FACING) == Direction.EAST, "no belt east at " + x);
        }
        helper.assertTrue(player.getInventory().countItem(ModItems.CONVEYOR_MK1.get()) == 6, "wrong number of belts used");
        helper.succeed();
    }

    private static void plannerModes(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.CREATIVE);

        // a wide dip: the default route follows the ground, the straight one stays level
        BlockPos from = new BlockPos(0, 20, 0), to = from.east(20);
        for (int x = 0; x <= 20; x++) helper.setBlock(new BlockPos(x, x < 3 || x > 17 ? 19 : 18, 0), Blocks.STONE);
        helper.setBlock(from, Blocks.CHEST);
        helper.setBlock(to, Blocks.CHEST);
        ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
        place(helper, player, planner, from, Direction.EAST);
        int level = helper.absolutePos(from).getY();
        helper.assertTrue(planned(helper, planner, RouteMode.DEFAULT, to).stream().anyMatch(p -> p.getY() < level), "default route floats");
        helper.assertTrue(planned(helper, planner, RouteMode.STRAIGHT, to).stream().allMatch(p -> p.getY() == level), "straight route dips");
        helper.assertTrue(planned(helper, planner, RouteMode.OTHER_CORNER, to).size() == 19, "other corner should not leave a straight line");

        // in the open the other corner is just as short, but shares little with the default route
        BlockPos aside = new BlockPos(12, 30, 9), start = new BlockPos(0, 30, 0);
        helper.setBlock(start, Blocks.CHEST);
        helper.setBlock(aside, Blocks.CHEST);
        ItemStack second = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
        place(helper, player, second, start, Direction.EAST);
        List<BlockPos> usual = planned(helper, second, RouteMode.DEFAULT, aside), other = planned(helper, second, RouteMode.OTHER_CORNER, aside);
        helper.assertTrue(usual.size() == other.size(), "other corner is longer");
        helper.assertTrue(other.stream().filter(usual::contains).count() <= 4, "other corner follows the default route");
        helper.succeed();
    }

    private static List<BlockPos> planned(GameTestHelper helper, ItemStack planner, RouteMode mode, BlockPos to) {
        ConveyorPlannerItem.setMode(planner, mode);
        return ConveyorPlannerItem.plan(helper.makeMockPlayer(GameType.CREATIVE), planner, helper.absolutePos(to), Direction.WEST).positions();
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
                new BlockPos(0, y, z), Direction.SOUTH, SmelterBlockEntity.class);
        belt(helper, new BlockPos(2, y, z), Direction.EAST);
        ConstructorBlockEntity constructor = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC,
                new BlockPos(4, y, z), Direction.SOUTH, ConstructorBlockEntity.class);
        constructor.selectRecipe(IRON_PLATE_RECIPE);
        belt(helper, new BlockPos(6, y, z), Direction.EAST);
        helper.setBlock(new BlockPos(7, y, z), ModBlocks.SPLITTER.get().defaultBlockState()
                .setValue(BeltJunctionBlock.FACING, Direction.EAST));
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
        // Takes 6 ingots, so the splitter has a plate for each chest.
        helper.succeedWhen(() -> {
            helper.assertContainerContains(chestA, ModItems.IRON_PLATE.get());
            helper.assertContainerContains(chestB, ModItems.IRON_PLATE.get());
        });
    }

    /** Saves a line with all kinds of blocks around it and builds it in all four directions, each copy above the last. They must all run. */
    private static void blueprintsBuildCopies(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(-9, 0, -9, 9, 40, 9)) helper.setBlock(pos, Blocks.AIR);
        BlockPos min = new BlockPos(-3, 0, -3), in = new BlockPos(-3, 1, 0), out = new BlockPos(3, 1, 1), sign = new BlockPos(1, 1, 3), valve = new BlockPos(2, 1, 3);
        BlockPos poleAt = new BlockPos(0, 1, 2), machineAt = new BlockPos(0, 1, 0);
        for (BlockPos pos : BlockPos.betweenClosed(-3, 0, -3, 4, 0, 3)) helper.setBlock(pos, Blocks.SMOOTH_STONE);
        helper.setBlock(in, Blocks.CHEST);
        helper.getBlockEntity(in, ChestBlockEntity.class).setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        helper.setBlock(in.east(), ModBlocks.CONVEYOR_MK1.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST).setValue(ConveyorBlock.IMPORTING, true));
        ConstructorBlockEntity constructor = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.STEEL, machineAt, Direction.SOUTH, ConstructorBlockEntity.class);
        constructor.selectRecipe(IRON_PLATE_RECIPE);
        constructor.clock().shards.setItem(0, new ItemStack(ModItems.POWER_SHARD.get(), 2));
        belt(helper, new BlockPos(2, 1, 0), Direction.EAST);
        helper.setBlock(new BlockPos(3, 1, 0), ModBlocks.FILTER_SPLITTER.get().defaultBlockState().setValue(BeltJunctionBlock.FACING, Direction.EAST));
        helper.getBlockEntity(new BlockPos(3, 1, 0), FilterSplitterBlockEntity.class).filters.setItem(1, new ItemStack(ModItems.IRON_PLATE.get()));
        helper.setBlock(out, Blocks.CHEST);
        helper.setBlock(poleAt, ModBlocks.POWER_POLE.get());
        helper.setBlock(new BlockPos(-3, 1, 3), Blocks.WATER_CAULDRON);
        helper.setBlock(new BlockPos(-2, 1, 3), Blocks.OAK_DOOR);
        helper.setBlock(new BlockPos(-2, 2, 3), Blocks.OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        helper.setBlock(new BlockPos(-1, 1, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(-1, 1, 2), Blocks.WALL_TORCH); // hangs on the stone behind it
        helper.setBlock(sign, Blocks.OAK_SIGN);
        var front = SignTextSlot.FRONT;
        var signBE = helper.getBlockEntity(sign, SignBlockEntity.class);
        signBE.setText(signBE.getText(front).asMutable().setLine(0, Component.literal("Plates")).asImmutable(), front);
        helper.setBlock(valve, ModBlocks.VALVE.get().defaultBlockState().setValue(InlinePipeBlock.FACING, Direction.EAST));
        helper.getBlockEntity(valve, ValveBlockEntity.class).setLimit(7);
        pipe(helper, new BlockPos(3, 1, 3), ModBlocks.PIPE.get(), null);
        pipe(helper, new BlockPos(4, 1, 3), ModBlocks.PIPE.get(), null);
        helper.setBlock(new BlockPos(3, 1, 3), helper.getBlockState(new BlockPos(3, 1, 3)).setValue(BlockStateProperties.EAST, false)); // kept apart
        helper.setBlock(new BlockPos(1, 1, -3), Blocks.COMPOSTER.defaultBlockState().setValue(BlockStateProperties.LEVEL_COMPOSTER, 5));
        helper.setBlock(new BlockPos(2, 1, -3), Blocks.POTTED_POPPY);
        helper.setBlock(new BlockPos(3, 1, -3), Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 3));
        helper.setBlock(new BlockPos(4, 1, -3), Blocks.OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, SlabType.DOUBLE));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get()));
        wire(helper, player, poleAt, machineAt);
        ItemStack stack = new ItemStack(ModItems.BLUEPRINT.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        wire(helper, player, min, new BlockPos(4, 0, 3), poleAt); // marks the floor, and the whole pole with one click
        BlueprintItem.act(player, BlueprintItem.Action.SAVE, "Plates");
        Blueprint blueprint = BlueprintItem.saved(stack);
        helper.assertTrue(blueprint != null && blueprint.size().equals(new Vec3i(8, 4, 7)), "not saved: " + (blueprint == null ? null : blueprint.size()));
        helper.assertTrue(stack.getHoverName().getString().equals("Plates"), "no name");
        var parts = blueprint.parts();
        for (var part : Map.of(Items.SMOOTH_STONE, 56, Items.OAK_DOOR, 1, Items.CANDLE, 3, Items.OAK_SLAB, 2, Items.FLOWER_POT, 1, Items.POPPY, 1, Items.CHEST, 2,
                ModItems.POWER_POLE.get(), 1, ModItems.POWER_WIRE.get(), 1).entrySet()) {
            helper.assertTrue(part.getValue().equals(parts.get(part.getKey())), part + " expected, got " + parts.get(part.getKey()));
        }
        helper.assertTrue(!parts.containsKey(ModItems.POWER_SHARD.get()) && !parts.containsKey(Items.COBBLESTONE), "contents cost something");
        // it survives being saved with the world
        var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        helper.assertTrue(Blueprint.CODEC.parse(ops, Blueprint.CODEC.encodeStart(ops, blueprint).getOrThrow()).getOrThrow().equals(blueprint), "changed by saving");
        // and being pasted as text into a blank one, which takes nothing that could not have been saved
        ItemStack pasted = new ItemStack(ModItems.BLUEPRINT.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, pasted);
        BlueprintItem.act(player, BlueprintItem.Action.PASTE, blueprint.toText("Plates"));
        helper.assertTrue(blueprint.equals(BlueprintItem.saved(pasted)) && pasted.getHoverName().getString().equals("Plates"), "not pasted");
        helper.assertTrue(Blueprint.fromText(blueprint.toText(""), 7) == null && Blueprint.fromText("SFactory blueprint xyz", 32) == null, "pasted what it should not");
        for (BlockState free : List.of(Blocks.OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), Blocks.COMMAND_BLOCK.defaultBlockState())) {
            Blueprint crafted = new Blueprint(new Vec3i(1, 1, 1), Direction.NORTH, List.of(free), IntList.of(0, 0), Map.of(), IntList.of());
            helper.assertTrue(Blueprint.fromText(crafted.toText(""), 32) == null, "pasted " + free);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);

        List<BlockPos> chests = new ArrayList<>();
        Level level = helper.getLevel();
        int height = 8;
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos below = new BlockPos(0, height - 1, 0).relative(facing, 3);
            height += 8;
            helper.setBlock(below, Blocks.STONE);
            PlacementRotation.choose(player, facing);
            Blueprint.Placement at = blueprint.placement(helper.absolutePos(below.above()), facing);

            parts.forEach((item, count) -> player.getInventory().add(new ItemStack(item, count - (item == Items.CANDLE ? 1 : 0))));
            wire(helper, player, below);
            helper.assertBlockPresent(Blocks.AIR, below.above());
            assertHas(helper, player, Items.SMOOTH_STONE, 56);
            player.getInventory().add(new ItemStack(Items.CANDLE));
            wire(helper, player, below);
            parts.keySet().forEach(item -> assertHas(helper, player, item, 0));

            blueprint.forEachBlock(at, (pos, state) -> helper.assertTrue(Blueprint.clean(level.getBlockState(pos)).equals(Blueprint.clean(state)),
                    facing + ": " + state + " became " + level.getBlockState(pos)));
            Function<BlockPos, BlockPos> copyOf = pos -> pos.subtract(min).rotate(at.rotation()).offset(at.origin());
            helper.assertTrue(((ChestBlockEntity) level.getBlockEntity(copyOf.apply(in))).isEmpty(), "copied what was in a chest");
            helper.assertTrue(((ValveBlockEntity) level.getBlockEntity(copyOf.apply(valve))).flowPerMinute() == 7, "valve lost its limit");
            helper.assertTrue(((SignBlockEntity) level.getBlockEntity(copyOf.apply(sign))).getText(front).getMessages(false).getFirst().getString().equals("Plates"), "sign is empty");
            PowerPoleBlockEntity pole = (PowerPoleBlockEntity) level.getBlockEntity(copyOf.apply(poleAt));
            ConstructorBlockEntity machine = (ConstructorBlockEntity) level.getBlockEntity(copyOf.apply(machineAt));
            helper.assertTrue(pole.connections.size() == 1 && machine.tier == MachineTier.STEEL && machine.clock().shards.isEmpty(), "wrong machine");
            ((ChestBlockEntity) level.getBlockEntity(copyOf.apply(in))).setItem(0, new ItemStack(Items.IRON_INGOT, 12));
            helper.onEachTick(() -> pole.energyCap.set(20_000));
            chests.add(helper.relativePos(copyOf.apply(out)));
        }
        helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(9, 40, 9)).isEmpty(), "something fell off");
        helper.succeedWhen(() -> chests.forEach(chest -> helper.assertContainerContains(chest, ModItems.IRON_PLATE.get())));
    }

    /** A line and everything with a left and a right side is built mirrored, once for each axis, and still runs. */
    private static void blueprintsMirrorLines(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(-5, 0, -5, 5, 24, 5)) helper.setBlock(pos, Blocks.AIR);
        BlockPos in = new BlockPos(-3, 1, 0), machineAt = new BlockPos(0, 1, 0), splitter = new BlockPos(3, 1, 0), out = new BlockPos(3, 1, 2), bundle = new BlockPos(-3, 1, 2), stairs = new BlockPos(-1, 1, 3), power = new BlockPos(0, 1, 2);
        for (BlockPos pos : BlockPos.betweenClosed(-3, 0, -1, 4, 0, 3)) helper.setBlock(pos, Blocks.SMOOTH_STONE);
        helper.setBlock(in, Blocks.CHEST);
        helper.setBlock(in.east(), ModBlocks.CONVEYOR_MK1.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST).setValue(ConveyorBlock.IMPORTING, true));
        build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.STEEL, machineAt, Direction.SOUTH, ConstructorBlockEntity.class).selectRecipe(IRON_PLATE_RECIPE);
        belt(helper, new BlockPos(2, 1, 0), Direction.EAST);
        helper.setBlock(splitter, ModBlocks.FILTER_SPLITTER.get().defaultBlockState().setValue(BeltJunctionBlock.FACING, Direction.EAST));
        helper.getBlockEntity(splitter, FilterSplitterBlockEntity.class).filters.setItem(1, new ItemStack(ModItems.IRON_PLATE.get()));
        belt(helper, splitter.south(), Direction.EAST);
        belt(helper, splitter.south().east(), Direction.SOUTH);
        belt(helper, out.east(), Direction.WEST);
        helper.setBlock(out, Blocks.CHEST);
        helper.setBlock(power, ModBlocks.POWER_POLE.get());
        helper.setBlock(bundle, BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(SFactory.MODID, "pipe_bundle_corner")).defaultBlockState().setValue(BundleCornerBlock.TURN, BundleCornerBlock.Turn.SIDE));
        helper.setBlock(stairs, Blocks.OAK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST)); // makes an inner corner with the next
        helper.setBlock(stairs.west(), Blocks.OAK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        helper.setBlock(stairs, helper.getBlockState(stairs).setValue(BlockStateProperties.STAIRS_SHAPE, StairsShape.INNER_RIGHT));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get()));
        wire(helper, player, power, machineAt);

        BlockPos min = new BlockPos(-3, 0, -1), max = new BlockPos(4, 3, 3);
        Level level = helper.getLevel();
        List<BlockPos> chests = new ArrayList<>();
        for (Direction front : List.of(Direction.NORTH, Direction.EAST)) {
            Blueprint blueprint = Blueprint.scan(level, BoundingBox.fromCorners(helper.absolutePos(min), helper.absolutePos(max)), front).blueprint(), mirrored = blueprint.mirrored();
            Blueprint back = mirrored.mirrored();
            helper.assertTrue(back.blocks().equals(blueprint.blocks()) && back.wires().equals(blueprint.wires()) && back.settings().equals(blueprint.settings())
                    && !mirrored.blocks().equals(blueprint.blocks()) && mirrored.parts().equals(blueprint.parts()), "mirrored twice is not the same");
            int up = front == Direction.NORTH ? 8 : 16;
            Blueprint.Placement at = new Blueprint.Placement(helper.absolutePos(min.above(up)), Rotation.NONE);
            mirrored.build(level, at, true);
            mirrored.forEachBlock(at, (pos, state) -> helper.assertTrue(Blueprint.clean(level.getBlockState(pos)).equals(Blueprint.clean(state)),
                    front + ": " + state + " became " + level.getBlockState(pos)));
            Function<BlockPos, BlockPos> copyOf = pos -> front == Direction.NORTH ? new BlockPos(min.getX() + max.getX() - pos.getX(), pos.getY() + up, pos.getZ())
                    : new BlockPos(pos.getX(), pos.getY() + up, min.getZ() + max.getZ() - pos.getZ());
            BlockState bend = helper.getBlockState(copyOf.apply(bundle)); // it went out to the north and the east
            Set<Direction> sides = Set.of(bend.getValue(BundleCornerBlock.FACING), bend.getValue(BundleCornerBlock.FACING).getClockWise());
            helper.assertTrue(sides.equals(front == Direction.NORTH ? Set.of(Direction.NORTH, Direction.WEST) : Set.of(Direction.SOUTH, Direction.EAST)), "bundle goes out to " + sides);
            PowerPoleBlockEntity pole = helper.getBlockEntity(copyOf.apply(power), PowerPoleBlockEntity.class);
            helper.assertTrue(pole.connections.size() == 1, "not wired");
            helper.getBlockEntity(copyOf.apply(in), ChestBlockEntity.class).setItem(0, new ItemStack(Items.IRON_INGOT, 12));
            helper.onEachTick(() -> pole.energyCap.set(20_000));
            chests.add(copyOf.apply(out));
        }
        helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(6, 26, 6)).isEmpty(), "something fell off");
        helper.succeedWhen(() -> chests.forEach(chest -> helper.assertContainerContains(chest, ModItems.IRON_PLATE.get())));
    }

    /** Every machine has its ports and its shape on the other side. */
    private static void blueprintsMirrorMachines(GameTestHelper helper) {
        Level level = helper.getLevel();
        for (MultiblockTemplate template : MultiblockTemplates.ALL) {
            for (Direction facing : List.of(Direction.NORTH, Direction.EAST)) {
                boolean large = template == MultiblockTemplates.LAUNCH_PAD;
                int reach = large ? 3 : 1, apart = 2 * reach + 2;
                BlockPos min = new BlockPos(-reach, 1, -reach), max = new BlockPos(reach, large ? 12 : 3, reach);
                for (BlockPos pos : BlockPos.betweenClosed(min.offset(-1, 0, -1), max.offset(apart + 1, 1, 1))) helper.setBlock(pos, Blocks.AIR);
                AbstractMultiblockControllerBlock block = BuildGunItem.machineBlock(template);
                build(helper, block, block.hasOneTier() ? block.getMinTier() : MachineTier.ALUMINUM, new BlockPos(0, large ? 1 : 2, 0), facing, MultiblockBE.class);
                Blueprint.scan(level, BoundingBox.fromCorners(helper.absolutePos(min), helper.absolutePos(max)), Direction.NORTH).blueprint().mirrored()
                        .build(level, new Blueprint.Placement(helper.absolutePos(min.east(apart)), Rotation.NONE), true);
                for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
                    BlockPos other = new BlockPos(apart - pos.getX(), pos.getY(), pos.getZ());
                    BlockState was = helper.getBlockState(pos), is = helper.getBlockState(other);
                    helper.assertTrue(is.is(was.getBlock()) && is.getOptionalValue(MachineFrameBlock.PORT_TYPE).equals(was.getOptionalValue(MachineFrameBlock.PORT_TYPE)),
                            template.name() + " facing " + facing + ": " + was + " at " + pos.toShortString() + " became " + is);
                    VoxelShape before = was.getCollisionShape(level, helper.absolutePos(pos)), after = is.getCollisionShape(level, helper.absolutePos(other));
                    helper.assertTrue(before.isEmpty() == after.isEmpty() && (before.isEmpty() || Math.abs(before.min(Direction.Axis.X) - 1 + after.max(Direction.Axis.X)) < 0.01),
                            template.name() + " facing " + facing + ": other shape at " + pos.toShortString());
                }
            }
        }
        helper.succeed();
    }

    /** It takes in saved Blueprints only, builds and mirrors the chosen one, and gives them back. */
    private static void blueprintCacheBuilds(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(-3, 1, -3, 3, 5, 3)) helper.setBlock(pos, Blocks.AIR);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack cache = new ItemStack(ModItems.BLUEPRINT_CACHE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, cache);
        BlockPos at = new BlockPos(0, 1, 0);
        List<Blueprint> saved = new ArrayList<>();
        for (Block block : List.of(Blocks.STONE, Blocks.OAK_PLANKS)) {
            helper.setBlock(at, block);
            helper.setBlock(at.east(), Blocks.GLASS);
            saved.add(Blueprint.scan(helper.getLevel(), BoundingBox.fromCorners(helper.absolutePos(at), helper.absolutePos(at.east())), Direction.NORTH).blueprint());
            ItemStack sheet = new ItemStack(ModItems.BLUEPRINT.get());
            sheet.set(ModDataComponents.BLUEPRINT.get(), saved.getLast());
            player.getInventory().add(sheet);
        }
        helper.setBlock(at, Blocks.AIR);
        helper.setBlock(at.east(), Blocks.AIR);
        player.getInventory().add(new ItemStack(ModItems.BLUEPRINT.get())); // blank
        helper.assertTrue(BlueprintItem.saved(cache) == null, "not empty");
        BlueprintItem.act(player, BlueprintItem.Action.STORE, "0");
        assertHas(helper, player, ModItems.BLUEPRINT.get(), 1);
        helper.assertTrue(BlueprintCacheItem.contents(cache).size() == 2 && saved.getFirst().equals(BlueprintItem.saved(cache)), "not stored");
        for (String wrong : List.of("2", "-1", "x", "99999999999")) BlueprintItem.act(player, BlueprintItem.Action.TAKE, wrong);
        BlueprintItem.act(player, BlueprintItem.Action.CHOOSE, "1");
        helper.assertTrue(saved.getLast().equals(BlueprintItem.saved(cache)), "not chosen");
        BlueprintItem.act(player, BlueprintItem.Action.MIRROR, "");
        helper.assertTrue(saved.getLast().mirrored().equals(BlueprintItem.saved(cache)), "not mirrored");

        player.getInventory().add(new ItemStack(Items.OAK_PLANKS));
        player.getInventory().add(new ItemStack(Items.GLASS));
        helper.setBlock(at.below(), Blocks.STONE);
        PlacementRotation.choose(player, Direction.NORTH);
        BlockPos floor = helper.absolutePos(at.below());
        ModItems.BLUEPRINT_CACHE.get().onItemUseFirst(cache, new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, cache, new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
        helper.assertBlockPresent(Blocks.OAK_PLANKS, at);
        helper.assertBlockPresent(Blocks.GLASS, at.west());
        assertHas(helper, player, Items.OAK_PLANKS, 0);

        BlueprintItem.act(player, BlueprintItem.Action.TAKE, "0");
        BlueprintItem.act(player, BlueprintItem.Action.TAKE, "0");
        assertHas(helper, player, ModItems.BLUEPRINT.get(), 3);
        helper.assertTrue(BlueprintCacheItem.contents(cache).isEmpty() && BlueprintItem.saved(cache) == null, "not taken out");
        helper.succeed();
    }

    /** Twice the items and fluids from the same ingredients for 4 times the power, and it comes back when the machine is broken. */
    private static void amplifierDoubles(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0), oil = new BlockPos(5, 2, 0);
        ConstructorBlockEntity constructor = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC, pos, ConstructorBlockEntity.class);
        constructor.selectRecipe(IRON_PLATE_RECIPE);
        RefineryBlockEntity refinery = build(helper, ModBlocks.REFINERY.get(), MachineTier.STEEL, oil, RefineryBlockEntity.class);
        refinery.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, "refine_fuel"));
        int plates = constructor.making().resultStack().getCount(), resin = refinery.making().resultStack().getCount(), fuel = refinery.making().fluidOut().getAmount(), used = refinery.making().fluidIn().getAmount();
        int power = constructor.mostPower();

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(0, new ItemStack(ModItems.UMBRITE_AMPLIFIER.get(), 3));
        AbstractContainerMenu menu = constructor.createMenu(1, player.getInventory(), player);
        menu.quickMoveStack(player, 2 + 27); // first slot of the hotbar
        assertHas(helper, player, ModItems.UMBRITE_AMPLIFIER.get(), 2);
        menu.quickMoveStack(player, 2 + 27);
        assertHas(helper, player, ModItems.UMBRITE_AMPLIFIER.get(), 2);
        helper.assertTrue(constructor.clock().amplifiers() == 1 && constructor.making().resultStack().getCount() == 2 * plates, "not amplified");
        helper.assertTrue(Math.abs(constructor.mostPower() - 4 * power) <= 4, "takes " + constructor.mostPower() + " instead of 4 times " + power);
        refinery.clock().shards.setItem(1, new ItemStack(ModItems.UMBRITE_AMPLIFIER.get(), 2));
        BlockCutterBlockEntity cutter = new BlockCutterBlockEntity(helper.absolutePos(pos), ModBlocks.BLOCK_CUTTER.get().defaultBlockState());
        helper.assertTrue(cutter.clock().shards.getContainerSize() == 1, "a Block Cutter can be amplified");

        CompoundTag saved = constructor.saveWithoutMetadata(helper.getLevel().registryAccess());
        constructor.clock().shards.clearContent();
        constructor.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        helper.assertTrue(constructor.clock().amplifiers() == 1, "lost when saved");

        ItemStack iron = constructor.making().ingredientIcon(0);
        constructor.inventory.setItem(0, iron.copy());
        refinery.tank(false).set(0, FluidResource.of(refinery.making().fluidIn()), used);
        helper.onEachTick(() -> {
            constructor.energyCap.set(100_000);
            refinery.energyCap.set(100_000);
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(constructor.inventory.getItem(1).getCount() == 2 * plates && constructor.inventory.getItem(0).isEmpty(), "made " + constructor.inventory.getItem(1));
            helper.assertTrue(refinery.inventory.getItem(1).getCount() == 2 * resin && refinery.tank(true).getAmountAsInt(0) == 2 * fuel && refinery.tank(false).getAmountAsInt(0) == 0,
                    "refined " + refinery.inventory.getItem(1) + " and " + refinery.tank(true).getAmountAsInt(0));
            helper.setBlock(pos, Blocks.AIR);
            helper.assertItemEntityPresent(ModItems.UMBRITE_AMPLIFIER.get(), pos, 3);
        });
    }

    /** One of a Manufacturer's four amplifiers makes one more computer in four crafts, also when it is saved in between, but not of another item. */
    private static void amplifiersAddUp(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        ManufacturerBlockEntity machine = build(helper, ModBlocks.MANUFACTURER.get(), MachineTier.ALUMINUM, pos, ManufacturerBlockEntity.class);
        Identifier computer = Identifier.fromNamespaceAndPath(SFactory.MODID, "manufacture_computer"), motor = Identifier.fromNamespaceAndPath(SFactory.MODID, "manufacture_turbo_motor");
        machine.selectRecipe(computer);
        int power = machine.mostPower();
        machine.clock().shards.setItem(0, new ItemStack(ModItems.POWER_SHARD.get(), 2));
        machine.clock().shards.setItem(1, new ItemStack(ModItems.UMBRITE_AMPLIFIER.get()));
        helper.assertTrue(Math.abs(machine.mostPower() - power * 25 / 16) <= 1, "takes " + machine.mostPower() + " instead of 25/16 of " + power);
        helper.assertTrue(machine.making().resultStack().getCount() == 1 && machine.making().resultCount() == 1.25, "shows " + machine.making().resultCount());
        machine.clock().set(20_000);
        fill(machine, 3);
        helper.onEachTick(() -> machine.energyCap.set(1_000_000));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(machine.inventory.getItem(3).getCount() == 3 && machine.inventory.getItem(0).isEmpty(), "made " + machine.inventory.getItem(3)))
                .thenExecute(() -> {
                    CompoundTag saved = machine.saveWithoutMetadata(helper.getLevel().registryAccess());
                    machine.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
                    machine.inventory.setItem(3, ItemStack.EMPTY);
                    machine.selectRecipe(motor);
                    fill(machine, 1);
                })
                .thenWaitUntil(() -> helper.assertTrue(machine.inventory.getItem(3).is(ModItems.TURBO_MOTOR.get()), "no motor"))
                .thenExecute(() -> helper.assertTrue(machine.inventory.getItem(3).getCount() == 1, "computers became a motor"))
                .thenSucceed();
    }

    /** Worlds from when a machine took one amplifier keep it. */
    private static void oldAmplifierStays(GameTestHelper helper) {
        ManufacturerBlockEntity machine = build(helper, ModBlocks.MANUFACTURER.get(), MachineTier.ALUMINUM, new BlockPos(0, 1, 0), ManufacturerBlockEntity.class);
        CompoundTag saved = machine.saveWithoutMetadata(helper.getLevel().registryAccess());
        saved.putBoolean("amplifier", true);
        machine.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        helper.assertTrue(machine.clock().amplifiers() == 1, "the amplifier is gone");
        helper.succeed();
    }

    private static void fill(ManufacturerBlockEntity machine, int crafts) {
        for (int i = 0; i < 3; i++) {
            ItemStack needed = machine.making().ingredientIcon(i);
            machine.inventory.setItem(i, needed.copyWithCount(crafts * needed.getCount()));
        }
    }

    /** A ride goes around a corner to the last pole. Without power there is none, and when it stops, the ride ends at the next pole. */
    private static void ziplineFollowsPower(GameTestHelper helper) {
        tickEntities(helper);
        BlockPos[] at = {new BlockPos(0, 1, 0), new BlockPos(7, 1, 0), new BlockPos(7, 1, 7)};
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 5, 8)) helper.setBlock(pos, Blocks.AIR);
        for (BlockPos pos : at) helper.setBlock(pos, ModBlocks.POWER_POLE.get());
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 16));
        wire(helper, player, at[0], at[1], at[1], at[2]);
        PowerPoleBlockEntity pole = helper.getBlockEntity(at[0], PowerPoleBlockEntity.class);
        boolean[] on = {false};
        helper.onEachTick(() -> {
            if (!on[0]) return;
            pole.energyCap.set(100);
            pole.energyCap.set(0); // as if a machine took it
        });
        Runnable hook = () -> {
            player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 0.5)), -90, -20); // to the east, and up at the wire
            new ItemStack(ModItems.ZIPLINE.get()).use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        };
        helper.startSequence().thenIdle(5)
                .thenExecute(() -> {
                    hook.run();
                    helper.assertFalse(player.isPassenger(), "rides a line without power");
                    on[0] = true;
                })
                .thenIdle(5)
                .thenExecute(() -> {
                    hook.run();
                    helper.assertTrue(player.getVehicle() instanceof ZiplineRide, "does not ride");
                })
                .thenWaitUntil(() -> helper.assertFalse(player.isPassenger(), "still rides"))
                .thenExecute(() -> {
                    double left = helper.relativeVec(player.position()).distanceTo(new Vec3(7.5, 2, 7.5));
                    helper.assertTrue(left < 2, "ended " + left + " blocks from the last pole, at " + helper.relativeVec(player.position()));
                    hook.run();
                    on[0] = false;
                })
                .thenIdle(3)
                .thenExecute(() -> helper.assertTrue(player.isPassenger(), "the power was there a moment ago"))
                .thenWaitUntil(() -> helper.assertFalse(player.isPassenger(), "still rides"))
                .thenSucceed();
    }

    /** High up, where no other test is in the way. A wall on the way ends the flight, and the player falls slowly. */
    private static void launcherThrowsToCatcher(GameTestHelper helper) {
        BlockPos from = new BlockPos(0, 40, 0), to = new BlockPos(20, 44, 1), wall = new BlockPos(8, 40, 0);
        for (int x = 0; x <= 32; x += 8) for (int z = 0; z <= 2; z++) { // it can cross into the next chunk to the side as well
            BlockPos at = helper.absolutePos(new BlockPos(x, 0, z));
            helper.getLevel().setChunkForced(at.getX() >> 4, at.getZ() >> 4, true);
        }
        helper.setBlock(from, ModBlocks.LAUNCHER.get().defaultBlockState().setValue(LauncherBlock.FACING, Direction.EAST));
        LauncherBlockEntity launcher = helper.getBlockEntity(from, LauncherBlockEntity.class);
        launcher.aim(1, 0);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        launcher.energyCap.set(launcher.energyCap.getCapacityAsInt());
        helper.assertFalse(launcher.launch(player), "throws without a Catcher");
        helper.setBlock(to, ModBlocks.CATCHER.get());
        int before = launcher.energyCap.getAmountAsInt();
        helper.assertTrue(launcher.launch(player) && before - launcher.energyCap.getAmountAsInt() == launcher.cost(), "does not throw");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertFalse(player.isPassenger(), "still flies at " + helper.relativeVec(player.position())))
                .thenExecute(() -> {
                    Vec3 end = helper.relativeVec(player.position());
                    helper.assertTrue(end.distanceTo(new Vec3(20.5, 44.5, 1.5)) < 0.1, "landed at " + end);
                    helper.assertFalse(player.hasEffect(MobEffects.SLOW_FALLING), "still falls slowly");
                    for (int y = 0; y < 20; y++) helper.setBlock(wall.above(y), Blocks.STONE);
                    helper.assertTrue(launcher.launch(player), "does not throw again");
                })
                .thenWaitUntil(() -> helper.assertFalse(player.isPassenger(), "still flies at " + helper.relativeVec(player.position())))
                .thenExecute(() -> {
                    helper.assertTrue(helper.relativeVec(player.position()).x < 8 && player.hasEffect(MobEffects.SLOW_FALLING), "went through the wall, to " + helper.relativeVec(player.position()) + " with " + player.getActiveEffects());
                    for (int y = 0; y < 20; y++) helper.setBlock(wall.above(y), Blocks.AIR);
                    helper.setBlock(to, Blocks.AIR);
                    helper.assertFalse(launcher.launch(player), "aims at a Catcher that is gone");
                    launcher.setNeedsCatcher(false);
                    player.removeEffect(MobEffects.SLOW_FALLING);
                    helper.assertTrue(launcher.launch(player), "still needs a Catcher");
                })
                .thenWaitUntil(() -> helper.assertFalse(player.isPassenger(), "still flies at " + helper.relativeVec(player.position())))
                .thenExecute(() -> {
                    helper.assertTrue(helper.relativeVec(player.position()).x > 8 && !player.hasEffect(MobEffects.SLOW_FALLING), "slowed down, at " + helper.relativeVec(player.position()));
                    helper.assertTrue(player.fallDistance > 20 && player.getDeltaMovement().y < -1 && player.getDeltaMovement().x > 1, "lands too softly: fell " + player.fallDistance + ", moves " + player.getDeltaMovement());
                    CompoundTag saved = launcher.saveWithFullMetadata(helper.getLevel().registryAccess());
                    helper.setBlock(from, ModBlocks.LAUNCHER_MK2.get());
                    LauncherBlockEntity second = helper.getBlockEntity(from, LauncherBlockEntity.class);
                    helper.assertTrue(second.problem().startsWith("Needs a Catcher"), "a Mk.2 throws without a Catcher");
                    second.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
                    helper.assertFalse(second.needsCatcher(), "forgets what it was set to");
                })
                .thenSucceed();
    }

    private static void launcherAimsInRange(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, ModBlocks.LAUNCHER.get().defaultBlockState().setValue(LauncherBlock.FACING, Direction.EAST));
        LauncherBlockEntity launcher = helper.getBlockEntity(pos, LauncherBlockEntity.class);
        launcher.aim(30, 40);
        helper.assertTrue(launcher.aimed().equals(helper.absolutePos(pos).east(50)), "a Mk.1 aims at " + launcher.aimed());
        launcher.aim(0, 5000);
        helper.assertTrue(launcher.distance() == 256, "a Mk.1 throws " + launcher.distance());
        ItemStack second = new ItemStack(ModItems.LAUNCHER_MK2.get());
        helper.assertTrue(MarkUpgrade.tryUpgrade(helper.makeMockPlayer(GameType.SURVIVAL), second, helper.getLevel(), helper.absolutePos(pos)), "not upgraded");
        launcher = helper.getBlockEntity(pos, LauncherBlockEntity.class);
        launcher.aim(-300, 400);
        helper.assertTrue(launcher.aimed().equals(helper.absolutePos(pos).offset(-300, 0, 400)), "a Mk.2 aims at " + launcher.aimed());
        launcher.aim(-3000, 4000);
        helper.assertTrue(launcher.distance() == 1024, "a Mk.2 throws " + launcher.distance());
        launcher.aim(1, 0);
        helper.assertTrue(launcher.distance() == 102, "the least is " + launcher.distance());
        helper.succeed();
    }

    /** A Mk.2 put on a Mk.1 pumps four times as much. */
    private static void bigWaterExtractor(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 4);
        for (BlockPos p : BlockPos.betweenClosed(3, 1, 3, 5, 1, 5)) helper.setBlock(p, Blocks.WATER);
        helper.setBlock(pos, ModBlocks.FLUID_EXTRACTOR.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack big = new ItemStack(ModItems.FLUID_EXTRACTOR_MK2.get());
        helper.assertTrue(MarkUpgrade.tryUpgrade(player, big, helper.getLevel(), helper.absolutePos(pos)) && big.isEmpty(), "not upgraded");
        FluidExtractorBlockEntity pump = helper.getBlockEntity(pos, FluidExtractorBlockEntity.class);
        helper.onEachTick(() -> pump.energyCap.set(100_000));
        helper.succeedWhen(() -> helper.assertTrue(pump.flows().getFirst().perMinute() == 480_000 && pump.fluidCap.getAmountAsInt(0) == FluidExtractorBlockEntity.MAX_FLUID, "pumps " + pump.flows().getFirst().perMinute()));
    }

    /** The ruin has a full altar that the scanner finds until its relic is taken, and wrecks have relics only in the End. */
    private static void altarsGiveRelics(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var ruin = level.getServer().getStructureTemplateManager().get(Identifier.fromNamespaceAndPath(SFactory.MODID, "relic_ruin")).orElseThrow();
        BlockPos corner = helper.absolutePos(new BlockPos(0, 1, 0)), end = corner.offset(ruin.getSize());
        ruin.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS);
        List<BlockPos> altars = BlockPos.betweenClosedStream(corner, end).filter(p -> level.getBlockState(p).is(ModBlocks.RELIC_ALTAR.get())).map(BlockPos::immutable).toList();
        helper.assertTrue(altars.size() == 1, altars.size() + " altars");
        var hogs = level.getEntitiesOfClass(com.kingcast25.sfactory.entity.Hog.class, AABB.encapsulatingFullBlocks(corner, end));
        helper.assertTrue(hogs.size() == 3 && hogs.stream().allMatch(hog -> hog.isPersistenceRequired() && level.noCollision(hog)), hogs.size() + " guards, or one is stuck");
        hogs.forEach(hog -> hog.discard());

        ServerPlayer player = builder(helper);
        player.snapTo(Vec3.atBottomCenterOf(corner));
        ItemStack scanner = new ItemStack(ModItems.NODE_SCANNER_MK2.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, scanner);
        player.setShiftKeyDown(true);
        for (int i = 0; i < 11; i++) scanner.getItem().use(level, player, InteractionHand.MAIN_HAND); // the altar is the last it looks for
        player.setShiftKeyDown(false);
        scanner.getItem().use(level, player, InteractionHand.MAIN_HAND);

        var loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("sfactory", "chests/crash_site")));
        for (var key : List.of(Level.OVERWORLD, Level.NETHER, Level.END)) {
            boolean relic = loot.getRandomItems(new LootParams.Builder(level.getServer().getLevel(key)).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST))
                    .stream().anyMatch(stack -> stack.is(ModItems.ANCIENT_RELIC.get()));
            helper.assertTrue(relic == (key == Level.END), "wrong loot in " + key);
        }
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(altars.getFirst().equals(NodeScannerItem.target(scanner)), "found " + NodeScannerItem.target(scanner))).thenExecute(() -> {
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(altars.getFirst()), Direction.UP, altars.getFirst(), false);
            for (int i = 0; i < 2; i++) level.getBlockState(altars.getFirst()).useWithoutItem(level, player, hit);
            assertHas(helper, player, ModItems.ANCIENT_RELIC.get(), 1);
            helper.assertTrue(Block.getDrops(level.getBlockState(altars.getFirst()), level, altars.getFirst(), null).isEmpty(), "an empty altar drops a relic");
            scanner.getItem().use(level, player, InteractionHand.MAIN_HAND);
        }).thenWaitUntil(() -> helper.assertTrue(NodeScannerItem.target(scanner) == null, "finds an empty altar")).thenExecute(() -> {
            for (BlockPos p : BlockPos.betweenClosed(corner, end)) level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
        }).thenSucceed();
    }

    /** Other mods see all of the storage through it, nothing is kept or lost if they change their mind, and tools don't count it twice. */
    private static void interfaceOpensStorage(GameTestHelper helper) {
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        BlockPos pos = new BlockPos(1, 1, 1);
        placeAs(helper, helper.getLevel(), helper.absolutePos(pos), ModBlocks.DIMENSIONAL_INTERFACE.get(), Direction.NORTH, player);
        DimensionalInterfaceBlockEntity block = helper.getBlockEntity(pos, DimensionalInterfaceBlockEntity.class);
        DimensionalStorage.Store store = DimensionalStorage.of(player);
        ItemResource screw = ItemResource.of(ModItems.SCREW.get()), plate = ItemResource.of(ModItems.IRON_PLATE.get());
        store.insert(screw, 40);
        var items = helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(pos), Direction.UP);
        helper.assertTrue(items.size() == 0, "open without power");
        helper.onEachTick(() -> block.energyCap.set(100_000));
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(items.size() == 2 && items.getResource(0).equals(screw) && items.getAmountAsInt(0) == 40, "does not show the storage");
            int version = store.version();
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertTrue(items.extract(screw, 40, tx) == 40 && items.insert(plate, 10, tx) == 10 && store.count(screw) == 0, "nothing moved");
                try (Transaction inner = Transaction.open(tx)) {
                    helper.assertTrue(items.extract(plate, 4, inner) == 4, "nothing moved");
                }
                helper.assertTrue(store.count(plate) == 10, "the inner one was not taken back");
            }
            helper.assertTrue(store.count(screw) == 40 && store.count(plate) == 0 && store.version() == version && store.entries().size() == 1, "not taken back");
            try (Transaction tx = Transaction.openRoot()) {
                int in = items.insert(plate, 64, tx);
                helper.assertTrue(in > 10 && in < 40 && items.insert(plate, 64, tx) == 0, "took " + in + " in 3 seconds");
                helper.assertTrue(items.extract(screw, 10, tx) == 10, "nothing came out");
                tx.commit();
            }
            helper.assertTrue(store.count(screw) == 30 && store.count(plate) > 10, "not moved");

            player.setShiftKeyDown(true);
            place(helper, player, new ItemStack(ModItems.BUILD_GUN.get()), pos, Direction.UP);
            helper.assertTrue(BuildingStock.count(player, ModItems.SCREW.get()) == 30, "not linked");
            player.getInventory().setItem(5, new ItemStack(ModItems.DIMENSIONAL_BAG.get()));
            helper.assertTrue(BuildingStock.count(player, ModItems.SCREW.get()) == 30, "counted twice: " + BuildingStock.count(player, ModItems.SCREW.get()));
            BuildingStock.take(player, ModItems.SCREW.get(), 20);
            helper.assertTrue(store.count(screw) == 10 && BuildingStock.count(player, ModItems.SCREW.get()) == 10, "took a wrong number");
            helper.succeed();
        });
    }

    /** What needs a node, or is only half inside, is not saved. Water and grass are ignored. A pipe that ends at the edge joins what is there. */
    private static void blueprintsLeaveOut(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(-4, 1, -4, 6, 6, 4)) helper.setBlock(pos, Blocks.AIR);
        build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, new BlockPos(-3, 1, 0), SmelterBlockEntity.class);
        helper.setBlock(new BlockPos(0, 1, 0), ModBlocks.MINER_MK1.get());
        helper.setBlock(new BlockPos(1, 1, 0), ModBlocks.POWER_POLE.get());
        helper.setBlock(new BlockPos(2, 0, 0), Blocks.GRASS_BLOCK);
        helper.setBlock(new BlockPos(2, 1, 0), Blocks.SHORT_GRASS);
        pipe(helper, new BlockPos(3, 1, 0), ModBlocks.PIPE.get(), null);
        var box = BoundingBox.fromCorners(helper.absolutePos(new BlockPos(-3, 1, 0)), helper.absolutePos(new BlockPos(3, 2, 0)));
        Blueprint.Scan scan = Blueprint.scan(helper.getLevel(), box, Direction.NORTH);
        helper.assertTrue(scan.blueprint().parts().equals(Map.of(ModItems.PIPE.get(), 1)), "saved " + scan.blueprint().parts());
        List<BlockPos> leftOut = scan.leftOut().stream().map(helper::relativePos).toList();
        helper.assertTrue(leftOut.containsAll(List.of(new BlockPos(-3, 1, 0), new BlockPos(0, 1, 0), new BlockPos(1, 1, 0), new BlockPos(1, 2, 0))), "left out " + leftOut);

        // at (3, 4, 0), beside a pipe that was already there
        pipe(helper, new BlockPos(4, 4, 0), ModBlocks.PIPE.get(), null);
        BlockPos corner = helper.absolutePos(new BlockPos(-3, 4, 0));
        scan.blueprint().build(helper.getLevel(), new Blueprint.Placement(corner, Rotation.NONE), true);
        helper.assertTrue(helper.getBlockState(new BlockPos(3, 4, 0)).getValue(BlockStateProperties.EAST)
                && helper.getBlockState(new BlockPos(4, 4, 0)).getValue(BlockStateProperties.WEST), "pipes did not join");
        helper.succeed();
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

        BlockPos port = helper.absolutePos(pos.east());
        helper.assertFalse(Transfer.pushItem(helper.getLevel(), port, Direction.WEST, new ItemStack(Items.COBBLESTONE)),
                "input port took an item the recipe can't use");
        helper.assertTrue(Transfer.pushItem(helper.getLevel(), port, Direction.WEST, new ItemStack(Items.IRON_INGOT)),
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
        constructor.writeMenuData(buf, player);
        ConstructorMenu menu = new ConstructorMenu(0, player.getInventory(), buf);
        helper.assertTrue(buf.readableBytes() == 0 && menu.blockPos.equals(constructor.getBlockPos()), "menu data mismatch");
        RecipeInfo shown = menu.recipes.get(constructor.containerData.get(2));
        helper.assertTrue(shown.resultStack().is(ModItems.IRON_PLATE.get()) && shown.ingredientIcon(0).is(Items.IRON_INGOT),
                "the menu shows a different recipe from the one selected");
        for (var holder : helper.getLevel().recipeAccess().getRecipes()) {
            if (!(holder.value() instanceof MachineRecipe recipe) || recipe instanceof SmelterRecipe || recipe instanceof BlenderRecipe) continue;
            helper.assertTrue(RecipeInfo.of(recipe, 1).tierName().startsWith("Tier"), holder.id().identifier() + " is in no tier of the recipe list");
        }
        helper.assertTrue(RecipeInfo.perMinute(2, 80).equals("30") && RecipeInfo.perMinute(1, 160).equals("7.5"), "wrong rate");

        // A recipe that doesn't use iron ingots: they must come back to the player.
        constructor.pickRecipe(99, player);
        helper.assertTrue(constructor.getSelectedRecipe().equals(IRON_PLATE_RECIPE), "accepted a recipe that doesn't exist");
        for (int i = 0; i < menu.recipes.size(); i++) {
            if (menu.recipes.get(i).resultStack().is(ModItems.CABLE.get())) constructor.pickRecipe(i, player);
        }
        helper.assertTrue(constructor.inventory.getItem(0).isEmpty()
                && player.getInventory().countItem(Items.IRON_INGOT) == 3, "ingredients were not returned");
        helper.succeed();
    }

    /** Two belts feed the Assembler's two inputs, a third takes the result away. */
    private static void assemblerLine(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        AssemblerBlockEntity assembler = build(helper, ModBlocks.ASSEMBLER_MK1.get(), MachineTier.REINFORCED,
                pos, AssemblerBlockEntity.class);
        assembler.selectRecipe(Identifier.fromNamespaceAndPath(SFactory.MODID, "assemble_reinforced_iron_plate"));
        BlockPos front = pos.offset(2, 0, -1), back = pos.offset(2, 0, 1);
        belt(helper, front, Direction.WEST);
        belt(helper, back, Direction.WEST);
        belt(helper, pos.west(2), Direction.WEST);
        helper.setBlock(pos.west(3), Blocks.CHEST);
        helper.onEachTick(() -> assembler.energyCap.set(2000));
        for (int i = 0; i < 3; i++) helper.runAfterDelay(1 + 20 * i, () -> {
            helper.assertTrue(Transfer.pushItem(helper.getLevel(), helper.absolutePos(front), Direction.WEST,
                    new ItemStack(ModItems.IRON_PLATE.get())), "belt refused the plate");
            helper.assertTrue(Transfer.pushItem(helper.getLevel(), helper.absolutePos(back), Direction.WEST,
                    new ItemStack(ModItems.SCREW.get())), "belt refused the screw");
        });
        helper.succeedWhen(() -> helper.assertContainerContains(pos.west(3), ModItems.REINFORCED_IRON_PLATE.get()));
    }

    /** Copying any part of a machine makes the gun build that machine, tier and recipe. */
    private static void buildGunCopiesMachine(GameTestHelper helper) {
        BlockPos original = new BlockPos(0, 1, 0), floor = new BlockPos(0, 3, 0), copyPos = floor.above();
        ConstructorBlockEntity source = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.STEEL,
                original, ConstructorBlockEntity.class);
        Identifier cable = Identifier.fromNamespaceAndPath(SFactory.MODID, "construct_cable");
        source.selectRecipe(cable);

        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack gun = new ItemStack(ModItems.BUILD_GUN.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);
        BuildGunItem.copy(player, helper.absolutePos(original.east())); // a hidden frame, not the controller
        helper.assertTrue(BuildGunItem.getRecipeResult(gun).is(ModItems.CABLE.get()), "recipe was not copied");

        for (BlockPos pos : BlockPos.betweenClosed(-1, 4, 0, 1, 5, 1)) helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(floor, Blocks.STONE);
        gun.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(
                helper.absoluteVec(Vec3.atCenterOf(floor)), Direction.UP, helper.absolutePos(floor), false)));
        ConstructorBlockEntity copy = helper.getBlockEntity(copyPos, ConstructorBlockEntity.class);
        helper.assertTrue(copy.isFormed() && copy.tier == MachineTier.STEEL && cable.equals(copy.getSelectedRecipe()),
                "the copy differs from the original");

        // another machine can't use the copied recipe
        BuildGunItem.select(gun, MultiblockTemplates.ALL.indexOf(MultiblockTemplates.ASSEMBLER), 2);
        helper.assertTrue(BuildGunItem.getRecipeResult(gun).isEmpty(), "recipe kept for a different machine");
        helper.succeed();
    }

    /** Only the Build Gun places machines, and breaking any part gives back exactly what it cost. */
    private static void buildGunRefunds(GameTestHelper helper) {
        BlockPos floor = new BlockPos(0, 0, 0);
        // the test area is one block wide with barriers around it
        for (BlockPos pos : BlockPos.betweenClosed(-1, 1, 0, 1, 2, 2)) helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(floor, Blocks.STONE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockHitResult hit = new BlockHitResult(
                helper.absoluteVec(Vec3.atCenterOf(floor)), Direction.UP, helper.absolutePos(floor), false);
        ItemStack gun = new ItemStack(ModItems.BUILD_GUN.get());
        Item frame = ModItems.MACHINE_FRAME_REINFORCED.get();

        for (Block block : new Block[]{ModBlocks.SMELTER_MK1.get(), ModBlocks.CONSTRUCTOR_MK1.get(), ModBlocks.ASSEMBLER_MK1.get()}) {
            MultiblockTemplate template = ((AbstractMultiblockControllerBlock) block).getTemplate();
            // Reinforced, the lowest tier the Assembler can be
            BuildGunItem.select(gun, MultiblockTemplates.ALL.indexOf(template), MachineTier.REINFORCED.ordinal());
            BlockPos controller = template.controllerPosFor(floor.above(), Direction.NORTH);
            int frames = template.entries().size() - 1;
            for (BlockPos broken : new BlockPos[]{controller, controller.above()}) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(block));
                player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
                helper.assertBlockPresent(Blocks.AIR, floor.above());

                player.setItemInHand(InteractionHand.MAIN_HAND, gun);
                player.getInventory().setItem(10, new ItemStack(block));
                player.getInventory().setItem(11, new ItemStack(frame, frames));
                gun.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
                helper.assertTrue(helper.getBlockEntity(controller, AbstractMultiblockControllerBE.class).isFormed(), "not built");
                helper.assertTrue(player.getInventory().countItem(frame) == 0
                        && player.getInventory().countItem(block.asItem()) == 0, "materials not used up");

                helper.getLevel().destroyBlock(helper.absolutePos(broken), true);
                helper.assertBlockPresent(Blocks.AIR, controller);
                helper.assertItemEntityCountIs(frame, controller, 5, frames);
                helper.assertItemEntityCountIs(block.asItem(), controller, 5, 1);
                helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(controller)).inflate(6))
                        .forEach(ItemEntity::discard);
            }
        }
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

    private static void dismantlingRefunds(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack gun = new ItemStack(ModItems.BUILD_GUN.get());
        BlockPos floor = new BlockPos(0, 20, 0), litter = floor.above(3);
        for (int x = 0; x < 8; x++) helper.setBlock(floor.east(x), Blocks.STONE);

        // a filled machine, taken down by one of its frames
        MultiblockTemplate template = MultiblockTemplates.SMELTER;
        int frames = template.entries().size() - 1;
        player.getInventory().setItem(10, new ItemStack(ModBlocks.SMELTER_MK1.get()));
        player.getInventory().setItem(11, new ItemStack(ModItems.MACHINE_FRAME.get(), frames));
        place(helper, player, gun, floor, Direction.UP);
        BlockPos controller = template.controllerPosFor(floor.above(), player.getDirection().getOpposite());
        helper.getBlockEntity(controller, AbstractMultiblockControllerBE.class).inventory.setItem(0, new ItemStack(Items.RAW_IRON, 7));
        helper.spawnItem(Items.DIRT, Vec3.atCenterOf(litter));
        BuildGunItem.dismantle(player, helper.absolutePos(controller.above()));
        helper.assertBlockPresent(Blocks.AIR, controller);
        assertHas(helper, player, ModBlocks.SMELTER_MK1.get().asItem(), 1);
        assertHas(helper, player, ModItems.MACHINE_FRAME.get(), frames);
        assertHas(helper, player, Items.RAW_IRON, 7);
        assertHas(helper, player, Items.DIRT, 0); // was already lying there

        // everything else that can be built, the pole by its top
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(SFactory.MODID)) continue;
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, gun);
            BlockPos pos = floor.above().east(5);
            helper.setBlock(pos, block);
            boolean pole = block instanceof PowerPoleBlock;
            BuildGunItem.dismantle(player, helper.absolutePos(pole ? pos.above(2) : pos));
            boolean natural = block.getClass() == Block.class || block instanceof ResourceNodeBlock || block instanceof LiquidBlock;
            helper.assertBlockPresent(natural ? block : Blocks.AIR, pos);
            if (pole) helper.assertBlockPresent(Blocks.AIR, pos.above(2));
            if (block.asItem() != Items.AIR) assertHas(helper, player, block.asItem(), natural ? 0 : 1);
        }

        // items riding on a belt come along
        BlockPos belt = floor.above();
        helper.setBlock(belt, ModBlocks.CONVEYOR_MK1.get());
        helper.getBlockEntity(belt, ConveyorBlockEntity.class).items.add(new ConveyorBlockEntity.BeltItem(new ItemStack(Items.COAL), 0.5f));
        BuildGunItem.dismantle(player, helper.absolutePos(belt));
        assertHas(helper, player, Items.COAL, 1);
        helper.assertItemEntityCountIs(Items.COAL, belt, 5, 0);
        helper.succeed();
    }

    private static void dismantlingTakesLine(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get()), gun = new ItemStack(ModItems.BUILD_GUN.get());
        Item belt = ModItems.CONVEYOR_MK1.get();

        // up a hill, down again and round a corner, with a second line running alongside
        for (int height : new int[]{3, -3}) {
            BlockPos from = new BlockPos(0, 40 + height * 2, 0), to = from.offset(10, height, 6);
            helper.setBlock(from, Blocks.CHEST);
            helper.setBlock(to, Blocks.CHEST);
            place(helper, player, planner, from, Direction.EAST);
            ConveyorRoute route = ConveyorPlannerItem.plan(player, planner, helper.absolutePos(to), Direction.WEST);
            player.getInventory().setItem(10, new ItemStack(belt, 64));
            place(helper, player, planner, to, Direction.WEST);
            BlockPos first = from.east(), beside = first.north();
            helper.setBlock(beside, ModBlocks.CONVEYOR_MK1.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST));
            for (BlockPos aim : new BlockPos[]{route.positions().getFirst(), route.positions().get(route.length() / 2), route.positions().getLast()}) {
                int size = helper.getLevel().getBlockEntity(aim) instanceof ConveyorBlockEntity b ? b.line().size() : 0;
                helper.assertTrue(size == route.length(), "line has " + size + " belts of " + route.length());
            }
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, gun);

            BuildGunItem.setWholeLines(gun, false);
            BuildGunItem.dismantle(player, route.positions().getLast());
            assertHas(helper, player, belt, 1);
            BuildGunItem.setWholeLines(gun, true);
            BuildGunItem.dismantle(player, route.positions().get(route.length() / 2));
            assertHas(helper, player, belt, route.length());
            helper.assertBlockPresent(ModBlocks.CONVEYOR_MK1.get(), beside);
        }
        helper.succeed();
    }

    private static void assertHas(GameTestHelper helper, Player player, Item item, int count) {
        int has = player.getInventory().countItem(item);
        helper.assertTrue(has == count, "expected " + count + " " + item + ", got " + has);
    }

    private static void brokenBurnerDropsFuel(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        BiomassBurnerBlockEntity burner = burner(helper, pos);
        burner.inventory.setItem(0, new ItemStack(Items.COAL, 5));
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityPresent(Items.COAL, pos, 2);
        helper.assertItemEntityCountIs(ModItems.BIOMASS_BURNER.get(), pos, 4, 1);
        helper.assertItemEntityCountIs(ModItems.MACHINE_FRAME.get(), pos, 4, 7);

        // one from before generators had frames hands itself back
        BlockPos old = new BlockPos(8, 1, 0);
        helper.setBlock(old.below(), Blocks.STONE);
        helper.setBlock(old, ModBlocks.COAL_GENERATOR.get());
        helper.getBlockEntity(old, CoalGeneratorBlockEntity.class).inventory.setItem(0, new ItemStack(Items.CHARCOAL, 3));
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.AIR, old);
            helper.assertItemEntityCountIs(ModItems.COAL_GENERATOR.get(), old, 4, 1);
            helper.assertItemEntityCountIs(Items.CHARCOAL, old, 4, 3);
        });
    }

    /** Every block except resource nodes (permanent) and power poles (dropped by code) has a working loot table. */
    private static void blocksDropThemselves(GameTestHelper helper) {
        ItemStack pickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
        for (var holder : ModBlocks.BLOCKS.getEntries()) {
            Block block = holder.get();
            if (block instanceof ResourceNodeBlock || block instanceof PowerPoleBlock || block instanceof LiquidBlock) continue;
            helper.assertTrue(pickaxe.isCorrectToolForDrops(block.defaultBlockState()), holder.getId() + " can't be mined");
            helper.assertTrue(!Block.getDrops(block.defaultBlockState(), helper.getLevel(), helper.absolutePos(BlockPos.ZERO),
                    null, null, pickaxe).isEmpty(), holder.getId() + " drops nothing");
        }

        // power shards can't be made, so Fortune counts, but only up to 3
        for (int fortune = 0; fortune <= 3; fortune++) {
            ItemStack tool = new ItemStack(Items.NETHERITE_PICKAXE);
            tool.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), Math.max(1, fortune));
            int most = 0;
            for (int i = 0; i < 100; i++) {
                most = Math.max(most, Block.getDrops(ModBlocks.POWER_SHARD_ORE.get().defaultBlockState(), helper.getLevel(), helper.absolutePos(BlockPos.ZERO),
                        null, null, fortune == 0 ? pickaxe : tool).stream().mapToInt(ItemStack::getCount).sum());
            }
            helper.assertTrue(most == Math.min(3, fortune + 1), "Fortune " + fortune + " gives up to " + most + " shards");
        }
        helper.succeed();
    }

    /** 5,000 FE/t that go into one end of 20 Mk.3 poles come out at the other end. */
    private static void longLineCarriesPower(GameTestHelper helper) {
        List<PowerPoleBlockEntity> poles = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            BlockPos pos = new BlockPos(i / 5, 4, i % 5);
            helper.setBlock(pos.below(), Blocks.STONE);
            helper.setBlock(pos, ModBlocks.POWER_POLE_MK3.get());
            poles.add(helper.getBlockEntity(pos, PowerPoleBlockEntity.class));
            if (i == 0) continue;
            poles.get(i).addConnection(poles.get(i - 1).getBlockPos());
            poles.get(i - 1).addConnection(poles.get(i).getBlockPos());
        }
        int[] got = {0};
        helper.onEachTick(() -> {
            poles.getFirst().energyCap.set(Math.min(20_000, poles.getFirst().energyCap.getAmountAsInt() + 5_000));
            try (Transaction tx = Transaction.openRoot()) {
                got[0] += poles.getLast().energyCap.extract(5_000, tx);
                tx.commit();
            }
        });
        helper.runAfterDelay(60, () -> got[0] = 0);
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(got[0] >= 39 * 4_000, "only " + got[0] / 40 + " FE/t at the end of the line");
            helper.succeed();
        });
    }

    private static void burnerMakesPower(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        BiomassBurnerBlockEntity burner = burner(helper, pos);
        burner.inventory.setItem(0, new ItemStack(Items.OAK_PLANKS));
        // Planks burn for 300 ticks in a furnace, so this also checks the fuel value is the vanilla one.
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(burner.energyCap.getAmountAsInt()
                        == 300 / BiomassBurnerBlockEntity.BURN_SPEED * BiomassBurnerBlockEntity.FE_PER_TICK, "burn not finished"))
                .thenExecute(() -> burner.inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 5)))
                .thenIdle(200)
                .thenExecute(() -> helper.assertTrue(burner.inventory.getItem(0).getCount() == 4, "burns while nothing uses the power"))
                .thenSucceed();
    }

    /** A datapack can name any block or tag, give several items at a time, and set the speed. Every node of ours has a recipe. */
    private static void minerRecipesTakeAnyBlock(GameTestHelper helper) {
        var ops = helper.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE);
        MinerRecipe recipe = (MinerRecipe) Recipe.CODEC.parse(ops, JsonParser.parseString("""
                {"type": "sfactory:miner", "block": "#minecraft:logs", "result": {"id": "minecraft:stick", "count": 3}, "duration": 40}
                """)).getOrThrow().value();
        helper.assertTrue(recipe.matches(new MinerRecipe.Input(Blocks.OAK_LOG.defaultBlockState()), helper.getLevel())
                && !recipe.matches(new MinerRecipe.Input(Blocks.STONE.defaultBlockState()), helper.getLevel()), "tag does not match");
        helper.assertTrue(recipe.result().create().getCount() == 3 && recipe.duration() == 40, "result or duration was lost");
        for (Block block : BuiltInRegistries.BLOCK) {
            helper.assertTrue(!(block instanceof ResourceNodeBlock) || block == ModBlocks.OIL_RESOURCE_NODE.get() || helper.getLevel().recipeAccess().getRecipeFor(ModRecipeTypes.MINER.get(),
                    new MinerRecipe.Input(block.defaultBlockState()), helper.getLevel()).isPresent(), "nothing to mine from " + block);
        }
        helper.succeed();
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

    static ServerPlayer builder(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.connection = helper.makeMockServerPlayerInLevel().connection; // messages need one
        return player;
    }

    /** Places a block the way a player does, without its item. */
    private static void placeAs(GameTestHelper helper, ServerLevel level, BlockPos pos, Block block, Direction facing, Player player) {
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(LinkBlock.FACING)) state = state.setValue(LinkBlock.FACING, facing);
        level.setBlockAndUpdate(pos, state);
        block.setPlacedBy(level, pos, state, player, ItemStack.EMPTY);
    }

    private static void storageIsShared(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = builder(helper), mate = builder(helper);
        mate.setUUID(UUID.randomUUID());
        player.setUUID(UUID.randomUUID());
        BlockPos at = new BlockPos(2, 1, 2);
        belt(helper, at.west(), Direction.EAST);
        placeAs(helper, level, helper.absolutePos(at), ModBlocks.DIMENSIONAL_STORAGE.get(), Direction.NORTH, player);
        DimensionalStorageBlockEntity block = helper.getBlockEntity(at, DimensionalStorageBlockEntity.class);
        DimensionalStorage.Store store = DimensionalStorage.of(player);
        ItemResource screw = ItemResource.of(ModItems.SCREW.get());
        helper.assertTrue(store.kinds() == 16 && store.stacks() == 1 && DimensionalStorage.of(mate).kinds() == 16, "wrong size: " + store.kinds());
        for (int i = 0; i < 3; i++) store.upgrade(false);
        helper.assertTrue(store.stacks() == 4, "the upgrade did nothing");
        helper.getBlockEntity(at.west(), ConveyorBlockEntity.class).setItem(0, screw.toStack(1));
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(store.count(screw) == 0 && block.problem() != null, "took an item without power");
            block.energyCap.set(2_000);
        });
        helper.runAfterDelay(90, () -> {
            helper.assertTrue(store.count(screw) == 1 && block.energyCap.getAmountAsInt() < 2_000, "the item did not arrive, or was free");
            helper.assertTrue(store.insert(screw, 1_000) == 255 && store.insert(screw, 1) == 0, "holds more than 4 stacks");
            helper.assertTrue(!block.canPlaceItem(0, screw.toStack(1)) && store.insert(ItemResource.of(ModItems.DIMENSIONAL_BAG.get()), 1) == 0, "takes what doesn't fit");
            helper.assertTrue(block.kind().is(ModItems.SCREW.get()) && !block.canPlaceItem(0, new ItemStack(ModItems.IRON_PLATE.get())), "takes a second kind");
            block.clearKind();
            helper.assertTrue(block.kind().isEmpty(), "the kind was not cleared");

            // building uses the pockets first, and the storage only with a bag
            player.getInventory().setItem(0, screw.toStack(10));
            helper.assertTrue(BuildingStock.count(player, ModItems.SCREW.get()) == 10, "builds from the storage without a bag");
            player.getInventory().setItem(1, new ItemStack(ModItems.DIMENSIONAL_BAG.get()));
            helper.assertTrue(BuildingStock.count(player, ModItems.SCREW.get()) == 266, "does not count the storage");
            BuildingStock.take(player, ModItems.SCREW.get(), 16);
            helper.assertTrue(player.getInventory().getItem(0).isEmpty() && store.count(screw) == 250, "took from the wrong place");

            // the menu
            StorageMenu menu = new StorageMenu(1, player.getInventory());
            menu.click(player, screw, StorageClickPayload.Action.STACK);
            helper.assertTrue(menu.getCarried().getCount() == 64 && store.count(screw) == 186, "wrong amount taken out");
            menu.click(player, ItemResource.EMPTY, StorageClickPayload.Action.ONE);
            helper.assertTrue(menu.getCarried().getCount() == 63 && store.count(screw) == 187, "wrong amount put in");
            menu.click(player, ItemResource.EMPTY, StorageClickPayload.Action.STACK);
            menu.click(player, screw, StorageClickPayload.Action.TO_INVENTORY);
            helper.assertTrue(menu.getCarried().isEmpty() && player.getInventory().countItem(ModItems.SCREW.get()) == 64 && store.count(screw) == 186, "did not go to the inventory");
            menu.click(player, ItemResource.of(Items.DIAMOND), StorageClickPayload.Action.STACK);
            helper.assertTrue(menu.getCarried().isEmpty(), "gave something that isn't there");

            // a team has one store, and nothing is lost on the way to it
            PlayerTeam team = level.getScoreboard().addPlayerTeam("storage_test");
            level.getScoreboard().addPlayerToTeam(player.getScoreboardName(), team);
            helper.assertTrue(DimensionalStorage.of(player).count(screw) == 186 && DimensionalStorage.of(player).stacks() == 4, "lost when joining a team");
            helper.assertTrue(DimensionalStorage.of(player) == block.store(), "the block fills the old store");
            level.getScoreboard().removePlayerTeam(team);

            helper.destroyBlock(at);
            helper.succeed();
        });
    }

    private static void storageSurvivesSaving(GameTestHelper helper) {
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        BlockPos at = new BlockPos(1, 1, 1);
        placeAs(helper, helper.getLevel(), helper.absolutePos(at), ModBlocks.DIMENSIONAL_STORAGE.get(), Direction.NORTH, player);
        ItemStack named = new ItemStack(ModItems.SCREW.get());
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Lucky"));
        DimensionalStorage.Store store = DimensionalStorage.of(player);
        store.insert(ItemResource.of(named), 5);
        store.insert(ItemResource.of(ModItems.SCREW.get()), 7);
        store.upgrade(true);
        for (int i = 0; i < 5; i++) helper.assertTrue(store.addNexus() == i < 4, "wrong number of nexuses");
        helper.assertTrue(store.entries().size() == 2, "named items are mixed with others");
        DimensionalStorage again = DimensionalStorage.copyForTest(helper.getLevel().getServer());
        DimensionalStorage.Store loaded = again.storeOf(player.getUUID());
        helper.assertTrue(loaded.entries().equals(store.entries()) && loaded.kinds() == 32 + 4 * 64 && loaded.stacks() == 1 + 4 * 16, "not the same after loading: " + loaded.entries());
        helper.succeed();
    }

    private static void personalLinkChargesAnywhere(GameTestHelper helper) {
        ServerPlayer player = builder(helper), other = builder(helper);
        player.setUUID(UUID.randomUUID());
        other.setUUID(UUID.randomUUID());
        BlockPos at = new BlockPos(1, 1, 1);
        placeAs(helper, helper.getLevel(), helper.absolutePos(at), ModBlocks.PERSONAL_POWER_LINK.get(), Direction.NORTH, player);
        PersonalPowerLinkBlockEntity link = helper.getBlockEntity(at, PersonalPowerLinkBlockEntity.class);
        link.energyCap.set(3_000);
        for (ServerPlayer p : List.of(player, other)) {
            p.getInventory().setItem(5, new ItemStack(ModItems.POWER_DRILL.get()));
            p.setPos(helper.absoluteVec(new Vec3(1, 200, 1))); // far from any pole
            PoleCharging.charge(p);
        }
        int rate = PersonalPowerLinkBlockEntity.RATE;
        helper.assertTrue(PowerDrillItem.energy(player.getInventory().getItem(5)) == rate && link.energyCap.getAmountAsInt() == 3_000 - rate, "wrong charge");
        helper.assertTrue(PowerDrillItem.energy(other.getInventory().getItem(5)) == 0, "charged someone else");
        helper.succeed();
    }

    private static void dronePortsHaveNames(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        BlockPos home = new BlockPos(1, 1, 1), mine = new BlockPos(3, 1, 1);
        for (BlockPos pos : List.of(home, mine)) placeAs(helper, level, helper.absolutePos(pos), ModBlocks.DRONE_PORT.get(), Direction.NORTH, player);
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        tag.set(DataComponents.CUSTOM_NAME, Component.literal("Iron Mine"));
        BlockState state = helper.getBlockState(mine);
        BlockPos at = helper.absolutePos(mine);
        state.useItemOn(tag, level, player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        helper.assertTrue(DronePortBlockEntity.label(level, at).equals("Iron Mine") && tag.getCount() == 1, "not named, or the tag was used up");
        helper.assertTrue(DronePortBlockEntity.label(level, helper.absolutePos(home)).equals(helper.absolutePos(home).toShortString()), "a port without a name");
        helper.succeed();
    }

    private static void wrenchRelinks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        BlockPos a = new BlockPos(1, 1, 1), b = new BlockPos(3, 1, 1), c = new BlockPos(1, 1, 3);
        for (BlockPos pos : List.of(a, b, c)) placeAs(helper, level, helper.absolutePos(pos), ModBlocks.BELT_LINK.get(), Direction.NORTH, player);
        ItemStack wrench = new ItemStack(ModItems.DIMENSIONAL_WRENCH.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        Consumer<BlockPos> click = pos -> ModItems.DIMENSIONAL_WRENCH.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(pos)), Direction.UP, helper.absolutePos(pos), false)));
        Function<BlockPos, BlockPos> partner = pos -> {
            GlobalPos at = Links.partner(level, helper.absolutePos(pos));
            return at == null ? null : helper.relativePos(at.pos());
        };
        helper.assertTrue(b.equals(partner.apply(a)) && partner.apply(c) == null, "not linked as placed");
        click.accept(a);
        click.accept(c);
        helper.assertTrue(c.equals(partner.apply(a)) && a.equals(partner.apply(c)) && partner.apply(b) == null, "not linked by the wrench");
        player.setShiftKeyDown(true);
        click.accept(c);
        helper.assertTrue(partner.apply(a) == null && partner.apply(c) == null, "not unlinked");
        helper.succeed();
    }

    private static void linksReachOtherDimensions(GameTestHelper helper) {
        ServerLevel here = helper.getLevel(), nether = here.getServer().getLevel(Level.NETHER);
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        nether.setChunkForced(0, 0, true);
        BlockPos at = new BlockPos(2, 1, 2), there = new BlockPos(4, 100, 4);
        for (BlockPos pos : BlockPos.betweenClosed(there.offset(-3, -1, -3), there.offset(5, 2, 5))) nether.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());

        belt(helper, at.west(), Direction.EAST);
        placeAs(helper, here, helper.absolutePos(at), ModBlocks.BELT_LINK.get(), Direction.EAST, player);
        placeAs(helper, nether, there, ModBlocks.BELT_LINK.get(), Direction.EAST, player);
        nether.setBlockAndUpdate(there.east(), Blocks.CHEST.defaultBlockState());
        helper.getBlockEntity(at.west(), ConveyorBlockEntity.class).setItem(0, new ItemStack(ModItems.SCREW.get()));

        BlockPos pipe = at.south(3), pipeThere = there.south(3);
        placeAs(helper, here, helper.absolutePos(pipe), ModBlocks.PIPE_LINK.get(), Direction.EAST, player);
        placeAs(helper, nether, pipeThere, ModBlocks.PIPE_LINK.get(), Direction.EAST, player);
        PipeLinkBlockEntity pipeHere = helper.getBlockEntity(pipe, PipeLinkBlockEntity.class), pipeOut = (PipeLinkBlockEntity) nether.getBlockEntity(pipeThere);
        helper.assertTrue(pipeHere.tank(Direction.UP) == null, "pipes join at the side");
        pipeHere.tank(Direction.WEST).set(0, FluidResource.of(Fluids.WATER), 3_000);

        BlockPos power = at.south(6), powerThere = there.south(5);
        placeAs(helper, here, helper.absolutePos(power), ModBlocks.POWER_LINK.get(), Direction.EAST, player);
        placeAs(helper, nether, powerThere, ModBlocks.POWER_LINK.get(), Direction.EAST, player);
        PowerLinkBlockEntity powerHere = helper.getBlockEntity(power, PowerLinkBlockEntity.class), powerOut = (PowerLinkBlockEntity) nether.getBlockEntity(powerThere);
        powerHere.energyCap.set(30_000);
        powerHere.tick(); // a pole keeps only what it passes on, so the rest is lost first
        int kept = powerHere.energyCap.getAmountAsInt(), got = powerOut.energyCap.getAmountAsInt();
        helper.assertTrue(got > 0 && kept >= got, "wrong power: " + kept + " and " + got);
        powerOut.tick();
        helper.assertTrue(powerHere.energyCap.getAmountAsInt() == kept, "power runs uphill");

        BeltLinkBlockEntity beltHere = helper.getBlockEntity(at, BeltLinkBlockEntity.class), beltOut = (BeltLinkBlockEntity) nether.getBlockEntity(there);
        helper.runAfterDelay(50, () -> {
            helper.assertTrue(!beltHere.getItem(0).isEmpty() && pipeOut.tank(Direction.EAST).getAmountAsInt(0) == 0, "works without power, or the item is gone");
            for (LinkBlockEntity<?> end : List.of(beltHere, beltOut, pipeHere, pipeOut)) end.energyCap.set(10_000);
        });
        helper.runAfterDelay(70, () -> {
            helper.assertTrue(pipeOut.tank(Direction.EAST).getAmountAsInt(0) == 3_000 && pipeHere.tank(Direction.WEST).getAmountAsInt(0) == 0, "the water did not arrive");
            helper.assertTrue(nether.getBlockEntity(there.east()) instanceof Container chest && chest.countItem(ModItems.SCREW.get()) == 1, "the item did not arrive");
            helper.assertTrue(beltHere.energyCap.getAmountAsInt() < 10_000 && beltOut.energyCap.getAmountAsInt() < 10_000, "free of charge");

            // breaking one end and placing it elsewhere links it again, and another player's ends stay out of it
            helper.destroyBlock(at);
            helper.assertTrue(Links.partner(nether, there) == null, "still linked to a broken end");
            ServerPlayer other = builder(helper);
            other.setUUID(UUID.randomUUID());
            placeAs(helper, here, helper.absolutePos(at.north()), ModBlocks.BELT_LINK.get(), Direction.EAST, other);
            placeAs(helper, here, helper.absolutePos(at), ModBlocks.BELT_LINK.get(), Direction.EAST, player);
            helper.assertTrue(GlobalPos.of(here.dimension(), helper.absolutePos(at)).equals(Links.partner(nether, there)), "not linked again");
            for (BlockPos pos : List.of(there, pipeThere, powerThere, there.east())) nether.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            nether.setChunkForced(0, 0, false);
            helper.succeed();
        });
    }

    private static void gatesSendPlayers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BlockPos a = helper.absolutePos(new BlockPos(2, 1, 2)), b = helper.absolutePos(new BlockPos(5, 1, 5));
        placeAs(helper, level, a, ModBlocks.HYPERTUBE_GATE.get(), Direction.NORTH, player);
        HypertubeGateBlockEntity gate = (HypertubeGateBlockEntity) level.getBlockEntity(a);
        helper.assertTrue(level.getBlockEntity(a.above()) == null && level.getBlockState(a.above()).is(ModBlocks.HYPERTUBE_GATE.get()), "no upper half");
        gate.energyCap.set(30_000);
        player.setPos(Vec3.atBottomCenterOf(a));
        gate.send(player);
        helper.assertTrue(gate.energyCap.getAmountAsInt() == 30_000, "a gate without a partner used power");
        placeAs(helper, level, b, ModBlocks.HYPERTUBE_GATE.get(), Direction.EAST, player);
        gate.send(player);
        helper.assertTrue(player.position().closerThan(Vec3.atBottomCenterOf(b), 0.5) && player.getDeltaMovement().x > 1, "did not come out: " + player.position());
        helper.assertTrue(gate.energyCap.getAmountAsInt() == 20_000 && player.isOnPortalCooldown(), "free, or would go right back");
        level.destroyBlock(a.above(), false);
        helper.assertTrue(level.getBlockState(a).isAir() && Links.partner(level, b) == null, "half a gate is left");
        level.getServer().getPlayerList().remove(player);
        helper.succeed();
    }

    private static void poweredGearWorks(GameTestHelper helper) {
        ServerPlayer player = builder(helper);
        player.setPos(helper.absoluteVec(new Vec3(2.5, 3, 2.5)));
        player.setOnGround(false);
        ItemStack boots = new ItemStack(ModItems.BLADE_RUNNERS.get()), pack = new ItemStack(ModItems.HOVER_PACK.get());
        player.setItemSlot(EquipmentSlot.FEET, boots);
        player.setItemSlot(EquipmentSlot.CHEST, pack);
        double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        Runnable second = () -> {
            for (player.tickCount = 1; player.tickCount <= 20; player.tickCount++) PoweredArmorItem.onPlayerTick(new PlayerTickEvent.Pre(player));
        };
        player.setKnownMovement(new Vec3(0, -1, 0));
        player.fallDistance = 10;
        second.run();
        helper.assertTrue(player.getAttributeValue(Attributes.MOVEMENT_SPEED) == speed && player.fallDistance == 10 && !player.mayFly(), "works without power");
        for (ItemStack gear : List.of(boots, pack)) gear.set(ModDataComponents.ENERGY.get(), 10_000);
        player.setSprinting(true);
        second.run();
        helper.assertTrue(player.getAttributeValue(Attributes.MOVEMENT_SPEED) > speed * 1.4 && PoweredArmorItem.energy(boots) == 9_600, "no faster, or free: " + PoweredArmorItem.energy(boots));
        helper.assertTrue(player.fallDistance == 0 && !player.mayFly() && PoweredArmorItem.energy(pack) == 9_000, "does not slow the fall: " + PoweredArmorItem.energy(pack));
        helper.setBlock(new BlockPos(1, 1, 1), ModBlocks.POWER_POLE.get());
        PowerPoleBlockEntity pole = helper.getBlockEntity(new BlockPos(1, 1, 1), PowerPoleBlockEntity.class);
        second.run();
        helper.assertTrue(!player.mayFly(), "flies at a pole without power");
        pole.energyCap.set(10_000);
        second.run();
        helper.assertTrue(player.mayFly(), "does not fly near a powered pole");
        float slow = player.getAbilities().getFlyingSpeed();
        ItemStack fast = new ItemStack(ModItems.HOVER_PACK_MK2.get());
        fast.set(ModDataComponents.ENERGY.get(), 10_000);
        player.setItemSlot(EquipmentSlot.CHEST, fast);
        second.run();
        helper.assertTrue(player.mayFly() && player.getAbilities().getFlyingSpeed() == 2 * slow, "Mk.2 flies at " + player.getAbilities().getFlyingSpeed());
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        second.run();
        helper.assertTrue(!player.mayFly() && player.getAttributeValue(Attributes.MOVEMENT_SPEED) < speed * 1.4, "still works after taking it off");
        helper.assertTrue(player.getAbilities().getFlyingSpeed() == slow, "keeps the speed of Mk.2");
        helper.succeed();
    }

    private static void blueprintsLinkWhatTheyBuild(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 6, 4, 6)) helper.setBlock(pos, Blocks.AIR);
        BlockPos gate = new BlockPos(1, 1, 1), link = new BlockPos(3, 1, 1), storage = new BlockPos(2, 1, 1);
        placeAs(helper, level, helper.absolutePos(gate), ModBlocks.HYPERTUBE_GATE.get(), Direction.SOUTH, player);
        placeAs(helper, level, helper.absolutePos(link), ModBlocks.BELT_LINK.get(), Direction.SOUTH, player);
        placeAs(helper, level, helper.absolutePos(storage), ModBlocks.DIMENSIONAL_STORAGE.get(), Direction.SOUTH, player);
        ItemStack stack = new ItemStack(ModItems.BLUEPRINT.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        wire(helper, player, gate, link); // marks them
        BlueprintItem.act(player, BlueprintItem.Action.SAVE, "Links");
        Blueprint blueprint = BlueprintItem.saved(stack);
        helper.assertTrue(blueprint != null && blueprint.parts().equals(Map.of(ModItems.HYPERTUBE_GATE.get(), 1, ModItems.BELT_LINK.get(), 1, ModItems.DIMENSIONAL_STORAGE.get(), 1)), "wrong parts");

        // the parts come out of the storage
        player.getInventory().setItem(5, new ItemStack(ModItems.DIMENSIONAL_BAG.get()));
        DimensionalStorage.Store store = DimensionalStorage.of(player);
        blueprint.parts().keySet().forEach(part -> store.insert(ItemResource.of(part), 2));
        PlacementRotation.choose(player, blueprint.facing());
        player.setPos(helper.absoluteVec(new Vec3(3, 2, 4)));
        BlueprintItem item = ModItems.BLUEPRINT.get();
        BlockPos floor = helper.absolutePos(new BlockPos(2, 0, 4));
        item.onItemUseFirst(stack, new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
        helper.assertTrue(store.entries().size() == 3 && store.entries().stream().allMatch(e -> e.count() == 1), "not built from the storage: " + store.entries());
        boolean owned = false;
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 6, 4, 6))
            if (!pos.equals(storage) && level.getBlockEntity(helper.absolutePos(pos)) instanceof DimensionalStorageBlockEntity built) owned |= player.getUUID().equals(built.owner());
        helper.assertTrue(owned, "the new input belongs to nobody");
        for (BlockPos pos : List.of(gate, link)) {
            GlobalPos other = Links.partner(level, helper.absolutePos(pos));
            helper.assertTrue(other != null && level.getBlockState(other.pos()).is(helper.getBlockState(pos).getBlock()), "not linked: " + pos);
        }
        int halves = 0;
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 2, 6, 4, 6)) if (helper.getBlockState(pos).is(ModBlocks.HYPERTUBE_GATE.get())) halves++;
        helper.assertTrue(halves == 2, "a gate of " + halves + " blocks");
        helper.succeed();
    }

    /** Lit while it works, dark when it stops, and a full Miner uses no power. */
    private static void runningBuildingsShowIt(GameTestHelper helper) {
        BlockPos smelter = new BlockPos(3, 1, 1), miner = new BlockPos(0, 1, 5);
        SmelterBlockEntity machine = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, smelter, SmelterBlockEntity.class);
        helper.setBlock(miner.below(), ModBlocks.IRON_RESOURCE_NODE.get());
        helper.setBlock(miner, ModBlocks.MINER_MK1.get());
        MinerBlockEntity digger = helper.getBlockEntity(miner, MinerBlockEntity.class);
        machine.inventory.setItem(0, new ItemStack(Items.RAW_IRON, 64));
        machine.energyCap.set(2_000);
        digger.energyCap.set(2_000);
        helper.assertBlockProperty(smelter, Running.LIT, false);
        helper.runAfterDelay(10, () -> {
            helper.assertBlockProperty(smelter, Running.LIT, true);
            helper.assertBlockProperty(miner, Running.LIT, true);
            machine.inventory.clearContent();
            for (int slot = 0; slot < MinerBlockEntity.OUTPUT_SLOTS; slot++) digger.inventory.setItem(slot, new ItemStack(Items.DIRT, 64));
            int power = digger.energyCap.getAmountAsInt();
            helper.runAfterDelay(50, () -> {
                helper.assertBlockProperty(smelter, Running.LIT, false);
                helper.assertBlockProperty(miner, Running.LIT, false);
                helper.assertTrue(digger.energyCap.getAmountAsInt() == power, "a full Miner uses power");
                helper.succeed();
            });
        });
    }

    private static void gunUpgradesMachines(GameTestHelper helper) {
        BlockPos at = new BlockPos(2, 1, 2), poleAt = new BlockPos(6, 1, 2);
        ConstructorBlockEntity machine = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC, at, ConstructorBlockEntity.class);
        helper.setBlock(poleAt, ModBlocks.POWER_POLE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 16));
        wire(helper, player, poleAt, at);
        Identifier cable = Identifier.fromNamespaceAndPath(SFactory.MODID, "construct_cable");
        machine.selectRecipe(cable);
        machine.inventory.setItem(0, new ItemStack(ModItems.WIRE.get(), 9));
        machine.clock().shards.setItem(0, new ItemStack(ModItems.POWER_SHARD.get(), 1));
        machine.clock().set(150_00);

        player.getInventory().clearContent();
        ItemStack gun = new ItemStack(ModItems.BUILD_GUN.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);
        BlockPos clicked = helper.absolutePos(at.east()); // one of its frames
        int constructor = MultiblockTemplates.ALL.indexOf(MultiblockTemplates.CONSTRUCTOR), frames = MultiblockTemplates.CONSTRUCTOR.entries().size() - 1;
        BuildGunItem.select(gun, constructor, MachineTier.BASIC.ordinal());
        helper.assertTrue(!BuildGunItem.tryUpgrade(player, gun, helper.getLevel(), clicked), "upgraded to the same tier");
        BuildGunItem.select(gun, MultiblockTemplates.ALL.indexOf(MultiblockTemplates.SMELTER), MachineTier.STEEL.ordinal());
        helper.assertTrue(!BuildGunItem.tryUpgrade(player, gun, helper.getLevel(), clicked), "upgraded to another machine");
        BuildGunItem.select(gun, constructor, MachineTier.STEEL.ordinal());
        player.getInventory().setItem(5, new ItemStack(ModItems.MACHINE_FRAME_STEEL.get(), frames - 1));
        BuildGunItem.tryUpgrade(player, gun, helper.getLevel(), clicked);
        helper.assertTrue(machine.tier == MachineTier.BASIC && machine.isFormed(), "upgraded without enough frames");
        assertHas(helper, player, ModItems.MACHINE_FRAME_STEEL.get(), frames - 1);

        player.getInventory().setItem(5, new ItemStack(ModItems.MACHINE_FRAME_STEEL.get(), frames + 2));
        helper.assertTrue(BuildGunItem.tryUpgrade(player, gun, helper.getLevel(), clicked), "not upgraded");
        assertHas(helper, player, ModItems.MACHINE_FRAME_STEEL.get(), 2);
        assertHas(helper, player, ModItems.MACHINE_FRAME.get(), frames);
        helper.assertTrue(helper.getBlockEntity(at, ConstructorBlockEntity.class) == machine && machine.isFormed() && machine.tier == MachineTier.STEEL, "the machine is gone or has the old tier");
        helper.assertTrue(cable.equals(machine.getSelectedRecipe()) && machine.inventory.countItem(ModItems.WIRE.get()) == 9 && machine.clock().speed() == 150_00, "it lost its recipe, contents or speed");
        helper.assertTrue(helper.getBlockState(at).getValue(AbstractMultiblockControllerBlock.TIER) == MachineTier.STEEL, "looks like the old tier");
        PowerPoleBlockEntity pole = helper.getBlockEntity(poleAt, PowerPoleBlockEntity.class);
        helper.onEachTick(() -> pole.energyCap.set(pole.energyCap.getCapacityAsInt()));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(machine.inventory.getItem(machine.outputSlot()).is(ModItems.CABLE.get()), "it does not work, or lost its wire"))
                .thenExecute(() -> {
                    helper.assertItemEntityNotPresent(ModItems.MACHINE_FRAME.get(), at, 6);
                    player.getInventory().clearContent();
                    player.setItemInHand(InteractionHand.MAIN_HAND, gun);
                    BuildGunItem.dismantle(player, clicked);
                    assertHas(helper, player, ModItems.MACHINE_FRAME_STEEL.get(), frames);
                    assertHas(helper, player, ModItems.POWER_SHARD.get(), 1);
                })
                .thenSucceed();
    }

    /** Places a beacon that belongs to {@code player}, with some power. */
    private static FactoryBeaconBlockEntity beacon(GameTestHelper helper, BlockPos pos, Player player, int power) {
        placeAs(helper, helper.getLevel(), helper.absolutePos(pos), ModBlocks.FACTORY_BEACON.get(), Direction.NORTH, player);
        FactoryBeaconBlockEntity beacon = helper.getBlockEntity(pos, FactoryBeaconBlockEntity.class);
        beacon.energyCap.set(power);
        return beacon;
    }

    private static void beaconsHoldChunks(GameTestHelper helper) {
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        ServerLevel level = helper.getLevel();
        int most = Config.BEACONS.get();
        BlockPos first = BlockPos.ZERO.above();
        ChunkPos own = ChunkPos.containing(helper.absolutePos(first)), last = ChunkPos.containing(helper.absolutePos(first.east(most)));
        FactoryBeaconBlockEntity old = beacon(helper, first, player, 2 * Config.powerUse(FactoryBeaconBlockEntity.POWER));
        // one from 1.0.0 held 5 by 5 chunks and didn't save which
        CompoundTag saved = old.saveWithoutMetadata(level.registryAccess());
        saved.remove("held");
        old.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), saved));
        ChunkPos corner = new ChunkPos(own.x() + 2, own.z() + 2);
        FactoryBeaconBlockEntity.TICKETS.forceChunk(level, helper.absolutePos(first), corner.x(), corner.z(), true, false);
        helper.runAfterDelay(5, () -> {
            helper.assertBlockProperty(first, Running.LIT, true);
            helper.assertTrue(holds(level, helper.absolutePos(first), own), "does not hold its own chunk");
            helper.assertTrue(!holds(level, helper.absolutePos(first), corner), "still holds a chunk from before");
            // one more than allowed
            for (int i = 1; i <= most; i++) beacon(helper, first.east(i), player, 2_000);
        });
        helper.runAfterDelay(10, () -> {
            for (int i = 0; i <= most; i++) helper.assertBlockProperty(first.east(i), Running.LIT, i < most);
            helper.assertTrue(helper.getBlockEntity(first.east(most), FactoryBeaconBlockEntity.class).energyCap.getAmountAsInt() == 2_000, "uses power although it may not work");
        });
        // the first runs out of power, goes on for a while, and then makes room for the last
        helper.runAfterDelay(150, () -> helper.assertBlockProperty(first, Running.LIT, true));
        helper.runAfterDelay(230, () -> {
            helper.assertBlockProperty(first, Running.LIT, false);
            helper.assertTrue(!holds(level, helper.absolutePos(first), own), "still holds chunks without power");
            helper.assertBlockProperty(first.east(most), Running.LIT, true);
            helper.destroyBlock(first.east(most));
            helper.assertTrue(!holds(level, helper.absolutePos(first.east(most)), last), "still holds chunks although it was broken");
            for (int i = 0; i < most; i++) helper.destroyBlock(first.east(i));
            helper.succeed();
        });
    }

    private static boolean holds(ServerLevel level, BlockPos beacon, ChunkPos chunk) {
        // letting go says whether there was something to let go of
        boolean held = FactoryBeaconBlockEntity.TICKETS.forceChunk(level, beacon, chunk.x(), chunk.z(), false, false);
        if (held) FactoryBeaconBlockEntity.TICKETS.forceChunk(level, beacon, chunk.x(), chunk.z(), true, false);
        return held;
    }

    private static void marketTrades(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = builder(helper);
        player.setUUID(UUID.randomUUID());
        BlockPos at = new BlockPos(3, 1, 3), chest = at.north(2);
        placeAs(helper, level, helper.absolutePos(at), ModBlocks.MARKET.get(), Direction.NORTH, player);
        belt(helper, at.north(), Direction.NORTH);
        helper.setBlock(chest, Blocks.CHEST);
        belt(helper, at.south(), Direction.NORTH);
        belt(helper, at.east(), Direction.WEST);
        MarketBlockEntity market = helper.getBlockEntity(at, MarketBlockEntity.class);
        DimensionalStorage.Store store = DimensionalStorage.of(player);
        Item screw = ModItems.SCREW.get(), rotor = ModItems.ROTOR.get();
        Market.Offer screws = Market.offers(level).get(screw), rotors = Market.offers(level).get(rotor);
        helper.getBlockEntity(at.south(), ConveyorBlockEntity.class).setItem(0, new ItemStack(screw));
        helper.getBlockEntity(at.east(), ConveyorBlockEntity.class).setItem(0, new ItemStack(rotor));
        MarketMenu menu = new MarketMenu(1, player.getInventory(), market, List.copyOf(Market.offers(level).values()));
        int button = menu.offers.indexOf(screws) + 1;
        helper.assertTrue(!menu.clickMenuButton(player, button), "sells what was never delivered");
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(store.credits() == 0 && market.problem() == MarketBlockEntity.Problem.POWER, "works without power");
            market.energyCap.set(2_000);
        });
        helper.runAfterDelay(110, () -> {
            helper.assertTrue(store.credits() == screws.value() + rotors.value() && store.hasDelivered(screw) && store.hasDelivered(rotor), "wrong credits: " + store.credits());
            helper.assertTrue(menu.credits() == store.credits(), "the menu shows other credits");
            ItemStack named = new ItemStack(screw);
            named.set(DataComponents.CUSTOM_NAME, Component.literal("Lucky"));
            helper.assertTrue(!market.canPlaceItem(0, named) && !market.canPlaceItem(0, new ItemStack(Items.DIRT)) && !market.canPlaceItem(0, new ItemStack(ModItems.POWER_SHARD.get())), "takes what it should not");
            store.deliver(Items.RAW_IRON);
            helper.assertTrue(!menu.clickMenuButton(player, menu.offers.indexOf(Market.offers(level).get(Items.RAW_IRON)) + 1), "sells raw ore");
            // enough for exactly two
            store.addCredits(2L * screws.price() - store.credits());
            market.energyCap.set(2_000);
            helper.assertTrue(menu.clickMenuButton(player, button) && market.buying() == screw && menu.buying() == screws, "does not buy");
        });
        for (int delay = 115; delay < 400; delay += 5) helper.runAfterDelay(delay, () -> market.energyCap.set(2_000));
        helper.runAfterDelay(150, () -> helper.assertTrue(store.credits() == 2 * screws.price(), "delivers too fast"));
        helper.runAfterDelay(400, () -> {
            helper.assertTrue(store.credits() == 0 && count(helper, chest, screw) == 2, "bought " + count(helper, chest, screw) + ", left " + store.credits());
            helper.assertTrue(market.problem() == MarketBlockEntity.Problem.CREDITS, "does not say what is missing");

            store.addCredits(100_000);
            helper.assertTrue(menu.credits() == 100_000, "large numbers arrive wrong: " + menu.credits());
            DimensionalStorage.Store loaded = DimensionalStorage.copyForTest(level.getServer()).storeOf(player.getUUID());
            helper.assertTrue(loaded.credits() == 100_000 && loaded.hasDelivered(screw) && !loaded.hasDelivered(Items.COAL), "credits are not saved");
            PlayerTeam team = level.getScoreboard().addPlayerTeam("market_test");
            level.getScoreboard().addPlayerToTeam(player.getScoreboardName(), team);
            helper.assertTrue(market.store() != store && market.store().credits() == 100_000 && market.store().hasDelivered(rotor) && store.credits() == 0, "a team does not share credits");
            level.getScoreboard().removePlayerTeam(team);
            helper.succeed();
        });
    }

    private static void marketPricesAddUp(GameTestHelper helper) {
        var offers = Market.offers(helper.getLevel());
        for (Item item : List.of(ModItems.UMBRITE_FRAGMENT.get(), ModItems.UMBRITE_FLUCTUATOR.get(), Items.RAW_IRON, Items.COAL)) {
            helper.assertTrue(offers.containsKey(item) && !offers.get(item).forSale(), item + " should be taken but not sold");
        }
        helper.assertTrue(!offers.containsKey(ModItems.POWER_SHARD.get()), "takes Power Shards");
        for (RecipeHolder<?> holder : helper.getLevel().recipeAccess().recipeMap().values()) {
            if (!(holder.value() instanceof MachineRecipe recipe) || recipe.result() == null || !isOurs(recipe.result().create().getItem())) continue;
            if (recipe.ingredients().stream().anyMatch(i -> i.ingredient().test(new ItemStack(ModItems.XENIUM.get())))) continue; // has no price itself
            ItemStack made = recipe.result().create();
            helper.assertTrue(offers.containsKey(made.getItem()), "no value for " + made.getItem());
            if (recipe instanceof RefineryRecipe) continue; // the fluid is not bought
            // making something of bought parts must not pay
            long cost = 0;
            boolean buyable = true;
            for (SizedIngredient needed : recipe.ingredients()) {
                OptionalInt cheapest = needed.ingredient().items().map(i -> offers.get(i.value())).filter(o -> o != null && o.forSale()).mapToInt(Market.Offer::price).min();
                buyable &= cheapest.isPresent();
                cost += (long) needed.count() * cheapest.orElse(0);
            }
            long pays = (long) made.getCount() * offers.get(made.getItem()).value();
            helper.assertTrue(!buyable || pays * 2 < cost, holder.id().identifier() + " makes credits: " + cost + " for " + pays);
        }
        helper.succeed();
    }

    private static void averagesForget(GameTestHelper helper) {
        Running running = new Running();
        for (int i = 0; i < 600; i++) running.count(i % 2 * 100, i % 2 == 0 ? Running.Stop.NO_ROOM : null);
        helper.assertTrue(running.busy() == 0.5 && running.stop() == Running.Stop.NO_ROOM, "half the time is " + running.busy());
        for (int i = 0; i < 1_190; i++) running.count(100, null);
        helper.assertTrue(running.busy() > 0.99 && running.busy() <= 1 && running.stop() == null, "still remembers the stop: " + running.busy());
        for (int i = 0; i < 5_003; i++) running.count(0, Running.Stop.NO_POWER);
        helper.assertTrue(running.busy() == 0 && running.stop() == Running.Stop.NO_POWER, "still remembers the work: " + running.busy());
        Average average = new Average();
        for (int i = 0; i < 3_007; i++) average.add(250);
        helper.assertTrue(average.get() == 250, "a steady 250 is " + average.get());
        helper.succeed();
    }

    private static Overview.Rate rate(GameTestHelper helper, Overview overview, Item item) {
        return overview.rates().stream().filter(r -> r.thing().item().is(item)).findFirst().orElseThrow(() -> helper.assertionException("nothing about " + item));
    }

    private static Overview.Group group(GameTestHelper helper, Overview overview, Block block) {
        return overview.groups().stream().filter(g -> g.icon().is(block.asItem())).findFirst().orElseThrow(() -> helper.assertionException("nothing about " + block));
    }

    /** Burner → pole → pole → Smelter and two Constructors, and a pole with a Smelter that isn't wired to them. */
    private static void overviewAddsUp(GameTestHelper helper) {
        BlockPos source = new BlockPos(0, 1, 0), poleA = new BlockPos(2, 1, 0), poleB = new BlockPos(6, 1, 2), other = new BlockPos(13, 1, 8);
        BiomassBurnerBlockEntity burner = burner(helper, source);
        for (BlockPos pole : List.of(poleA, poleB, other)) helper.setBlock(pole, ModBlocks.POWER_POLE.get());
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, new BlockPos(5, 1, 5), SmelterBlockEntity.class);
        ConstructorBlockEntity hungry = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC, new BlockPos(9, 1, 5), ConstructorBlockEntity.class);
        ConstructorBlockEntity full = build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC, new BlockPos(10, 1, 1), ConstructorBlockEntity.class);
        SmelterBlockEntity separate = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, new BlockPos(13, 1, 11), SmelterBlockEntity.class);
        Identifier rod = Identifier.fromNamespaceAndPath(SFactory.MODID, "construct_iron_rod");
        hungry.selectRecipe(rod);
        full.selectRecipe(rod);
        full.inventory.setItem(0, new ItemStack(Items.IRON_INGOT, 64));
        full.inventory.setItem(full.outputSlot(), new ItemStack(ModItems.IRON_ROD.get(), 64));
        smelter.inventory.setItem(0, new ItemStack(Items.RAW_IRON, 64));
        burner.inventory.setItem(0, new ItemStack(Items.COAL, 64));

        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 16));
        wire(helper, player, source, poleA, poleA, poleB, poleB, clickAt(helper, smelter), poleB, clickAt(helper, hungry), poleB, clickAt(helper, full));
        wire(helper, player, other, clickAt(helper, separate));
        PowerPoleBlockEntity pole = helper.getBlockEntity(poleA, PowerPoleBlockEntity.class);
        for (var machine : List.of(smelter, hungry, full)) machine.energyCap.set(2_000); // so that only work uses power
        int filled = 0;
        for (BlockPos at : List.of(poleA, poleB)) {
            PowerPoleBlockEntity filling = helper.getBlockEntity(at, PowerPoleBlockEntity.class);
            filling.energyCap.set(filling.energyCap.getCapacityAsInt());
            filled += filling.energyCap.getCapacityAsInt();
        }
        int poured = filled;
        helper.runAfterDelay(1_100, () -> {
            Overview overview = Overview.of(pole);
            helper.assertTrue(overview.power().poles() == 2 && overview.groups().stream().mapToInt(g -> g.positions().size()).sum() == 4,
                    "wrong buildings: " + overview.groups());
            double ingots = smelter.making().resultStack().getCount() * 1200 / smelter.making().ticks();
            double needed = hungry.making().ingredients().getFirst().count() * 1200 / hungry.making().ticks();
            Overview.Rate ingot = rate(helper, overview, Items.IRON_INGOT);
            helper.assertTrue(Math.abs(ingot.made() - ingots) < 0.5 && ingot.used() == 0 && Math.abs(ingot.wanted() - needed) < 0.01,
                    "ingots are wrong, expected " + ingots + " and " + needed + ": " + ingot);
            helper.assertTrue(Math.abs(rate(helper, overview, Items.RAW_IRON).used() - ingots) < 0.5 && rate(helper, overview, Items.COAL).used() >= 0, "raw iron is wrong");
            Overview.Group stopped = overview.groups().getFirst();
            helper.assertTrue(stopped.isBad() && stopped.busy() == 0, "what stands still is not first: " + overview.groups());
            for (ConstructorBlockEntity machine : List.of(hungry, full)) {
                Running.Stop stop = machine == full ? Running.Stop.NO_ROOM : Running.Stop.INGREDIENTS;
                helper.assertTrue(overview.groups().stream().anyMatch(g -> g.positions().equals(List.of(machine.getBlockPos())) && g.stop().equals(Optional.of(stop))),
                        "no " + stop + " in " + overview.groups());
            }
            Overview.Group fire = group(helper, overview, ModBlocks.BIOMASS_BURNER.get());
            helper.assertTrue(fire.stop().equals(Optional.of(Running.Stop.NOT_NEEDED)) && !fire.isBad() && fire.busy() > 0 && fire.busy() < 0.5, "the burner: " + fire);
            int power = smelter.mostPower(); // and filling the poles above counts as power made
            helper.assertTrue(overview.power().mostUsed() == power + hungry.mostPower() + full.mostPower() && overview.power().mostMade() == -burner.mostPower(), "wrong limits: " + overview.power());
            helper.assertTrue(Math.abs(overview.power().used() - power) <= 1 && Math.abs(overview.power().made() - power - poured / 1_100) <= 2, "expected " + power + " FE/t: " + overview.power());
            helper.assertTrue(Overview.of(helper.getBlockEntity(other, PowerPoleBlockEntity.class)).groups().size() == 1, "two lines are mixed");
            helper.assertTrue(overview.usedHistory().size() == PowerPoleBlockEntity.STEPS - 1 && overview.usedHistory().getLast() > 0
                    && overview.madeHistory().getLast() > 0, "no graph: " + overview.madeHistory() + " " + overview.usedHistory());

            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess(), ConnectionType.NEOFORGE);
            Overview.STREAM_CODEC.encode(buf, overview);
            Overview received = Overview.STREAM_CODEC.decode(buf);
            helper.assertTrue(received.rates().equals(overview.rates()) && received.power().equals(overview.power()) && received.groups().size() == overview.groups().size(), "arrives differently");
            helper.succeed();
        });
    }

    /** Where to click a machine to wire it. */
    private static BlockPos clickAt(GameTestHelper helper, MultiblockBE machine) { return helper.relativePos(machine.getBlockPos()); }

    private static void buildingsSayWhyTheyStop(GameTestHelper helper) {
        BlockPos noNode = new BlockPos(0, 1, 0), noPower = new BlockPos(2, 1, 0), dry = new BlockPos(4, 1, 0), packager = new BlockPos(6, 1, 0), dark = new BlockPos(8, 1, 0);
        BlockPos noOil = new BlockPos(0, 1, 3), fullMiner = new BlockPos(2, 1, 3);
        helper.setBlock(noNode, ModBlocks.MINER_MK1.get());
        for (BlockPos pos : List.of(noPower, fullMiner)) {
            helper.setBlock(pos.below(), ModBlocks.IRON_RESOURCE_NODE.get());
            helper.setBlock(pos, ModBlocks.MINER_MK1.get());
        }
        MinerBlockEntity digger = helper.getBlockEntity(fullMiner, MinerBlockEntity.class);
        for (int slot = 0; slot < MinerBlockEntity.OUTPUT_SLOTS; slot++) digger.inventory.setItem(slot, new ItemStack(Items.DIRT, 64));
        helper.setBlock(dry, ModBlocks.FLUID_EXTRACTOR.get());
        helper.setBlock(noOil, ModBlocks.OIL_EXTRACTOR.get());
        helper.setBlock(packager, ModBlocks.PACKAGER.get());
        helper.getBlockEntity(packager, PackagerBlockEntity.class).setItem(PackagerBlockEntity.IN, new ItemStack(Items.BUCKET));
        helper.setBlock(dark, ModBlocks.SOLAR_PANEL.get());
        helper.setBlock(dark.above(), Blocks.STONE);
        BiomassBurnerBlockEntity burner = burner(helper, new BlockPos(6, 1, 4));
        CoalGeneratorBlockEntity coal = build(helper, ModBlocks.COAL_GENERATOR.get(), MachineTier.REINFORCED, new BlockPos(11, 1, 4), CoalGeneratorBlockEntity.class);
        helper.runAfterDelay(30, () -> {
            Map<BlockPos, Running.Stop> expected = Map.of(noNode, Running.Stop.NO_NODE, noPower, Running.Stop.NO_POWER, fullMiner, Running.Stop.NO_ROOM,
                    dry, Running.Stop.NO_SOURCES, noOil, Running.Stop.NO_NODE, packager, Running.Stop.FLUID, dark, Running.Stop.NO_SUN,
                    helper.relativePos(burner.getBlockPos()), Running.Stop.FUEL, helper.relativePos(coal.getBlockPos()), Running.Stop.WATER);
            expected.forEach((pos, stop) -> {
                Running.Stop said = ((Monitored) helper.getLevel().getBlockEntity(helper.absolutePos(pos))).running().stop();
                helper.assertTrue(said == stop, helper.getBlockState(pos).getBlock() + " says " + said + " instead of " + stop);
            });
            helper.succeed();
        });
    }

    /** Stands for machines of other mods, which are by position: one that takes 40 FE at a time from the south only. */
    private static final Map<BlockPos, SimpleEnergyHandler> OTHER_MOD = new HashMap<>();

    private static void registerOtherMod(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.Energy.BLOCK, (level, pos, state, be, side) -> side == Direction.SOUTH ? OTHER_MOD.computeIfAbsent(pos, p -> new SimpleEnergyHandler(100_000, 40, 0)) : null,
                Blocks.LODESTONE);
    }

    /** A generator that only pushes → interface → pole → interface → machine with power on one side, and a Pump wired to the pole. */
    private static void otherModsJoinTheLine(GameTestHelper helper) {
        BlockPos generator = new BlockPos(0, 1, 0), in = generator.south(), pole = new BlockPos(3, 1, 3), machine = new BlockPos(6, 1, 0), out = machine.south(), pump = new BlockPos(6, 1, 5);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 7, 3, 6)) helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(generator, Blocks.IRON_BLOCK);
        helper.setBlock(machine, Blocks.LODESTONE);
        helper.setBlock(pump, ModBlocks.PUMP.get());
        helper.setBlock(pole, ModBlocks.POWER_POLE.get());
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_INTERFACE.get(), 2));
        for (BlockPos at : List.of(generator, machine)) place(helper, player, player.getMainHandItem(), at, Direction.SOUTH);
        helper.assertTrue(helper.getBlockState(in).getValue(PowerInterfaceBlock.FACING) == Direction.NORTH, "does not face the machine");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get(), 16));
        wire(helper, player, machine, pole); // the machine has no power without a side, so this only starts at the pole
        wire(helper, player, in, pole, out, pole, pump);
        PowerPoleBlockEntity middle = helper.getBlockEntity(pole, PowerPoleBlockEntity.class);
        helper.assertTrue(middle.connections.size() == 3, "not wired: " + middle.connections);
        helper.assertTrue(helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(in), Direction.EAST) == null, "others can use the interface");

        for (int tick = 0; tick < 300; tick++) {
            helper.runAfterDelay(tick, () -> {
                EnergyHandler power = helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(in), Direction.NORTH);
                try (Transaction tx = Transaction.openRoot()) {
                    power.insert(100, tx);
                    tx.commit();
                }
            });
        }
        helper.runAfterDelay(299, () -> {
            Overview overview = Overview.of(middle);
            int made = group(helper, overview, Blocks.IRON_BLOCK).power().orElseThrow(), used = group(helper, overview, Blocks.LODESTONE).power().orElseThrow();
            helper.assertTrue(made >= 40 && made < 90 && Math.abs(used + 40) <= 1, "expected only what is used of 100, and -40 FE/t: " + overview.groups());
            helper.assertTrue(OTHER_MOD.get(helper.absolutePos(machine)).getAmountAsInt() > 11_000, "the machine got too little");
            helper.assertTrue(overview.power().stored() < 1_000, "the line is a battery: " + overview.power());
            helper.assertTrue(overview.groups().size() == 3 && group(helper, overview, ModBlocks.PUMP.get()).power().isPresent(), "wrong machines: " + overview.groups());
            helper.assertTrue(Math.abs(overview.power().made() - made) <= 1 && overview.power().mostMade() >= made - 1 && overview.power().mostUsed() >= 40, "wrong totals: " + overview.power());
            String said = helper.getBlockEntity(in, PowerInterfaceBlockEntity.class).describe().getString();
            helper.assertTrue(said.endsWith(" makes " + made + " FE/t"), said);

            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess(), ConnectionType.NEOFORGE);
            Overview.STREAM_CODEC.encode(buf, overview);
            helper.assertTrue(Overview.STREAM_CODEC.decode(buf).groups().stream().map(Overview.Group::power).toList().equals(overview.groups().stream().map(Overview.Group::power).toList()), "arrives differently");
            helper.setBlock(machine, Blocks.AIR);
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(Overview.of(middle).groups().size() == 2, "a removed machine is still there");
                helper.succeed();
            });
        });
    }

    /** Each building stands beside a redstone block that goes away after a while. */
    private static void redstoneStopsBuildings(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 12, 4, 9)) helper.setBlock(pos, Blocks.AIR);
        List<BlockPos> signals = new ArrayList<>();
        Map<BlockPos, Running.Stop> after = new HashMap<>(); // what is wrong once the signal is gone
        helper.setBlock(new BlockPos(0, 0, 0), ModBlocks.IRON_RESOURCE_NODE.get());
        after.put(new BlockPos(0, 1, 0), Running.Stop.NO_POWER);
        after.put(new BlockPos(2, 1, 0), Running.Stop.NO_SOURCES);
        after.put(new BlockPos(4, 1, 0), Running.Stop.INGREDIENTS);
        after.put(new BlockPos(6, 1, 0), Running.Stop.NO_POWER);
        List<Block> blocks = List.of(ModBlocks.MINER_MK1.get(), ModBlocks.FLUID_EXTRACTOR.get(), ModBlocks.PACKAGER.get(), ModBlocks.MARKET.get());
        for (int i = 0; i < blocks.size(); i++) {
            helper.setBlock(new BlockPos(2 * i, 1, 0), blocks.get(i));
            signals.add(new BlockPos(2 * i, 2, 0));
        }
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, new BlockPos(1, 1, 4), SmelterBlockEntity.class);
        smelter.inventory.setItem(0, new ItemStack(Items.RAW_IRON, 64));
        helper.onEachTick(() -> smelter.energyCap.set(smelter.energyCap.getCapacityAsInt()));
        BiomassBurnerBlockEntity burner = burner(helper, new BlockPos(6, 1, 4));
        burner.inventory.setItem(0, new ItemStack(Items.OAK_LOG, 64));
        for (MultiblockBE machine : List.of(smelter, burner)) { // on top of a frame
            signals.add(helper.relativePos(machine.structurePositions.stream().max(Comparator.comparingInt(BlockPos::getY)).orElseThrow().above()));
        }

        BlockPos belt = new BlockPos(9, 1, 0), valve = new BlockPos(10, 1, 4);
        belt(helper, belt, Direction.EAST);
        ConveyorBlockEntity riding = helper.getBlockEntity(belt, ConveyorBlockEntity.class);
        riding.items.add(new ConveyorBlockEntity.BeltItem(new ItemStack(Items.COAL), 0.2f));
        buffer(helper, valve.west(), Fluids.WATER, 400);
        pipe(helper, valve, ModBlocks.VALVE.get(), Direction.EAST);
        FluidBufferBlockEntity target = buffer(helper, valve.east(), Fluids.WATER, 0);
        signals.add(belt.below());
        signals.add(valve.above());

        signals.forEach(pos -> helper.setBlock(pos, Blocks.REDSTONE_BLOCK));
        helper.runAfterDelay(60, () -> {
            for (BlockPos pos : after.keySet()) {
                Running.Stop said = ((Monitored) helper.getLevel().getBlockEntity(helper.absolutePos(pos))).running().stop();
                helper.assertTrue(said == Running.Stop.REDSTONE, helper.getBlockState(pos).getBlock() + " says " + said);
            }
            helper.assertTrue(smelter.running().stop() == Running.Stop.REDSTONE && smelter.inventory.getItem(0).getCount() == 64, "the smelter runs");
            helper.assertTrue(burner.running().stop() == Running.Stop.REDSTONE && burner.inventory.getItem(0).getCount() == 64, "the burner burns");
            helper.assertTrue(riding.items.getFirst().progress == 0.2f, "the belt runs");
            helper.assertTrue(stored(target) == 0, "the valve is open");
            signals.forEach(pos -> helper.setBlock(pos, Blocks.AIR));
        });
        helper.runAfterDelay(200, () -> {
            after.forEach((pos, stop) -> {
                Running.Stop said = ((Monitored) helper.getLevel().getBlockEntity(helper.absolutePos(pos))).running().stop();
                helper.assertTrue(said == stop, helper.getBlockState(pos).getBlock() + " says " + said + " instead of " + stop);
            });
            helper.assertTrue(smelter.inventory.getItem(0).getCount() < 64, "the smelter stays off");
            helper.assertTrue(burner.energyCap.getAmountAsInt() > 0, "the burner stays off");
            helper.assertTrue(riding.items.isEmpty() || riding.items.getFirst().progress == 1, "the belt stands still");
            helper.assertTrue(stored(target) > 0, "the valve stays shut");
            helper.succeed();
        });
    }

    /** A truck takes fuel by hand, and stations beside it fill it or empty it onto the belt at their front. */
    private static void trucksLoadAndUnload(GameTestHelper helper) {
        tickEntities(helper);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 4, 8)) helper.setBlock(pos, Blocks.AIR);
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 8, 0, 8)) helper.setBlock(pos, Blocks.STONE);
        BlockPos loader = new BlockPos(1, 1, 4), unloader = new BlockPos(7, 1, 4), chest = unloader.north();
        helper.setBlock(loader, ModBlocks.TRUCK_STATION.get().defaultBlockState().setValue(StorageContainerBlock.FACING, Direction.NORTH));
        helper.setBlock(unloader, ModBlocks.TRUCK_STATION.get().defaultBlockState().setValue(StorageContainerBlock.FACING, Direction.NORTH).setValue(TruckStationBlock.UNLOADING, true));
        helper.setBlock(chest, Blocks.CHEST);
        Truck truck = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(3, 1, 4));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COAL, 30));
        truck.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(truck.fuel() == 20 * 1600 && player.getMainHandItem().getCount() == 10, "took " + truck.fuel() + " fuel");
        TruckStationBlockEntity station = helper.getBlockEntity(loader, TruckStationBlockEntity.class);
        station.setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(truck.countItem(Items.COBBLESTONE) == 64 && station.isEmpty(), "not loaded: " + truck.countItem(Items.COBBLESTONE));
            Vec3 to = helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(5, 1, 4))); // by the unloader only
            truck.teleportTo(to.x, to.y, to.z);
        });
        helper.runAfterDelay(40, () -> {
            int chested = helper.getBlockEntity(chest, ChestBlockEntity.class).countItem(Items.COBBLESTONE);
            helper.assertTrue(truck.isEmpty() && chested > 0 && chested + helper.getBlockEntity(unloader, TruckStationBlockEntity.class).countItem(Items.COBBLESTONE) == 64,
                    "not unloaded: " + truck.countItem(Items.COBBLESTONE) + " left, " + chested + " in the chest, truck at " + helper.relativeVec(truck.position()));
            helper.succeed();
        });
    }

    /** Sneaking and using a station switches it from loading to unloading to refueling, which only fills the tank, never the cargo. */
    private static void stationsRefuelTrucks(GameTestHelper helper) {
        tickEntities(helper);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 4, 8)) helper.setBlock(pos, Blocks.AIR);
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 8, 0, 8)) helper.setBlock(pos, Blocks.STONE);
        BlockPos pump = new BlockPos(1, 1, 4);
        helper.setBlock(pump, ModBlocks.TRUCK_STATION.get().defaultBlockState());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        helper.useBlock(pump, player);
        helper.assertTrue(helper.getBlockState(pump).getValue(TruckStationBlock.UNLOADING), "doesn't unload after one click");
        helper.useBlock(pump, player);
        helper.assertTrue(helper.getBlockState(pump).getValue(TruckStationBlock.REFUELING) && !helper.getBlockState(pump).getValue(TruckStationBlock.UNLOADING), "doesn't refuel after two");
        TruckStationBlockEntity station = helper.getBlockEntity(pump, TruckStationBlockEntity.class);
        station.setItem(0, new ItemStack(Items.COBBLESTONE, 5));
        station.setItem(1, new ItemStack(Items.LAVA_BUCKET));
        station.setItem(2, new ItemStack(Items.COAL, 30));
        Truck truck = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(3, 1, 4));
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(truck.fuel() == Truck.FUEL_CAPACITY && truck.isEmpty(), "fuel " + truck.fuel() + ", cargo empty: " + truck.isEmpty());
            helper.assertTrue(station.countItem(Items.COAL) == 10 && station.countItem(Items.COBBLESTONE) == 5 && station.countItem(Items.LAVA_BUCKET) == 1,
                    "station kept " + station.countItem(Items.COAL) + " coal");
            helper.assertTrue(helper.absolutePos(pump).equals(truck.refuelStop()), "the truck forgot its station");
            helper.useBlock(pump, player);
            BlockState loads = helper.getBlockState(pump);
            helper.assertTrue(!loads.getValue(TruckStationBlock.UNLOADING) && !loads.getValue(TruckStationBlock.REFUELING), "doesn't load after three");
            helper.succeed();
        });
    }

    /** A truck in unloaded land takes fuel from the station it knows, once, and only what fits. */
    private static void stationsRefuelUnloadedTrucks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pump = helper.absolutePos(new BlockPos(4, 1, 4)).north(3000);
        level.setBlockAndUpdate(pump, ModBlocks.TRUCK_STATION.get().defaultBlockState().setValue(TruckStationBlock.REFUELING, true));
        ((TruckStationBlockEntity) level.getBlockEntity(pump)).setItem(0, new ItemStack(Items.COAL, 64));
        List<Vec3> route = new ArrayList<>();
        for (int i = 0; i < 24; i++) route.add(Vec3.atBottomCenterOf(pump).add(3 * Math.cos(i * Math.PI / 12) + 3, 0, 3 * Math.sin(i * Math.PI / 12)));
        Truck truck = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(3, 1, 4));
        truck.setRoute(route);
        truck.setFuel(100); // for less than two loops
        truck.setRefuelStop(pump);
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(!level.isLoaded(pump), "the station is still loaded");
            truck.leave(level);
        });
        helper.runAfterDelay(200, () -> {
            helper.assertTrue(!level.isLoaded(pump), "the station stays loaded");
            int left = ((TruckStationBlockEntity) level.getBlockEntity(pump)).countItem(Items.COAL);
            helper.assertTrue(left == 45, left + " coal left"); // 19 fit beside what it still had
            helper.succeed();
        });
    }

    /** In the chunks around those of a Factory Beacon blocks run but entities don't: the stations there serve a truck all the same. */
    private static void stationsServeBesideLoadedLand(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ChunkPos chunk = ChunkPos.containing(helper.absolutePos(BlockPos.ZERO).south(3000));
        BlockPos corner = new BlockPos(chunk.getMinBlockX(), helper.absolutePos(BlockPos.ZERO).getY() + 1, chunk.getMinBlockZ());
        BlockPos loader = corner.offset(2, 0, 8), unloader = corner.offset(14, 0, 8), pump = corner.offset(8, 0, 2);
        BlockState station = ModBlocks.TRUCK_STATION.get().defaultBlockState();
        level.setBlockAndUpdate(loader, station);
        level.setBlockAndUpdate(unloader, station.setValue(TruckStationBlock.UNLOADING, true));
        level.setBlockAndUpdate(pump, station.setValue(TruckStationBlock.REFUELING, true));
        ((TruckStationBlockEntity) level.getBlockEntity(loader)).setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        ((TruckStationBlockEntity) level.getBlockEntity(pump)).setItem(0, new ItemStack(Items.COAL, 64));
        FactoryBeaconBlockEntity.TICKETS.forceChunk(level, corner, chunk.x() + 1, chunk.z(), true, false);
        List<Vec3> route = new ArrayList<>();
        for (int i = 0; i < 28; i++) route.add(Vec3.atBottomCenterOf(corner.offset(8, 0, 8)).add(4.5 * Math.cos(i * Math.PI / 14), 0, 4.5 * Math.sin(i * Math.PI / 14)));
        Truck truck = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(3, 1, 4));
        truck.setRoute(route);
        truck.setFuel(100);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(level.shouldTickBlocksAt(loader), "blocks don't run there yet"))
                .thenExecute(() -> {
                    helper.assertTrue(!level.isPositionEntityTicking(loader), "entities run there");
                    truck.leave(level);
                })
                .thenWaitUntil(() -> {
                    int coal = ((TruckStationBlockEntity) level.getBlockEntity(pump)).countItem(Items.COAL);
                    int left = ((TruckStationBlockEntity) level.getBlockEntity(loader)).countItem(Items.COBBLESTONE);
                    int there = ((TruckStationBlockEntity) level.getBlockEntity(unloader)).countItem(Items.COBBLESTONE);
                    helper.assertTrue(coal < 64 && left == 0 && there == 64, coal + " coal left, " + left + " items not loaded, " + there + " unloaded");
                })
                .thenExecute(() -> FactoryBeaconBlockEntity.TICKETS.forceChunk(level, corner, chunk.x() + 1, chunk.z(), false, false))
                .thenSucceed();
    }

    /** A truck on its route waits at an empty station with a redstone signal, and goes on without it. */
    private static void poweredStationsHoldTrucks(GameTestHelper helper) {
        tickEntities(helper);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 4, 8)) helper.setBlock(pos, Blocks.AIR);
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 8, 0, 8)) helper.setBlock(pos, Blocks.STONE);
        helper.setBlock(new BlockPos(4, 1, 4), ModBlocks.TRUCK_STATION.get().defaultBlockState());
        BlockPos power = new BlockPos(4, 2, 4);
        helper.setBlock(power, Blocks.REDSTONE_BLOCK);
        List<Vec3> route = new ArrayList<>();
        for (int i = 0; i < 24; i++) route.add(helper.absoluteVec(new Vec3(4.5 + 3 * Math.cos(i * Math.PI / 12), 1, 4.5 + 3 * Math.sin(i * Math.PI / 12))));
        Truck truck = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(7, 1, 4));
        truck.setRoute(route);
        truck.setFuel(10_000);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(truck.tickCount > 40, "the chunk doesn't tick yet"))
                .thenExecute(() -> {
                    helper.assertTrue(!truck.isRemoved() && truck.fuel() > 9_990, "drove off a powered station: fuel " + truck.fuel());
                    helper.setBlock(power, Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(truck.fuel() < 9_970, "still held without a signal: fuel " + truck.fuel()))
                .thenSucceed();
    }

    /** A truck with a route and no driver drives it, also after it was taken out of the world and brought back, with its cargo. */
    private static void trucksDriveTheirRoute(GameTestHelper helper) {
        tickEntities(helper);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 4, 8)) helper.setBlock(pos, Blocks.AIR);
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 8, 0, 8)) helper.setBlock(pos, Blocks.STONE);
        List<Vec3> route = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            double angle = i * Math.PI * 2 / 24;
            route.add(helper.absoluteVec(new Vec3(4.5 + 3 * Math.cos(angle), 1, 4.5 + 3 * Math.sin(angle))));
        }
        Truck truck = helper.spawn(ModEntities.TRUCK.get(), new BlockPos(7, 1, 4));
        truck.setRoute(route);
        truck.setItem(0, new ItemStack(Items.COBBLESTONE, 33));
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COAL));
        truck.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        truck.leave(helper.getLevel());
        AABB area = new AABB(helper.absoluteVec(Vec3.ZERO), helper.absoluteVec(new Vec3(9, 5, 9)));
        helper.succeedWhen(() -> { // once the forced chunks tick, which can take a while when many tests run
            List<Truck> back = helper.getLevel().getEntitiesOfClass(Truck.class, area);
            helper.assertTrue(back.size() == 1 && back.getFirst().countItem(Items.COBBLESTONE) == 33 && back.getFirst().route().size() == 24,
                    "not back as it was: " + back.size());
            helper.assertTrue(back.getFirst().fuel() < 1600 && back.getFirst().next() != 0, "didn't drive: point " + back.getFirst().next() + ", fuel " + back.getFirst().fuel());
        });
    }

    /** Storage takes items from belts, puts them out of its front, and keeps them when broken; it doesn't go into itself. */
    private static void storageKeepsAndGives(GameTestHelper helper) {
        BlockPos bin = new BlockPos(1, 1, 1), container = new BlockPos(4, 1, 1), chest = bin.north();
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 5, 2, 2)) helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(bin, ModBlocks.BULK_BIN.get().defaultBlockState().setValue(BulkBinBlock.FACING, Direction.NORTH));
        helper.setBlock(container, ModBlocks.STORAGE_CONTAINER.get().defaultBlockState().setValue(StorageContainerBlock.FACING, Direction.NORTH));
        BulkBinBlockEntity bins = helper.getBlockEntity(bin, BulkBinBlockEntity.class);
        ServerLevel level = helper.getLevel();
        BlockPos at = helper.absolutePos(bin);
        helper.assertTrue(Transfer.pushItem(level, at, Direction.NORTH, new ItemStack(Items.COBBLESTONE))
                && !Transfer.pushItem(level, at, Direction.NORTH, new ItemStack(Items.DIRT)), "takes the wrong items");
        helper.assertTrue(bins.add(new ItemStack(Items.COBBLESTONE, 99)) == 99 && bins.count() == 100, "holds " + bins.count());
        bins.add(new ItemStack(Items.COBBLESTONE, 99).copyWithCount(1)); // one more
        for (int i = 0; i < 100; i++) bins.add(new ItemStack(Items.COBBLESTONE, 99));
        helper.assertTrue(bins.count() == BulkBinBlockEntity.STACKS * 64, "holds more than it can: " + bins.count());
        List<ItemStack> drops = Block.getDrops(helper.getBlockState(bin), level, at, bins);
        int kept = drops.getFirst().getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemCopyStream().mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(drops.size() == 1 && kept == BulkBinBlockEntity.STACKS * 64, "kept " + kept + " of " + bins.count());
        helper.assertTrue(!bins.accepts(new ItemStack(ModItems.STORAGE_CONTAINER.get())), "takes storage");
        helper.assertTrue(!helper.getBlockEntity(container, StorageContainerBlockEntity.class).canPlaceItem(0, drops.getFirst()), "takes a full bin");
        helper.setBlock(chest, Blocks.CHEST);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(helper.getBlockEntity(chest, ChestBlockEntity.class).countItem(Items.COBBLESTONE) == 5 && bins.count() == BulkBinBlockEntity.STACKS * 64 - 5,
                    "does not put out of its front: " + bins.count());
            helper.succeed();
        });
    }

    /** A formed machine is solid only where its model is, so its low parts can be stepped on. */
    private static void machinesCollideLikeTheirModel(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(-1, 0, -1, 6, 4, 6)) helper.setBlock(pos, pos.getY() == 0 ? Blocks.STONE : Blocks.AIR);
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, new BlockPos(2, 1, 2), SmelterBlockEntity.class);
        List<Double> tops = smelter.structurePositions.stream()
                .map(pos -> helper.getLevel().getBlockState(pos).getCollisionShape(helper.getLevel(), pos))
                .map(shape -> shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y)).toList();
        helper.assertTrue(tops.stream().anyMatch(top -> top > 0 && top <= 0.5) && tops.stream().anyMatch(top -> top == 1), "wrong shapes, tops at " + tops);
        // seen from the front, the chimney stands at the back on the right; the cooler on the left is low
        Direction front = smelter.getBlockState().getValue(AbstractMultiblockControllerBlock.FACING);
        BlockPos above = smelter.getBlockPos().above().relative(front.getOpposite());
        BlockPos chimney = above.relative(front.getCounterClockWise()), cooler = above.relative(front.getClockWise());
        helper.assertTrue(helper.getLevel().getBlockState(chimney).getCollisionShape(helper.getLevel(), chimney).max(Direction.Axis.Y) == 1
                && helper.getLevel().getBlockState(cooler).getCollisionShape(helper.getLevel(), cooler).max(Direction.Axis.Y) <= 0.5, "the shape is turned the wrong way");
        helper.succeed();
    }

    private static void comparatorsReadBuildings(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(-1, 0, -1, 12, 4, 9)) helper.setBlock(pos, pos.getY() == 0 ? Blocks.STONE : Blocks.AIR);
        SmelterBlockEntity smelter = build(helper, ModBlocks.SMELTER_MK1.get(), MachineTier.BASIC, new BlockPos(3, 1, 4), SmelterBlockEntity.class);
        BlockPos miner = new BlockPos(8, 1, 0), pole = new BlockPos(8, 1, 4);
        helper.setBlock(miner, ModBlocks.MINER_MK1.get());
        helper.setBlock(pole, ModBlocks.POWER_POLE.get());
        BlockPos frame = helper.relativePos(smelter.structurePositions.stream().filter(p -> p.getY() == smelter.getBlockPos().getY()).max(Comparator.comparingInt(BlockPos::getX)).orElseThrow());
        List<BlockPos> comparators = List.of(frame.east(), miner.east(), pole.east());
        // a comparator faces what it reads
        comparators.forEach(pos -> helper.setBlock(pos, Blocks.COMPARATOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST)));
        int[] step = {0};
        Runnable check = () -> {
            int[] expected = step[0]++ == 0 ? new int[]{0, 0, 0} : new int[]{15, 15, 15};
            for (int i = 0; i < expected.length; i++) {
                int read = helper.getBlockEntity(comparators.get(i), ComparatorBlockEntity.class).getOutputSignal();
                helper.assertTrue(read == expected[i], "comparator " + i + " reads " + read + " instead of " + expected[i]);
            }
        };
        helper.runAfterDelay(10, () -> {
            check.run();
            smelter.inventory.setItem(smelter.outputSlot(), new ItemStack(Items.IRON_INGOT, 64));
            MinerBlockEntity digger = helper.getBlockEntity(miner, MinerBlockEntity.class);
            for (int slot = 0; slot < digger.inventory.getContainerSize(); slot++) digger.inventory.setItem(slot, new ItemStack(Items.DIRT, 64));
            PowerPoleBlockEntity power = helper.getBlockEntity(pole, PowerPoleBlockEntity.class);
            for (int tick = 0; tick <= 10; tick++) helper.runAfterDelay(tick, () -> power.energyCap.set(power.energyCap.getCapacityAsInt())); // more than is used
        });
        helper.runAfterDelay(20, () -> {
            check.run();
            helper.succeed();
        });
    }

    /** Twice the key takes down the last build, whatever it was made of, and gives everything back. */
    private static void undoTakesDownBuilds(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(-3, 0, -3, 9, 14, 9)) helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(new BlockPos(0, 0, 0), Blocks.STONE_BRICKS);
        build(helper, ModBlocks.CONSTRUCTOR_MK1.get(), MachineTier.BASIC, new BlockPos(1, 1, 1), ConstructorBlockEntity.class);
        BlockPos pole = new BlockPos(4, 1, 1), chest = new BlockPos(4, 1, 3);
        helper.setBlock(pole, ModBlocks.POWER_POLE.get());
        helper.setBlock(chest, Blocks.CHEST);
        helper.setBlock(new BlockPos(5, 1, 0), Blocks.STONE); // a player who digs it gets cobblestone
        helper.setBlock(new BlockPos(5, 1, 1), Blocks.WALL_TORCH.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        helper.setBlock(new BlockPos(5, 1, 3), Blocks.GLASS);
        helper.setBlock(new BlockPos(0, 0, 4), Blocks.STONE_BRICKS);
        helper.setBlock(new BlockPos(0, 1, 4), Blocks.OAK_DOOR);
        helper.setBlock(new BlockPos(0, 2, 4), Blocks.OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        BlockState bed = BuiltInRegistries.BLOCK.getValue(Identifier.parse("red_bed")).defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
        helper.setBlock(new BlockPos(2, 1, 4), bed);
        helper.setBlock(new BlockPos(3, 1, 4), bed.setValue(BlockStateProperties.BED_PART, BedPart.HEAD));
        helper.setBlock(new BlockPos(5, 1, 4), Blocks.OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, SlabType.DOUBLE));

        ServerPlayer player = builder(helper);
        player.snapTo(helper.absoluteVec(new Vec3(3, 5, 3)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POWER_WIRE.get()));
        wire(helper, player, pole, new BlockPos(1, 1, 1));
        ItemStack stack = new ItemStack(ModItems.BLUEPRINT.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        wire(helper, player, new BlockPos(0, 0, 0), new BlockPos(5, 1, 4), pole.above(2));
        BlueprintItem.act(player, BlueprintItem.Action.SAVE, "All");
        Blueprint blueprint = BlueprintItem.saved(stack);
        helper.assertTrue(blueprint != null && blueprint.parts().containsKey(bed.getBlock().asItem()) && blueprint.parts().containsKey(ModItems.POWER_WIRE.get()), "not saved: " + blueprint);

        BlockPos floor = new BlockPos(3, 7, 3);
        helper.setBlock(floor, Blocks.STONE_BRICKS);
        PlacementRotation.choose(player, Direction.NORTH);
        blueprint.parts().forEach((item, count) -> player.getInventory().add(new ItemStack(item, count)));
        wire(helper, player, floor);
        blueprint.parts().keySet().forEach(item -> assertHas(helper, player, item, 0));
        Blueprint.Placement at = blueprint.placement(helper.absolutePos(floor.above()), Direction.NORTH);
        List<BlockPos> built = new ArrayList<>();
        blueprint.forEach(at, (pos, state) -> built.add(pos));
        built.stream().filter(pos -> helper.getLevel().getBlockEntity(pos) instanceof ChestBlockEntity).forEach(pos ->
                ((ChestBlockEntity) helper.getLevel().getBlockEntity(pos)).setItem(0, new ItemStack(Items.COAL, 5)));

        BlockPos bricks = built.stream().filter(pos -> helper.getLevel().getBlockState(pos).is(Blocks.STONE_BRICKS)).findFirst().orElseThrow();

        // a machine after it, which goes first
        ItemStack gun = new ItemStack(ModItems.BUILD_GUN.get());
        BlockPos ground = new BlockPos(6, 0, 7);
        helper.setBlock(ground, Blocks.STONE_BRICKS);
        int frames = ModBlocks.SMELTER_MK1.get().getTemplate().entries().size() - 1;
        BuildGunItem.select(gun, MultiblockTemplates.ALL.indexOf(MultiblockTemplates.SMELTER), 0);
        player.getInventory().add(new ItemStack(ModBlocks.SMELTER_MK1.get()));
        player.getInventory().add(new ItemStack(ModItems.MACHINE_FRAME.get(), frames));
        ItemStack drawing = player.getMainHandItem();
        place(helper, player, gun, ground, Direction.UP);
        assertHas(helper, player, ModItems.MACHINE_FRAME.get(), 0);
        Undo.press(player);
        assertHas(helper, player, ModItems.MACHINE_FRAME.get(), 0); // only shown
        Undo.press(player);
        assertHas(helper, player, ModItems.MACHINE_FRAME.get(), frames);
        assertHas(helper, player, ModBlocks.SMELTER_MK1.get().asItem(), 1);
        helper.assertTrue(helper.getLevel().getBlockState(bricks).is(Blocks.STONE_BRICKS), "took two builds at once");

        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        Undo.press(player);
        Undo.press(player);
        helper.assertTrue(helper.getLevel().getBlockState(bricks).is(Blocks.STONE_BRICKS), "works without a tool");
        player.setItemInHand(InteractionHand.MAIN_HAND, drawing);
        Undo.press(player);
        Undo.press(player);
        blueprint.parts().forEach((item, count) -> assertHas(helper, player, item, count));
        assertHas(helper, player, Items.COAL, 5);
        assertHas(helper, player, Items.COBBLESTONE, 0);
        built.forEach(pos -> helper.assertTrue(helper.getLevel().getBlockState(pos).isAir(), helper.getLevel().getBlockState(pos) + " is still there"));
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(floor)).inflate(9)).isEmpty(), "something lies around");

        // a line of belts, of which one is gone and one was made faster
        helper.setBlock(new BlockPos(0, 10, 7), Blocks.CHEST);
        helper.setBlock(new BlockPos(6, 10, 7), Blocks.CHEST);
        player.getInventory().clearContent();
        ItemStack planner = new ItemStack(ModItems.CONVEYOR_PLANNER.get());
        player.getInventory().setItem(10, new ItemStack(ModItems.CONVEYOR_MK1.get(), 5));
        place(helper, player, planner, new BlockPos(0, 10, 7), Direction.EAST);
        place(helper, player, planner, new BlockPos(6, 10, 7), Direction.WEST);
        assertHas(helper, player, ModItems.CONVEYOR_MK1.get(), 0);
        helper.setBlock(new BlockPos(2, 10, 7), Blocks.DIRT);
        helper.setBlock(new BlockPos(3, 10, 7), ModBlocks.CONVEYOR_MK2.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST));
        Undo.press(player);
        Undo.press(player);
        assertHas(helper, player, ModItems.CONVEYOR_MK1.get(), 3);
        assertHas(helper, player, ModItems.CONVEYOR_MK2.get(), 1);
        helper.assertBlockPresent(Blocks.DIRT, new BlockPos(2, 10, 7));
        Undo.press(player); // nothing left
        helper.succeed();
    }

    /** A tree comes down from where it is cut, a log house doesn't, and each log takes fuel. */
    private static void chainsawFellsTrees(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 10, 8)) helper.setBlock(pos, Blocks.AIR);
        for (int y = 1; y <= 6; y++) helper.setBlock(new BlockPos(2, y, 2), Blocks.OAK_LOG);
        helper.setBlock(new BlockPos(3, 6, 2), Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        for (BlockPos pos : BlockPos.betweenClosed(1, 7, 1, 3, 7, 3)) helper.setBlock(pos, Blocks.OAK_LEAVES);
        for (int y = 1; y <= 3; y++) helper.setBlock(new BlockPos(6, y, 2), Blocks.SPRUCE_LOG); // a wall
        helper.setBlock(new BlockPos(6, 4, 2), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));

        ServerPlayer player = builder(helper);
        ItemStack saw = new ItemStack(ModItems.CHAINSAW.get()), coal = new ItemStack(Items.COAL, 20), bucket = new ItemStack(Items.LAVA_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, saw);
        helper.assertTrue(ChainsawItem.refuel(saw, coal, player) && coal.getCount() == 10 && ChainsawItem.fuel(saw) == ChainsawItem.CAPACITY, "took " + coal);
        saw.set(ModDataComponents.CHAINSAW_FUEL.get(), 1_000);
        helper.assertTrue(ChainsawItem.refuel(saw, bucket, player) && bucket.is(Items.LAVA_BUCKET), "burned the bucket");
        helper.assertTrue(!ChainsawItem.refuel(saw, new ItemStack(Items.STONE), player), "stone is fuel");

        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(2, 1, 2));
        for (int y = 2; y <= 6; y++) helper.assertBlockPresent(Blocks.AIR, new BlockPos(2, y, 2));
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(3, 6, 2));
        for (BlockPos pos : BlockPos.betweenClosed(1, 7, 1, 3, 7, 3)) helper.assertBlockPresent(Blocks.AIR, pos.immutable());
        helper.assertTrue(ChainsawItem.fuel(saw) == 1_000 - 6 * ChainsawItem.PER_LOG, "has " + ChainsawItem.fuel(saw) + " fuel left");
        helper.assertItemEntityCountIs(Items.OAK_LOG, new BlockPos(2, 4, 2), 8, 6);

        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(6, 1, 2)));
        helper.assertBlockPresent(Blocks.SPRUCE_LOG, new BlockPos(6, 2, 2));

        // a bush with one log, whose leaves touch those of the next bush
        helper.setBlock(new BlockPos(2, 1, 6), Blocks.OAK_LOG);
        helper.setBlock(new BlockPos(6, 1, 6), Blocks.OAK_LOG);
        for (int x = 3; x <= 5; x++) helper.setBlock(new BlockPos(x, 1, 6), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, Math.min(x - 2, 6 - x)));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 1, 6)));
        for (int x = 2; x <= 4; x++) helper.assertBlockPresent(Blocks.AIR, new BlockPos(x, 1, 6));
        helper.assertBlockPresent(Blocks.OAK_LEAVES, new BlockPos(5, 1, 6));
        player.setShiftKeyDown(true);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 1, 2)));
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(2, 1, 2));
        helper.succeed();
    }

    /** Thrown charges wait for the Detonator, then break what is around them; everything drops, machines and chests stay. */
    private static void blastChargesMine(GameTestHelper helper) {
        tickEntities(helper);
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 8, 8, 8)) helper.setBlock(pos, pos.getY() <= 6 ? Blocks.STONE : Blocks.AIR);
        BlockPos ore = new BlockPos(4, 5, 4), chest = new BlockPos(5, 5, 4), obsidian = new BlockPos(3, 5, 4), bedrock = new BlockPos(4, 5, 5);
        helper.setBlock(ore, Blocks.DIAMOND_ORE);
        helper.setBlock(chest, Blocks.CHEST);
        helper.setBlock(obsidian, Blocks.OBSIDIAN);
        helper.setBlock(bedrock, Blocks.BEDROCK);

        ServerPlayer player = builder(helper);
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 9, 4.5)), 0, 90); // looking straight down
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BLAST_CHARGE.get(), 2));
        player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "not thrown");
        Supplier<List<BlastCharge>> thrown = () -> helper.getLevel().getEntitiesOfClass(BlastCharge.class, new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(12));
        helper.startSequence().thenWaitUntil(() -> { // it only flies once the forced chunks tick, which can take a while when many tests run
            List<BlastCharge> charges = thrown.get();
            helper.assertTrue(charges.size() == 1 && charges.getFirst().getDeltaMovement().equals(Vec3.ZERO), "does not stick: " + charges);
        }).thenExecute(() -> {
            List<BlastCharge> charges = thrown.get();
            helper.assertBlockPresent(Blocks.STONE, new BlockPos(4, 6, 4)); // waits
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.DETONATOR.get()));
            player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            helper.assertTrue(charges.getFirst().isRemoved(), "did not go off");
            helper.assertBlockPresent(Blocks.AIR, new BlockPos(4, 6, 4));
            helper.assertBlockPresent(Blocks.AIR, ore);
            for (BlockPos stays : List.of(chest, obsidian, bedrock)) helper.assertTrue(!helper.getBlockState(stays).isAir(), stays + " was broken");
            AABB around = new AABB(helper.absolutePos(ore)).inflate(6);
            int cobble = helper.getLevel().getEntitiesOfClass(ItemEntity.class, around, e -> e.getItem().is(Items.COBBLESTONE)).stream().mapToInt(e -> e.getItem().getCount()).sum();
            helper.assertTrue(cobble > 20, "only " + cobble + " cobblestone dropped");
            helper.assertTrue(!helper.getLevel().getEntitiesOfClass(ItemEntity.class, around, e -> e.getItem().is(Items.DIAMOND)).isEmpty(), "no diamond");
            helper.succeed();
        });
    }

    /** The seed stays, water and power are used, and bone meal doubles a harvest. */
    private static void greenhouseGrows(GameTestHelper helper) {
        GreenhouseBlockEntity greenhouse = build(helper, ModBlocks.GREENHOUSE.get(), MachineTier.BASIC, new BlockPos(2, 2, 2), GreenhouseBlockEntity.class);
        try (Transaction tx = Transaction.openRoot()) {
            helper.assertTrue(greenhouse.tank(false).insert(0, FluidResource.of(Fluids.WATER), 1, tx) == 1, "takes no water before the seed");
        }
        helper.assertTrue(greenhouse.inventory.canPlaceItem(GreenhouseBlockEntity.SEED, new ItemStack(Items.WHEAT_SEEDS)) && !greenhouse.inventory.canPlaceItem(GreenhouseBlockEntity.SEED, new ItemStack(Items.DIRT)), "the wrong seeds");
        greenhouse.inventory.setItem(GreenhouseBlockEntity.SEED, new ItemStack(Items.WHEAT_SEEDS)); // picks grow_wheat
        greenhouse.inventory.setItem(GreenhouseBlockEntity.FERTILIZER, new ItemStack(Items.BONE_MEAL));
        greenhouse.tank(false).set(0, FluidResource.of(Fluids.WATER), 7_000);
        helper.onEachTick(() -> greenhouse.energyCap.set(1000));
        helper.runAfterDelay(650, () -> { // one harvest at basic speed takes 600 ticks
            helper.assertTrue(greenhouse.inventory.getItem(GreenhouseBlockEntity.SEED).is(Items.WHEAT_SEEDS), "the seed was used up");
            helper.assertTrue(greenhouse.inventory.getItem(GreenhouseBlockEntity.FERTILIZER).isEmpty(), "bone meal not used");
            helper.assertTrue(greenhouse.inventory.getItem(greenhouse.outputSlot()).getCount() == 4, "made " + greenhouse.inventory.getItem(greenhouse.outputSlot()));
            helper.assertTrue(greenhouse.tank(false).getAmountAsInt(0) == 2_000, "water left: " + greenhouse.tank(false).getAmountAsInt(0));
            helper.assertTrue(Running.Stop.INGREDIENTS.text.equals(greenhouse.problem()), "grows without water: " + greenhouse.problem());
            helper.succeed();
        });
    }

    /** Everything that does something has a page in the guide, and what the pages name exists. A wrong name only shows as red text in the game. */
    private static void guideIsComplete(GameTestHelper helper) {
        Map<String, String> pages = new HashMap<>();
        try (Stream<Path> files = Files.walk(Path.of(SFactory.class.getResource("/assets/sfactory/guides/sfactory/guide/index.md").toURI()).getParent())) {
            for (Path file : files.filter(f -> f.toString().endsWith(".md")).toList()) pages.put(file.getFileName().toString(), Files.readString(file).replace("\r", ""));
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException(e);
        }
        Set<Item> explained = new HashSet<>();
        pages.forEach((name, text) -> {
            String head = text.split("---\n")[1];
            for (String line : head.split("\n")) {
                if (line.startsWith("  - ")) helper.assertTrue(explained.add(guideItem(helper, name, line.substring(4))), line + " is in two pages, also in " + name);
                if (line.startsWith("  icon: ")) guideItem(helper, name, line.substring(8));
                if (line.startsWith("  parent: ")) helper.assertTrue(pages.containsKey(line.substring(10)), name + " has no parent" + line.substring(10));
            }
            Pattern.compile("\\]\\(([^)]+)\\)|SubPages id=\"([^\"]+)\"").matcher(text).results().map(m -> m.group(1) != null ? m.group(1) : m.group(2))
                    .forEach(link -> helper.assertTrue(pages.containsKey(link), name + " links to the missing page " + link));
        });
        Set<Item> crafted = new HashSet<>(); // the guide can't show recipes of machines
        for (RecipeHolder<?> holder : helper.getLevel().recipeAccess().getRecipes()) {
            if (holder.value() instanceof ShapedRecipe recipe) crafted.add(recipe.assemble(CraftingInput.EMPTY).getItem());
        }
        pages.forEach((name, text) -> Pattern.compile("<(Block|ItemLink|RecipeFor) [^>]*?id=\"([^\"]+)\"").matcher(text).results().forEach(m -> {
            if (m.group(2).equals("minecraft:water")) return; // has no item
            Item item = guideItem(helper, name, m.group(2));
            helper.assertTrue(!m.group(1).equals("ItemLink") || explained.contains(item), name + " links to " + item + ", which has no page");
            helper.assertTrue(!m.group(1).equals("RecipeFor") || crafted.contains(item), name + " shows a recipe of " + item + ", which has none");
        }));
        for (DeferredHolder<Item, ? extends Item> holder : ModItems.ITEMS.getEntries()) {
            Item item = holder.get();
            boolean does = item instanceof BlockItem block ? block.getBlock() instanceof EntityBlock || block.getBlock() instanceof ResourceNodeBlock
                    : item.getClass() != Item.class && !(item instanceof BucketItem);
            helper.assertTrue(!does || explained.contains(item), "no page of the guide explains " + item);
        }
        helper.succeed();
    }

    private static Item guideItem(GameTestHelper helper, String page, String name) {
        Identifier id = Identifier.parse(name.contains(":") ? name : SFactory.MODID + ":" + name);
        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(id), page + " names the unknown item " + name);
        return BuiltInRegistries.ITEM.getValue(id);
    }
}
