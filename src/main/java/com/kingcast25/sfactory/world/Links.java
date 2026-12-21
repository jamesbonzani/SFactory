package com.kingcast25.sfactory.world;

import com.kingcast25.sfactory.SFactory;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jetbrains.annotations.Nullable;

/**
 * Which link blocks belong together, in all dimensions. An end is linked to the last one of its kind that the same player placed
 * and that has no partner, so that breaking one and placing it elsewhere links it again.
 */
public class Links extends SavedData {

    private record End(GlobalPos pos, Block kind, UUID owner, Optional<GlobalPos> partner, Optional<String> name) {
        private static final Codec<End> CODEC = RecordCodecBuilder.create(i -> i.group(
                GlobalPos.CODEC.fieldOf("at").forGetter(End::pos),
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("kind").forGetter(End::kind),
                UUIDUtil.CODEC.fieldOf("owner").forGetter(End::owner),
                GlobalPos.CODEC.optionalFieldOf("partner").forGetter(End::partner),
                Codec.STRING.optionalFieldOf("name").forGetter(End::name)).apply(i, End::new));

        private End linkedTo(@Nullable GlobalPos other) { return new End(pos, kind, owner, Optional.ofNullable(other), name); }
    }

    /** The last one that was placed or lost its partner comes last. */
    private final Map<GlobalPos, End> ends = new LinkedHashMap<>();

    private static final SavedDataType<Links> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "links"), Links::new,
            End.CODEC.listOf().xmap(Links::new, links -> List.copyOf(links.ends.values())));

    private Links() {}

    private Links(List<End> saved) { saved.forEach(this::put); }

    private static Links get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE); }

    private void put(End end) {
        ends.remove(end.pos);
        ends.put(end.pos, end);
        setDirty();
    }

    public static void place(ServerLevel level, BlockPos pos, Block kind, UUID owner) {
        Links links = get(level);
        links.remove(GlobalPos.of(level.dimension(), pos));
        End end = new End(GlobalPos.of(level.dimension(), pos), kind, owner, Optional.empty(), Optional.empty()), free = null;
        for (End other : links.ends.values()) if (other.partner.isEmpty() && other.kind == kind && other.owner.equals(owner)) free = other;
        links.put(end.linkedTo(free == null ? null : free.pos));
        if (free != null) links.put(free.linkedTo(end.pos));
    }

    public static void remove(ServerLevel level, BlockPos pos) { get(level).remove(GlobalPos.of(level.dimension(), pos)); }

    private void remove(GlobalPos pos) {
        End end = ends.remove(pos);
        if (end == null) return;
        setDirty();
        end.partner.map(ends::get).ifPresent(other -> put(other.linkedTo(null)));
    }

    /** Takes the end at {@code pos} from its partner. */
    public static void unlink(ServerLevel level, BlockPos pos) {
        Links links = get(level);
        End end = links.ends.get(GlobalPos.of(level.dimension(), pos));
        if (end == null || end.partner.isEmpty()) return;
        End other = links.ends.get(end.partner.get());
        links.put(end.linkedTo(null));
        if (other != null) links.put(other.linkedTo(null));
    }

    /** Links two ends of the same kind, which leave their partners. Returns false if they are not two ends of one kind. */
    public static boolean link(ServerLevel level, GlobalPos a, GlobalPos b) {
        Links links = get(level);
        End first = links.ends.get(a), second = links.ends.get(b);
        if (first == null || second == null || a.equals(b) || first.kind != second.kind) return false;
        ServerLevel there = level.getServer().getLevel(a.dimension());
        if (there != null) unlink(there, a.pos());
        there = level.getServer().getLevel(b.dimension());
        if (there != null) unlink(there, b.pos());
        links.put(links.ends.get(a).linkedTo(b));
        links.put(links.ends.get(b).linkedTo(a));
        return true;
    }

    /** Names the end at {@code pos}, as a Name Tag or a renamed item does. */
    public static void setName(ServerLevel level, BlockPos pos, String name) {
        Links links = get(level);
        End end = links.ends.get(GlobalPos.of(level.dimension(), pos));
        if (end == null) return;
        links.ends.put(end.pos, new End(end.pos, end.kind, end.owner, end.partner, Optional.of(name)));
        links.setDirty();
    }

    /** The name of the end at {@code pos}, or null if it has none. */
    public static @Nullable String name(ServerLevel level, BlockPos pos) {
        End end = get(level).ends.get(GlobalPos.of(level.dimension(), pos));
        return end == null ? null : end.name.orElse(null);
    }

    public static boolean isKnown(ServerLevel level, BlockPos pos) { return get(level).ends.containsKey(GlobalPos.of(level.dimension(), pos)); }

    /** Where the other end is, or null if there is none. */
    public static @Nullable GlobalPos partner(ServerLevel level, BlockPos pos) {
        End end = get(level).ends.get(GlobalPos.of(level.dimension(), pos));
        return end == null ? null : end.partner.orElse(null);
    }

    /** The other end, or null if there is none or its chunk isn't loaded. */
    public static <T extends BlockEntity> @Nullable T partner(ServerLevel level, BlockPos pos, Class<T> type) {
        GlobalPos at = partner(level, pos);
        ServerLevel there = at == null ? null : level.getServer().getLevel(at.dimension());
        return there != null && there.isLoaded(at.pos()) && type.isInstance(there.getBlockEntity(at.pos())) ? type.cast(there.getBlockEntity(at.pos())) : null;
    }

    /** Who placed the end at {@code pos}, or null. */
    public static @Nullable UUID owner(ServerLevel level, BlockPos pos) {
        End end = get(level).ends.get(GlobalPos.of(level.dimension(), pos));
        return end == null ? null : end.owner;
    }

    /** Every end of that kind the owner placed in this dimension. */
    public static List<BlockPos> ends(ServerLevel level, Block kind, UUID owner) {
        return get(level).ends.values().stream().filter(e -> e.kind == kind && e.owner.equals(owner) && e.pos.dimension().equals(level.dimension()))
                .map(e -> e.pos.pos()).toList();
    }

    /** "120, 64, -300", and the dimension if it is another one than {@code from}. */
    public static String describe(GlobalPos at, ServerLevel from) {
        return at.pos().toShortString() + (at.dimension().equals(from.dimension()) ? "" : " in " + at.dimension().identifier().getPath().replace('_', ' '));
    }
}
