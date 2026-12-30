package com.kingcast25.sfactory;

import com.kingcast25.sfactory.screen.NuclearPowerPlantScreen;
import com.kingcast25.sfactory.screen.BreakerScreen;
import com.kingcast25.sfactory.screen.LaunchPadScreen;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.Map;
import com.kingcast25.sfactory.client.renderer.DroneRenderer;
import com.kingcast25.sfactory.screen.DronePortScreen;
import com.kingcast25.sfactory.screen.BlockCutterScreen;
import com.kingcast25.sfactory.screen.GreenhouseScreen;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.phys.AABB;
import com.kingcast25.sfactory.network.UndoPayload;
import com.kingcast25.sfactory.network.TruckRoutePayload;
import com.kingcast25.sfactory.network.VehiclesPayload;
import com.kingcast25.sfactory.item.Undo;
import java.util.Comparator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import com.kingcast25.sfactory.block.entity.TruckStationBlockEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import com.kingcast25.sfactory.item.NodeScannerItem;
import com.kingcast25.sfactory.screen.Theme;
import com.kingcast25.sfactory.screen.OverviewScreen;
import com.kingcast25.sfactory.network.OverviewPayload;
import com.kingcast25.sfactory.screen.MarketScreen;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import com.kingcast25.sfactory.client.renderer.LaunchPadRenderer;
import com.kingcast25.sfactory.client.renderer.MovingPartsRenderer;
import com.kingcast25.sfactory.client.renderer.SlidingDoorRenderer;
import com.kingcast25.sfactory.client.GearOverlay;
import com.kingcast25.sfactory.screen.StorageScreen;
import com.kingcast25.sfactory.client.renderer.RebarRenderer;
import com.kingcast25.sfactory.init.ModEntities;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.world.item.crafting.RecipeMap;
import com.kingcast25.sfactory.screen.PackagerScreen;
import com.kingcast25.sfactory.screen.XeniumMachineScreen;
import com.kingcast25.sfactory.screen.ResearchBenchScreen;
import com.kingcast25.sfactory.block.MultiblockTemplates;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementHolder;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.renderer.block.FluidModel;
import com.kingcast25.sfactory.screen.RefineryScreen;
import com.kingcast25.sfactory.init.ModFluids;
import com.kingcast25.sfactory.client.renderer.FluidRendering;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.screen.ValveScreen;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.entity.BeltBlockEntity;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.util.ARGB;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.client.renderer.ClientEvents;
import com.kingcast25.sfactory.client.renderer.ConveyorBER;
import com.kingcast25.sfactory.client.renderer.LiftBER;
import com.kingcast25.sfactory.client.renderer.BulkBinRenderer;
import com.kingcast25.sfactory.client.renderer.PipeMeterRenderer;
import com.kingcast25.sfactory.client.renderer.DisplayRenderer;
import com.kingcast25.sfactory.client.renderer.TruckRenderer;
import com.kingcast25.sfactory.client.renderer.MossbackRenderer;
import com.kingcast25.sfactory.entity.Truck;
import com.kingcast25.sfactory.client.renderer.WireRenderer;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.item.Blueprint;
import com.kingcast25.sfactory.item.BlueprintCacheItem;
import com.kingcast25.sfactory.item.BlueprintItem;
import com.kingcast25.sfactory.item.BuildGunItem;
import com.kingcast25.sfactory.item.ConstructionToolItem;
import com.kingcast25.sfactory.item.ConveyorPlannerItem;
import com.kingcast25.sfactory.item.PlacementRotation;
import com.kingcast25.sfactory.network.CopyMachinePayload;
import com.kingcast25.sfactory.network.DismantlePayload;
import com.kingcast25.sfactory.network.RotatePlacementPayload;
import com.kingcast25.sfactory.network.SelectMachinePayload;
import com.kingcast25.sfactory.network.BlueprintPayload;
import com.kingcast25.sfactory.network.CyclePlannerTierPayload;
import com.kingcast25.sfactory.network.TogglePlannerModePayload;
import com.kingcast25.sfactory.screen.AssemblerMenu;
import com.kingcast25.sfactory.screen.BiomassBurnerScreen;
import com.kingcast25.sfactory.screen.PowerStorageScreen;
import com.kingcast25.sfactory.screen.BlueprintCacheScreen;
import com.kingcast25.sfactory.screen.BlueprintScreen;
import com.kingcast25.sfactory.screen.ConstructionToolScreen;
import com.kingcast25.sfactory.screen.BuildGunScreen;
import com.kingcast25.sfactory.screen.CoalGeneratorScreen;
import com.kingcast25.sfactory.screen.ConstructorMenu;
import com.kingcast25.sfactory.screen.FluidExtractorScreen;
import com.kingcast25.sfactory.screen.FilterSplitterScreen;
import com.kingcast25.sfactory.screen.FoundryMenu;
import com.kingcast25.sfactory.screen.ManufacturerMenu;
import com.kingcast25.sfactory.screen.MachineScreen;
import com.kingcast25.sfactory.screen.MinerScreen;
import com.kingcast25.sfactory.screen.SmelterMenu;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import com.kingcast25.sfactory.item.ToolBeltItem;
import com.kingcast25.sfactory.screen.ToolBeltScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;

