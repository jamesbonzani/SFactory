package com.kingcast25.sfactory.world;

import com.kingcast25.sfactory.SFactory;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * What every power pole is wired to, saved per dimension, so power can follow the wires through poles whose chunks aren't loaded.
 * A pole writes its wires here when they change and when it loads, so poles from before this was kept join once they load.
 */
public class PoleWires extends SavedData {

    private record Pole(BlockPos pos, List<BlockPos> wires, int passes) {
        private static final Codec<Pole> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Pole::pos),
                BlockPos.CODEC.listOf().fieldOf("wires").forGetter(Pole::wires),
                Codec.INT.optionalFieldOf("passes", 0).forGetter(Pole::passes)).apply(i, Pole::new));
    }

    private final Map<BlockPos, Pole> poles = new HashMap<>();

    private static final SavedDataType<PoleWires> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "pole_wires"), PoleWires::new,
            Pole.CODEC.listOf().xmap(PoleWires::new, wires -> wires.poles.entrySet().stream().map(Map.Entry::getValue).toList()));

    private PoleWires() {}

    private PoleWires(List<Pole> saved) { saved.forEach(pole -> poles.put(pole.pos, pole)); }

    private static final Pole NONE = new Pole(BlockPos.ZERO, List.of(), 0);

    private static PoleWires get(ServerLevel level) { return level.getDataStorage().computeIfAbsent(TYPE); }

    /** {@code passes}: FE per tick, before the config changes it. */
    public static void set(ServerLevel level, BlockPos pos, List<BlockPos> wires, int passes) {
        PoleWires all = get(level);
        Pole pole = new Pole(pos.immutable(), List.copyOf(wires), passes);
        if (pole.equals(all.poles.put(pole.pos, pole))) return;
        all.setDirty();
    }

    public static void remove(ServerLevel level, BlockPos pole) {
        PoleWires all = get(level);
        if (all.poles.remove(pole) != null) all.setDirty();
    }

    /** What the pole at {@code pole} was last wired to, or nothing if there is no pole there. */
    public static List<BlockPos> of(ServerLevel level, BlockPos pole) { return get(level).poles.getOrDefault(pole, NONE).wires; }

    /** The poles with a wire to what is at {@code end}. */
    public static List<BlockPos> wiredTo(ServerLevel level, BlockPos end) {
        return get(level).poles.values().stream().filter(pole -> pole.wires.contains(end)).map(Pole::pos).toList();
    }

    /** What it passes on, or 0 if that isn't known, because it was last loaded before this was saved. */
    public static int passes(ServerLevel level, BlockPos pole) { return get(level).poles.getOrDefault(pole, NONE).passes; }
}
