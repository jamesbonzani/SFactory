package com.kingcast25.sfactory.client.renderer;

import static com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity.*;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity;
import com.kingcast25.sfactory.init.ModSounds;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Smoke, fire and noise of a flight. {@link LaunchPadRenderer} draws the rocket and shakes the camera. */
public final class LaunchEffects {

    /** How hard the engines shake the ground at the pad, from 0 to 1, by the clock of {@link #shakes}. */
    private static float shake;
    private static long shakenAt;
    private static Vec3 shakenFrom = Vec3.ZERO;

    public static void tick(Level level, LaunchPadBlockEntity pad) {
        int t = (int) pad.flight(0);
        if (t < 0 || t >= STANDS) return;
        RandomSource random = level.getRandom();
        Vec3 ground = Vec3.atBottomCenterOf(pad.getBlockPos().above());
        if (t < LIFTOFF && t % 20 < 1) sound(level, ground, ModSounds.SIREN, 3, 1);
        double height = height(t);
        boolean burns = burn(t) > 0;
        if (Double.isNaN(height) || !burns) return;
        Vec3 engine = ground.add(0, height, 0);
        if (t % 3 == 0) sound(level, engine, ModSounds.ROCKET, 8, 0.6f + 0.2f * random.nextFloat());

        float near = burn(t) * (float) Mth.clamp(1 - height / 60, 0, 1);
        if (level.getGameTime() != shakenAt || near > shake) {
            shake = near;
            shakenAt = level.getGameTime();
            shakenFrom = ground;
        }
        // rolls over the ground while the engines are close to it
        for (int i = Mth.ceil(24 * near); i > 0; i--) {
            float angle = random.nextFloat() * Mth.TWO_PI, speed = 0.15f + 0.45f * random.nextFloat();
            double x = Mth.cos(angle), z = Mth.sin(angle);
            puff(i % 2 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.CLOUD, ground.add(1.5 * x, 0.3 + 0.5 * random.nextFloat(), 1.5 * z), speed * x, 0.02, speed * z, 1.5f + 1.5f * random.nextFloat());
            if (i % 3 == 0) puff(ParticleTypes.FLAME, ground.add(x, 0.2, z), 0.3 * x, 0.02, 0.3 * z, 2);
        }
        // the trail, without gaps however fast it is
        if (t > LIFTOFF || t > IN_SIGHT) {
            double before = height(t - 1), length = Double.isNaN(before) ? 0 : Math.abs(height - before);
            for (double along = 0; along < Math.min(length, 9); along += 0.6) {
                Vec3 at = engine.add(random.nextGaussian() * 0.4, height > before ? -3 - along : 12 + along, random.nextGaussian() * 0.4);
                puff(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, at, random.nextGaussian() * 0.02, 0, random.nextGaussian() * 0.02, 2.5f + 1.5f * random.nextFloat());
            }
            for (int i = 0; i < 4; i++) puff(ParticleTypes.FLAME, engine.add(random.nextGaussian() * 0.4, -2, random.nextGaussian() * 0.4), random.nextGaussian() * 0.05, -0.5, random.nextGaussian() * 0.05, 2);
        }
        if (t == BOOSTERS_DROP) {
            sound(level, engine, ModSounds.ROCKET, 8, 1.6f);
            for (int i = 0; i < 30; i++) puff(ParticleTypes.CLOUD, engine.add(0, 5, 0), random.nextGaussian() * 0.3, random.nextGaussian() * 0.3, random.nextGaussian() * 0.3, 4);
        }
    }

    /** How strongly the engines burn at this time of a flight, from 0 to 1. */
    public static float burn(double t) {
        if (t < IGNITION || t >= STANDS || t > GONE && t < STANDS - 150) return 0;
        return t < LIFTOFF ? (float) (t - IGNITION) / (LIFTOFF - IGNITION) : t < GONE ? 1 : 0.6f;
    }

    /** How much a player at this place is shaken now. */
    public static float shakeAt(Level level, Vec3 place) {
        return level.getGameTime() - shakenAt > 1 ? 0 : shake * (float) Mth.clamp(1 - place.distanceTo(shakenFrom) / 56, 0, 1);
    }

    /** Always shown, also from far away, and larger than the game's own. */
    private static void puff(ParticleOptions kind, Vec3 at, double x, double y, double z, float size) {
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(kind, at.x, at.y, at.z, x, y, z);
        if (particle != null) particle.scale(size);
    }

    private static void sound(Level level, Vec3 at, Supplier<SoundEvent> sound, float volume, float pitch) {
        level.playLocalSound(at.x, at.y, at.z, sound.get(), SoundSource.BLOCKS, volume * Config.MACHINE_VOLUME.get().floatValue(), pitch, false);
    }

    private LaunchEffects() {}
}
