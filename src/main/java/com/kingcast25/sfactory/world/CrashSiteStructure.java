package com.kingcast25.sfactory.world;

import com.kingcast25.sfactory.init.ModWorld;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

import java.util.Optional;
import java.util.stream.IntStream;

/**
 * One wreck from a template pool, on ground that is about level: dry land, or the floor of a cave if {@code height} is given.
 * The jigsaw structures of the game would also put it into the void, on water, or on the roof of the Nether.
 */
public class CrashSiteStructure extends Structure {

    public static final MapCodec<CrashSiteStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i),
            StructureTemplatePool.CODEC.fieldOf("pool").forGetter(s -> s.pool),
            HeightProvider.CODEC.optionalFieldOf("height").forGetter(s -> s.height)
    ).apply(i, CrashSiteStructure::new));

    private static final int MAX_SLOPE = 4, HEADROOM = 7;

    private final Holder<StructureTemplatePool> pool;
    /** Where to start looking down for a floor. */
    private final Optional<HeightProvider> height;

    public CrashSiteStructure(StructureSettings settings, Holder<StructureTemplatePool> pool, Optional<HeightProvider> height) {
        super(settings);
        this.pool = pool;
        this.height = height;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        var random = context.random();
        Rotation rotation = Rotation.getRandom(random);
        StructurePoolElement wreck = pool.value().getRandomTemplate(random);
        BlockPos corner = context.chunkPos().getWorldPosition();
        BoundingBox box = wreck.getBoundingBox(context.structureTemplateManager(), corner, rotation);
        BlockPos center = box.getCenter();
        int from = height.map(h -> h.sample(random, new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()))).orElse(0);

        int[] xs = {center.getX(), box.minX(), box.maxX(), box.minX(), box.maxX()}, zs = {center.getZ(), box.minZ(), box.minZ(), box.maxZ(), box.maxZ()};
        int[] ground = IntStream.range(0, xs.length).map(i -> height.isPresent() ? floor(context, xs[i], zs[i], from) : surface(context, xs[i], zs[i])).toArray();
        int low = IntStream.of(ground).min().getAsInt(), high = IntStream.of(ground).max().getAsInt();
        if (low <= context.heightAccessor().getMinY() || high - low > MAX_SLOPE) return Optional.empty();

        // the lowest layer of a wreck is the ground it lies on
        BlockPos pos = new BlockPos(corner.getX(), ground[0], corner.getZ());
        return Optional.of(new GenerationStub(new BlockPos(center.getX(), ground[0], center.getZ()), builder -> builder.addPiece(new PoolElementStructurePiece(
                context.structureTemplateManager(), wreck, pos, wreck.getGroundLevelDelta(), rotation,
                wreck.getBoundingBox(context.structureTemplateManager(), pos, rotation), LiquidSettings.IGNORE_WATERLOGGING))));
    }

    /** The top block of dry land, or the bottom of the world. */
    private static int surface(GenerationContext c, int x, int z) {
        int top = c.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState());
        int solid = c.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState());
        return top == solid ? top : c.heightAccessor().getMinY();
    }

    /** The first solid block from {@code y} down with enough air above it, or the bottom of the world. */
    private static int floor(GenerationContext c, int x, int z, int y) {
        NoiseColumn column = c.chunkGenerator().getBaseColumn(x, z, c.heightAccessor(), c.randomState());
        int air = 0;
        for (; y > c.heightAccessor().getMinY(); y--) {
            if (column.getBlock(y).isAir()) air++;
            else if (air >= HEADROOM && column.getBlock(y).getFluidState().isEmpty()) return y;
            else air = 0;
        }
        return c.heightAccessor().getMinY();
    }

    @Override
    public StructureType<?> type() { return ModWorld.CRASH_SITE.get(); }
}
