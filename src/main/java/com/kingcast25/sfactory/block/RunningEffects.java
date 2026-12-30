package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/** Smoke, sparks and sounds of buildings that work. Only runs on the client. Places are in pixels of the model, which looks north. */
public final class RunningEffects {

    /** Ticks for one stroke of a press, arm or piston. */
    public static final int STROKE = 40;
    /** When the press hits. */
    public static final int HIT = 20;
    private static final int HEARING = 20, SEEING = 48;
    /** A big factory would otherwise drown out everything else, and use up the game's sound channels. */
    private static final int MAX_SOUNDS = 10, SOUND_WINDOW = 40;

    private static long windowStart;
    private static int sounds;

    /** Buildings side by side don't move in step. */
    public static int tickOf(Level level, BlockPos pos, int period) { return (int) Math.floorMod(level.getGameTime() + pos.hashCode(), (long) period); }

    /** What a block's {@code getTicker} gives on the client. The game asks again when the block state changes. */
    public static @Nullable <T extends BlockEntity> BlockEntityTicker<T> ticker(BlockState state) {
        return state.getValue(Running.LIT) ? (level, pos, now, be) -> tick(level, pos, now) : null;
    }

    private static void tick(Level level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        int t = tickOf(level, pos, 80), stroke = t % STROKE;
        RandomSource random = level.getRandom();
        if (block == ModBlocks.SMELTER_MK1.get()) {
            if (t % 16 == 0) smoke(level, pos, state, -9, 33, 23);
            if (t % STROKE == 0) sound(level, pos, ModSounds.FURNACE, 0.9f);
        } else if (block == ModBlocks.FOUNDRY.get()) {
            if (t % 16 == 0) smoke(level, pos, state, -10, 33, 23);
            if (t % 20 == 0) particle(level, pos, state, ParticleTypes.LAVA, 8, 28, 13, 0);
            if (t % STROKE == 0) sound(level, pos, ModSounds.FURNACE, 0.7f);
        } else if (block == ModBlocks.CONSTRUCTOR_MK1.get()) {
            if (stroke != HIT) return;
            for (int i = 0; i < 5; i++) particle(level, pos, state, ParticleTypes.CRIT, 3 + random.nextInt(11), 10.5, 3, 0.05);
            sound(level, pos, ModSounds.PRESS, 0.8f);
        } else if (block == ModBlocks.BLOCK_CUTTER.get()) {
            if (t % 3 == 0) particle(level, pos, state, ParticleTypes.CRIT, 8, 15, 4 + random.nextInt(4), 0.08);
            if (t % 20 == 0) sound(level, pos, ModSounds.SAW, 0.9f + 0.2f * random.nextFloat());
        } else if (block == ModBlocks.BLENDER.get()) {
            if (t % 4 == 0) particle(level, pos, state, ParticleTypes.SPLASH, -2 + 20 * random.nextInt(2) + 4 * random.nextDouble(), 28, 2, 0.05);
            if (t % 20 == 0) sound(level, pos, ModSounds.BUBBLES, 0.9f + 0.2f * random.nextFloat());
        } else if (block == ModBlocks.ASSEMBLER_MK1.get()) {
            if (stroke != 0 && stroke != HIT) return;
            for (int i = 0; i < 3; i++) particle(level, pos, state, ParticleTypes.ELECTRIC_SPARK, 8, 15.5, -3, 0);
            sound(level, pos, ModSounds.ARM, stroke == 0 ? 1.3f : 1.5f);
        } else if (block == ModBlocks.MANUFACTURER.get()) {
            if (t % 20 == 0) particle(level, pos, state, ParticleTypes.POOF, 8, 29, 9, 0.04);
            if (t == 0) sound(level, pos, ModSounds.HUM, 1.2f);
            if (stroke == HIT) sound(level, pos, ModSounds.ARM, 1.1f);
        } else if (block == ModBlocks.REFINERY.get()) {
            if (t % 2 == 0) particle(level, pos, state, ParticleTypes.FLAME, 7 + 2 * random.nextDouble(), 32.5, -3 + 2 * random.nextDouble(), 0.03);
            if (t % 16 == 0) smoke(level, pos, state, 8, 38, -2);
            if (t == 0) sound(level, pos, ModSounds.HUM, 0.8f);
            if (t == HIT) sound(level, pos, ModSounds.BUBBLES, 0.8f);
        } else if (block == ModBlocks.BIOMASS_BURNER.get()) {
            if (t % 12 == 0) smoke(level, pos, state, 25.5, 33, 24);
            if (t % STROKE == 0) sound(level, pos, ModSounds.FURNACE, 1);
        } else if (block == ModBlocks.COAL_GENERATOR.get()) {
            if (t % 6 == 0) smoke(level, pos, state, -10, 33, 22);
            if (t % STROKE == 0) sound(level, pos, ModSounds.FURNACE, 0.6f);
            if (t == HIT) sound(level, pos, ModSounds.HUM, 0.7f);
        } else if (block == ModBlocks.FUEL_GENERATOR.get()) {
            if (t % 8 == 0) smoke(level, pos, state, t % 16 == 0 ? -10 : 26, 33, 23);
            if (t % 8 == 0) sound(level, pos, ModSounds.ENGINE, 0.6f);
        } else if (block == ModBlocks.NUCLEAR_POWER_PLANT.get()) {
            if (t % 2 == 0) particle(level, pos, state, ParticleTypes.CLOUD, -11 + random.nextInt(9), 33, 18 + random.nextInt(9), 0.06);
            if (t % STROKE == 0) sound(level, pos, ModSounds.HUM, 0.5f);
        } else if (block == ModBlocks.STEAM_TURBINE.get()) {
            if (t % 5 == 0) particle(level, pos, state, ParticleTypes.CLOUD, -11 + 4 * random.nextDouble(), 17, 20 + 4 * random.nextDouble(), 0.05);
            if (t % 16 == 0) sound(level, pos, ModSounds.HUM, 1.6f);
        } else if (block instanceof MinerBlock) {
            if (t % 3 == 0) particle(level, pos, state, new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(pos.below())),
                    5 + 6 * random.nextDouble(), 1, 8 + 5 * random.nextDouble(), 0.1);
            if (t % 20 == 0) sound(level, pos, ModSounds.DRILL, 0.6f);
        } else if (block == ModBlocks.OIL_EXTRACTOR.get()) {
            if (stroke == 0) sound(level, pos, ModSounds.PUMP, 0.7f);
        } else if (block == ModBlocks.FLUID_EXTRACTOR.get() || block == ModBlocks.FLUID_EXTRACTOR_MK2.get()) {
            if (t % 4 == 0) particle(level, pos, state, ParticleTypes.SPLASH, random.nextBoolean() ? -2 : 18, 1, 16 * random.nextDouble(), 0);
            if (stroke == 0) sound(level, pos, ModSounds.PUMP, 1);
            if (t == HIT) sound(level, pos, ModSounds.BUBBLES, 1);
        } else if (block instanceof FactoryBeaconBlock || block == ModBlocks.CREEPER_REPELLER.get()) {
            if (t == 0) sound(level, pos, ModSounds.HUM, 1.8f);
        } else if (block instanceof XeniumMachineBlock || block == ModBlocks.POWER_AUGMENTER.get()) {
            if (t % 4 == 0) particle(level, pos, state, ParticleTypes.GLOW, 1 + 14 * random.nextDouble(), 15 + 8 * random.nextDouble(), 1 + 14 * random.nextDouble(), 0.5);
            if (t == 0) sound(level, pos, ModSounds.HUM, 1.5f);
        } else if (block == ModBlocks.MARKET.get()) {
            if (t == 0) sound(level, pos, ModSounds.ARM, 0.8f);
        } else if (block == ModBlocks.PACKAGER.get()) {
            if (t % 20 == 0) sound(level, pos, ModSounds.PUMP, 1.6f);
        }
    }

    private static boolean playerNear(Level level, BlockPos pos, int range) {
        return level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, range);
    }

    private static void smoke(Level level, BlockPos pos, BlockState state, double x, double y, double z) {
        particle(level, pos, state, ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 0.06);
    }

    private static void particle(Level level, BlockPos pos, BlockState state, ParticleOptions kind, double x, double y, double z, double up) {
        if (!playerNear(level, pos, SEEING)) return;
        if (state.getValueOrElse(AbstractMultiblockControllerBlock.MIRRORED, false)) x = 16 - x;
        Vec3 at = turn(state.getValueOrElse(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), x, y, z).add(Vec3.atLowerCornerOf(pos));
        level.addParticle(kind, at.x, at.y, at.z, 0, up, 0);
    }

    private static Vec3 turn(Direction facing, double x, double y, double z) {
        double dx = x / 16 - 0.5, dz = z / 16 - 0.5;
        return switch (facing) {
            case EAST -> new Vec3(0.5 - dz, y / 16, 0.5 + dx);
            case SOUTH -> new Vec3(0.5 - dx, y / 16, 0.5 - dz);
            case WEST -> new Vec3(0.5 + dz, y / 16, 0.5 - dx);
            default -> new Vec3(x / 16, y / 16, z / 16);
        };
    }

    private static void sound(Level level, BlockPos pos, Supplier<SoundEvent> sound, float pitch) {
        float volume = Config.MACHINE_VOLUME.get().floatValue();
        if (volume == 0 || !playerNear(level, pos, HEARING)) return;
        long now = level.getGameTime();
        if (now - windowStart >= SOUND_WINDOW || now < windowStart) {
            windowStart = now;
            sounds = 0;
        }
        if (sounds++ >= MAX_SOUNDS) return;
        level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound.get(), SoundSource.BLOCKS, volume, pitch, false);
    }

    private RunningEffects() {}
}
