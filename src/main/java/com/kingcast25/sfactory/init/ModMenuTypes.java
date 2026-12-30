package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.screen.LaunchPadMenu;
import com.kingcast25.sfactory.screen.NuclearPowerPlantMenu;
import com.kingcast25.sfactory.screen.BreakerMenu;
import com.kingcast25.sfactory.screen.DronePortMenu;
import com.kingcast25.sfactory.screen.BlockCutterMenu;
import com.kingcast25.sfactory.screen.BlenderMenu;
import com.kingcast25.sfactory.screen.GreenhouseMenu;
import com.kingcast25.sfactory.screen.MarketMenu;
import com.kingcast25.sfactory.screen.StorageMenu;
import com.kingcast25.sfactory.screen.PackagerMenu;
import com.kingcast25.sfactory.screen.XeniumMachineMenu;
import com.kingcast25.sfactory.screen.ResearchBenchMenu;
import com.kingcast25.sfactory.screen.RefineryMenu;
import com.kingcast25.sfactory.screen.ValveMenu;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.screen.AssemblerMenu;
import com.kingcast25.sfactory.screen.FilterSplitterMenu;
import com.kingcast25.sfactory.screen.FoundryMenu;
import com.kingcast25.sfactory.screen.ManufacturerMenu;
import com.kingcast25.sfactory.screen.BiomassBurnerMenu;
import com.kingcast25.sfactory.screen.PowerStorageMenu;
import com.kingcast25.sfactory.screen.CoalGeneratorMenu;
import com.kingcast25.sfactory.screen.ConstructorMenu;
import com.kingcast25.sfactory.screen.FluidExtractorMenu;
import com.kingcast25.sfactory.screen.MinerMenu;
import com.kingcast25.sfactory.screen.SmelterMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, SFactory.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<AssemblerMenu>> ASSEMBLER_MENU =
            MENU_TYPES.register("assembler", () ->
                    IMenuTypeExtension.create(AssemblerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<FilterSplitterMenu>> FILTER_SPLITTER_MENU =
            MENU_TYPES.register("filter_splitter", () -> new MenuType<>(FilterSplitterMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<BreakerMenu>> BREAKER_MENU =
            MENU_TYPES.register("breaker", () -> new MenuType<>(BreakerMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<ValveMenu>> VALVE_MENU =
            MENU_TYPES.register("valve", () -> new MenuType<>(ValveMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<FoundryMenu>> FOUNDRY_MENU =
            MENU_TYPES.register("foundry", () ->
                    IMenuTypeExtension.create(FoundryMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ManufacturerMenu>> MANUFACTURER_MENU =
            MENU_TYPES.register("manufacturer", () ->
                    IMenuTypeExtension.create(ManufacturerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<RefineryMenu>> REFINERY_MENU =
            MENU_TYPES.register("refinery", () ->
                    IMenuTypeExtension.create(RefineryMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<BlenderMenu>> BLENDER_MENU =
            MENU_TYPES.register("blender", () ->
                    IMenuTypeExtension.create(BlenderMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<BlockCutterMenu>> BLOCK_CUTTER_MENU =
            MENU_TYPES.register("block_cutter", () ->
                    IMenuTypeExtension.create(BlockCutterMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<GreenhouseMenu>> GREENHOUSE_MENU =
            MENU_TYPES.register("greenhouse", () ->
                    IMenuTypeExtension.create(GreenhouseMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<MinerMenu>> MINER_MENU =
            MENU_TYPES.register("miner", () ->
                    IMenuTypeExtension.create(MinerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SmelterMenu>> SMELTER_MENU =
            MENU_TYPES.register("smelter", () ->
                    IMenuTypeExtension.create(SmelterMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ConstructorMenu>> CONSTRUCTOR_MENU =
            MENU_TYPES.register("constructor", () ->
                    IMenuTypeExtension.create(ConstructorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<BiomassBurnerMenu>> BIOMASS_BURNER_MENU =
            MENU_TYPES.register("biomass_burner", () ->
                    IMenuTypeExtension.create(BiomassBurnerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<DronePortMenu>> DRONE_PORT_MENU =
            MENU_TYPES.register("drone_port", () ->
                    IMenuTypeExtension.create(DronePortMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PowerStorageMenu>> POWER_STORAGE_MENU =
            MENU_TYPES.register("power_storage", () ->
                    IMenuTypeExtension.create(PowerStorageMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<CoalGeneratorMenu>> COAL_GENERATOR_MENU =
            MENU_TYPES.register("coal_generator", () ->
                    IMenuTypeExtension.create(CoalGeneratorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<NuclearPowerPlantMenu>> NUCLEAR_POWER_PLANT_MENU =
            MENU_TYPES.register("nuclear_power_plant", () ->
                    IMenuTypeExtension.create(NuclearPowerPlantMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<LaunchPadMenu>> LAUNCH_PAD_MENU =
            MENU_TYPES.register("launch_pad", () ->
                    IMenuTypeExtension.create(LaunchPadMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<MarketMenu>> MARKET_MENU =
            MENU_TYPES.register("market", () ->
                    IMenuTypeExtension.create(MarketMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<XeniumMachineMenu>> XENIUM_MACHINE_MENU =
            MENU_TYPES.register("xenium_machine", () ->
                    IMenuTypeExtension.create(XeniumMachineMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PackagerMenu>> PACKAGER_MENU =
            MENU_TYPES.register("packager", () ->
                    IMenuTypeExtension.create(PackagerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ResearchBenchMenu>> RESEARCH_BENCH_MENU =
            MENU_TYPES.register("research_bench", () ->
                    IMenuTypeExtension.create(ResearchBenchMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<FluidExtractorMenu>> FLUID_EXTRACTOR_MENU =
            MENU_TYPES.register("fluid_extractor", () ->
                    IMenuTypeExtension.create(FluidExtractorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<StorageMenu>> STORAGE_MENU =
            MENU_TYPES.register("dimensional_storage", () ->
                    IMenuTypeExtension.create((id, inventory, buf) -> new StorageMenu(id, inventory)));
}
