package com.kingcast25.satisfactorycraft;

import com.kingcast25.satisfactorycraft.block.multiblock.AbstractMultiblockControllerBlock;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.kingcast25.satisfactorycraft.block.MachineTier;
import com.kingcast25.satisfactorycraft.block.entity.MachineFrameBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.satisfactorycraft.client.renderer.ClientEvents;
import com.kingcast25.satisfactorycraft.client.renderer.ConveyorBER;
import com.kingcast25.satisfactorycraft.client.renderer.WireRenderer;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.init.ModMenuTypes;
import com.kingcast25.satisfactorycraft.item.BuildGunItem;
import com.kingcast25.satisfactorycraft.item.ConveyorPlannerItem;
import com.kingcast25.satisfactorycraft.item.PlacementRotation;
import com.kingcast25.satisfactorycraft.network.CopyMachinePayload;
import com.kingcast25.satisfactorycraft.network.DismantlePayload;
import com.kingcast25.satisfactorycraft.network.RotatePlacementPayload;
import com.kingcast25.satisfactorycraft.network.SelectMachinePayload;
import com.kingcast25.satisfactorycraft.network.CyclePlannerTierPayload;
import com.kingcast25.satisfactorycraft.network.TogglePlannerModePayload;
import com.kingcast25.satisfactorycraft.screen.AssemblerMenu;
import com.kingcast25.satisfactorycraft.screen.BiomassBurnerScreen;
import com.kingcast25.satisfactorycraft.screen.BuildGunScreen;
import com.kingcast25.satisfactorycraft.screen.CoalGeneratorScreen;
import com.kingcast25.satisfactorycraft.screen.ConstructorMenu;
import com.kingcast25.satisfactorycraft.screen.FluidExtractorScreen;
import com.kingcast25.satisfactorycraft.screen.MachineScreen;
import com.kingcast25.satisfactorycraft.screen.MinerScreen;
import com.kingcast25.satisfactorycraft.screen.SmelterMenu;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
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
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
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

@Mod(value = SatisfactoryCraft.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = SatisfactoryCraft.MODID, value = Dist.CLIENT)
public class SatisfactoryCraftClient {

    public static final KeyMapping.Category SATISFACTORYCRAFT_CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "satisfactorycraft"));

    public static final KeyMapping BUILD_MENU_KEY = new KeyMapping(
            "key.satisfactorycraft.build_menu",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_N,
            SATISFACTORYCRAFT_CATEGORY);

    public static final KeyMapping CYCLE_TIER_KEY = new KeyMapping(
            "key.satisfactorycraft.cycle_machine_tier",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_B,
            SATISFACTORYCRAFT_CATEGORY);

    public static final KeyMapping DISMANTLE_KEY = new KeyMapping(
            "key.satisfactorycraft.dismantle",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_X,
            SATISFACTORYCRAFT_CATEGORY);

    public static final KeyMapping ROTATE_KEY = new KeyMapping(
            "key.satisfactorycraft.rotate",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_R,
            SATISFACTORYCRAFT_CATEGORY);

    public static final KeyMapping TOGGLE_PLANNER_MODE_KEY = new KeyMapping(
            "key.satisfactorycraft.toggle_planner_mode",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_M,
            SATISFACTORYCRAFT_CATEGORY);

    public SatisfactoryCraftClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(SatisfactoryCraftClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientEvents::onSubmitGeometry);
        NeoForge.EVENT_BUS.addListener(WireRenderer::onSubmitGeometry);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        SatisfactoryCraft.LOGGER.info("HELLO FROM CLIENT SETUP");
        SatisfactoryCraft.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    // Fires every client tick; dispatches keybind packets based on what the player is holding.
    static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ItemStack main = mc.player.getMainHandItem();
        ItemStack off  = mc.player.getOffhandItem();

        // Build Gun: open its menu, or step to the next tier
        ItemStack gun = BuildGunItem.heldBy(mc.player);
        if (!gun.isEmpty()) {
            if (BUILD_MENU_KEY.consumeClick()) {
                mc.gui.setScreen(new BuildGunScreen(gun));
            }
            if (CYCLE_TIER_KEY.consumeClick()) {
                ClientPacketDistributor.sendToServer(new SelectMachinePayload(BuildGunItem.getTemplateIndex(gun),
                        (BuildGunItem.getTierIndex(gun) + 1) % MachineTier.values().length, BuildGunItem.takesWholeLines(gun)));
            }
        }

        tickDismantling(mc, gun);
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
        event.register(ModMenuTypes.BIOMASS_BURNER_MENU.get(), BiomassBurnerScreen::new);
        event.register(ModMenuTypes.COAL_GENERATOR_MENU.get(), CoalGeneratorScreen::new);
        event.register(ModMenuTypes.FLUID_EXTRACTOR_MENU.get(), FluidExtractorScreen::new);
    }

    @SubscribeEvent
    static void registerBER(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CONVEYOR.get(), ConveyorBER::new);
    }

    @SubscribeEvent
    static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(SATISFACTORYCRAFT_CATEGORY);
        event.register(BUILD_MENU_KEY);
        event.register(CYCLE_TIER_KEY);
        event.register(DISMANTLE_KEY);
        event.register(ROTATE_KEY);
        event.register(TOGGLE_PLANNER_MODE_KEY);
    }
}
