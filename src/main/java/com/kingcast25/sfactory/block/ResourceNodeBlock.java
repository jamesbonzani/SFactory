package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.world.Purity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * An infinite resource node, analogous to resource nodes in Satisfactory.
 *
 * Unlike regular ore blocks, resource nodes:
 * - Cannot be productively mined by hand (no loot table = drops nothing)
 * - Require a Miner machine placed on them to extract resources
 * - Are infinite — the Miner produces items indefinitely
 * - Have a PURITY blockstate (IMPURE / NORMAL / PURE) that the Miner reads
 *   to determine its extraction rate (0.5x / 1.0x / 2.0x base rate)
 *
 * Purity is set during world generation via the blockstate's Properties field
 * in the ConfiguredFeature JSON.
 */
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

public class ResourceNodeBlock extends Block {

    public static final EnumProperty<Purity> PURITY =
            EnumProperty.create("purity", Purity.class);

    public ResourceNodeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PURITY, Purity.NORMAL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PURITY);
    }

    /** Empty-handed click: the patches look alike, so say how rich this one is. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            String purity = state.getValue(PURITY).getSerializedName();
            player.sendOverlayMessage(getName().append(": " + purity + ", gives " + (int) (getExtractionMultiplier(state) * 100) + "%"));
        }
        return InteractionResult.SUCCESS;
    }

    /** Nodes in this tag (and registered with random ticks) bring cave spiders while a player is near and fewer than {@link #SPIDERS} are around. */
    public static final TagKey<Block> SPAWNS_CAVE_SPIDERS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sfactory", "spawns_cave_spiders"));
    private static final int SPIDERS = 3, PLAYER_RANGE = 24;

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos at = pos.above();
        if (!state.is(SPAWNS_CAVE_SPIDERS) || level.getDifficulty() == Difficulty.PEACEFUL || !level.getBlockState(at).isAir()
                || level.getMaxLocalRawBrightness(at) > 7 || !level.hasNearbyAlivePlayer(pos.getX(), pos.getY(), pos.getZ(), PLAYER_RANGE)
                || level.getEntitiesOfClass(CaveSpider.class, new AABB(pos).inflate(8)).size() >= SPIDERS) return;
        CaveSpider spider = EntityTypes.CAVE_SPIDER.create(level, EntitySpawnReason.SPAWNER);
        if (spider == null) return;
        spider.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360, 0);
        if (level.noCollision(spider)) level.addFreshEntity(spider);
    }

    /** Returns the extraction rate multiplier for the Miner machine to use. */
    public float getExtractionMultiplier(BlockState state) {
        return state.getValue(PURITY).getExtractionMultiplier();
    }
}
