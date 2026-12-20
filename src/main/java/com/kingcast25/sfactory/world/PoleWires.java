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

    private record Pole(BlockPos pos, List<BlockPos> wires) {
        private static final Codec<Pole> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Pole::pos),
                BlockPos.CODEC.listOf().fieldOf("wires").forGetter(Pole::wires)).apply(i, Pole::new));
    }

    private final Map<BlockPos, List<BlockPos>> poles = new HashMap<>();

    private static final SavedDataType<PoleWires> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "pole_wires"), PoleWires::new,
            Pole.CODEC.listOf().xmap(PoleWires::new, wires -> wires.poles.entrySet().stream().map(e -> new Pole(e.getKey(), e.getValue())).toList()));

    private PoleWires() {}

    private PoleWires(List<Pole> saved) { saved.forEach(pole -> poles.put(pole.pos, pole.wires)); }

    private static PoleWires get(ServerLevel level) { return level.getDataStorage().computeIfAbsent(TYPE); }

    public static void set(ServerLevel level, BlockPos pole, List<BlockPos> wires) {
        PoleWires all = get(level);
        if (wires.equals(all.poles.get(pole))) return;
        all.poles.put(pole.immutable(), List.copyOf(wires));
        all.setDirty();
    }

    public static void remove(ServerLevel level, BlockPos pole) {
        PoleWires all = get(level);
        if (all.poles.remove(pole) != null) all.setDirty();
    }

    /** What the pole at {@code pole} was last wired to, or nothing if there is no pole there. */
    public static List<BlockPos> of(ServerLevel level, BlockPos pole) { return get(level).poles.getOrDefault(pole, List.of()); }
}
