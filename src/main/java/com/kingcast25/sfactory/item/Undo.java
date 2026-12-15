package com.kingcast25.sfactory.item;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.network.MarkPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Takes down what the Build Gun, a planner or a Blueprint built last, and gives the parts back. The first press of the
 * key only shows what that is, the second one does it. Forgotten when the player leaves or dies.
 */
public final class Undo {

    /** How many builds back it goes. */
    private static final int MOST = 20;
    /** How long the second press may take, in ticks. As long as the outlines show. */
    private static final int TIME = 200;
    /** More blocks than this are shown as one box. */
    private static final int MOST_OUTLINES = 256;

    private record Build(Component name, ResourceKey<Level> dimension, Map<BlockPos, Block> blocks) {

        /** Its blocks that are still there, possibly with another Mk. Those have the same class. */
        private List<BlockPos> standing(Level level) {
            return blocks.entrySet().stream().filter(e -> {
                Block now = level.getBlockState(e.getKey()).getBlock();
                return now == e.getValue() || BuildGunItem.isBuilding(now) && now.getClass() == e.getValue().getClass();
            }).map(Map.Entry::getKey).toList();
        }
    }

    private static final class History {
        private final Deque<Build> builds = new ArrayDeque<>();
        private @Nullable Build shown;
        private long shownAt;
    }

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFactory.MODID);

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<History>> HISTORY = ATTACHMENTS.register(
            "undo", () -> AttachmentType.builder(() -> new History()).build());

    /** Call this after placing {@code blocks}. Only the controller of a machine has to be among them. */
    public static void remember(Player player, Component name, List<BlockPos> blocks) {
        if (player.level().isClientSide()) return;
        Map<BlockPos, Block> placed = new LinkedHashMap<>();
        for (BlockPos pos : blocks) placed.put(pos.immutable(), player.level().getBlockState(pos).getBlock());
        Deque<Build> builds = player.getData(HISTORY).builds;
        builds.addLast(new Build(name, player.level().dimension(), placed));
        if (builds.size() > MOST) builds.removeFirst();
    }

    /** Whether the undo key does anything for this item. */
    public static boolean applies(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof BuildGunItem || item instanceof BlueprintItem || item instanceof ConveyorPlannerItem || item instanceof ConstructionToolItem;
    }

    public static void press(ServerPlayer player) {
        if (!player.mayBuild() || !applies(player.getMainHandItem()) && !applies(player.getOffhandItem())) return;
        player.sendOverlayMessage(undo(player));
    }

    private static Component undo(ServerPlayer player) {
        History history = player.getData(HISTORY);
        ServerLevel level = player.level();
        while (!history.builds.isEmpty()) {
            Build build = history.builds.getLast();
            if (build.dimension != level.dimension()) return Component.empty().append(build.name).append(" is in another dimension");
            if (!build.blocks.keySet().stream().allMatch(level::isLoaded)) return Component.empty().append(build.name).append(" is too far away");
            List<BlockPos> standing = build.standing(level).stream().filter(pos -> player.mayInteract(level, pos)).toList();
            if (standing.isEmpty()) { // already gone
                history.builds.removeLast();
                continue;
            }
            if (history.shown != build || level.getGameTime() - history.shownAt > TIME) {
                history.shown = build;
                history.shownAt = level.getGameTime();
                if (player.connection.hasChannel(MarkPayload.TYPE)) PacketDistributor.sendToPlayer(player, outline(standing)); // not in game tests
                return Component.literal("Press ").append(Component.keybind("key.sfactory.undo")).append(" again to take down: ").append(build.name);
            }
            history.builds.removeLast();
            BuildGunItem.takeDown(player, level, standing);
            return Component.literal("Took down ").append(build.name);
        }
        return Component.literal("Nothing left to undo");
    }

    private static MarkPayload outline(List<BlockPos> blocks) {
        if (blocks.size() <= MOST_OUTLINES) return new MarkPayload(blocks, false);
        BoundingBox box = BoundingBox.encapsulatingPositions(blocks).orElseThrow();
        return new MarkPayload(List.of(new BlockPos(box.minX(), box.minY(), box.minZ()), new BlockPos(box.maxX(), box.maxY(), box.maxZ())), true);
    }

    private Undo() {}
}
