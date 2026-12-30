package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.ValveBlock;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.ConveyorShape;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.OilExtractorBlock;
import com.kingcast25.sfactory.block.PipeBlock;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.ResourceNodeBlock;
import com.kingcast25.sfactory.block.building.BundleCornerBlock;
import com.kingcast25.sfactory.block.building.RailingBlock;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.block.SignBlock;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.IntUnaryOperator;
import java.util.stream.Stream;

/**
 * A saved piece of a factory. It knows blocks and how they were set up, but never what was in them.
 *
 * @param facing   the side that was towards the player when it was saved
 * @param blocks   pairs of a position (see {@link #index}) and a number in the palette. A machine is only its controller
 * @param settings recipes, filters and the like, by position
 * @param wires    pairs of positions
 */
public record Blueprint(Vec3i size, Direction facing, List<BlockState> palette, IntList blocks, Map<Integer, CompoundTag> settings, IntList wires) {

    private static final Codec<IntList> INTS = Codec.INT_STREAM.xmap(s -> IntArrayList.wrap(s.toArray()), IntList::intStream);

    public static final Codec<Blueprint> CODEC = RecordCodecBuilder.create(i -> i.group(
            Vec3i.CODEC.fieldOf("size").forGetter(Blueprint::size),
            Direction.CODEC.fieldOf("facing").forGetter(Blueprint::facing),
            BlockState.CODEC.listOf().fieldOf("palette").forGetter(Blueprint::palette),
            INTS.fieldOf("blocks").forGetter(Blueprint::blocks),
            Codec.unboundedMap(Codec.STRING.xmap(Integer::valueOf, String::valueOf), CompoundTag.CODEC).fieldOf("settings").forGetter(Blueprint::settings),
            INTS.fieldOf("wires").forGetter(Blueprint::wires)).apply(i, Blueprint::new));

    /** What was found in an area, and the buildings there that can't be saved. */
    public record Scan(Blueprint blueprint, List<BlockPos> leftOut) {}

    /** A blueprint read from text, with the name it was shared under. */
    public record Text(Blueprint blueprint, String name) {}

    /** Where a blueprint goes: the world position of its corner, and how far it is turned. */
    public record Placement(BlockPos origin, Rotation rotation) {}

    // -------------------------------------------------------------------------
    // Saving
    // -------------------------------------------------------------------------

    private static final Set<String> SETTINGS = Set.of("recipe", "speed", "filters", "limit", "emptying", "buying", "priority", "resets", "color", "steam"), SIGN_SETTINGS = Set.of("front_text", "back_text");

    /** How many of the item such a block stands for. */
    private static final List<IntegerProperty> AMOUNTS = List.of(BlockStateProperties.LAYERS, BlockStateProperties.CANDLES, BlockStateProperties.PICKLES,
            BlockStateProperties.EGGS, BlockStateProperties.FLOWER_AMOUNT, BlockStateProperties.SEGMENT_AMOUNT);

    /** Numbers that a player can set for free. All others, such as the age of a crop, start over. */
    private static final List<IntegerProperty> FREE = List.of(BlockStateProperties.ROTATION_16, BlockStateProperties.DELAY, BlockStateProperties.NOTE);

    /** Contents, or something that is only true for a moment. */
    private static final List<Property<?>> MOMENTARY = List.of(BlockStateProperties.WATERLOGGED, BlockStateProperties.LIT, BlockStateProperties.POWERED,
            BlockStateProperties.TRIGGERED, BlockStateProperties.CRAFTING, BlockStateProperties.EXTENDED, BlockStateProperties.BERRIES, BlockStateProperties.EYE,
            BlockStateProperties.HAS_RECORD, BlockStateProperties.HAS_BOOK, BlockStateProperties.HAS_BOTTLE_0, BlockStateProperties.HAS_BOTTLE_1,
            BlockStateProperties.HAS_BOTTLE_2, BlockStateProperties.SLOT_0_OCCUPIED, BlockStateProperties.SLOT_1_OCCUPIED, BlockStateProperties.SLOT_2_OCCUPIED,
            BlockStateProperties.SLOT_3_OCCUPIED, BlockStateProperties.SLOT_4_OCCUPIED, BlockStateProperties.SLOT_5_OCCUPIED,
            BlockStateProperties.NATURAL, BlockStateProperties.CAN_SUMMON, BlockStateProperties.SHRIEKING, AbstractMultiblockControllerBlock.FORMED, com.kingcast25.sfactory.block.BreakerBlock.POSITION);

