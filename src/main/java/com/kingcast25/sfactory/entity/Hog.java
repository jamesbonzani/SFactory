package com.kingcast25.sfactory.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;

/** Guards crash sites: a tougher Hoglin that charges and throws, and never turns into a Zoglin outside the Nether. */
public class Hog extends Hoglin {

    public Hog(EntityType<? extends Hog> type, Level level) {
        super(type, level);
        setImmuneToZombification(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Hoglin.createAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ATTACK_DAMAGE, 7);
    }

    /** At night in a crash site, which is the only place its spawns are listed. */
    public static boolean canSpawn(EntityType<Hog> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }
}
