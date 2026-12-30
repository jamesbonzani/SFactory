package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.compat.Ae2Compat;
import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

/**
 * A storage block a player linked with the Build Gun (sneak and use it on the block). Building tools take parts from it after the inventory,
 * through the block's item capability, so chests and other mods' storage work, wherever it is, as long as its chunk is loaded.
 * A block of an AE2 network stands for the whole network ({@link Ae2Compat}), which goes before the capability: an ME Interface has both.
 */
public final class LinkedStorage {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFactory.MODID);

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<GlobalPos>>> LINK = ATTACHMENTS.register(
            "linked_storage", () -> AttachmentType.<Optional<GlobalPos>>builder(Optional::empty)
                    .serialize(GlobalPos.CODEC.optionalFieldOf("at")).copyOnDeath().build());

    /** What the linked storage holds, as the server last told this client. */
    private static Map<ItemResource, Integer> client = Map.of();

    private static final boolean AE2 = ModList.get().isLoaded("ae2");

    /** Whether the block belongs to an AE2 network. Ae2Compat may only be used after this said yes. */
    private static boolean isNetwork(Level level, BlockPos pos) { return AE2 && Ae2Compat.isNetwork(level, pos); }

    /** Whether the block has items to give at all. */
    public static boolean canLink(Level level, BlockPos pos) { return isNetwork(level, pos) || handler(level, pos) != null; }

    /** Links the block, or unlinks it if it is the one already linked. */
    public static void toggle(ServerPlayer player, BlockPos pos) {
        GlobalPos at = GlobalPos.of(player.level().dimension(), pos);
        boolean unlink = player.getData(LINK).filter(at::equals).isPresent();
        player.setData(LINK, unlink ? Optional.empty() : Optional.of(at));
        player.sendOverlayMessage(Component.literal(unlink ? "Storage unlinked" : "Building tools now also take parts from this storage"));
        if (unlink) send(player, List.of());
    }

    private static @Nullable ResourceHandler<ItemResource> handler(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) return null;
        ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, pos, null);
        if (handler == null) handler = level.getCapability(Capabilities.Item.BLOCK, pos, Direction.UP);
        // our own Storage Containers and Truck Stations, and other chest-like blocks without the capability
        if (handler == null && level.getBlockEntity(pos) instanceof BaseContainerBlockEntity container) handler = VanillaContainerWrapper.of(container);
        return handler;
    }

    /** Where the player's storage is, or null if none is linked. */
    private record Place(ServerLevel level, BlockPos pos) {}

    private static @Nullable Place place(ServerPlayer player) {
        GlobalPos at = player.getData(LINK).orElse(null);
        ServerLevel level = at == null ? null : player.level().getServer().getLevel(at.dimension());
        return level == null ? null : new Place(level, at.pos());
    }

    /**
     * Someone with a Dimensional Bag builds from their Dimensional Storage anyway. If the linked storage reaches it too, through a Dimensional
     * Interface, its items must not count twice, so it is left out there.
     */
    private static <T> T withoutBag(ServerPlayer player, Supplier<T> task) {
        DimensionalStorage.hidden = DimensionalBagItem.isCarriedBy(player) ? DimensionalStorage.of(player) : null;
        try {
            return task.get();
        } finally {
            DimensionalStorage.hidden = null;
        }
    }

    public static int count(Player player, Item item) {
        ItemResource resource = ItemResource.of(item);
        return player instanceof ServerPlayer server ? withoutBag(server, () -> count(server, resource)) : client.getOrDefault(resource, 0);
    }

    private static int count(ServerPlayer server, ItemResource resource) {
        Place at = place(server);
        if (at == null) return 0;
        if (isNetwork(at.level, at.pos)) return Ae2Compat.count(at.level, at.pos, server, resource);
        ResourceHandler<ItemResource> handler = handler(at.level, at.pos);
        if (handler == null) return 0;
        long count = 0;
        for (int i = 0; i < handler.size(); i++) if (handler.getResource(i).equals(resource)) count += handler.getAmountAsLong(i);
        return (int) Math.min(Integer.MAX_VALUE, count);
    }

    /** Takes up to {@code count} and says how many it got. */
    public static int take(ServerPlayer player, Item item, int count) { return withoutBag(player, () -> takeFrom(player, item, count)); }

    private static int takeFrom(ServerPlayer player, Item item, int count) {
        Place at = place(player);
        if (at == null || count <= 0) return 0;
        if (isNetwork(at.level, at.pos)) return Ae2Compat.take(at.level, at.pos, player, ItemResource.of(item), count);
        ResourceHandler<ItemResource> handler = handler(at.level, at.pos);
        if (handler == null) return 0;
        try (Transaction tx = Transaction.openRoot()) {
            int taken = handler.extract(ItemResource.of(item), count, tx);
            tx.commit();
            return taken;
        }
    }

    /** Keeps the client's counts up to date while a building tool is in hand, for previews and the parts list. */
    // ponytail: the whole contents once a second; send only what building tools use if a big storage network makes this heavy
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0 || player.getData(LINK).isEmpty()) return;
        Item held = player.getMainHandItem().getItem();
        if (!(held instanceof BuildGunItem || held instanceof ConveyorPlannerItem || held instanceof ConstructionToolItem || held instanceof BlueprintItem)) return;
        Place at = place(player);
        if (at != null) send(player, withoutBag(player, () -> contents(player, at)));
    }

    private static List<DimensionalStorage.Entry> contents(ServerPlayer player, Place at) {
        Map<ItemResource, Integer> counts = new LinkedHashMap<>();
        boolean network = isNetwork(at.level, at.pos);
        if (network) {
            Ae2Compat.addContents(at.level, at.pos, counts);
            // AE2 remembers what it saw earlier, so what is hidden now has to be counted again
            if (DimensionalStorage.hidden != null) for (DimensionalStorage.Entry e : DimensionalStorage.hidden.entries()) {
                counts.computeIfPresent(e.item(), (item, n) -> Ae2Compat.count(at.level, at.pos, player, item));
            }
        }
        ResourceHandler<ItemResource> handler = network ? null : handler(at.level, at.pos);
        for (int i = 0; handler != null && i < handler.size(); i++) {
            if (!handler.getResource(i).isEmpty()) counts.merge(handler.getResource(i), handler.getAmountAsInt(i), Integer::sum);
        }
        List<DimensionalStorage.Entry> entries = new ArrayList<>();
        counts.forEach((item, n) -> entries.add(new DimensionalStorage.Entry(item, n)));
        return entries;
    }

    private static void send(ServerPlayer player, List<DimensionalStorage.Entry> entries) {
        if (player.connection.hasChannel(Payload.TYPE)) PacketDistributor.sendToPlayer(player, new Payload(entries));
    }

    /** Sent server → client: what the linked storage holds. */
    public record Payload(List<DimensionalStorage.Entry> items) implements CustomPacketPayload {

        public static final Type<Payload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "linked_storage"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC =
                DimensionalStorage.Entry.STREAM_CODEC.apply(ByteBufCodecs.list()).map(Payload::new, Payload::items);

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }

        public static void handle(Payload payload, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Map<ItemResource, Integer> counts = new LinkedHashMap<>();
                payload.items.forEach(e -> counts.merge(e.item(), e.count(), Integer::sum));
                client = counts;
            });
        }
    }

    private LinkedStorage() {}
}
