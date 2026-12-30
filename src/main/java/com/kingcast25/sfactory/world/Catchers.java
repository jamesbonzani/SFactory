package com.kingcast25.sfactory.world;

import com.kingcast25.sfactory.SFactory;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jetbrains.annotations.Nullable;

/** Where the Catchers of a dimension are, so that Launchers can aim at them while their chunks aren't loaded. */
public class Catchers extends SavedData {

    private final Set<BlockPos> all = new HashSet<>();

    private static final SavedDataType<Catchers> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "catchers"), Catchers::new,
            BlockPos.CODEC.listOf().xmap(Catchers::new, catchers -> List.copyOf(catchers.all)));

    private Catchers() {}

    private Catchers(List<BlockPos> saved) { all.addAll(saved); }

    private static Catchers get(ServerLevel level) { return level.getDataStorage().computeIfAbsent(TYPE); }

    public static void add(ServerLevel level, BlockPos pos) { if (get(level).all.add(pos.immutable())) get(level).setDirty(); }

    public static void remove(ServerLevel level, BlockPos pos) { if (get(level).all.remove(pos)) get(level).setDirty(); }

    /** The one of those that fit for which {@code distance} is least, or null. */
    public static @Nullable BlockPos best(ServerLevel level, Predicate<BlockPos> fits, ToDoubleFunction<BlockPos> distance) {
        return get(level).all.stream().filter(fits).min(Comparator.comparingDouble(distance)).orElse(null);
    }
}
