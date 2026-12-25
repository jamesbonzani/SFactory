package com.kingcast25.sfactory.init;

import java.util.EnumSet;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LevelChunk;
import com.google.common.collect.ImmutableSet;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.world.CrashSiteStructure;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Set;

/** What the mod adds to explore: crash sites, and Engineers with their houses in villages. Trades and loot are data. */
public class ModWorld {

    private static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, SFactory.MODID);
    private static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, SFactory.MODID);
    private static final DeferredRegister<VillagerProfession> PROFESSIONS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, SFactory.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<CrashSiteStructure>> CRASH_SITE =
            STRUCTURE_TYPES.register("crash_site", () -> () -> CrashSiteStructure.CODEC);

    public static final DeferredHolder<PoiType, PoiType> ENGINEER_SITE = POI_TYPES.register("engineer", () ->
            new PoiType(Set.copyOf(ModBlocks.RESEARCH_BENCH.get().getStateDefinition().getPossibleStates()), 1, 1));

    public static final DeferredHolder<VillagerProfession, VillagerProfession> ENGINEER = PROFESSIONS.register("engineer", () -> {
        var trades = new Int2ObjectOpenHashMap<ResourceKey<TradeSet>>();
        for (int level = 1; level <= 5; level++) {
            trades.put(level, ResourceKey.create(Registries.TRADE_SET, Identifier.fromNamespaceAndPath(SFactory.MODID, "engineer/level_" + level)));
        }
        return new VillagerProfession(Component.translatable("entity.sfactory.villager.engineer"),
                site -> site.is(ENGINEER_SITE.getKey()), site -> site.is(ENGINEER_SITE.getKey()),
                ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_TOOLSMITH, trades);
    });

    private static final List<String> VILLAGES = List.of("plains", "desert", "savanna", "snowy", "taiga");
    /** How often the house stands in a village. The game's own houses have 1 to 5 each. */
    private static final int HOUSE_WEIGHT = 3;

    public static void register(IEventBus modBus) {
        STRUCTURE_TYPES.register(modBus);
        POI_TYPES.register(modBus);
        PROFESSIONS.register(modBus);
    }

    /** Adds the Engineer's house to the villages. A datapack could only replace the list of houses, and so undo what other mods add. */
    public static void addHouses(ServerAboutToStartEvent event) {
        var pools = event.getServer().registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
        for (String village : VILLAGES) {
            StructurePoolElement house = StructurePoolElement.legacy(SFactory.MODID + ":village/" + village + "_engineer").apply(StructureTemplatePool.Projection.RIGID);
            pools.getOptional(Identifier.withDefaultNamespace("village/" + village + "/houses")).ifPresent(pool -> {
                for (int i = 0; i < HOUSE_WEIGHT; i++) pool.templates.add(house);
            });
        }
    }

    /**
     * Rain falls to a height that chunks save. Those saved by 1.0.0, when our blocks weren't in the tag that stops rain, have it wrong,
     * so it is worked out again for chunks with our blocks in them.
     */
    public static void fixRain(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide() || event.isNewChunk()) return;
        LevelChunk chunk = event.getChunk();
        for (LevelChunkSection section : chunk.getSections()) {
            if (!section.maybeHas(state -> state.typeHolder().unwrapKey().orElseThrow().identifier().getNamespace().equals(SFactory.MODID))) continue;
            Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES));
            return;
        }
    }
}
