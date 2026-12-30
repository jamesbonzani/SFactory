package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.RelicAltarBlock;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModFluids;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Util;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.function.Consumer;

/**
 * Finds the nearest resource node that has no Miner or Oil Extractor yet, and points to it while held.
 * Use it to scan, sneak and use it to choose the resource. The Mk.1 only looks for resources its user has picked up, and only in
 * loaded chunks; the Mk.2 looks for all of them and also reads the chunks that were generated before from disk, never generating any.
 */
public class NodeScannerItem extends Item {

    private static final int COOLDOWN_TICKS = 20;
    private static final String TAG_RESOURCE = "resource", TAG_TARGET = "target";

    /** What it can look for, in the order a factory needs them, with the item that has to be picked up first for the Mk.1. */
    private record Resource(DeferredBlock<? extends Block> node, Supplier<? extends Item> sample) {}
    private static final List<Resource> NODES = List.of(
            new Resource(ModBlocks.IRON_RESOURCE_NODE, () -> Items.RAW_IRON), new Resource(ModBlocks.COPPER_RESOURCE_NODE, () -> Items.RAW_COPPER),
            new Resource(ModBlocks.LIMESTONE_RESOURCE_NODE, ModItems.LIMESTONE), new Resource(ModBlocks.COAL_RESOURCE_NODE, () -> Items.COAL),
            new Resource(ModBlocks.AURITE_RESOURCE_NODE, ModItems.RAW_AURITE), new Resource(ModBlocks.RAW_QUARTZ_RESOURCE_NODE, ModItems.RAW_QUARTZ),
            new Resource(ModBlocks.BAUXITE_RESOURCE_NODE, ModItems.RAW_BAUXITE), new Resource(ModBlocks.OIL_RESOURCE_NODE, () -> ModFluids.CRUDE_OIL.bucket().get()),
            new Resource(ModBlocks.SULFUR_RESOURCE_NODE, ModItems.SULFUR_CRYSTAL), new Resource(ModBlocks.UMBRITE_RESOURCE_NODE, ModItems.UMBRITE_FRAGMENT),
            new Resource(ModBlocks.URANIUM_RESOURCE_NODE, ModItems.RAW_URANIUM), new Resource(ModBlocks.RELIC_ALTAR, ModItems.ANCIENT_RELIC));

    /** In chunks, in every direction. */
    private final int range;
    /** The Mk.2: knows every resource and reads chunks that are not loaded. */
    private final boolean everything;

