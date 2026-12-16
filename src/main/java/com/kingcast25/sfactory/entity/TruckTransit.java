package com.kingcast25.sfactory.entity;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.init.ModEntities;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.List;

/**
 * Trucks on autopilot whose road ahead isn't loaded, saved per dimension. Each moves along its route at {@link #SPEED}
 * and burns fuel as it would driving, and comes back into the world where the chunks are loaded. Stations it passes meanwhile are skipped.
 */
public class TruckTransit extends SavedData {

    /** In route points (about blocks) per tick; a little under top speed, for the bends. */
    private static final float SPEED = 0.4f;
    /** How far ahead must be loaded for a truck to drive itself, in route points. */
    private static final int AHEAD = 16;

    /** A truck as it was saved, and where it is now. */
    private static final class Moving {
        final CompoundTag truck;
        final List<Vec3> route;
        int next, fuel;
        float progress;

        Moving(CompoundTag truck) {
            this.truck = truck;
            route = Vec3.CODEC.listOf().parse(NbtOps.INSTANCE, truck.get("route")).result().orElse(List.of());
            next = truck.getIntOr("next", 0);
            fuel = truck.getIntOr("fuel", 0);
        }

        CompoundTag save() {
            truck.putInt("next", next);
            truck.putInt("fuel", fuel);
            return truck;
        }
    }

    private static final SavedDataType<TruckTransit> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "truck_transit"),
            TruckTransit::new, CompoundTag.CODEC.listOf().xmap(TruckTransit::new, transit -> transit.moving.stream().map(Moving::save).toList()));

    /**
     * Trucks that drove themselves lately. Checked every level tick, because a truck whose chunk stops ticking
     * (the player went away at once) doesn't tick to notice, and would otherwise wait there with its chunk.
     */
    static final Set<Truck> DRIVING = Collections.newSetFromMap(new WeakHashMap<>());

    private final List<Moving> moving = new ArrayList<>();

    private TruckTransit() {}

    private TruckTransit(List<CompoundTag> saved) { saved.forEach(tag -> moving.add(new Moving(tag.copy()))); }

    public static TruckTransit get(ServerLevel level) { return level.getDataStorage().computeIfAbsent(TYPE); }

    /** Whether a truck at {@code at} can drive itself: it and the road ahead are where entities tick. */
    public static boolean canDrive(ServerLevel level, List<Vec3> route, int next, Vec3 at) {
        return level.isPositionEntityTicking(BlockPos.containing(at))
                && level.isPositionEntityTicking(BlockPos.containing(route.get((next + AHEAD) % route.size())));
    }

    /** Takes over a truck, which the caller then removes. */
    public void add(Truck truck) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, truck.registryAccess());
        truck.save(output);
        Moving it = new Moving(output.buildResult());
        it.truck.remove("UUID"); // the old one may not be gone yet when it comes back
        if (it.route.isEmpty()) return;
        moving.add(it);
        setDirty();
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (Truck truck : List.copyOf(DRIVING)) {
            if (truck.isRemoved() || !truck.onAutopilot()) DRIVING.remove(truck);
            else if (truck.level() == level && !canDrive(level, truck.route(), truck.next(), truck.position())) {
                DRIVING.remove(truck);
                truck.leave(level);
            }
        }
        TruckTransit transit = level.getDataStorage().get(TYPE);
        if (transit == null || transit.moving.isEmpty()) return;
        transit.setDirty();
        transit.moving.removeIf(it -> {
            if (it.fuel > 0) {
                it.fuel--;
                it.progress += SPEED;
                for (; it.progress >= 1; it.progress--) it.next = (it.next + 1) % it.route.size();
            }
            Vec3 at = it.route.get(it.next);
            boolean out = it.fuel > 0 ? canDrive(level, it.route, it.next, at) : level.isPositionEntityTicking(BlockPos.containing(at));
            if (!out) return false;
            Vec3 to = it.route.get((it.next + 1) % it.route.size()).subtract(at);
            EntityType.create(ModEntities.TRUCK.get(), TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), it.save()), level, EntitySpawnReason.LOAD)
                    .ifPresent(truck -> {
                        truck.snapTo(at, (float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG), 0);
                        level.addFreshEntity(truck);
                    });
            return true;
        });
    }
}
