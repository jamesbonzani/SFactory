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
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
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
 * is added to it. It starts with room for 16 kinds of items, one stack of each; upgrades add kinds and stacks. Nothing is lost when it
 * holds more than that, for example after joining a team: it only takes no more.
 */
public class DimensionalStorage extends SavedData {

    /** Kinds of items it starts with and each upgrade adds; most kinds and most stacks of each it can be upgraded to. */
    public static final int KINDS = 16, MOST_KINDS = 128, MOST_STACKS = 16;

    public record Entry(ItemResource item, int count) {
        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemResource.CODEC.fieldOf("item").forGetter(Entry::item),
                Codec.INT.fieldOf("count").forGetter(Entry::count)).apply(i, Entry::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ItemResource.STREAM_CODEC, Entry::item, ByteBufCodecs.VAR_INT, Entry::count, Entry::new);
    }

    /** What a player or team has at the Market: credits, and the items they have delivered at least once. */
    private record Account(int credits, List<Identifier> delivered, int kindUpgrades, int stackUpgrades) {
        private static final Codec<Account> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("credits").forGetter(Account::credits),
                Identifier.CODEC.listOf().fieldOf("delivered").forGetter(Account::delivered),
                Codec.INT.optionalFieldOf("kind_upgrades", 0).forGetter(Account::kindUpgrades),
                Codec.INT.optionalFieldOf("stack_upgrades", 0).forGetter(Account::stackUpgrades)).apply(i, Account::new));
    }

    /** One player's or one team's items. */
    public class Store {
        private final Map<ItemResource, Integer> items = new LinkedHashMap<>();
        /** Items that can't be read, for example because their mod was removed. They are kept in case it comes back. */
        private final List<Dynamic<?>> unknown = new ArrayList<>();
        /** Changes with the contents, so that players are only told about news. */
        private int version;
        private int credits, kindUpgrades, stackUpgrades;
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
        public int kinds() { return KINDS * (1 + kindUpgrades); }

        /** How many stacks of each kind fit. */
        public int stacks() { return 1 + stackUpgrades; }

        /** Adds room for more kinds, or for more stacks of each. Returns false if there is as much room as there can be. */
        public boolean upgrade(boolean kinds) {
            if (kinds ? kinds() >= MOST_KINDS : stacks() >= MOST_STACKS) return false;
            if (kinds) kindUpgrades++;
            else stackUpgrades++;
            changed();
            return true;
        }

        /** How many more of this item fit. A Dimensional Bag can't go into itself. */
        public int room(ItemResource item) {
            if (item.isEmpty() || item.is(ModItems.DIMENSIONAL_BAG.get()) || !items.containsKey(item) && items.size() >= kinds()) return 0;
            return Math.max(0, stacks() * item.getMaxStackSize() - count(item));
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
            if (other.kindUpgrades > kindUpgrades || other.stackUpgrades > stackUpgrades) {  // a team gets the largest of its stores
                kindUpgrades = Math.max(kindUpgrades, other.kindUpgrades);
                stackUpgrades = Math.max(stackUpgrades, other.stackUpgrades);
                changed();
            }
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

    private final Map<String, Store> stores = new HashMap<>();
    /** Teams know their members by name, also those who are offline. */
    private final Map<UUID, String> names = new HashMap<>();
    private @Nullable MinecraftServer server;

    private static final Codec<DimensionalStorage> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(Codec.STRING, Codec.<Entry, Dynamic<?>>either(Entry.CODEC, Codec.PASSTHROUGH).listOf()).fieldOf("stores").forGetter(s -> {
                Map<String, List<Either<Entry, Dynamic<?>>>> saved = new HashMap<>();
                s.stores.forEach((name, store) -> saved.put(name, store.saved()));
                return saved;
            }),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.STRING).fieldOf("names").forGetter(s -> s.names),
            Codec.unboundedMap(Codec.STRING, Account.CODEC).optionalFieldOf("accounts", Map.of()).forGetter(s -> {
                Map<String, Account> saved = new HashMap<>();
                s.stores.forEach((name, store) -> saved.put(name, new Account(store.credits, List.copyOf(store.delivered), store.kindUpgrades, store.stackUpgrades)));
                return saved;
            })).apply(i, DimensionalStorage::new));

    private static final SavedDataType<DimensionalStorage> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SFactory.MODID, "dimensional_storage"), DimensionalStorage::new, CODEC);

    private DimensionalStorage() {}

    private DimensionalStorage(Map<String, List<Either<Entry, Dynamic<?>>>> stores, Map<UUID, String> names, Map<String, Account> accounts) {
        stores.forEach((name, saved) -> this.stores.put(name, new Store(saved)));
        this.names.putAll(names);
        accounts.forEach((name, account) -> {
            Store store = this.stores.computeIfAbsent(name, id -> new Store());
            store.credits = account.credits;
            store.delivered.addAll(account.delivered);
            store.kindUpgrades = account.kindUpgrades;
            store.stackUpgrades = account.stackUpgrades;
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

    // ---------------------------------------------------------------- what players see

    /** The store of the player at this computer, as far as the server has told. */
    public static StoragePayload client = new StoragePayload(List.of(), 0, 0);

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
        PacketDistributor.sendToPlayer(player, new StoragePayload(store.entries(), store.kinds(), store.stacks()));
    }
}
