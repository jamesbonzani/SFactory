package com.kingcast25.satisfactorycraft;

import com.kingcast25.satisfactorycraft.client.renderer.ClientEvents;
import com.kingcast25.satisfactorycraft.client.renderer.ConveyorBER;
import com.kingcast25.satisfactorycraft.client.renderer.WireRenderer;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import com.kingcast25.satisfactorycraft.init.ModMenuTypes;
import com.kingcast25.satisfactorycraft.item.BuildGunItem;
import com.kingcast25.satisfactorycraft.item.ConveyorPlannerItem;
import com.kingcast25.satisfactorycraft.network.CycleMachinePayload;
import com.kingcast25.satisfactorycraft.network.CycleMachineTierPayload;
import com.kingcast25.satisfactorycraft.network.CyclePlannerTierPayload;
import com.kingcast25.satisfactorycraft.network.TogglePlannerModePayload;
import com.kingcast25.satisfactorycraft.screen.AssemblerScreen;
import com.kingcast25.satisfactorycraft.screen.BiomassBurnerScreen;
import com.kingcast25.satisfactorycraft.screen.CoalGeneratorScreen;
import com.kingcast25.satisfactorycraft.screen.ConstructorScreen;
import com.kingcast25.satisfactorycraft.screen.FluidExtractorScreen;
import com.kingcast25.satisfactorycraft.screen.MinerScreen;
import com.kingcast25.satisfactorycraft.screen.SmelterScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = SatisfactoryCraft.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = SatisfactoryCraft.MODID, value = Dist.CLIENT)
public class SatisfactoryCraftClient {

    public static final KeyMapping.Category SATISFACTORYCRAFT_CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "satisfactorycraft"));

    public static final KeyMapping CYCLE_MACHINE_KEY = new KeyMapping(
            "key.satisfactorycraft.cycle_machine",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_N,
            SATISFACTORYCRAFT_CATEGORY);

    public static final KeyMapping CYCLE_MACHINE_TIER_KEY = new KeyMapping(
            "key.satisfactorycraft.cycle_machine_tier",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_B,
            SATISFACTORYCRAFT_CATEGORY);

    public static final KeyMapping CYCLE_PLANNER_TIER_KEY = new KeyMapping(
            "key.satisfactorycraft.cycle_planner_tier",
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

        // Build Gun: cycle machine and cycle tier
        boolean holdingGun = main.getItem() instanceof BuildGunItem
                          || off.getItem()  instanceof BuildGunItem;
        if (holdingGun) {
            if (CYCLE_MACHINE_KEY.consumeClick()) {
                ClientPacketDistributor.sendToServer(new CycleMachinePayload());
            }
            if (CYCLE_MACHINE_TIER_KEY.consumeClick()) {
                ClientPacketDistributor.sendToServer(new CycleMachineTierPayload());
            }
        }

        // Conveyor Planner keybinds
        boolean holdingPlanner = main.getItem() instanceof ConveyorPlannerItem
                              || off.getItem()  instanceof ConveyorPlannerItem;
        if (holdingPlanner) {
            if (CYCLE_PLANNER_TIER_KEY.consumeClick()) {
                ClientPacketDistributor.sendToServer(new CyclePlannerTierPayload());
            }
            if (TOGGLE_PLANNER_MODE_KEY.consumeClick()) {
                ClientPacketDistributor.sendToServer(new TogglePlannerModePayload());
            }
        }
    }

    @SubscribeEvent
    static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.MINER_MENU.get(), MinerScreen::new);
        event.register(ModMenuTypes.SMELTER_MENU.get(), SmelterScreen::new);
        event.register(ModMenuTypes.CONSTRUCTOR_MENU.get(), ConstructorScreen::new);
        event.register(ModMenuTypes.ASSEMBLER_MENU.get(), AssemblerScreen::new);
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
        event.register(CYCLE_MACHINE_KEY);
        event.register(CYCLE_MACHINE_TIER_KEY);
        event.register(CYCLE_PLANNER_TIER_KEY);
        event.register(TOGGLE_PLANNER_MODE_KEY);
    }
}
