package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.item.ExperienceCharmItem;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.item.component.CookingFuel;
import com.kingcast25.sfactory.item.DetonatorItem;
import com.kingcast25.sfactory.item.ToolBeltItem;
import com.kingcast25.sfactory.item.BlastChargeItem;
import com.kingcast25.sfactory.item.ChainsawItem;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.sounds.SoundEvents;
import com.kingcast25.sfactory.item.HoverPackItem;
import com.kingcast25.sfactory.item.BladeRunnersItem;
import com.kingcast25.sfactory.item.DimensionalBagItem;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.Rarity;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.BuiltInRegistries;
import com.kingcast25.sfactory.item.RebarCaseItem;
import com.kingcast25.sfactory.item.RebarGunItem;
import com.kingcast25.sfactory.item.PowerDrillItem;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import com.kingcast25.sfactory.item.JetpackItem;
import com.kingcast25.sfactory.item.CanisterItem;
import com.kingcast25.sfactory.item.FluidBufferItem;
import com.kingcast25.sfactory.item.StorageItem;
import com.kingcast25.sfactory.item.RouteCopierItem;
import com.kingcast25.sfactory.item.TruckItem;
import com.kingcast25.sfactory.item.InlinePipeItem;
import com.kingcast25.sfactory.item.WaterExtractorItem;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.entity.SolarPanelBlockEntity;
import com.kingcast25.sfactory.item.BeltJunctionItem;
import com.kingcast25.sfactory.item.DataCableItem;
import com.kingcast25.sfactory.item.BlueprintCacheItem;
import com.kingcast25.sfactory.item.BlueprintItem;
import com.kingcast25.sfactory.item.BuildGunItem;
import com.kingcast25.sfactory.item.ConstructionToolItem;
import com.kingcast25.sfactory.item.ConveyorPlannerItem;
import com.kingcast25.sfactory.item.LiftItem;
import com.kingcast25.sfactory.item.ItemMagnetItem;
import com.kingcast25.sfactory.item.MachineItem;
import com.kingcast25.sfactory.item.DimensionalWrenchItem;
import com.kingcast25.sfactory.item.NodeScannerItem;
import com.kingcast25.sfactory.item.StorageUpgradeItem;
import com.kingcast25.sfactory.world.DimensionalStorage;
import com.kingcast25.sfactory.item.PipePlannerItem;
import com.kingcast25.sfactory.item.WireItem;
import com.kingcast25.sfactory.item.ZiplineItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(SFactory.MODID);

    // =========================================================================
    // BLOCK ITEMS
    // =========================================================================

    // Ore block items
    public static final DeferredItem<BlockItem> AURITE_ORE =
            ITEMS.registerSimpleBlockItem("aurite_ore", ModBlocks.AURITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_AURITE_ORE =
            ITEMS.registerSimpleBlockItem("deepslate_aurite_ore", ModBlocks.DEEPSLATE_AURITE_ORE);
    public static final DeferredItem<BlockItem> BAUXITE_ORE =
            ITEMS.registerSimpleBlockItem("bauxite_ore", ModBlocks.BAUXITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_BAUXITE_ORE =
            ITEMS.registerSimpleBlockItem("deepslate_bauxite_ore", ModBlocks.DEEPSLATE_BAUXITE_ORE);
    public static final DeferredItem<BlockItem> RAW_QUARTZ_ORE =
            ITEMS.registerSimpleBlockItem("raw_quartz_ore", ModBlocks.RAW_QUARTZ_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_RAW_QUARTZ_ORE =
            ITEMS.registerSimpleBlockItem("deepslate_raw_quartz_ore", ModBlocks.DEEPSLATE_RAW_QUARTZ_ORE);
    public static final DeferredItem<BlockItem> SULFUR_ORE =
            ITEMS.registerSimpleBlockItem("sulfur_ore", ModBlocks.SULFUR_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SULFUR_ORE =
            ITEMS.registerSimpleBlockItem("deepslate_sulfur_ore", ModBlocks.DEEPSLATE_SULFUR_ORE);
    public static final DeferredItem<BlockItem> UMBRITE_ORE =
            ITEMS.registerSimpleBlockItem("umbrite_ore", ModBlocks.UMBRITE_ORE);
    public static final DeferredItem<BlockItem> NETHER_SULFUR_ORE =
            ITEMS.registerSimpleBlockItem("nether_sulfur_ore", ModBlocks.NETHER_SULFUR_ORE);
    public static final DeferredItem<BlockItem> NETHER_AURITE_ORE =
            ITEMS.registerSimpleBlockItem("nether_aurite_ore", ModBlocks.NETHER_AURITE_ORE);
    public static final DeferredItem<BlockItem> END_UMBRITE_ORE =
            ITEMS.registerSimpleBlockItem("end_umbrite_ore", ModBlocks.END_UMBRITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_UMBRITE_ORE =
            ITEMS.registerSimpleBlockItem("deepslate_umbrite_ore", ModBlocks.DEEPSLATE_UMBRITE_ORE);
    public static final DeferredItem<BlockItem> POWER_SHARD_ORE =
            ITEMS.registerSimpleBlockItem("power_shard_ore", ModBlocks.POWER_SHARD_ORE);

    public static final DeferredItem<BlockItem> LIMESTONE_BLOCK =
            ITEMS.registerSimpleBlockItem("limestone_block", ModBlocks.LIMESTONE_BLOCK);

    // Resource node block items
    public static final DeferredItem<BlockItem> IRON_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("iron_resource_node", ModBlocks.IRON_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> COPPER_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("copper_resource_node", ModBlocks.COPPER_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> LIMESTONE_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("limestone_resource_node", ModBlocks.LIMESTONE_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> COAL_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("coal_resource_node", ModBlocks.COAL_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> AURITE_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("aurite_resource_node", ModBlocks.AURITE_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> BAUXITE_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("bauxite_resource_node", ModBlocks.BAUXITE_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> RAW_QUARTZ_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("raw_quartz_resource_node", ModBlocks.RAW_QUARTZ_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> OIL_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("oil_resource_node", ModBlocks.OIL_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> SULFUR_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("sulfur_resource_node", ModBlocks.SULFUR_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> UMBRITE_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("umbrite_resource_node", ModBlocks.UMBRITE_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> URANIUM_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("uranium_resource_node", ModBlocks.URANIUM_RESOURCE_NODE);

    // =========================================================================
    // RAW RESOURCES — dropped by ore blocks; Miner output from resource nodes
    // =========================================================================

    public static final DeferredItem<Item> RAW_AURITE =
            ITEMS.registerSimpleItem("raw_aurite");
    public static final DeferredItem<Item> RAW_BAUXITE =
            ITEMS.registerSimpleItem("raw_bauxite");
    public static final DeferredItem<Item> RAW_QUARTZ =
            ITEMS.registerSimpleItem("raw_quartz");
    public static final DeferredItem<Item> SULFUR_CRYSTAL =
            ITEMS.registerSimpleItem("sulfur_crystal");
    public static final DeferredItem<Item> UMBRITE_FRAGMENT =
            ITEMS.registerSimpleItem("umbrite_fragment");
    public static final DeferredItem<Item> RAW_URANIUM =
            ITEMS.registerSimpleItem("raw_uranium");
    /** Burns as long as 20 coal, in anything that burns furnace fuel. */
    public static final DeferredItem<Item> ENCASED_URANIUM_CELL =
            ITEMS.registerSimpleItem("encased_uranium_cell", p -> p.component(DataComponents.COOKING_FUEL, fuel(32_000)));
    public static final DeferredItem<Item> ELECTROMAGNETIC_CONTROL_ROD = ITEMS.registerSimpleItem("electromagnetic_control_rod");
    /** Only for the Nuclear Power Plant. */
    public static final DeferredItem<Item> URANIUM_FUEL_ROD = ITEMS.registerSimpleItem("uranium_fuel_rod");
    /** Radioactive, see Radiation. */
    public static final DeferredItem<Item> URANIUM_WASTE = ITEMS.registerSimpleItem("uranium_waste");
    public static final DeferredItem<Item> PLUTONIUM_PELLET = ITEMS.registerSimpleItem("plutonium_pellet");
    public static final DeferredItem<Item> ENCASED_PLUTONIUM_CELL = ITEMS.registerSimpleItem("encased_plutonium_cell");
    public static final DeferredItem<Item> PLUTONIUM_FUEL_ROD = ITEMS.registerSimpleItem("plutonium_fuel_rod");
    /** Nothing can be made of it, only the aliens take it. */
    public static final DeferredItem<Item> PLUTONIUM_WASTE = ITEMS.registerSimpleItem("plutonium_waste");
    public static final DeferredItem<Item> DEPLETED_URANIUM = ITEMS.registerSimpleItem("depleted_uranium");
    // Produced by Miner on Limestone Resource Node; crafted from stone as an early-game bootstrap.
    public static final DeferredItem<Item> LIMESTONE =
            ITEMS.registerSimpleItem("limestone");

    // =========================================================================
    // IRON CHAIN  (iron ingot → plate → rod → screw → reinforced plate → frame)
    // =========================================================================

    public static final DeferredItem<Item> IRON_PLATE =
            ITEMS.registerSimpleItem("iron_plate");
    public static final DeferredItem<Item> IRON_ROD =
            ITEMS.registerSimpleItem("iron_rod");
    public static final DeferredItem<Item> SCREW =
            ITEMS.registerSimpleItem("screw");
    public static final DeferredItem<Item> REINFORCED_IRON_PLATE =
            ITEMS.registerSimpleItem("reinforced_iron_plate");
    public static final DeferredItem<Item> MODULAR_FRAME =
            ITEMS.registerSimpleItem("modular_frame");

    // =========================================================================
    // COPPER CHAIN  (copper ingot → wire → cable / copper sheet → rotor → motor)
    // =========================================================================

    public static final DeferredItem<Item> WIRE =
            ITEMS.registerSimpleItem("wire");
    public static final DeferredItem<Item> CABLE =
            ITEMS.registerSimpleItem("cable");
    public static final DeferredItem<Item> COPPER_SHEET =
            ITEMS.registerSimpleItem("copper_sheet");
    public static final DeferredItem<Item> ROTOR =
            ITEMS.registerSimpleItem("rotor");
    public static final DeferredItem<Item> STATOR =
            ITEMS.registerSimpleItem("stator");
    public static final DeferredItem<Item> MOTOR =
            ITEMS.registerSimpleItem("motor");

    // =========================================================================
    // STEEL CHAIN  (iron + coal → steel ingot → beam / pipe → frames)
    // =========================================================================

    public static final DeferredItem<Item> STEEL_INGOT =
            ITEMS.registerSimpleItem("steel_ingot");
    public static final DeferredItem<Item> STEEL_BEAM =
            ITEMS.registerSimpleItem("steel_beam");
    public static final DeferredItem<Item> STEEL_PIPE =
            ITEMS.registerSimpleItem("steel_pipe");
    public static final DeferredItem<Item> STEEL_FRAMEWORK =
            ITEMS.registerSimpleItem("steel_framework");
    public static final DeferredItem<Item> ENCASED_INDUSTRIAL_BEAM =
            ITEMS.registerSimpleItem("encased_industrial_beam");
    public static final DeferredItem<Item> HEAVY_MODULAR_FRAME =
            ITEMS.registerSimpleItem("heavy_modular_frame");
    public static final DeferredItem<Item> COOLING_SYSTEM = ITEMS.registerSimpleItem("cooling_system");
    public static final DeferredItem<Item> SUPERCOMPUTER = ITEMS.registerSimpleItem("supercomputer");
    public static final DeferredItem<Item> TURBO_MOTOR = ITEMS.registerSimpleItem("turbo_motor");
    public static final DeferredItem<Item> FUSED_MODULAR_FRAME = ITEMS.registerSimpleItem("fused_modular_frame");
    public static final DeferredItem<Item> SATELLITE = ITEMS.registerSimpleItem("satellite", p -> p.stacksTo(1));
    /** From Hogs and Mossbacks. Raw, it makes whoever eats it glow for a while. */
    public static final DeferredItem<Item> ALIEN_MEAT = ITEMS.registerSimpleItem("alien_meat", p -> p.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build(),
            Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.GLOWING, 300))).build()));
    public static final DeferredItem<Item> COOKED_ALIEN_MEAT = ITEMS.registerSimpleItem("cooked_alien_meat", p -> p.food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8f).build()));
    /** The aliens pay with it. */
    public static final DeferredItem<Item> XENIUM = ITEMS.registerSimpleItem("xenium", p -> p.rarity(Rarity.EPIC));

    // =========================================================================
    // CONCRETE CHAIN  (limestone → concrete)
    // =========================================================================

    public static final DeferredItem<Item> CONCRETE =
            ITEMS.registerSimpleItem("concrete");

    // =========================================================================
    // AURITE CHAIN  (raw aurite → aurite ingot → aurite wire → AI limiter)
    // =========================================================================

    public static final DeferredItem<Item> AURITE_INGOT =
            ITEMS.registerSimpleItem("aurite_ingot");
    public static final DeferredItem<Item> AURITE_WIRE =
            ITEMS.registerSimpleItem("aurite_wire");
    /** Works wherever aurite wire does, through the tag precious_wire. */
    public static final DeferredItem<Item> GOLD_WIRE =
            ITEMS.registerSimpleItem("gold_wire");
    public static final DeferredItem<Item> AI_LIMITER =
            ITEMS.registerSimpleItem("ai_limiter");

    // =========================================================================
    // QUARTZ CHAIN  (raw quartz → quartz crystal / silica → crystal oscillator)
    // =========================================================================

    public static final DeferredItem<Item> QUARTZ_CRYSTAL =
            ITEMS.registerSimpleItem("quartz_crystal");
    public static final DeferredItem<Item> SILICA =
            ITEMS.registerSimpleItem("silica");

    /** Made from oil, so nothing makes it yet; every recipe with it has a dearer one without. */
    public static final DeferredItem<Item> PLASTIC =
            ITEMS.registerSimpleItem("plastic");
    public static final DeferredItem<Item> RUBBER =
            ITEMS.registerSimpleItem("rubber");
    public static final DeferredItem<Item> POLYMER_RESIN =
            ITEMS.registerSimpleItem("polymer_resin");
    public static final DeferredItem<Item> BIOMASS =
            ITEMS.registerSimpleItem("biomass", p -> p.component(DataComponents.COOKING_FUEL, fuel(960)));
    /** Burns 1.5 times as long as coal. */
    public static final DeferredItem<Item> SOLID_BIOFUEL =
            ITEMS.registerSimpleItem("solid_biofuel", p -> p.component(DataComponents.COOKING_FUEL, fuel(2400)));
    public static final DeferredItem<Item> COMPACTED_BIOFUEL =
            ITEMS.registerSimpleItem("compacted_biofuel", p -> p.component(DataComponents.COOKING_FUEL, fuel(9 * 2400)));
    public static final DeferredItem<Item> COMPACTED_COAL =
            ITEMS.registerSimpleItem("compacted_coal");
    public static final DeferredItem<Item> CRYSTAL_OSCILLATOR =
            ITEMS.registerSimpleItem("crystal_oscillator");

    // =========================================================================
    // ELECTRONICS  (copper sheet + wire → circuit board → computer / HSC)
    // =========================================================================

    public static final DeferredItem<Item> CIRCUIT_BOARD =
            ITEMS.registerSimpleItem("circuit_board");
    public static final DeferredItem<Item> HIGH_SPEED_CONNECTOR =
            ITEMS.registerSimpleItem("high_speed_connector");
    public static final DeferredItem<Item> COMPUTER =
            ITEMS.registerSimpleItem("computer");

    // =========================================================================
    // ALUMINUM CHAIN  (raw bauxite → alumina solution → aluminum scrap → aluminum ingot → alclad sheet / casing)
    // =========================================================================

    public static final DeferredItem<Item> ALUMINUM_SCRAP =
            ITEMS.registerSimpleItem("aluminum_scrap");
    public static final DeferredItem<Item> ALUMINUM_INGOT =
            ITEMS.registerSimpleItem("aluminum_ingot");
    public static final DeferredItem<Item> ALCLAD_ALUMINUM_SHEET =
            ITEMS.registerSimpleItem("alclad_aluminum_sheet");
    public static final DeferredItem<Item> ALUMINUM_CASING =
            ITEMS.registerSimpleItem("aluminum_casing");

    // =========================================================================
    // UMBRITE CHAIN  (umbrite fragment → umbrite fluctuator)
    // =========================================================================

    /** Makes machines faster, see {@link com.kingcast25.sfactory.block.entity.Clock}. */
    public static final DeferredItem<Item> POWER_SHARD =
            ITEMS.registerSimpleItem("power_shard");

    public static final DeferredItem<Item> UMBRITE_FLUCTUATOR =
            ITEMS.registerSimpleItem("umbrite_fluctuator");

    // =========================================================================
    // MULTIBLOCK MACHINES
    // =========================================================================

    public static final DeferredItem<BlockItem> MACHINE_FRAME =
            ITEMS.registerSimpleBlockItem("machine_frame", ModBlocks.MACHINE_FRAME);

    public static final DeferredItem<BlockItem> MACHINE_FRAME_REINFORCED =
            ITEMS.registerSimpleBlockItem("machine_frame_reinforced", ModBlocks.MACHINE_FRAME_REINFORCED);

    public static final DeferredItem<BlockItem> MACHINE_FRAME_STEEL =
            ITEMS.registerSimpleBlockItem("machine_frame_steel", ModBlocks.MACHINE_FRAME_STEEL);

    public static final DeferredItem<BlockItem> MACHINE_FRAME_ALUMINUM =
            ITEMS.registerSimpleBlockItem("machine_frame_aluminum", ModBlocks.MACHINE_FRAME_ALUMINUM);

    public static Item frameItemForTier(MachineTier tier) {
        return switch (tier) {
            case BASIC      -> MACHINE_FRAME.get();
            case REINFORCED -> MACHINE_FRAME_REINFORCED.get();
            case STEEL      -> MACHINE_FRAME_STEEL.get();
            case ALUMINUM   -> MACHINE_FRAME_ALUMINUM.get();
        };
    }

    public static final DeferredItem<MachineItem> SMELTER_MK1 =
            ITEMS.registerItem("smelter",
                    props -> new MachineItem(ModBlocks.SMELTER_MK1.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> CONSTRUCTOR_MK1 =
            ITEMS.registerItem("constructor",
                    props -> new MachineItem(ModBlocks.CONSTRUCTOR_MK1.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> ASSEMBLER_MK1 =
            ITEMS.registerItem("assembler",
                    props -> new MachineItem(ModBlocks.ASSEMBLER_MK1.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> FOUNDRY =
            ITEMS.registerItem("foundry",
                    props -> new MachineItem(ModBlocks.FOUNDRY.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> MANUFACTURER =
            ITEMS.registerItem("manufacturer",
                    props -> new MachineItem(ModBlocks.MANUFACTURER.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> REFINERY =
            ITEMS.registerItem("refinery",
                    props -> new MachineItem(ModBlocks.REFINERY.get(), props.useBlockDescriptionPrefix()));
    public static final DeferredItem<MachineItem> GREENHOUSE =
            ITEMS.registerItem("greenhouse",
                    props -> new MachineItem(ModBlocks.GREENHOUSE.get(), props.useBlockDescriptionPrefix()));
    public static final DeferredItem<MachineItem> BLOCK_CUTTER =
            ITEMS.registerItem("block_cutter",
                    props -> new MachineItem(ModBlocks.BLOCK_CUTTER.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> BLENDER =
            ITEMS.registerItem("blender",
                    props -> new MachineItem(ModBlocks.BLENDER.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<BuildGunItem> BUILD_GUN =
            ITEMS.registerItem("build_gun", BuildGunItem::new);

    public static final DeferredItem<BlueprintItem> BLUEPRINT =
            ITEMS.registerItem("blueprint", BlueprintItem::new);

    public static final DeferredItem<BlueprintCacheItem> BLUEPRINT_CACHE =
            ITEMS.registerItem("blueprint_cache", BlueprintCacheItem::new);

    // =========================================================================
    // MACHINES
    // =========================================================================

    public static final DeferredItem<BlockItem> MINER_MK1 =
            ITEMS.registerSimpleBlockItem("miner_mk1", ModBlocks.MINER_MK1);

    public static final DeferredItem<BlockItem> MINER_MK2 =
            ITEMS.registerSimpleBlockItem("miner_mk2", ModBlocks.MINER_MK2);

    public static final DeferredItem<BlockItem> MINER_MK3 =
            ITEMS.registerSimpleBlockItem("miner_mk3", ModBlocks.MINER_MK3);

    public static final DeferredItem<BlockItem> SPLITTER =
            ITEMS.registerItem("splitter", p -> new BeltJunctionItem(ModBlocks.SPLITTER.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> FILTER_SPLITTER =
            ITEMS.registerItem("filter_splitter", p -> new BeltJunctionItem(ModBlocks.FILTER_SPLITTER.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> MERGER =
            ITEMS.registerItem("merger", p -> new BeltJunctionItem(ModBlocks.MERGER.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> PRIORITY_MERGER =
            ITEMS.registerItem("priority_merger", p -> new BeltJunctionItem(ModBlocks.PRIORITY_MERGER.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> CONVEYOR_MK1 =
            ITEMS.registerSimpleBlockItem("conveyor_mk1", ModBlocks.CONVEYOR_MK1);

    public static final DeferredItem<BlockItem> CONVEYOR_MK2 =
            ITEMS.registerSimpleBlockItem("conveyor_mk2", ModBlocks.CONVEYOR_MK2);

    public static final DeferredItem<BlockItem> CONVEYOR_MK3 =
            ITEMS.registerSimpleBlockItem("conveyor_mk3", ModBlocks.CONVEYOR_MK3);
    public static final DeferredItem<BlockItem> CONVEYOR_MK4 =
            ITEMS.registerSimpleBlockItem("conveyor_mk4", ModBlocks.CONVEYOR_MK4);
    public static final DeferredItem<BlockItem> CONVEYOR_MK5 =
            ITEMS.registerSimpleBlockItem("conveyor_mk5", ModBlocks.CONVEYOR_MK5);

    public static final DeferredItem<BlockItem> CONVEYOR_LIFT =
            ITEMS.registerItem("conveyor_lift", p -> new LiftItem(ModBlocks.CONVEYOR_LIFT.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<NodeScannerItem> NODE_SCANNER =
            ITEMS.registerItem("node_scanner", p -> new NodeScannerItem(p, 8, false), p -> p.stacksTo(1));
    public static final DeferredItem<NodeScannerItem> NODE_SCANNER_MK2 =
            ITEMS.registerItem("node_scanner_mk2", p -> new NodeScannerItem(p, 32, true), p -> p.stacksTo(1));

    public static final DeferredItem<ItemMagnetItem> ITEM_MAGNET =
            ITEMS.registerItem("item_magnet", ItemMagnetItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<ExperienceCharmItem> EXPERIENCE_CHARM =
            ITEMS.registerItem("experience_charm", ExperienceCharmItem::new, p -> p.stacksTo(1));

    public static final DeferredItem<ToolBeltItem> TOOL_BELT =
            ITEMS.registerItem("tool_belt", ToolBeltItem::new, p -> p.stacksTo(1));

    public static final DeferredItem<PowerDrillItem> POWER_DRILL =
            ITEMS.registerItem("power_drill", PowerDrillItem::new, p -> drill(p, BlockTags.INCORRECT_FOR_IRON_TOOL, 6));
    /** Digs like netherite. */
    public static final DeferredItem<PowerDrillItem> POWER_DRILL_MK2 =
            ITEMS.registerItem("power_drill_mk2", PowerDrillItem::new, p -> drill(p, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 9));
    /** A Mk.2 upgraded with a Reinforcement Kit: digs 5 by 5 and holds twice as much. */
    public static final DeferredItem<PowerDrillItem> POWER_DRILL_MK3 =
            ITEMS.registerItem("power_drill_mk3", p -> new PowerDrillItem(p, 2, 2 * PowerDrillItem.CAPACITY), p -> drill(p, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 10).fireResistant());

    private static Item.Properties drill(Item.Properties p, TagKey<Block> incorrect, float speed) {
        var blocks = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
        return p.stacksTo(1).enchantable(14).component(DataComponents.TOOL, new Tool(List.of(
                Tool.Rule.deniesDrops(blocks.getOrThrow(incorrect)),
                Tool.Rule.minesAndDrops(blocks.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), speed),
                Tool.Rule.minesAndDrops(blocks.getOrThrow(BlockTags.MINEABLE_WITH_SHOVEL), speed)), 1, 0, true));
    }

    public static final DeferredItem<ChainsawItem> CHAINSAW =
            ITEMS.registerItem("chainsaw", ChainsawItem::new, p -> p.stacksTo(1).enchantable(14).component(DataComponents.TOOL, new Tool(List.of(
                    Tool.Rule.minesAndDrops(BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK).getOrThrow(BlockTags.MINEABLE_WITH_AXE), 8)), 1, 0, true))
                    .attributes(ItemAttributeModifiers.builder()
                            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, ChainsawItem.DAMAGE, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, ChainsawItem.SPEED, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));

    public static final DeferredItem<Item> BLACK_POWDER =
            ITEMS.registerSimpleItem("black_powder");
    public static final DeferredItem<BlastChargeItem> BLAST_CHARGE =
            ITEMS.registerItem("blast_charge", BlastChargeItem::new, p -> p.stacksTo(16));
    public static final DeferredItem<DetonatorItem> DETONATOR =
            ITEMS.registerItem("detonator", DetonatorItem::new, p -> p.stacksTo(1));

    public static final DeferredItem<RebarGunItem> REBAR_GUN =
            ITEMS.registerItem("rebar_gun", RebarGunItem::new, p -> p.stacksTo(1).enchantable(1));
    /** Upgrading a case keeps what is in it. */
    public static final DeferredItem<RebarCaseItem> REBAR_CASE = rebarCase("rebar_case", 1), REBAR_CASE_MK2 = rebarCase("rebar_case_mk2", 3), REBAR_CASE_MK3 = rebarCase("rebar_case_mk3", 6);

    private static DeferredItem<RebarCaseItem> rebarCase(String name, int rows) { return ITEMS.registerItem(name, p -> new RebarCaseItem(p, rows), p -> p.stacksTo(1)); }

    public static final DeferredItem<Item> STEEL_REBAR =
            ITEMS.registerSimpleItem("steel_rebar");
    public static final DeferredItem<Item> EXPLOSIVE_REBAR =
            ITEMS.registerSimpleItem("explosive_rebar");
    public static final DeferredItem<Item> DEPLETED_URANIUM_REBAR = ITEMS.registerSimpleItem("depleted_uranium_rebar");

    public static final DeferredItem<JetpackItem> JETPACK =
            ITEMS.registerItem("jetpack", JetpackItem::new, p -> p.stacksTo(1).component(DataComponents.EQUIPPABLE,
                    Equippable.builder(EquipmentSlot.CHEST).setDamageOnHurt(false)
                            .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(SFactory.MODID, "jetpack"))).build()));

    public static final DeferredItem<ConveyorPlannerItem> CONVEYOR_PLANNER =
            ITEMS.registerItem("conveyor_planner", ConveyorPlannerItem::new);

    public static final DeferredItem<ConstructionToolItem> CONSTRUCTION_TOOL =
            ITEMS.registerItem("construction_tool", ConstructionToolItem::new);

    public static final DeferredItem<PipePlannerItem> PIPE_PLANNER =
            ITEMS.registerItem("pipe_planner", PipePlannerItem::new);

    // =========================================================================
    // POWER
    // =========================================================================

    // =========================================================================
    // FLUID
    // =========================================================================

    public static final DeferredItem<BlockItem> PIPE =
            ITEMS.registerSimpleBlockItem("pipe", ModBlocks.PIPE);

    public static final DeferredItem<BlockItem> PIPE_MK2 =
            ITEMS.registerSimpleBlockItem("pipe_mk2", ModBlocks.PIPE_MK2);

    public static final DeferredItem<BlockItem> PUMP =
            ITEMS.registerItem("pump", p -> new InlinePipeItem(ModBlocks.PUMP.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> PUMP_MK2 =
            ITEMS.registerItem("pump_mk2", p -> new InlinePipeItem(ModBlocks.PUMP_MK2.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> VALVE =
            ITEMS.registerItem("valve", p -> new InlinePipeItem(ModBlocks.VALVE.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> PIPE_METER =
            ITEMS.registerItem("pipe_meter", p -> new InlinePipeItem(ModBlocks.PIPE_METER.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> BELT_METER =
            ITEMS.registerItem("belt_meter", p -> new BeltJunctionItem(ModBlocks.BELT_METER.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<TruckItem> TRUCK =
            ITEMS.registerItem("truck", TruckItem::new, p -> p.stacksTo(1));

    public static final DeferredItem<RouteCopierItem> ROUTE_COPIER =
            ITEMS.registerItem("route_copier", RouteCopierItem::new, p -> p.stacksTo(1));

    public static final DeferredItem<Item> DRONE =
            ITEMS.registerSimpleItem("drone", p -> p.stacksTo(1));

    public static final DeferredItem<BlockItem> DRONE_PORT =
            ITEMS.registerSimpleBlockItem("drone_port", ModBlocks.DRONE_PORT);

    public static final DeferredItem<BlockItem> TRUCK_STATION =
            ITEMS.registerItem("truck_station", p -> new StorageItem(ModBlocks.TRUCK_STATION.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> STORAGE_CONTAINER =
            ITEMS.registerItem("storage_container", p -> new StorageItem(ModBlocks.STORAGE_CONTAINER.get(), p.useBlockDescriptionPrefix()));
    public static final DeferredItem<BlockItem> BULK_BIN =
            ITEMS.registerItem("bulk_bin", p -> new StorageItem(ModBlocks.BULK_BIN.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> FLUID_BUFFER =
            ITEMS.registerItem("fluid_buffer", p -> new FluidBufferItem(ModBlocks.FLUID_BUFFER.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> LARGE_FLUID_BUFFER =
            ITEMS.registerItem("large_fluid_buffer", p -> new FluidBufferItem(ModBlocks.LARGE_FLUID_BUFFER.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> FLUID_EXTRACTOR =
            ITEMS.registerItem("fluid_extractor", p -> new WaterExtractorItem(ModBlocks.FLUID_EXTRACTOR.get(), p.useBlockDescriptionPrefix()));
    public static final DeferredItem<BlockItem> FLUID_EXTRACTOR_MK2 =
            ITEMS.registerItem("fluid_extractor_mk2", p -> new WaterExtractorItem(ModBlocks.FLUID_EXTRACTOR_MK2.get(), p.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> FACTORY_BEACON =
            ITEMS.registerSimpleBlockItem("factory_beacon", ModBlocks.FACTORY_BEACON);

    public static final DeferredItem<BlockItem> LAUNCHER =
            ITEMS.registerSimpleBlockItem("launcher", ModBlocks.LAUNCHER);
    public static final DeferredItem<BlockItem> LAUNCHER_MK2 =
            ITEMS.registerSimpleBlockItem("launcher_mk2", ModBlocks.LAUNCHER_MK2);
    public static final DeferredItem<BlockItem> CATCHER =
            ITEMS.registerSimpleBlockItem("catcher", ModBlocks.CATCHER);
    public static final DeferredItem<ZiplineItem> ZIPLINE =
            ITEMS.registerItem("zipline", ZiplineItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<BlockItem> CREEPER_REPELLER =
            ITEMS.registerSimpleBlockItem("creeper_repeller", ModBlocks.CREEPER_REPELLER);

    public static final DeferredItem<BlockItem> POWERED_BOOKSHELF =
            ITEMS.registerSimpleBlockItem("powered_bookshelf", ModBlocks.POWERED_BOOKSHELF);

    public static final DeferredItem<BlockItem> MARKET =
            ITEMS.registerSimpleBlockItem("market", ModBlocks.MARKET);

    public static final DeferredItem<BlockItem> FACTORY_BEACON_MK2 =
            ITEMS.registerSimpleBlockItem("factory_beacon_mk2", ModBlocks.FACTORY_BEACON_MK2);
    public static final DeferredItem<BlockItem> XENIUM_INFUSER =
            ITEMS.registerSimpleBlockItem("xenium_infuser", ModBlocks.XENIUM_INFUSER);
    public static final DeferredItem<BlockItem> MATTER_DUPLICATOR =
            ITEMS.registerSimpleBlockItem("matter_duplicator", ModBlocks.MATTER_DUPLICATOR);
    public static final DeferredItem<BlockItem> POWER_AUGMENTER =
            ITEMS.registerSimpleBlockItem("power_augmenter", ModBlocks.POWER_AUGMENTER);
    public static final DeferredItem<BlockItem> PACKAGER =
            ITEMS.registerSimpleBlockItem("packager", ModBlocks.PACKAGER);

    public static final DeferredItem<BlockItem> RESEARCH_BENCH =
            ITEMS.registerSimpleBlockItem("research_bench", ModBlocks.RESEARCH_BENCH);

    public static final DeferredItem<Item> HARD_DRIVE =
            ITEMS.registerSimpleItem("hard_drive");

    public static final DeferredItem<CanisterItem> FLUID_CANISTER =
            ITEMS.registerItem("fluid_canister", CanisterItem::new);

    public static final DeferredItem<BlockItem> OIL_EXTRACTOR =
            ITEMS.registerSimpleBlockItem("oil_extractor", ModBlocks.OIL_EXTRACTOR);

    public static final DeferredItem<MachineItem> FUEL_GENERATOR =
            ITEMS.registerItem("fuel_generator", props -> new MachineItem(ModBlocks.FUEL_GENERATOR.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> NUCLEAR_POWER_PLANT =
            ITEMS.registerItem("nuclear_power_plant", props -> new MachineItem(ModBlocks.NUCLEAR_POWER_PLANT.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> STEAM_TURBINE =
            ITEMS.registerItem("steam_turbine", props -> new MachineItem(ModBlocks.STEAM_TURBINE.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> LAUNCH_PAD =
            ITEMS.registerItem("launch_pad", props -> new MachineItem(ModBlocks.LAUNCH_PAD.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> COAL_GENERATOR =
            ITEMS.registerItem("coal_generator", props -> new MachineItem(ModBlocks.COAL_GENERATOR.get(), props.useBlockDescriptionPrefix()));

    // =========================================================================
    // POWER
    // =========================================================================

    public static final DeferredItem<BlockItem> POWER_POLE =
            ITEMS.registerSimpleBlockItem("power_pole", ModBlocks.POWER_POLE);

    public static final DeferredItem<BlockItem> POWER_POLE_MK2 =
            ITEMS.registerSimpleBlockItem("power_pole_mk2", ModBlocks.POWER_POLE_MK2);

    public static final DeferredItem<BlockItem> POWER_POLE_MK3 =
            ITEMS.registerSimpleBlockItem("power_pole_mk3", ModBlocks.POWER_POLE_MK3);

    public static final DeferredItem<BlockItem> TRANSMISSION_TOWER =
            ITEMS.registerSimpleBlockItem("transmission_tower", ModBlocks.TRANSMISSION_TOWER);

    public static final DeferredItem<BlockItem> TRANSFORMER =
            ITEMS.registerSimpleBlockItem("transformer", ModBlocks.TRANSFORMER);

    public static final DeferredItem<BlockItem> HV_TRANSMISSION_TOWER =
            ITEMS.registerSimpleBlockItem("hv_transmission_tower", ModBlocks.HV_TRANSMISSION_TOWER);

    public static final DeferredItem<BlockItem> HV_TRANSFORMER =
            ITEMS.registerSimpleBlockItem("hv_transformer", ModBlocks.HV_TRANSFORMER);

    public static final DeferredItem<BlockItem> BREAKER =
            ITEMS.registerSimpleBlockItem("breaker", ModBlocks.BREAKER);

    public static final DeferredItem<MachineItem> BIOMASS_BURNER =
            ITEMS.registerItem("biomass_burner", props -> new MachineItem(ModBlocks.BIOMASS_BURNER.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<MachineItem> POWER_STORAGE =
            ITEMS.registerItem("power_storage", props -> new MachineItem(ModBlocks.POWER_STORAGE.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> SOLAR_PANEL =
            ITEMS.registerSimpleBlockItem("solar_panel", ModBlocks.SOLAR_PANEL, props -> props.component(DataComponents.LORE,
                    new ItemLore(List.of(Component.literal("Makes " + SolarPanelBlockEntity.FE_PER_TICK + " FE/t in daylight under open sky")
                            .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false))))));

    public static final DeferredItem<WireItem> POWER_WIRE =
            ITEMS.registerItem("power_wire", WireItem::new);

    public static final DeferredItem<DataCableItem> DATA_CABLE =
            ITEMS.registerItem("data_cable", DataCableItem::new);

    public static final DeferredItem<BlockItem> DATA_CONNECTOR =
            ITEMS.registerSimpleBlockItem("data_connector", ModBlocks.DATA_CONNECTOR);

    public static final DeferredItem<BlockItem> DATA_PASS_THROUGH =
            ITEMS.registerSimpleBlockItem("data_pass_through", ModBlocks.DATA_PASS_THROUGH);

    public static final DeferredItem<BlockItem> DISPLAY =
            ITEMS.registerSimpleBlockItem("display", ModBlocks.DISPLAY);

    // =========================================================================
    // DIMENSIONAL
    // =========================================================================

    public static final DeferredItem<BlockItem> DIMENSIONAL_STORAGE =
            ITEMS.registerSimpleBlockItem("dimensional_storage", ModBlocks.DIMENSIONAL_STORAGE);
    public static final DeferredItem<BlockItem> DIMENSIONAL_STORAGE_MK2 =
            ITEMS.registerSimpleBlockItem("dimensional_storage_mk2", ModBlocks.DIMENSIONAL_STORAGE_MK2);
    public static final DeferredItem<BlockItem> DIMENSIONAL_STORAGE_MK3 =
            ITEMS.registerSimpleBlockItem("dimensional_storage_mk3", ModBlocks.DIMENSIONAL_STORAGE_MK3);
    public static final DeferredItem<BlockItem> DIMENSIONAL_INTERFACE =
            ITEMS.registerSimpleBlockItem("dimensional_interface", ModBlocks.DIMENSIONAL_INTERFACE);
    public static final DeferredItem<Item> ANCIENT_RELIC = ITEMS.registerSimpleItem("ancient_relic");
    public static final DeferredItem<Item> UMBRITE_AMPLIFIER = ITEMS.registerSimpleItem("umbrite_amplifier");
    public static final DeferredItem<StorageUpgradeItem> DIMENSIONAL_EXPANSION =
            ITEMS.registerItem("dimensional_expansion", p -> new StorageUpgradeItem(p, store -> store.upgrade(true)));
    public static final DeferredItem<StorageUpgradeItem> DIMENSIONAL_COMPRESSOR =
            ITEMS.registerItem("dimensional_compressor", p -> new StorageUpgradeItem(p, store -> store.upgrade(false)));
    public static final DeferredItem<StorageUpgradeItem> DIMENSIONAL_NEXUS =
            ITEMS.registerItem("dimensional_nexus", p -> new StorageUpgradeItem(p.rarity(Rarity.EPIC), DimensionalStorage.Store::addNexus));
    public static final DeferredItem<BlockItem> PERSONAL_POWER_LINK =
            ITEMS.registerSimpleBlockItem("personal_power_link", ModBlocks.PERSONAL_POWER_LINK);
    public static final DeferredItem<DimensionalWrenchItem> DIMENSIONAL_WRENCH =
            ITEMS.registerItem("dimensional_wrench", DimensionalWrenchItem::new, p -> p.stacksTo(1));

    public static final DeferredItem<BlockItem> BELT_LINK =
            ITEMS.registerSimpleBlockItem("belt_link", ModBlocks.BELT_LINK);

    public static final DeferredItem<BlockItem> PIPE_LINK =
            ITEMS.registerSimpleBlockItem("pipe_link", ModBlocks.PIPE_LINK);

    public static final DeferredItem<BlockItem> POWER_CONNECTOR =
            ITEMS.registerSimpleBlockItem("power_connector", ModBlocks.POWER_CONNECTOR);

    public static final DeferredItem<BlockItem> POWER_CONNECTOR_MK2 =
            ITEMS.registerSimpleBlockItem("power_connector_mk2", ModBlocks.POWER_CONNECTOR_MK2);

    public static final DeferredItem<BlockItem> POWER_CONNECTOR_MK3 =
            ITEMS.registerSimpleBlockItem("power_connector_mk3", ModBlocks.POWER_CONNECTOR_MK3);

    public static final DeferredItem<BlockItem> POWER_PASS_THROUGH =
            ITEMS.registerSimpleBlockItem("power_pass_through", ModBlocks.POWER_PASS_THROUGH);

    public static final DeferredItem<BlockItem> POWER_PASS_THROUGH_MK2 =
            ITEMS.registerSimpleBlockItem("power_pass_through_mk2", ModBlocks.POWER_PASS_THROUGH_MK2);

    public static final DeferredItem<BlockItem> POWER_PASS_THROUGH_MK3 =
            ITEMS.registerSimpleBlockItem("power_pass_through_mk3", ModBlocks.POWER_PASS_THROUGH_MK3);

    public static final DeferredItem<BlockItem> POWER_INTERFACE =
            ITEMS.registerSimpleBlockItem("power_interface", ModBlocks.POWER_INTERFACE);

    public static final DeferredItem<BlockItem> POWER_LINK =
            ITEMS.registerSimpleBlockItem("power_link", ModBlocks.POWER_LINK);

    public static final DeferredItem<BlockItem> HYPERTUBE_GATE =
            ITEMS.registerSimpleBlockItem("hypertube_gate", ModBlocks.HYPERTUBE_GATE);

    public static final DeferredItem<DimensionalBagItem> DIMENSIONAL_BAG =
            ITEMS.registerItem("dimensional_bag", DimensionalBagItem::new);

    public static final DeferredItem<BladeRunnersItem> BLADE_RUNNERS =
            ITEMS.registerItem("blade_runners", BladeRunnersItem::new, p -> poweredArmor(p, "blade_runners", EquipmentSlot.FEET, 3));

    public static final DeferredItem<HoverPackItem> HOVER_PACK =
            ITEMS.registerItem("hover_pack", p -> new HoverPackItem(p, 24, 50, false), p -> poweredArmor(p, "hover_pack", EquipmentSlot.CHEST, 8));

    public static final DeferredItem<HoverPackItem> HOVER_PACK_MK2 =
            ITEMS.registerItem("hover_pack_mk2", p -> new HoverPackItem(p, 48, 150, true), p -> poweredArmor(p, "hover_pack_mk2", EquipmentSlot.CHEST, 8));

    // STEEL AND ALCLAD GEAR: steel is about diamond, alclad between diamond and netherite, Reinforced Alclad (a Reinforcement Kit from a
    // Nether crash site upgrades alclad in a Smithing Table) like netherite but faster and lighter
    private static final ToolMaterial STEEL_TOOLS = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1200, 7.5F, 3, 14, itemTag("steel_tool_materials"));
    private static final ToolMaterial ALCLAD_TOOLS = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1600, 8.5F, 3, 16, itemTag("alclad_tool_materials"));
    private static final ToolMaterial REINFORCED_ALCLAD_TOOLS = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2100, 10, 4, 16, itemTag("alclad_tool_materials"));
    private static final ArmorMaterial STEEL_ARMOR = new ArmorMaterial(30, defense(3, 6, 8, 3), 12, SoundEvents.ARMOR_EQUIP_IRON, 1.5F, 0,
            itemTag("steel_tool_materials"), ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(SFactory.MODID, "steel")));
    private static final ArmorMaterial ALCLAD_ARMOR = new ArmorMaterial(34, defense(3, 6, 8, 3), 16, SoundEvents.ARMOR_EQUIP_IRON, 2.5F, 0,
            itemTag("alclad_tool_materials"), ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(SFactory.MODID, "alclad")));
    private static final ArmorMaterial REINFORCED_ALCLAD_ARMOR = new ArmorMaterial(37, defense(3, 6, 8, 3), 16, SoundEvents.ARMOR_EQUIP_NETHERITE, 3, 0.05F,
            itemTag("alclad_tool_materials"), ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(SFactory.MODID, "reinforced_alclad")));

    /** Only in chests of Nether crash sites; upgrades alclad gear. */
    public static final DeferredItem<Item> REINFORCEMENT_KIT = ITEMS.registerItem("reinforcement_kit", Item::new, p -> p.fireResistant());

    public static final DeferredItem<Item> STEEL_SWORD = ITEMS.registerItem("steel_sword", Item::new, p -> p.sword(STEEL_TOOLS, 3, -2.4F));
    public static final DeferredItem<Item> STEEL_PICKAXE = ITEMS.registerItem("steel_pickaxe", Item::new, p -> p.pickaxe(STEEL_TOOLS, 1, -2.8F));
    public static final DeferredItem<Item> STEEL_AXE = ITEMS.registerItem("steel_axe", Item::new, p -> p.axe(STEEL_TOOLS, 5, -3));
    public static final DeferredItem<Item> STEEL_SHOVEL = ITEMS.registerItem("steel_shovel", Item::new, p -> p.shovel(STEEL_TOOLS, 1.5F, -3));
    public static final DeferredItem<Item> STEEL_HOE = ITEMS.registerItem("steel_hoe", Item::new, p -> p.hoe(STEEL_TOOLS, -3, 0));
    public static final DeferredItem<Item> STEEL_HELMET = ITEMS.registerItem("steel_helmet", Item::new, p -> p.humanoidArmor(STEEL_ARMOR, ArmorType.HELMET));
    public static final DeferredItem<Item> STEEL_CHESTPLATE = ITEMS.registerItem("steel_chestplate", Item::new, p -> p.humanoidArmor(STEEL_ARMOR, ArmorType.CHESTPLATE));
    public static final DeferredItem<Item> STEEL_LEGGINGS = ITEMS.registerItem("steel_leggings", Item::new, p -> p.humanoidArmor(STEEL_ARMOR, ArmorType.LEGGINGS));
    public static final DeferredItem<Item> STEEL_BOOTS = ITEMS.registerItem("steel_boots", Item::new, p -> p.humanoidArmor(STEEL_ARMOR, ArmorType.BOOTS));
    public static final DeferredItem<Item> ALCLAD_SWORD = ITEMS.registerItem("alclad_sword", Item::new, p -> p.sword(ALCLAD_TOOLS, 3, -2.3F));
    public static final DeferredItem<Item> ALCLAD_PICKAXE = ITEMS.registerItem("alclad_pickaxe", Item::new, p -> p.pickaxe(ALCLAD_TOOLS, 1, -2.7F));
    public static final DeferredItem<Item> ALCLAD_AXE = ITEMS.registerItem("alclad_axe", Item::new, p -> p.axe(ALCLAD_TOOLS, 5, -2.9F));
    public static final DeferredItem<Item> ALCLAD_SHOVEL = ITEMS.registerItem("alclad_shovel", Item::new, p -> p.shovel(ALCLAD_TOOLS, 1.5F, -2.9F));
    public static final DeferredItem<Item> ALCLAD_HOE = ITEMS.registerItem("alclad_hoe", Item::new, p -> p.hoe(ALCLAD_TOOLS, -3.5F, 0));
    public static final DeferredItem<Item> ALCLAD_HELMET = ITEMS.registerItem("alclad_helmet", Item::new, p -> p.humanoidArmor(ALCLAD_ARMOR, ArmorType.HELMET));
    public static final DeferredItem<Item> ALCLAD_CHESTPLATE = ITEMS.registerItem("alclad_chestplate", Item::new, p -> p.humanoidArmor(ALCLAD_ARMOR, ArmorType.CHESTPLATE));
    public static final DeferredItem<Item> ALCLAD_LEGGINGS = ITEMS.registerItem("alclad_leggings", Item::new, p -> p.humanoidArmor(ALCLAD_ARMOR, ArmorType.LEGGINGS));
    public static final DeferredItem<Item> ALCLAD_BOOTS = ITEMS.registerItem("alclad_boots", Item::new, p -> p.humanoidArmor(ALCLAD_ARMOR, ArmorType.BOOTS));
    public static final DeferredItem<Item> REINFORCED_ALCLAD_SWORD = ITEMS.registerItem("reinforced_alclad_sword", Item::new, p -> p.sword(REINFORCED_ALCLAD_TOOLS, 3, -2.2F).fireResistant());
    public static final DeferredItem<Item> REINFORCED_ALCLAD_PICKAXE = ITEMS.registerItem("reinforced_alclad_pickaxe", Item::new, p -> p.pickaxe(REINFORCED_ALCLAD_TOOLS, 1, -2.7F).fireResistant());
    public static final DeferredItem<Item> REINFORCED_ALCLAD_AXE = ITEMS.registerItem("reinforced_alclad_axe", Item::new, p -> p.axe(REINFORCED_ALCLAD_TOOLS, 5, -2.9F).fireResistant());
    public static final DeferredItem<Item> REINFORCED_ALCLAD_SHOVEL = ITEMS.registerItem("reinforced_alclad_shovel", Item::new, p -> p.shovel(REINFORCED_ALCLAD_TOOLS, 1.5F, -2.9F).fireResistant());
    public static final DeferredItem<Item> REINFORCED_ALCLAD_HOE = ITEMS.registerItem("reinforced_alclad_hoe", Item::new, p -> p.hoe(REINFORCED_ALCLAD_TOOLS, -4, 0).fireResistant());
    public static final DeferredItem<Item> REINFORCED_ALCLAD_HELMET = ITEMS.registerItem("reinforced_alclad_helmet", Item::new, p -> p.humanoidArmor(REINFORCED_ALCLAD_ARMOR, ArmorType.HELMET).fireResistant());
    public static final DeferredItem<Item> REINFORCED_ALCLAD_CHESTPLATE = ITEMS.registerItem("reinforced_alclad_chestplate", Item::new, p -> p.humanoidArmor(REINFORCED_ALCLAD_ARMOR, ArmorType.CHESTPLATE).fireResistant());
    public static final DeferredItem<Item> REINFORCED_ALCLAD_LEGGINGS = ITEMS.registerItem("reinforced_alclad_leggings", Item::new, p -> p.humanoidArmor(REINFORCED_ALCLAD_ARMOR, ArmorType.LEGGINGS).fireResistant());
    public static final DeferredItem<Item> REINFORCED_ALCLAD_BOOTS = ITEMS.registerItem("reinforced_alclad_boots", Item::new, p -> p.humanoidArmor(REINFORCED_ALCLAD_ARMOR, ArmorType.BOOTS).fireResistant());

    private static TagKey<Item> itemTag(String name) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SFactory.MODID, name));
    }

    private static Map<ArmorType, Integer> defense(int boots, int legs, int chest, int helmet) {
        return Map.of(ArmorType.BOOTS, boots, ArmorType.LEGGINGS, legs, ArmorType.CHESTPLATE, chest, ArmorType.HELMET, helmet, ArmorType.BODY, chest);
    }

    /** As tough as diamond armor. */
    private static Item.Properties poweredArmor(Item.Properties props, String name, EquipmentSlot slot, int armor) {
        Identifier id = Identifier.fromNamespaceAndPath(SFactory.MODID, name);
        return props.stacksTo(1).component(DataComponents.EQUIPPABLE, Equippable.builder(slot).setDamageOnHurt(false).setEquipSound(SoundEvents.ARMOR_EQUIP_DIAMOND)
                        .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, id)).build())
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ARMOR, new AttributeModifier(id, armor, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.bySlot(slot))
                        .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.bySlot(slot)).build());
    }

    /** Burns this many ticks in a furnace. */
    private static CookingFuel fuel(int ticks) {
        return new CookingFuel(new ResolvableInt.Constant(ticks), ResolvableFloat.fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER));
    }
}
