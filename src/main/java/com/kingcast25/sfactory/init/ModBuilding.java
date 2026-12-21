package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.block.BeltWallBlock;
import com.kingcast25.sfactory.block.building.BeamBlock;
import com.kingcast25.sfactory.block.building.CatwalkBlock;
import com.kingcast25.sfactory.block.building.BundleCornerBlock;
import com.kingcast25.sfactory.block.building.FixtureBlock;
import com.kingcast25.sfactory.block.building.MarkingBlock;
import com.kingcast25.sfactory.block.building.RailingBlock;
import com.kingcast25.sfactory.block.building.SlidingDoorBlock;
import com.kingcast25.sfactory.block.building.TurnedBlock;
import com.kingcast25.sfactory.block.building.WindowBlock;
import com.kingcast25.sfactory.block.building.WindowPaneBlock;
import com.kingcast25.sfactory.item.BeltJunctionItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * Blocks to build halls with. They do nothing else, except for the belt walls.
 * Models, recipes, names and all other data come from generate_building_blocks.py, which lists the same blocks.
 */
public final class ModBuilding {

    /** Everything, in the order of the creative tab. */
    public static final List<DeferredItem<? extends Item>> ITEMS = new ArrayList<>();

    /** Blocks that only differ in colour, such as all stairs of painted foundations. */
    private static final List<Map<DyeColor, DeferredBlock<? extends Block>>> PAINTED = new ArrayList<>();

    private static final Map<DyeColor, DeferredBlock<? extends Block>> BELT_WALLS;

    public static final DeferredBlock<Block> FACTORY_DOOR;

    static {
        var foundations = painted("foundation", colour -> Block::new);
        painted("foundation_slab", colour -> SlabBlock::new);
        painted("foundation_stairs", colour -> props -> new StairBlock(foundations.get(colour).get().defaultBlockState(), props));
        painted("foundation_ramp", colour -> ModBuilding::ramp);
        for (String top : List.of("brick", "stone_brick", "tiled", "smooth", "plated")) painted(top + "_foundation", colour -> Block::new);
        for (String top : List.of("brick", "stone_brick", "tiled", "plated")) block(top + "_foundation_slab", SlabBlock::new, SoundType.METAL);
        painted("smooth_foundation_slab", colour -> SlabBlock::new);
        for (String floor : List.of("concrete_foundation", "polished_concrete", "asphalt", "grip_metal")) {
            SoundType sound = floor.equals("grip_metal") ? SoundType.METAL : SoundType.STONE;
            family(floor, sound);
            block(floor + "_ramp", ModBuilding::ramp, sound);
        }

        painted("wall_panel", colour -> Block::new);
        painted("corrugated_steel", colour -> Block::new);
        block("concrete_wall", Block::new, SoundType.STONE);
        BELT_WALLS = inEveryColour(colour -> {
            String name = colour.getName() + "_belt_wall";
            DeferredBlock<BeltWallBlock> wall = ModBlocks.BLOCKS.registerBlock(name, BeltWallBlock::new, () -> metal().mapColor(colour).noOcclusion());
            ITEMS.add(ModItems.ITEMS.registerItem(name, props -> new BeltJunctionItem(wall.get(), props.useBlockDescriptionPrefix())));
            return wall;
        });

        block("steel_girder", props -> new BeamBlock(props, 12), SoundType.METAL);
        block("steel_pillar", props -> new BeamBlock(props, 10), SoundType.METAL);
        block("plain_pillar", props -> new BeamBlock(props, 10), SoundType.METAL);
        block("concrete_pillar", props -> new BeamBlock(props, 12), SoundType.STONE);
        open("frame_pillar", props -> new BeamBlock(props, 12));
        block("small_metal_pillar", props -> new BeamBlock(props, 6), SoundType.METAL);
        block("brick_pillar", props -> new BeamBlock(props, 12), SoundType.STONE);
        painted("banded_pillar", colour -> props -> new BeamBlock(props, 10));
        painted("striped_pillar", colour -> props -> new BeamBlock(props, 10));
        block("girder_brace", props -> new TurnedBlock(props, TurnedBlock.BRACE), SoundType.METAL);
        open("steel_scaffold", TransparentBlock::new);
        block("steel_plating", Block::new, SoundType.METAL);

        open("catwalk", CatwalkBlock::new);
        open("catwalk_stairs", props -> new TurnedBlock(props, TurnedBlock.STAIRS));
        open("railing", RailingBlock::new);
        open("industrial_ladder", LadderBlock::new);

        for (String glass : List.of("factory_window", "reinforced_glass", "broken_window")) {
            block(glass, WindowBlock::new, SoundType.GLASS, ModBuilding::glass);
            block(glass + "_pane", WindowPaneBlock::new, SoundType.GLASS, ModBuilding::glass);
        }

        FACTORY_DOOR = open("factory_door", SlidingDoorBlock::new);
        open("factory_hatch", props -> new TrapDoorBlock(BlockSetType.COPPER, props));
        lamp("ceiling_light", 14, 14, 2);
        lamp("wall_light", 6, 10, 5);
        lamp("floodlight", 14, 12, 9);

        block("hazard_block", Block::new, SoundType.STONE);
        for (String marking : List.of("arrow_marking", "lane_marking", "hazard_marking")) {
            block(marking, MarkingBlock::new, SoundType.STONE, props -> props.noCollision().noOcclusion().instabreak());
        }
        for (String sign : List.of("power_sign", "fluid_sign", "danger_sign", "items_sign")) open(sign, props -> new FixtureBlock(props, 14, 14, 1));
        block("industrial_vent", props -> new TurnedBlock(props, Shapes.block()), SoundType.METAL);
        block("pipe_bundle", props -> new BeamBlock(props, 14), SoundType.METAL);
        block("cable_bundle", props -> new BeamBlock(props, 8), SoundType.WOOL);
        block("pipe_bundle_corner", BundleCornerBlock::new, SoundType.METAL);
        block("cable_bundle_corner", BundleCornerBlock::new, SoundType.WOOL);
        block("cargo_crate", Block::new, SoundType.METAL);

        for (String hull : List.of("dented_hull", "scorched_hull", "rusted_hull")) family(hull, SoundType.METAL);
        block("torn_cables", props -> new FixtureBlock(props, 12, 12, 12), SoundType.WOOL, props -> props.noCollision().noOcclusion().instabreak());
    }

