package com.kingcast25.satisfactorycraft.init;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(SatisfactoryCraft.MODID);

    // =========================================================================
    // BLOCK ITEMS
    // =========================================================================

    // Ore block items
    public static final DeferredItem<BlockItem> CATERIUM_ORE =
            ITEMS.registerSimpleBlockItem("caterium_ore", ModBlocks.CATERIUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_CATERIUM_ORE =
            ITEMS.registerSimpleBlockItem("deepslate_caterium_ore", ModBlocks.DEEPSLATE_CATERIUM_ORE);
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
    public static final DeferredItem<BlockItem> SAM_ORE =
            ITEMS.registerSimpleBlockItem("sam_ore", ModBlocks.SAM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SAM_ORE =
            ITEMS.registerSimpleBlockItem("deepslate_sam_ore", ModBlocks.DEEPSLATE_SAM_ORE);

    // Resource node block items
    public static final DeferredItem<BlockItem> IRON_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("iron_resource_node", ModBlocks.IRON_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> COPPER_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("copper_resource_node", ModBlocks.COPPER_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> LIMESTONE_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("limestone_resource_node", ModBlocks.LIMESTONE_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> COAL_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("coal_resource_node", ModBlocks.COAL_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> CATERIUM_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("caterium_resource_node", ModBlocks.CATERIUM_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> BAUXITE_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("bauxite_resource_node", ModBlocks.BAUXITE_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> RAW_QUARTZ_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("raw_quartz_resource_node", ModBlocks.RAW_QUARTZ_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> SULFUR_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("sulfur_resource_node", ModBlocks.SULFUR_RESOURCE_NODE);
    public static final DeferredItem<BlockItem> SAM_RESOURCE_NODE =
            ITEMS.registerSimpleBlockItem("sam_resource_node", ModBlocks.SAM_RESOURCE_NODE);

    // =========================================================================
    // RAW RESOURCES — dropped by ore blocks; Miner output from resource nodes
    // =========================================================================

    public static final DeferredItem<Item> RAW_CATERIUM =
            ITEMS.register("raw_caterium", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> RAW_BAUXITE =
            ITEMS.register("raw_bauxite", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> RAW_QUARTZ =
            ITEMS.register("raw_quartz", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SULFUR_CRYSTAL =
            ITEMS.register("sulfur_crystal", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SAM_FRAGMENT =
            ITEMS.register("sam_fragment", () -> new Item(new Item.Properties()));
    /** Produced by Miner on Limestone Resource Node; crafted from stone as an early-game bootstrap. */
    public static final DeferredItem<Item> LIMESTONE =
            ITEMS.register("limestone", () -> new Item(new Item.Properties()));

    // =========================================================================
    // IRON CHAIN  (iron ingot → plate → rod → screw → reinforced plate → frame)
    // =========================================================================

    public static final DeferredItem<Item> IRON_PLATE =
            ITEMS.register("iron_plate", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> IRON_ROD =
            ITEMS.register("iron_rod", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SCREW =
            ITEMS.register("screw", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> REINFORCED_IRON_PLATE =
            ITEMS.register("reinforced_iron_plate", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> MODULAR_FRAME =
            ITEMS.register("modular_frame", () -> new Item(new Item.Properties()));

    // =========================================================================
    // COPPER CHAIN  (copper ingot → wire → cable / copper sheet → rotor → motor)
    // =========================================================================

    public static final DeferredItem<Item> WIRE =
            ITEMS.register("wire", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> CABLE =
            ITEMS.register("cable", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> COPPER_SHEET =
            ITEMS.register("copper_sheet", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> ROTOR =
            ITEMS.register("rotor", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> STATOR =
            ITEMS.register("stator", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> MOTOR =
            ITEMS.register("motor", () -> new Item(new Item.Properties()));

    // =========================================================================
    // STEEL CHAIN  (iron + coal → steel ingot → beam / pipe → frames)
    // =========================================================================

    public static final DeferredItem<Item> STEEL_INGOT =
            ITEMS.register("steel_ingot", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> STEEL_BEAM =
            ITEMS.register("steel_beam", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> STEEL_PIPE =
            ITEMS.register("steel_pipe", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> VERSATILE_FRAMEWORK =
            ITEMS.register("versatile_framework", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> ENCASED_INDUSTRIAL_BEAM =
            ITEMS.register("encased_industrial_beam", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> HEAVY_MODULAR_FRAME =
            ITEMS.register("heavy_modular_frame", () -> new Item(new Item.Properties()));

    // =========================================================================
    // CONCRETE CHAIN  (limestone → concrete)
    // =========================================================================

    public static final DeferredItem<Item> CONCRETE =
            ITEMS.register("concrete", () -> new Item(new Item.Properties()));

    // =========================================================================
    // CATERIUM CHAIN  (raw caterium → caterium ingot → quickwire → AI limiter)
    // =========================================================================

    public static final DeferredItem<Item> CATERIUM_INGOT =
            ITEMS.register("caterium_ingot", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> QUICKWIRE =
            ITEMS.register("quickwire", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> AI_LIMITER =
            ITEMS.register("ai_limiter", () -> new Item(new Item.Properties()));

    // =========================================================================
    // QUARTZ CHAIN  (raw quartz → quartz crystal / silica → crystal oscillator)
    // =========================================================================

    public static final DeferredItem<Item> QUARTZ_CRYSTAL =
            ITEMS.register("quartz_crystal", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SILICA =
            ITEMS.register("silica", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> CRYSTAL_OSCILLATOR =
            ITEMS.register("crystal_oscillator", () -> new Item(new Item.Properties()));

    // =========================================================================
    // ELECTRONICS  (copper sheet + wire → circuit board → computer / HSC)
    // =========================================================================

    public static final DeferredItem<Item> CIRCUIT_BOARD =
            ITEMS.register("circuit_board", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> HIGH_SPEED_CONNECTOR =
            ITEMS.register("high_speed_connector", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> COMPUTER =
            ITEMS.register("computer", () -> new Item(new Item.Properties()));

    // =========================================================================
    // ALUMINUM CHAIN  (raw bauxite → aluminum ingot → alclad sheet / casing)
    // =========================================================================

    public static final DeferredItem<Item> ALUMINUM_INGOT =
            ITEMS.register("aluminum_ingot", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> ALCLAD_ALUMINUM_SHEET =
            ITEMS.register("alclad_aluminum_sheet", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> ALUMINUM_CASING =
            ITEMS.register("aluminum_casing", () -> new Item(new Item.Properties()));

    // =========================================================================
    // SAM CHAIN  (sam fragment → sam fluctuator)
    // =========================================================================

    public static final DeferredItem<Item> SAM_FLUCTUATOR =
            ITEMS.register("sam_fluctuator", () -> new Item(new Item.Properties()));
}