    public NodeScannerItem(Properties props, int range, boolean everything) {
        super(props);
        this.range = range;
        this.everything = everything;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        int index = index(stack);
        if (player.isShiftKeyDown() || !knows(player, index)) {
            int next = index;
            do next = (next + 1) % NODES.size(); while (next != index && !knows(player, next));
            if (!knows(player, next)) {
                player.sendOverlayMessage(Component.literal("Pick up a resource first, such as Raw Iron, to scan for its nodes"));
                return InteractionResult.SUCCESS;
            }
            int chosen = next;
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                tag.putInt(TAG_RESOURCE, chosen);
                tag.remove(TAG_TARGET);
            });
            player.sendOverlayMessage(Component.literal("Looking for: ").append(node(stack).getName()));
            if (player.isShiftKeyDown()) return InteractionResult.SUCCESS;
        }
        Block node = node(stack);
        player.getCooldowns().addCooldown(stack, everything ? COOLDOWN_TICKS * 5 : COOLDOWN_TICKS);
        if (everything) player.sendOverlayMessage(Component.literal("Scanning..."));
        findNearest(server, player.blockPosition(), node).thenAccept(found -> server.getServer().execute(() -> {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                if (found == null) tag.remove(TAG_TARGET);
                else tag.putLong(TAG_TARGET, found.asLong());
            });
            player.sendOverlayMessage(found != null ? directions(player, found, node.getName())
                    : Component.literal("No free ").append(node.getName()).append(" within " + range * 16 + " blocks"
                            + (everything ? " of explored land" : "")));
        }));
        return InteractionResult.SUCCESS;
    }

    /** Whether this scanner may look for the resource at {@code index}: the Mk.2 always, the Mk.1 once it was picked up or is carried. */
    private boolean knows(Player player, int index) {
        if (everything || player.hasInfiniteMaterials()) return true;
        Item sample = NODES.get(index).sample().get();
        return player instanceof ServerPlayer server && server.getStats().getValue(Stats.ITEM_PICKED_UP.get(sample)) > 0
                || player.getInventory().contains(new ItemStack(sample));
    }

    /** Keeps pointing at the node that was found. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (slot == null || slot.getType() != EquipmentSlot.Type.HAND || level.getGameTime() % 5 != 0 || !(owner instanceof Player player)) return;
        BlockPos target = target(stack);
        if (target == null) return;
        if (level.isLoaded(target) && !isFree(level, target, node(stack))) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_TARGET));
            return;
        }
        player.sendOverlayMessage(directions(player, target, node(stack).getName()));
    }

    /** The position the last scan found, or null. */
    public static @Nullable BlockPos target(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getLong(TAG_TARGET).map(BlockPos::of).orElse(null);
    }

    private static int index(ItemStack stack) {
        return Math.floorMod(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(TAG_RESOURCE, 0), NODES.size());
    }

    private static Block node(ItemStack stack) {
        return NODES.get(index(stack)).node().get();
    }

    /** Whether it is such a node, or an altar that still has its relic. */
    private static boolean is(BlockState state, Block node) { return state.is(node) && state.getValueOrElse(RelicAltarBlock.RELIC, true); }

    private static boolean isFree(ServerLevel level, BlockPos pos, Block node) {
        return is(level.getBlockState(pos), node) && !(level.getBlockState(pos.above()).getBlock() instanceof MinerBlock || level.getBlockState(pos.above()).is(ModBlocks.OIL_EXTRACTOR.get()));
    }

    /**
     * The nearest free node, from the loaded chunks and, for the Mk.2, from the other chunks saved on disk, which are read and parsed
     * off the server thread. Skips every section that doesn't contain the node at all.
     */
    private CompletableFuture<@Nullable BlockPos> findNearest(ServerLevel level, BlockPos from, Block node) {
        List<BlockPos> found = new ArrayList<>();
        List<CompletableFuture<List<BlockPos>>> saved = new ArrayList<>();
        PalettedContainerFactory containers = PalettedContainerFactory.create(level.registryAccess());
        int cx = SectionPos.blockToSectionCoord(from.getX()), cz = SectionPos.blockToSectionCoord(from.getZ());
        for (int x = cx - range; x <= cx + range; x++) {
            for (int z = cz - range; z <= cz + range; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk != null) {
                    for (int i = 0; i < chunk.getSectionsCount(); i++) {
                        LevelChunkSection section = chunk.getSection(i);
                        if (!section.maybeHas(state -> is(state, node))) continue;
                        BlockPos corner = SectionPos.of(x, chunk.getSectionYFromSectionIndex(i), z).origin();
                        for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(15, 15, 15))) {
                            if (isFree(level, pos, node)) found.add(pos.immutable());
                        }
                    }
                } else if (everything) {
                    saved.add(level.getChunkSource().chunkMap.read(new ChunkPos(x, z))
                            .thenApplyAsync(tag -> tag.map(t -> onDisk(level, containers, t, node)).orElse(List.of()), Util.backgroundExecutor()));
                }
            }
        }
        return CompletableFuture.allOf(saved.toArray(CompletableFuture[]::new)).handle((ignored, error) -> {
            for (CompletableFuture<List<BlockPos>> chunk : saved) if (!chunk.isCompletedExceptionally()) found.addAll(chunk.join());
            return found.stream().min((a, b) -> Double.compare(a.distSqr(from), b.distSqr(from))).orElse(null);
        });
    }

    /** The free nodes in a chunk saved on disk. A chunk that cannot be read has none. */
    private static List<BlockPos> onDisk(ServerLevel level, PalettedContainerFactory containers, CompoundTag tag, Block node) {
        List<BlockPos> found = new ArrayList<>();
        try {
            SerializableChunkData data = SerializableChunkData.parse(level, containers, tag);
            Map<Integer, LevelChunkSection> sections = new HashMap<>();
            for (SerializableChunkData.SectionData section : data.sectionData()) {
                if (section.chunkSection() != null) sections.put(section.y(), section.chunkSection());
            }
            for (Map.Entry<Integer, LevelChunkSection> entry : sections.entrySet()) {
                if (!entry.getValue().maybeHas(state -> is(state, node))) continue;
                BlockPos corner = SectionPos.of(data.chunkPos().x(), entry.getKey(), data.chunkPos().z()).origin();
                for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(15, 15, 15))) {
                    if (!is(entry.getValue().getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15), node)) continue;
                    LevelChunkSection above = sections.get(SectionPos.blockToSectionCoord(pos.getY() + 1));
                    BlockState top = above == null ? Blocks.AIR.defaultBlockState() : above.getBlockState(pos.getX() & 15, (pos.getY() + 1) & 15, pos.getZ() & 15);
                    if (!(top.getBlock() instanceof MinerBlock || top.is(ModBlocks.OIL_EXTRACTOR.get()))) found.add(pos.immutable());
                }
            }
        } catch (RuntimeException e) {
            // an old or damaged chunk: skip it
        }
        return found;
    }

    /** For example "Aurite Resource Node: 64 blocks ahead". Not how far up or down: that is left to find. */
    public static Component directions(Player player, BlockPos target, Component name) {
        double dx = target.getX() + 0.5 - player.getX(), dz = target.getZ() + 0.5 - player.getZ();
        int distance = (int) Math.round(Math.sqrt(Vec3.atCenterOf(target).distanceToSqr(player.position())));
        double turn = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - player.getYRot()); // 0 is straight ahead, 90 is right
        String side = new String[]{"behind you", "behind you on the left", "to the left", "ahead on the left", "ahead", "ahead on the right",
                "to the right", "behind you on the right"}[Math.floorMod((int) Math.round(turn / 45) + 4, 8)];
        String where = distance < 2 ? "right here" : dx * dx + dz * dz < 4 ? distance + " blocks away" : distance + " blocks " + side;
        return Component.empty().append(name).append(": " + where);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal("Looking for: ").append(node(stack).getName()).withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("[Use] Scan   [Sneak + Use] Next resource").withStyle(ChatFormatting.DARK_GRAY));
    }
}