import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Mod(value = SFactory.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = SFactory.MODID, value = Dist.CLIENT)
public class SFactoryClient {

    public static final KeyMapping.Category SFACTORY_CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(SFactory.MODID, "sfactory"));

    public static final KeyMapping BUILD_MENU_KEY = new KeyMapping(
            "key.sfactory.build_menu",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_N,
            SFACTORY_CATEGORY);

    public static final KeyMapping CYCLE_TIER_KEY = new KeyMapping(
            "key.sfactory.cycle_machine_tier",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_B,
            SFACTORY_CATEGORY);

    public static final KeyMapping DISMANTLE_KEY = new KeyMapping(
            "key.sfactory.dismantle",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_X,
            SFACTORY_CATEGORY);

    public static final KeyMapping UNDO_KEY = new KeyMapping(
            "key.sfactory.undo",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_Z,
            SFACTORY_CATEGORY);

    public static final KeyMapping ROTATE_KEY = new KeyMapping(
            "key.sfactory.rotate",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_R,
            SFACTORY_CATEGORY);

    public static final KeyMapping TOGGLE_PLANNER_MODE_KEY = new KeyMapping(
            "key.sfactory.toggle_planner_mode",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_M,
            SFACTORY_CATEGORY);

    public static final KeyMapping TOOL_BELT_KEY = new KeyMapping(
            "key.sfactory.tool_belt",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_V,
            SFACTORY_CATEGORY);

    public static final KeyMapping HORN_KEY = new KeyMapping(
            "key.sfactory.horn",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_H,
            SFACTORY_CATEGORY);

    /** The machines' recipes, as the server sent them for JEI. */
    public static RecipeMap recipes = RecipeMap.EMPTY;

    public SFactoryClient(ModContainer container) {
        SFactoryGuide.register();
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(SFactoryClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (RecipesReceivedEvent event) -> recipes = event.getRecipeMap()); // before JEI looks at them
        NeoForge.EVENT_BUS.addListener(ClientEvents::onSubmitGeometry);
        NeoForge.EVENT_BUS.addListener(WireRenderer::onSubmitGeometry);
        NeoForge.EVENT_BUS.addListener(LaunchPadRenderer::onSubmitGeometry);
        NeoForge.EVENT_BUS.addListener(LaunchPadRenderer::onCameraAngles);
    }

    /** Held in both hands and aimed, like a loaded crossbow. */
    @SubscribeEvent
    static void registerClientExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.InteractionHand hand, ItemStack stack) {
                return net.minecraft.client.model.HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }
        }, com.kingcast25.sfactory.init.ModItems.REBAR_GUN.get());
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() { // held up to the wire
            @Override
            public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.InteractionHand hand, ItemStack stack) {
                return entity.getVehicle() instanceof com.kingcast25.sfactory.entity.ZiplineRide ? net.minecraft.client.model.HumanoidModel.ArmPose.THROW_TRIDENT : null;
            }
        }, com.kingcast25.sfactory.init.ModItems.ZIPLINE.get());
    }

    @SubscribeEvent
    static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, Identifier.fromNamespaceAndPath(SFactory.MODID, "gear"), GearOverlay::draw);
    }

    @SubscribeEvent
    static void registerStandaloneModels(ModelEvent.RegisterStandalone event) {
        MovingPartsRenderer.registerModels(event);
        LaunchPadRenderer.registerModels(event);
        SlidingDoorRenderer.registerModels(event);
    }

    /** Like {@link BuildGunItem#isUnlocked}, which the client can't ask because advancements are kept apart there. */
    public static boolean isUnlocked(MachineTier tier) {
        Minecraft mc = Minecraft.getInstance();
        if (tier == MachineTier.BASIC || mc.player.isCreative()) return true;
        ClientAdvancements advancements = mc.getConnection().getAdvancements();
        AdvancementHolder needed = advancements.get(tier.advancement());
        AdvancementProgress progress = needed == null ? null : advancements.progress().get(needed);
        return progress != null && progress.isDone();
    }

    /** The menu of a Blueprint that is saved or has an area marked. */
    public static void openBlueprint(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (stack.getItem() instanceof BlueprintCacheItem) {
            mc.gui.setScreen(new BlueprintCacheScreen());
            return;
        }
        Blueprint saved = BlueprintItem.saved(stack);
        BoundingBox marked = BlueprintItem.marked(stack, mc.level);
        Blueprint.Scan scan = saved != null ? new Blueprint.Scan(saved, List.of())
                : marked != null ? Blueprint.scan(mc.level, marked, Direction.NORTH)
                : new Blueprint.Scan(new Blueprint(Vec3i.ZERO, Direction.NORTH, List.of(), IntList.of(), Map.of(), IntList.of()), List.of());
        mc.gui.setScreen(new BlueprintScreen(stack, scan.blueprint(), scan.leftOut().size()));
    }

    public static void showOverview(OverviewPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.screen() instanceof OverviewScreen screen && screen.pole.equals(payload.pole())) screen.update(payload.overview());
        else if (payload.open()) mc.gui.setScreen(new OverviewScreen(payload));
    }

    /** Buildings to point out, and for how many ticks. */
    private static List<BlockPos> marked = List.of();
    private static int markTicks;
    /** Whether the marked blocks are two corners of one area. */
    private static boolean markedArea;

    public static void mark(List<BlockPos> blocks, boolean area) {
        marked = blocks;
        markedArea = area;
        markTicks = 200;
    }

    /** Outlines these buildings for a while, also through walls, and says where the nearest one is. */
    public static void mark(Component name, List<BlockPos> buildings) {
        Player player = Minecraft.getInstance().player;
        mark(buildings, false);
        buildings.stream().min(Comparator.comparingDouble(player.blockPosition()::distSqr))
                .ifPresent(nearest -> player.sendOverlayMessage(NodeScannerItem.directions(player, nearest, name)));
    }

    public static void openLauncher(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level.getBlockEntity(pos) instanceof com.kingcast25.sfactory.block.entity.LauncherBlockEntity launcher) mc.gui.setScreen(new com.kingcast25.sfactory.screen.LauncherScreen(launcher));
    }

    /** Whether a truck's rider held the jump key in the last tick. */
    private static boolean jumped;

    private static Component describe(Minecraft mc, Truck truck) {
        Component key = mc.options.keyJump.getTranslatedKeyMessage();
        return switch (truck.mode()) {
            case AUTOPILOT -> Component.empty().append(truck.describeFuel()).append("   Autopilot on, ").append(key).append(" to pause");
            case PAUSED -> Component.empty().append(truck.describeFuel()).append("   Autopilot paused, ").append(key).append(" to resume");
            case RECORDING -> Component.empty().append(truck.describeFuel()).append("   Recording");
            case NONE -> truck.describeFuel();
        };
    }

    /** While a route is recorded: how far the stations nearby reach, and where the loop has to end. */
    private static void markStations(Minecraft mc, Truck truck) {
        truck.recordingStart().ifPresent(start -> Gizmos.circle(Vec3.atBottomCenterOf(start).add(0, 0.1, 0), Truck.CLOSE, GizmoStyle.stroke(Theme.GOOD, 4)).setAlwaysOnTop());
        ChunkPos at = truck.chunkPosition();
        for (int x = at.x() - 4; x <= at.x() + 4; x++) {
            for (int z = at.z() - 4; z <= at.z() + 4; z++) {
                LevelChunk chunk = mc.level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (var be : chunk.getBlockEntities().values()) {
                    if (be instanceof TruckStationBlockEntity) Gizmos.cuboid(TruckStationBlockEntity.area(be.getBlockPos()), GizmoStyle.stroke(Theme.ACCENT, 3)).setAlwaysOnTop();
                }
            }
        }
    }

    private static void tickMarks(Minecraft mc) {
        if (markTicks <= 0) return;
        markTicks--;
        if (markedArea) {
            Gizmos.cuboid(new AABB(marked.getFirst()).minmax(new AABB(marked.getLast())).inflate(0.02), GizmoStyle.stroke(Theme.ACCENT, 4)).setAlwaysOnTop();
            return;
        }
        for (BlockPos pos : marked) {
            BlockState state = mc.level.getBlockState(pos);
            if (state.getShape(mc.level, pos).isEmpty()) continue; // gone or too far away
            Gizmos.cuboid(ClientEvents.bounds(mc.level, pos, state).move(pos).inflate(0.02), GizmoStyle.stroke(Theme.ACCENT, 4)).setAlwaysOnTop();
        }
    }

    /** The next unlocked tier that can build the selected machine. */
    private static int nextTier(ItemStack gun) {
        int now = BuildGunItem.getTierIndex(gun), count = MachineTier.values().length;
        AbstractMultiblockControllerBlock machine = BuildGunItem.machineBlock(MultiblockTemplates.ALL.get(BuildGunItem.getTemplateIndex(gun)));
        for (int step = 1; step < count; step++) {
            int tier = (now + step) % count;
            if (machine.canUse(MachineTier.fromIndex(tier)) && isUnlocked(MachineTier.fromIndex(tier))) return tier;
        }
        return now;
    }

    // Fires every client tick; dispatches keybind packets based on what the player is holding.
    static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ItemStack main = mc.player.getMainHandItem();
        ItemStack off  = mc.player.getOffhandItem();

        if (TOOL_BELT_KEY.consumeClick()) {
            ItemStack belt = ToolBeltItem.find(mc.player);
            if (!belt.isEmpty()) mc.gui.setScreen(new ToolBeltScreen(belt, mc.player.getMainHandItem()));
        }

        // Build Gun: open its menu, or step to the next tier
        ItemStack gun = BuildGunItem.heldBy(mc.player);
        if (!gun.isEmpty()) {
            if (BUILD_MENU_KEY.consumeClick()) {
                mc.gui.setScreen(new BuildGunScreen(gun));
            }
            if (CYCLE_TIER_KEY.consumeClick()) {
                ClientPacketDistributor.sendToServer(new SelectMachinePayload(BuildGunItem.getTemplateIndex(gun),
                        nextTier(gun), BuildGunItem.takesWholeLines(gun)));
            }
        }

        if ((Undo.applies(main) || Undo.applies(off)) && UNDO_KEY.consumeClick()) ClientPacketDistributor.sendToServer(new UndoPayload());

        VehiclesPayload.ask(mc.level.getGameTime());

        // the driver's own client moves a truck, as with boats
        if (mc.player.getVehicle() instanceof Truck truck) {
            var keys = mc.player.input.keyPresses;
            truck.setInput(keys.forward(), keys.backward(), keys.left(), keys.right());
            if (mc.player.tickCount % 20 == 0) mc.player.sendOverlayMessage(describe(mc, truck));
            if (ROTATE_KEY.consumeClick()) ClientPacketDistributor.sendToServer(new TruckRoutePayload(TruckRoutePayload.RECORD));
            if (keys.jump() && !jumped) ClientPacketDistributor.sendToServer(new TruckRoutePayload(TruckRoutePayload.PAUSE));
            if (HORN_KEY.consumeClick()) ClientPacketDistributor.sendToServer(new TruckRoutePayload(TruckRoutePayload.HORN));
            jumped = keys.jump();
            if (truck.mode() == Truck.Mode.RECORDING) markStations(mc, truck);
        }

        tickDismantling(mc, gun);
        tickMarks(mc);
        tickRotation(mc, main);

        // Conveyor Planner keybinds
        boolean holdingPlanner = main.getItem() instanceof ConveyorPlannerItem
                              || off.getItem()  instanceof ConveyorPlannerItem;
        if (holdingPlanner) {
            if (CYCLE_TIER_KEY.consumeClick()) {
                ClientPacketDistributor.sendToServer(new CyclePlannerTierPayload());
            }
            if (TOGGLE_PLANNER_MODE_KEY.consumeClick()) {
                ClientPacketDistributor.sendToServer(new TogglePlannerModePayload());
            }
        }
        if (BlueprintItem.saved(BlueprintItem.heldBy(mc.player)) != null && TOGGLE_PLANNER_MODE_KEY.consumeClick()) {
            ClientPacketDistributor.sendToServer(new BlueprintPayload(BlueprintItem.Action.MIRROR, ""));
        }
        if (main.getItem() instanceof ConstructionToolItem) {
            if (TOGGLE_PLANNER_MODE_KEY.consumeClick()) ClientPacketDistributor.sendToServer(new TogglePlannerModePayload());
            if (BUILD_MENU_KEY.consumeClick()) mc.gui.setScreen(new ConstructionToolScreen(main));
        }
    }

    private static Item lastHeld;

    private static void tickRotation(Minecraft mc, ItemStack held) {
        if (held.getItem() != lastHeld) {
            lastHeld = held.getItem();
            if (PlacementRotation.chosen(mc.player) != null) rotateTo(mc, null);
        }
        if (PlacementRotation.applies(held) && ROTATE_KEY.consumeClick()) {
            Direction now = PlacementRotation.facing(mc.player);
            // a splitter or merger may have turned itself to fit the belts around it, so go on from there
            if (held.getItem() instanceof BlockItem item && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
                now = item.getBlock().getStateForPlacement(new BlockPlaceContext(mc.player, InteractionHand.MAIN_HAND, held, hit))
                        .getValue(BlockStateProperties.HORIZONTAL_FACING);
            }
            rotateTo(mc, now.getClockWise());
        }
    }

    private static void rotateTo(Minecraft mc, @Nullable Direction facing) {
        PlacementRotation.choose(mc.player, facing); // the preview shouldn't wait for the server
        ClientPacketDistributor.sendToServer(new RotatePlacementPayload(Optional.ofNullable(facing)));
    }

    /** What the dismantle key is being held on, and for how many ticks. */
    public static List<BlockPos> dismantling = List.of();
    public static int dismantleTicks;

    /** Machines and lines take longer, so that sweeping along some pipes doesn't take the machine behind them too. */
    public static int dismantleTime(Level level, List<BlockPos> targets) {
        return targets.size() > 1 || level.getBlockState(targets.getFirst()).getBlock() instanceof AbstractMultiblockControllerBlock ? 20 : 5;
    }

    private static void tickDismantling(Minecraft mc, ItemStack gun) {
        List<BlockPos> targets = !gun.isEmpty() && DISMANTLE_KEY.isDown()
                && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                ? BuildGunItem.dismantleTargets(mc.level, hit.getBlockPos(), gun) : List.of();
        // aiming at another belt of the same line changes the order, not what comes down
        boolean same = targets.size() == dismantling.size() && new HashSet<>(dismantling).containsAll(targets);
        dismantleTicks = same && !targets.isEmpty() ? dismantleTicks + 1 : 0;
        if (!same) dismantling = targets;
        if (!targets.isEmpty() && dismantleTicks == dismantleTime(mc.level, targets)) {
            ClientPacketDistributor.sendToServer(new DismantlePayload(((BlockHitResult) mc.hitResult).getBlockPos()));
        }
    }

    /** Pick-block (middle click) with the Build Gun copies the machine instead of picking the block. */
    @SubscribeEvent
    static void onPickBlock(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isPickBlock() || mc.player == null || BuildGunItem.heldBy(mc.player).isEmpty()) return;
        if (mc.hitResult instanceof BlockHitResult hit && (mc.level.getBlockEntity(hit.getBlockPos()) instanceof MachineFrameBlockEntity
                || mc.level.getBlockEntity(hit.getBlockPos()) instanceof AbstractMultiblockControllerBE)) {
            ClientPacketDistributor.sendToServer(new CopyMachinePayload(hit.getBlockPos()));
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.MINER_MENU.get(), MinerScreen::new);
        event.register(ModMenuTypes.SMELTER_MENU.get(), MachineScreen<SmelterMenu>::new);
        event.register(ModMenuTypes.CONSTRUCTOR_MENU.get(), MachineScreen<ConstructorMenu>::new);
        event.register(ModMenuTypes.ASSEMBLER_MENU.get(), MachineScreen<AssemblerMenu>::new);
        event.register(ModMenuTypes.FILTER_SPLITTER_MENU.get(), FilterSplitterScreen::new);
        event.register(ModMenuTypes.FOUNDRY_MENU.get(), MachineScreen<FoundryMenu>::new);
        event.register(ModMenuTypes.MANUFACTURER_MENU.get(), MachineScreen<ManufacturerMenu>::new);
        event.register(ModMenuTypes.REFINERY_MENU.get(), RefineryScreen::new);
        event.register(ModMenuTypes.GREENHOUSE_MENU.get(), GreenhouseScreen::new);
        event.register(ModMenuTypes.BLOCK_CUTTER_MENU.get(), BlockCutterScreen::new);
        event.register(ModMenuTypes.BLENDER_MENU.get(), RefineryScreen::new);
        event.register(ModMenuTypes.BIOMASS_BURNER_MENU.get(), BiomassBurnerScreen::new);
        event.register(ModMenuTypes.COAL_GENERATOR_MENU.get(), CoalGeneratorScreen::new);
        event.register(ModMenuTypes.NUCLEAR_POWER_PLANT_MENU.get(), NuclearPowerPlantScreen::new);
        event.register(ModMenuTypes.POWER_STORAGE_MENU.get(), PowerStorageScreen::new);
        event.register(ModMenuTypes.LAUNCH_PAD_MENU.get(), LaunchPadScreen::new);
        event.register(ModMenuTypes.DRONE_PORT_MENU.get(), DronePortScreen::new);
        event.register(ModMenuTypes.MARKET_MENU.get(), MarketScreen::new);
        event.register(ModMenuTypes.PACKAGER_MENU.get(), PackagerScreen::new);
        event.register(ModMenuTypes.XENIUM_MACHINE_MENU.get(), XeniumMachineScreen::new);
        event.register(ModMenuTypes.RESEARCH_BENCH_MENU.get(), ResearchBenchScreen::new);
        event.register(ModMenuTypes.VALVE_MENU.get(), ValveScreen::new);
        event.register(ModMenuTypes.BREAKER_MENU.get(), BreakerScreen::new);
        event.register(ModMenuTypes.STORAGE_MENU.get(), StorageScreen::new);
        event.register(ModMenuTypes.FLUID_EXTRACTOR_MENU.get(), FluidExtractorScreen::new);
    }

    @SubscribeEvent
    static void registerBER(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CONVEYOR.get(), ConveyorBER::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CONVEYOR_LIFT.get(), LiftBER::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLUID_BUFFER.get(), FluidRendering.Buffer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BULK_BIN.get(), BulkBinRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.PIPE_METER.get(), PipeMeterRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DISPLAY.get(), DisplayRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CONSTRUCTOR.get(), MovingPartsRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SLIDING_DOOR.get(), SlidingDoorRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.LAUNCH_PAD.get(), LaunchPadRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ASSEMBLER.get(), MovingPartsRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MANUFACTURER.get(), MovingPartsRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MINER.get(), MovingPartsRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.OIL_EXTRACTOR.get(), MovingPartsRenderer::new);
        event.registerEntityRenderer(ModEntities.REBAR.get(), RebarRenderer::new);
        event.registerEntityRenderer(ModEntities.BLAST_CHARGE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.TRUCK.get(), TruckRenderer::new);
        event.registerEntityRenderer(ModEntities.DRONE.get(), DroneRenderer::new);
        event.registerEntityRenderer(ModEntities.ZIPLINE_RIDE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.LAUNCH_RIDE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.HOG.get(), com.kingcast25.sfactory.client.renderer.HogRenderer::new);
        event.registerEntityRenderer(ModEntities.MOSSBACK.get(), MossbackRenderer::new);
    }

    @SubscribeEvent
    static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) { event.registerLayerDefinition(MossbackRenderer.LAYER, MossbackRenderer.Model::create); }

    @SubscribeEvent
    static void registerFluidModels(RegisterFluidModelsEvent event) {
        Material still = new Material(Identifier.fromNamespaceAndPath(SFactory.MODID, "block/oil_still"));
        Material flow = new Material(Identifier.fromNamespaceAndPath(SFactory.MODID, "block/oil_flow"));
        for (ModFluids.Oil fluid : ModFluids.ALL) {
            event.register(new FluidModel.Unbaked(still, flow, null, FluidTintSources.constant(fluid.color())), fluid.still(), fluid.flowing());
        }
        event.register(new FluidModel.Unbaked(still, flow, null, FluidTintSources.constant(ModFluids.STEAM_COLOR)), ModFluids.STEAM, ModFluids.FLOWING_STEAM);
    }

    @SubscribeEvent
    static void registerItemColors(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Identifier.fromNamespaceAndPath(SFactory.MODID, "fluid"), FluidRendering.ITEM_TINT_CODEC);
    }

    /** The brightest metal, by which belt_rail() in generate_machine_models.py was divided. */
    private static final int METAL = 0x6A707B;
    /** The top of a belt's rails, which has the colour of its Mk. without a dye, and their sides (and a lift's posts), which are bare metal then. */
    private static final List<BlockTintSource> BELT_TINTS = List.of(
            beltTint(state -> state.getBlock() instanceof ConveyorBlock belt ? belt.tier(state).colour : METAL), beltTint(state -> METAL));

    private static BlockTintSource beltTint(ToIntFunction<BlockState> plain) {
        return new BlockTintSource() {
            @Override
            public int color(BlockState state) { return ARGB.opaque(plain.applyAsInt(state)); }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return level.getBlockEntity(pos) instanceof BeltBlockEntity belt && belt.colour() != null ? ARGB.opaque(belt.colour().getTextureDiffuseColor()) : color(state);
            }
        };
    }

    @SubscribeEvent
    static void registerBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(FluidRendering.PIPE_TINT), ModBlocks.PIPE.get(), ModBlocks.PIPE_MK2.get());
        event.register(BELT_TINTS, ModBlocks.CONVEYOR_MK1.get(), ModBlocks.CONVEYOR_MK2.get(), ModBlocks.CONVEYOR_MK3.get(), ModBlocks.CONVEYOR_MK4.get(),
                ModBlocks.CONVEYOR_MK5.get(), ModBlocks.CONVEYOR_LIFT.get(), ModBlocks.BELT_METER.get());
    }

    @SubscribeEvent
    static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(SFACTORY_CATEGORY);
        event.register(BUILD_MENU_KEY);
        event.register(CYCLE_TIER_KEY);
        event.register(DISMANTLE_KEY);
        event.register(UNDO_KEY);
        event.register(ROTATE_KEY);
        event.register(TOGGLE_PLANNER_MODE_KEY);
        event.register(TOOL_BELT_KEY);
        event.register(HORN_KEY);
    }
}