    /** The same block in another colour, or null if it isn't painted. */
    public static @Nullable Block painted(Block block, DyeColor colour) {
        for (var kind : PAINTED) if (kind.values().stream().anyMatch(b -> b.get() == block)) return kind.get(colour).get();
        return null;
    }

    public static Stream<Block> beltWalls() { return BELT_WALLS.values().stream().map(DeferredBlock::get); }

    private static BlockBehaviour.Properties metal() { return BlockBehaviour.Properties.of().strength(2, 6).sound(SoundType.METAL); }

    private static BlockBehaviour.Properties glass(BlockBehaviour.Properties props) {
        return props.strength(0.5f, 6).noOcclusion().isValidSpawn((state, level, pos, entity) -> false)
                .isRedstoneConductor((state, level, pos) -> false).isSuffocating((state, level, pos) -> false);
    }

    private static Block ramp(BlockBehaviour.Properties props) { return new TurnedBlock(props, TurnedBlock.RAMP); }

    private static void lamp(String name, int width, int height, int depth) {
        block(name, props -> new FixtureBlock(props, width, height, depth), SoundType.METAL, props -> props.noOcclusion().lightLevel(state -> 15));
    }

    /** Something you can look past. */
    private static DeferredBlock<Block> open(String name, Function<BlockBehaviour.Properties, ? extends Block> factory) {
        return block(name, factory, SoundType.METAL, BlockBehaviour.Properties::noOcclusion);
    }

    private static DeferredBlock<Block> block(String name, Function<BlockBehaviour.Properties, ? extends Block> factory, SoundType sound) {
        return block(name, factory, sound, UnaryOperator.identity());
    }

    private static DeferredBlock<Block> block(String name, Function<BlockBehaviour.Properties, ? extends Block> factory, SoundType sound,
                                              UnaryOperator<BlockBehaviour.Properties> more) {
        DeferredBlock<Block> block = ModBlocks.BLOCKS.registerBlock(name, factory, () -> more.apply(metal().sound(sound)));
        ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(name, block));
        return block;
    }

    /** A block with its slab and stairs. */
    private static void family(String name, SoundType sound) {
        DeferredBlock<Block> base = block(name, Block::new, sound);
        block(name + "_slab", SlabBlock::new, sound);
        block(name + "_stairs", props -> new StairBlock(base.get().defaultBlockState(), props), sound);
    }

    private static Map<DyeColor, DeferredBlock<? extends Block>> painted(String kind, Function<DyeColor, Function<BlockBehaviour.Properties, ? extends Block>> factory) {
        return inEveryColour(colour -> block(colour.getName() + "_" + kind, factory.apply(colour), SoundType.METAL, props -> props.mapColor(colour)));
    }

    /** Orange first, the colour that they are made in. */
    private static Map<DyeColor, DeferredBlock<? extends Block>> inEveryColour(Function<DyeColor, DeferredBlock<? extends Block>> register) {
        Map<DyeColor, DeferredBlock<? extends Block>> kind = new EnumMap<>(DyeColor.class);
        kind.put(DyeColor.ORANGE, register.apply(DyeColor.ORANGE));
        for (DyeColor colour : DyeColor.values()) kind.computeIfAbsent(colour, register);
        PAINTED.add(kind);
        return kind;
    }

    /** Loads this class, and with that registers everything above. */
    public static void init() {}

    private ModBuilding() {}
}
