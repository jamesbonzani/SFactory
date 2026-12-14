package com.kingcast25.sfactory.world;

import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Set;
import java.util.HashSet;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.item.DimensionalBagItem;
import com.kingcast25.sfactory.network.StoragePayload;
import com.kingcast25.sfactory.screen.StorageMenu;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/**
 * What players keep in Dimensional Storage, and what they have at the {@link Market}. There is one store per player, and one per team for players on a team, whose own store
 * is added to it. How many kinds of items fit depends on their storage blocks, but nothing is lost when one is broken.
 */
public class DimensionalStorage extends SavedData {

    public static final int KINDS_PER_BLOCK = 27, STACKS_PER_KIND = 4;

    public record Entry(ItemResource item, int count) {
        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemResource.CODEC.fieldOf("item").forGetter(Entry::item),
                Codec.INT.fieldOf("count").forGetter(Entry::count)).apply(i, Entry::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ItemResource.STREAM_CODEC, Entry::item, ByteBufCodecs.VAR_INT, Entry::count, Entry::new);
    }

    /** What a player or team has at the Market: credits, and the items they have delivered at least once. */
    private record Account(int credits, List<Identifier> delivered) {
        private static final Codec<Account> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("credits").forGetter(Account::credits),
                Identifier.CODEC.listOf().fieldOf("delivered").forGetter(Account::delivered)).apply(i, Account::new));
    }

    /** One player's or one team's items. */
    public class Store {
        private final Map<ItemResource, Integer> items = new LinkedHashMap<>();
        /** Items that can't be read, for example because their mod was removed. They are kept in case it comes back. */
        private final List<Dynamic<?>> unknown = new ArrayList<>();
        /** Changes with the contents, so that players are only told about news. */
        private int version;
        private int credits;
        private final Set<Identifier> delivered = new HashSet<>();

        private Store() {}

        public int credits() { return credits; }

        public void addCredits(long more) {
            credits = Math.clamp(credits + more, 0, Integer.MAX_VALUE);
            setDirty();
        }

        public boolean hasDelivered(Item item) { return delivered.contains(BuiltInRegistries.ITEM.getKey(item)); }

        public void deliver(Item item) { if (delivered.add(BuiltInRegistries.ITEM.getKey(item))) setDirty(); }

        private Store(List<Either<Entry, Dynamic<?>>> saved) {
            for (var entry : saved) entry.ifLeft(e -> items.merge(e.item, e.count, Integer::sum)).ifRight(unknown::add);
        }

        private List<Either<Entry, Dynamic<?>>> saved() {
            List<Either<Entry, Dynamic<?>>> all = new ArrayList<>();
            entries().forEach(e -> all.add(Either.left(e)));
            unknown.forEach(e -> all.add(Either.right(e)));
            return all;
        }

        public List<Entry> entries() { return items.entrySet().stream().map(e -> new Entry(e.getKey(), e.getValue())).toList(); }

        public int version() { return version; }

        public int count(ItemResource item) { return items.getOrDefault(item, 0); }

        /** How many kinds of items fit. */
        public int kinds() { return KINDS_PER_BLOCK * (int) blocks.values().stream().filter(owner -> storeOf(owner) == this).count(); }

        /** How many more of this item fit. A Dimensional Bag can't go into itself. */
        public int room(ItemResource item) {
            if (item.isEmpty() || item.is(ModItems.DIMENSIONAL_BAG.get()) || !items.containsKey(item) && items.size() >= kinds()) return 0;
            return Math.max(0, STACKS_PER_KIND * item.getMaxStackSize() - count(item));
        }

        /** Returns how many went in. */
        public int insert(ItemResource item, int count) {
            int added = Math.min(count, room(item));
            if (added > 0) set(item, count(item) + added);
            return added;
        }

        /** Returns how many came out. */
        public int extract(ItemResource item, int count) {
            int taken = Math.min(count, count(item));
            if (taken > 0) set(item, count(item) - taken);
            return taken;
        }

        private void set(ItemResource item, int count) {
            if (count == 0) items.remove(item);
            else items.put(item, count);
            changed();
        }

        private void changed() {
            version++;
            setDirty();
        }

        private void takeAll(Store other) {
            if (other.credits > 0 || !other.delivered.isEmpty()) {
                addCredits(other.credits);
                delivered.addAll(other.delivered);
                other.credits = 0;
                other.delivered.clear();
            }
            if (other.items.isEmpty() && other.unknown.isEmpty()) return;
            other.items.forEach((item, count) -> items.merge(item, count, Integer::sum));
            unknown.addAll(other.unknown);
            other.items.clear();
            other.unknown.clear();
            other.changed();
            changed();
        }
    }

    private record Block(GlobalPos pos, UUID owner) {
        private static final Codec<Block> CODEC = RecordCodecBuilder.create(i -> i.group(
                GlobalPos.CODEC.fieldOf("at").forGetter(Block::pos), UUIDUtil.CODEC.fieldOf("owner").forGetter(Block::owner)).apply(i, Block::new));
    }

    private final Map<String, Store> stores = new HashMap<>();
    /** Every storage block and who placed it. */
    private final Map<GlobalPos, UUID> blocks = new HashMap<>();
    /** Teams know their members by name, also those who are offline. */
    private final Map<UUID, String> names = new HashMap<>();
    private @Nullable MinecraftServer server;

    private static final Codec<DimensionalStorage> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(Codec.STRING, Codec.<Entry, Dynamic<?>>either(Entry.CODEC, Codec.PASSTHROUGH).listOf()).fieldOf("stores").forGetter(s -> {
                Map<String, List<Either<Entry, Dynamic<?>>>> saved = new HashMap<>();
                s.stores.forEach((name, store) -> saved.put(name, store.saved()));
                return saved;
            }),
            Block.CODEC.listOf().fieldOf("blocks").forGetter(s -> s.blocks.entrySet().stream().map(e -> new Block(e.getKey(), e.getValue())).toList()),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.STRING).fieldOf("names").forGetter(s -> s.names),
            Codec.unboundedMap(Codec.STRING, Account.CODEC).optionalFieldOf("accounts", Map.of()).forGetter(s -> {
                Map<String, Account> saved = new HashMap<>();
                s.stores.forEach((name, store) -> saved.put(name, new Account(store.credits, List.copyOf(store.delivered))));
                return saved;
            })).apply(i, DimensionalStorage::new));

    private static final SavedDataType<DimensionalStorage> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SFactory.MODID, "dimensional_storage"), DimensionalStorage::new, CODEC);

    private DimensionalStorage() {}

    private DimensionalStorage(Map<String, List<Either<Entry, Dynamic<?>>>> stores, List<Block> blocks, Map<UUID, String> names, Map<String, Account> accounts) {
        stores.forEach((name, saved) -> this.stores.put(name, new Store(saved)));
        blocks.forEach(block -> this.blocks.put(block.pos, block.owner));
        this.names.putAll(names);
        accounts.forEach((name, account) -> {
            Store store = this.stores.computeIfAbsent(name, id -> new Store());
            store.credits = account.credits;
            store.delivered.addAll(account.delivered);
        });
    }

    private static DimensionalStorage get(MinecraftServer server) {
        DimensionalStorage all = server.overworld().getDataStorage().computeIfAbsent(TYPE);
        all.server = server;
        return all;
    }

    /** What would be there after saving and loading. */
    public static DimensionalStorage copyForTest(MinecraftServer server) {
        var ops = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        DimensionalStorage copy = CODEC.parse(ops, CODEC.encodeStart(ops, get(server)).getOrThrow()).getOrThrow();
        copy.server = server;
        return copy;
    }

    /** What this player can reach. */
    public static Store of(ServerPlayer player) {
        DimensionalStorage all = get(player.level().getServer());
        String name = player.getScoreboardName();
        if (!name.equals(all.names.put(player.getUUID(), name))) all.setDirty();
        return all.storeOf(player.getUUID());
    }

    public static Store of(MinecraftServer server, UUID owner) { return get(server).storeOf(owner); }

    public Store storeOf(UUID owner) {
        Store own = stores.computeIfAbsent(owner.toString(), id -> new Store());
        String name = names.get(owner);
        PlayerTeam team = name == null ? null : server.getScoreboard().getPlayersTeam(name);
        if (team == null) return own;
        Store shared = stores.computeIfAbsent("team:" + team.getName(), id -> new Store());
        shared.takeAll(own);
        return shared;
    }

    /** Tells which storage blocks there are. {@code owner} is null when one is gone. */
    public static void setBlock(ServerLevel level, BlockPos pos, @Nullable UUID owner) {
        DimensionalStorage all = get(level.getServer());
        GlobalPos at = GlobalPos.of(level.dimension(), pos);
        UUID before = owner == null ? all.blocks.remove(at) : all.blocks.put(at, owner);
        if (Objects.equals(before, owner)) return;
        for (UUID changed : new UUID[]{before, owner}) if (changed != null) all.storeOf(changed).changed();
    }

    // ---------------------------------------------------------------- what players see

    /** The store of the player at this computer, as far as the server has told. */
    public static StoragePayload client = new StoragePayload(List.of(), 0);

    private record Told(Store store, int version) {}

    private static final Map<ServerPlayer, Told> TOLD = new WeakHashMap<>();

    /** Keeps everyone up to date who carries a bag or looks into their storage. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        boolean looking = player.containerMenu instanceof StorageMenu;
        if (!looking && (player.tickCount % 10 != 0 || !DimensionalBagItem.isCarriedBy(player))) return;
        Store store = of(player);
        Told now = new Told(store, store.version);
        if (now.equals(TOLD.put(player, now))) return;
        PacketDistributor.sendToPlayer(player, new StoragePayload(store.entries(), store.kinds()));
    }
}