    public static Scan scan(Level level, BoundingBox box, Direction facing) {
        Map<BlockState, Integer> palette = new LinkedHashMap<>();
        IntList blocks = new IntArrayList(), wires = new IntArrayList();
        Map<Integer, CompoundTag> settings = new HashMap<>();
        List<BlockPos> leftOut = new ArrayList<>(), poles = new ArrayList<>();
        Set<BlockPos> saved = new HashSet<>();
        Vec3i size = box.getLength().offset(1, 1, 1);

        // machines first, so that their frames aren't taken for loose ones
        for (boolean machines : new boolean[]{true, false}) {
            for (BlockPos at : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                BlockState state = level.getBlockState(at);
                if (state.isAir() || machines != isFormed(state) || saved.contains(at)) continue;
                BlockPos pos = at.immutable();
                if (machines) {
                    List<BlockPos> parts = buildingAt(level, pos);
                    if (!parts.stream().allMatch(box::isInside)) {
                        leftOut.add(pos);
                        continue;
                    }
                    saved.addAll(parts);
                } else {
                    if (state.canBeReplaced() || state.getBlock() instanceof LiquidBlock) continue; // grass, snow, water
                    if (!canSave(level, pos, state, box)) {
                        leftOut.add(pos);
                        continue;
                    }
                    saved.add(pos);
                }
                int index = index(size, pos.getX() - box.minX(), pos.getY() - box.minY(), pos.getZ() - box.minZ());
                blocks.add(index);
                blocks.add((int) palette.computeIfAbsent(clean(state), s -> palette.size()));
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof PowerPoleBlockEntity) poles.add(pos);
                CompoundTag tag = be == null ? new CompoundTag() : settingsOf(be, level);
                if (!tag.isEmpty()) settings.put(index, tag);
            }
        }
        for (BlockPos pos : poles) {
            for (BlockPos other : ((PowerPoleBlockEntity) level.getBlockEntity(pos)).connections) {
                // two poles both know their wire
                if (!saved.contains(other) || poles.contains(other) && other.asLong() < pos.asLong()) continue;
                for (BlockPos end : new BlockPos[]{pos, other}) {
                    wires.add(index(size, end.getX() - box.minX(), end.getY() - box.minY(), end.getZ() - box.minZ()));
                }
            }
        }
        return new Scan(new Blueprint(size, facing, List.copyOf(palette.keySet()), blocks, settings, wires), leftOut);
    }

    private static boolean isFormed(BlockState state) {
        return state.getBlock() instanceof AbstractMultiblockControllerBlock && state.getValue(AbstractMultiblockControllerBlock.FORMED);
    }

    /** Every position of the building that this block is part of, which is usually just the block. */
    public static List<BlockPos> buildingAt(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame && isFormed(level.getBlockState(frame.controllerPos))) {
            pos = frame.controllerPos;
        }
        BlockState state = level.getBlockState(pos);
        if (isFormed(state)) {
            return ((AbstractMultiblockControllerBlock) state.getBlock()).getTemplate(state).getWorldEntries(pos, state.getValue(AbstractMultiblockControllerBlock.FACING))
                    .stream().map(MultiblockTemplate.WorldEntry::pos).toList();
        }
        return partsOf(state, pos);
    }

    /** Every position of what this block is part of, if it is not a machine. */
    private static List<BlockPos> partsOf(BlockState state, BlockPos pos) {
        if (state.getBlock() instanceof PowerPoleBlock) {
            BlockPos base = PowerPoleBlock.bottomPosOf(pos, state.getValue(PowerPoleBlock.PART));
            return List.of(base, base.above(), base.above(2));
        }
        Direction toOther = state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) ? state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF).getDirectionToOther()
                : state.getBlock() instanceof BedBlock ? BedBlock.getConnectedDirection(state) : null;
        return toOther == null ? List.of(pos) : List.of(pos, pos.relative(toOther));
    }

    /** Whether it can be built with items, and only with those it would cost. */
    private static boolean canSave(Level level, BlockPos pos, BlockState state, BoundingBox box) {
        return canSave(state) && buildingAt(level, pos).stream().allMatch(p -> box.isInside(p) && level.getBlockState(p).is(state.getBlock()));
    }

    private static boolean canSave(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof MachineFrameBlock && state.getValue(MachineFrameBlock.FORMED) || block instanceof AbstractMultiblockControllerBlock) return false;
        // these need a node below them
        if (block instanceof MinerBlock || block instanceof OilExtractorBlock || block instanceof ResourceNodeBlock) return false;
        if (block instanceof GameMasterBlock || state.hasBlockEntity() && !isOurs(block) && !BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("minecraft")) return false;
        return block instanceof FlowerPotBlock || block.asItem() != Items.AIR;
    }

    private static boolean isOurs(Block block) { return BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(SFactory.MODID); }

    /** The state of a block that was just placed, so that nothing comes for free. */
    public static BlockState clean(BlockState state) {
        if (state.getBlock() instanceof AbstractCauldronBlock) return Blocks.CAULDRON.defaultBlockState();
        for (Property<?> property : state.getProperties()) {
            boolean reset = property instanceof IntegerProperty ? !FREE.contains(property) && !AMOUNTS.contains(property) : MOMENTARY.contains(property);
            if (reset) state = copy(state.getBlock().defaultBlockState(), state, property);
        }
        return state.trySetValue(BlockStateProperties.PERSISTENT, true);
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property) {
        return to.setValue(property, from.getValue(property));
    }

    private static CompoundTag settingsOf(BlockEntity be, Level level) {
        Set<String> keep = kept(be.getBlockState());
        if (keep.isEmpty()) return new CompoundTag();
        CompoundTag tag = be.saveCustomOnly(level.registryAccess());
        for (String key : List.copyOf(tag.keySet())) if (!keep.contains(key)) tag.remove(key);
        return tag;
    }

    // -------------------------------------------------------------------------
    // Text
    // -------------------------------------------------------------------------

    private static final String TEXT = "SFactory blueprint ";

    /** It as one line of text, to share or to paste into a blank Blueprint. */
    public String toText(String name) {
        CompoundTag tag = (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow();
        tag.putString("name", name);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            NbtIo.writeCompressed(tag, bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return TEXT + Base64.getEncoder().encodeToString(bytes.toByteArray());
    }

    /** What {@link #toText} made, or null if the text is something else, larger than {@code max}, or holds what could not have been saved. */
    public static @Nullable Text fromText(String text, int max) {
        text = text.strip();
        if (!text.startsWith(TEXT)) return null;
        try {
            CompoundTag tag = NbtIo.readCompressed(new ByteArrayInputStream(Base64.getDecoder().decode(text.substring(TEXT.length()))), NbtAccounter.create(1 << 24));
            Blueprint blueprint = CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
            return blueprint != null && blueprint.couldBeSaved(max) ? new Text(blueprint, tag.getStringOr("name", "")) : null;
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
    }

    /** Whether a scan could have made it, so that text from elsewhere builds nothing that the parts don't pay for. */
    private boolean couldBeSaved(int max) {
        int volume = size.getX() * size.getY() * size.getZ();
        if (Math.min(size.getX(), Math.min(size.getY(), size.getZ())) < 1 || Math.max(size.getX(), Math.max(size.getY(), size.getZ())) > max
                || blocks.size() % 2 != 0 || wires.size() % 2 != 0) return false;
        if (!palette.stream().allMatch(s -> s.equals(clean(s)) && (s.getBlock() instanceof AbstractMultiblockControllerBlock || canSave(s)))) return false;
        Map<BlockPos, BlockState> cells = new HashMap<>();
        for (int i = 0; i < blocks.size(); i += 2) {
            int index = blocks.getInt(i), id = blocks.getInt(i + 1);
            if (index < 0 || index >= volume || id < 0 || id >= palette.size() || cells.put(relative(index), palette.get(id)) != null) return false;
        }
        for (var cell : cells.entrySet()) {
            Block block = cell.getValue().getBlock();
            if (!(block instanceof AbstractMultiblockControllerBlock) && !partsOf(cell.getValue(), cell.getKey()).stream().allMatch(p -> cells.containsKey(p) && cells.get(p).is(block))) return false;
        }
        for (int i = 0; i < wires.size(); i++) if (wires.getInt(i) < 0 || wires.getInt(i) >= volume) return false;
        return settings.entrySet().stream().allMatch(e -> e.getKey() >= 0 && e.getKey() < volume && cells.containsKey(relative(e.getKey()))
                && kept(cells.get(relative(e.getKey()))).containsAll(e.getValue().keySet()));
    }

    private static Set<String> kept(BlockState state) {
        return state.getBlock() instanceof SignBlock ? SIGN_SETTINGS : isOurs(state.getBlock()) ? SETTINGS : Set.of();
    }

    // -------------------------------------------------------------------------
    // Positions
    // -------------------------------------------------------------------------

    private static int index(Vec3i size, int x, int y, int z) { return x + size.getX() * (z + size.getZ() * y); }

    /** The position of a block in the box, from its {@link #index}. */
    private BlockPos relative(int index) {
        return new BlockPos(index % size.getX(), index / (size.getX() * size.getZ()), index / size.getX() % size.getZ());
    }

    private BlockPos worldPos(int index, Placement at) {
        int layer = size.getX() * size.getZ();
        return new BlockPos(index % size.getX(), index / layer, index % layer / size.getX()).rotate(at.rotation).offset(at.origin);
    }

    /** Puts the middle of the front at {@code target}, with the front turned to {@code facing}. */
    public Placement placement(BlockPos target, Direction facing) {
        Rotation rotation = Stream.of(Rotation.values()).filter(r -> r.rotate(this.facing) == facing).findFirst().orElse(Rotation.NONE);
        BlockPos front = new BlockPos(
                this.facing.getAxis() != Direction.Axis.X ? size.getX() / 2 : this.facing == Direction.EAST ? size.getX() - 1 : 0, 0,
                this.facing.getAxis() != Direction.Axis.Z ? size.getZ() / 2 : this.facing == Direction.SOUTH ? size.getZ() - 1 : 0);
        return new Placement(target.subtract(front.rotate(rotation)), rotation);
    }

    /** Every block that it consists of, as it will be in the world. Frames are given with the state of their machine. */
    public void forEach(Placement at, BiConsumer<BlockPos, BlockState> action) {
        forEachBlock(at, (pos, state) -> {
            if (state.getBlock() instanceof AbstractMultiblockControllerBlock machine) {
                machine.getTemplate(state).getWorldEntries(pos, state.getValue(AbstractMultiblockControllerBlock.FACING)).forEach(e -> action.accept(e.pos(), state));
            } else {
                action.accept(pos, state);
            }
        });
    }

    /** Like {@link #forEach}, but a machine is only its controller. */
    public void forEachBlock(Placement at, BiConsumer<BlockPos, BlockState> action) {
        List<BlockState> turned = palette.stream().map(s -> rotate(s, at.rotation)).toList();
        for (int i = 0; i < blocks.size(); i += 2) action.accept(worldPos(blocks.getInt(i), at), turned.get(blocks.getInt(i + 1)));
    }

    private static BlockState rotate(BlockState state, Rotation rotation) {
        if (!isOurs(state.getBlock()) || state.getBlock() instanceof LiftBlock) return state.rotate(rotation);
        for (var facing : List.of(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.FACING)) {
            if (state.hasProperty(facing)) return state.setValue(facing, rotation.rotate(state.getValue(facing)));
        }
        if (!(state.getBlock() instanceof PipeBlock)) return state.rotate(rotation);
        BlockState turned = state;
        for (Direction side : Direction.values()) turned = turned.setValue(PipeBlock.SIDES.get(rotation.rotate(side)), state.getValue(PipeBlock.SIDES.get(side)));
        return turned;
    }

    // -------------------------------------------------------------------------
    // Mirroring
    // -------------------------------------------------------------------------

    /** The same with left and right swapped, as seen from the front. Mirroring it again gives this one back. */
    public Blueprint mirrored() {
        Mirror mirror = facing.getAxis() == Direction.Axis.X ? Mirror.LEFT_RIGHT : Mirror.FRONT_BACK;
        IntUnaryOperator moved = index -> {
            BlockPos pos = relative(index);
            return mirror == Mirror.FRONT_BACK ? index(size, size.getX() - 1 - pos.getX(), pos.getY(), pos.getZ()) : index(size, pos.getX(), pos.getY(), size.getZ() - 1 - pos.getZ());
        };
        IntList blocks = new IntArrayList(this.blocks), wires = new IntArrayList(this.wires);
        for (int i = 0; i < blocks.size(); i += 2) blocks.set(i, moved.applyAsInt(blocks.getInt(i)));
        wires.replaceAll(moved);
        Map<Integer, CompoundTag> settings = new HashMap<>();
        this.settings.forEach((index, tag) -> settings.put(moved.applyAsInt(index), mirror(tag)));
        return new Blueprint(size, facing, palette.stream().map(s -> mirror(s, mirror)).toList(), blocks, settings, wires);
    }

    /** Swaps the right and left filter of a Filter Splitter. */
    private static CompoundTag mirror(CompoundTag settings) {
        CompoundTag mirrored = settings.copy();
        for (Tag filter : mirrored.getCompoundOrEmpty("filters").getListOrEmpty("Items")) {
            int slot = ((CompoundTag) filter).getIntOr("Slot", 0);
            if (slot > 0) ((CompoundTag) filter).putByte("Slot", (byte) (3 - slot));
        }
        return mirrored;
    }

    private static BlockState mirror(BlockState state, Mirror mirror) {
        boolean stairs = state.hasProperty(BlockStateProperties.STAIRS_SHAPE); // the game turns inner corners the wrong way
        if (!isOurs(state.getBlock()) && !stairs || state.getBlock() instanceof DoorBlock) return state.mirror(mirror);
        BlockState mirrored = state;
        for (var facing : List.of(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.FACING)) {
            if (state.hasProperty(facing)) mirrored = mirrored.setValue(facing, mirror.mirror(state.getValue(facing)));
        }
        for (Direction side : Direction.Plane.HORIZONTAL) { // pipes, railings and windows
            BooleanProperty open = PipeBlock.SIDES.get(side);
            if (state.hasProperty(open)) mirrored = mirrored.setValue(PipeBlock.SIDES.get(mirror.mirror(side)), state.getValue(open));
        }
        if (stairs) {
            mirrored = mirrored.setValue(BlockStateProperties.STAIRS_SHAPE, switch (state.getValue(BlockStateProperties.STAIRS_SHAPE)) {
                case INNER_LEFT -> StairsShape.INNER_RIGHT;
                case INNER_RIGHT -> StairsShape.INNER_LEFT;
                case OUTER_LEFT -> StairsShape.OUTER_RIGHT;
                case OUTER_RIGHT -> StairsShape.OUTER_LEFT;
                case STRAIGHT -> StairsShape.STRAIGHT;
            });
        }
        if (state.getBlock() instanceof AbstractMultiblockControllerBlock) return mirrored.cycle(AbstractMultiblockControllerBlock.MIRRORED);
        if (state.getBlock() instanceof LiftBlock) return mirrored.setValue(LiftBlock.IN, mirror.mirror(state.getValue(LiftBlock.IN)));
        if (state.getBlock() instanceof ConveyorBlock) {
            return switch (state.getValue(ConveyorBlock.SHAPE)) {
                case CORNER_LEFT -> mirrored.setValue(ConveyorBlock.SHAPE, ConveyorShape.CORNER_RIGHT);
                case CORNER_RIGHT -> mirrored.setValue(ConveyorBlock.SHAPE, ConveyorShape.CORNER_LEFT);
                default -> mirrored;
            };
        }
        // its second side is the one clockwise of its facing, so now that one comes first
        if (state.getBlock() instanceof BundleCornerBlock && state.getValue(BundleCornerBlock.TURN) == BundleCornerBlock.Turn.SIDE) {
            return mirrored.setValue(BundleCornerBlock.FACING, mirrored.getValue(BundleCornerBlock.FACING).getCounterClockWise());
        }
        return mirrored;
    }

    // -------------------------------------------------------------------------
    // Cost
    // -------------------------------------------------------------------------

    /** Everything it takes to build it, most needed first. */
    public Map<Item, Integer> parts() {
        Map<Item, Integer> parts = new HashMap<>();
        for (int i = 1; i < blocks.size(); i += 2) {
            BlockState state = palette.get(blocks.getInt(i));
            if (state.getBlock() instanceof AbstractMultiblockControllerBlock machine) {
                parts.merge(ModItems.frameItemForTier(state.getValue(AbstractMultiblockControllerBlock.TIER)), machine.getTemplate().entries().size() - 1, Integer::sum);
            }
            addParts(state, parts);
        }
        int wire = 0;
        for (int i = 0; i < wires.size(); i += 2) wire += WireItem.cost(relative(wires.getInt(i)), relative(wires.getInt(i + 1)));
        if (wire > 0) parts.put(ModItems.POWER_WIRE.get(), wire);
        Map<Item, Integer> sorted = new LinkedHashMap<>();
        parts.entrySet().stream().sorted(Map.Entry.<Item, Integer>comparingByValue().reversed()).forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    /** What one block costs, without the frames of a machine. */
    static void addParts(BlockState state, Map<Item, Integer> parts) {
        if (state.getBlock() instanceof FlowerPotBlock pot && pot.getPotted() != Blocks.AIR) {
            parts.merge(Items.FLOWER_POT, 1, Integer::sum);
            parts.merge(pot.getPotted().asItem(), 1, Integer::sum);
        } else if (amount(state) > 0) {
            parts.merge(state.getBlock().asItem(), amount(state), Integer::sum);
        }
    }

    /** What takes several blocks costs one item, for its lower part. */
    private static int amount(BlockState state) {
        if (state.getValueOrElse(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER) == DoubleBlockHalf.UPPER
                || state.getValueOrElse(BlockStateProperties.BED_PART, BedPart.FOOT) == BedPart.HEAD
                || state.getValueOrElse(PowerPoleBlock.PART, PowerPoleBlock.Part.BOTTOM) != PowerPoleBlock.Part.BOTTOM
                || state.getBlock() instanceof LiftBlock && !LiftBlock.isEnd(state)) return 0;
        if (state.getValueOrElse(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM) == SlabType.DOUBLE) return 2;
        if (state.getBlock() instanceof RailingBlock) return RailingBlock.count(state);
        return AMOUNTS.stream().filter(state::hasProperty).findFirst().map(state::getValue).orElse(1);
    }

    /** The best tier that its machines have. */
    public MachineTier tier() {
        return MachineTier.fromIndex(palette.stream().filter(s -> s.hasProperty(AbstractMultiblockControllerBlock.TIER))
                .mapToInt(s -> s.getValue(AbstractMultiblockControllerBlock.TIER).ordinal()).max().orElse(0));
    }

    // -------------------------------------------------------------------------
    // Building
    // -------------------------------------------------------------------------

    /** Builds it, without asking whether there is room or who pays. */
    public void build(Level level, Placement at, boolean drops) {
        Map<BlockPos, BlockState> cells = new HashMap<>();
        forEach(at, cells::put);

        // forming a machine updates what is around it, so nothing that could fall off may be there yet
        Map<BlockPos, BlockState> placed = new LinkedHashMap<>();
        forEachBlock(at, (pos, state) -> {
            if (state.getBlock() instanceof AbstractMultiblockControllerBlock) {
                BuildGunItem.assemble(level, state, pos, state.getValue(AbstractMultiblockControllerBlock.TIER));
            } else {
                placed.put(pos, state);
            }
        });
        // then everything at once, and only after that let the blocks look at each other
        placed.replaceAll((pos, state) -> {
            if (state.getBlock() instanceof PipeBlock) {
                for (Direction side : Direction.values()) {
                    if (!cells.containsKey(pos.relative(side))) state = state.setValue(PipeBlock.SIDES.get(side), PipeBlock.fits(level, pos.relative(side), side));
                }
            }
            return level.getFluidState(pos).is(Fluids.WATER) ? state.trySetValue(BlockStateProperties.WATERLOGGED, true) : state;
        });
        placed.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE));
        settings.forEach((index, tag) -> {
            if (level.getBlockEntity(worldPos(index, at)) instanceof BlockEntity be) set(be, tag, level);
        });
        placed.forEach((pos, state) -> state.updateNeighbourShapes(level, pos, Block.UPDATE_CLIENTS));
        placed.forEach((pos, state) -> {
            BlockState now = level.getBlockState(pos);
            Block.updateOrDestroy(now, Block.updateFromNeighbourShapes(now, level, pos), level, pos, drops ? Block.UPDATE_ALL : Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            if (now.getBlock() instanceof ConveyorBlock belt) belt.onPlace(now, level, pos, Blocks.AIR.defaultBlockState(), false); // slopes outside
            if (now.getBlock() instanceof ValveBlock) level.neighborChanged(pos, now.getBlock(), null);
            level.updateNeighborsAt(pos, state.getBlock(), null);
        });
        for (int i = 0; i < wires.size(); i += 2) {
            BlockPos a = worldPos(wires.getInt(i), at), b = worldPos(wires.getInt(i + 1), at);
            if (level.getBlockEntity(a) instanceof PowerPoleBlockEntity pole) pole.addConnection(b);
            if (level.getBlockEntity(b) instanceof PowerPoleBlockEntity pole) pole.addConnection(a);
        }
    }

    private static void set(BlockEntity be, CompoundTag settings, Level level) {
        CompoundTag tag = be.saveCustomOnly(level.registryAccess());
        tag.merge(settings);
        be.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
        if (be instanceof SignBlockEntity sign) {
            for (SignTextSlot slot : SignTextSlot.values()) sign.setText(plain(sign.getText(slot)), slot);
        }
        be.setChanged();
        level.sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** A sign can run commands when clicked, and those must not travel along. */
    private static SignText plain(SignText text) {
        return text.asMutable().modifyLines(line -> Component.literal(line.getString())).asImmutable();
    }

    /** The first positions, if any, where there is no room for it. */
    public List<BlockPos> blocked(Level level, Placement at) {
        List<BlockPos> blocked = new ArrayList<>();
        forEach(at, (pos, state) -> {
            if (blocked.size() < 64 && (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos) || !level.getBlockState(pos).canBeReplaced())) blocked.add(pos);
        });
        return blocked;
    }
}
