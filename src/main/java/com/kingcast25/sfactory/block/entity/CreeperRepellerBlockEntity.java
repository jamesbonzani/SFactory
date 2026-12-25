package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.world.Overview;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import org.jetbrains.annotations.Nullable;

/** While it has power, the mobs of a tag don't spawn near it, attack nobody there, walk away, and their explosions break no blocks. */
public class CreeperRepellerBlockEntity extends BlockEntity implements Monitored {

    /** Only creepers, unless a data pack adds more. */
    public static final TagKey<EntityType<?>> REPELLED = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(SFactory.MODID, "repelled"));
    /** In blocks, in every direction. */
    public static final int RANGE = 32;
    public static final int POWER = 20;
    /** Ticks between two looks at who is near. */
    private static final int PAUSE = 20;

    private static final Set<CreeperRepellerBlockEntity> WORKING = Collections.newSetFromMap(new WeakHashMap<>());

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);
    private final Running running = new Running();

    public CreeperRepellerBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.CREEPER_REPELLER.get(), pos, state); }

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return Config.powerUse(POWER); }

    @Override
    public List<Overview.Flow> flows() { return List.of(); }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CreeperRepellerBlockEntity be) {
        int power = Config.powerUse(POWER);
        be.energyCap.fit(power);
        Transfer.pullEnergy(level, pos, be.energyCap);
        boolean powered = be.energyCap.getAmountAsInt() >= power;
        if (powered) be.energyCap.set(be.energyCap.getAmountAsInt() - power);
        be.running.tick(level, pos, state, powered ? null : Running.Stop.NO_POWER);
        if (!level.getBlockState(pos).getValue(Running.LIT)) {
            WORKING.remove(be);
            return;
        }
        WORKING.add(be);
        if (level.getGameTime() % PAUSE != 0) return;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(RANGE), mob -> mob.is(REPELLED))) {
            mob.setTarget(null);
            Vec3 away = mob instanceof PathfinderMob walker ? LandRandomPos.getPosAway(walker, 16, 4, Vec3.atCenterOf(pos)) : null;
            if (away != null) mob.getNavigation().moveTo(away.x, away.y, away.z, 1.2);
        }
    }

    private static boolean covers(Level level, BlockPos at) {
        return WORKING.stream().anyMatch(be -> be.level == level && be.worldPosition.distChessboard(at) <= RANGE);
    }

    private static boolean repels(@Nullable Entity entity) { return entity != null && entity.is(REPELLED); }

    public static void onSpawn(MobSpawnEvent.PositionCheck event) {
        // while a chunk is made this runs on other threads, and nothing is built there yet
        if (event.getLevel() instanceof ServerLevel level && repels(event.getEntity()) && covers(level, BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    public static void onTarget(LivingChangeTargetEvent event) {
        Entity mob = event.getEntity();
        if (event.getNewAboutToBeSetTarget() != null && mob.level() instanceof ServerLevel level && repels(mob) && covers(level, mob.blockPosition())) event.setCanceled(true);
    }

    public static void onExplosion(ExplosionEvent.Detonate event) {
        // whoever explodes, or shot what explodes
        if (repels(event.getExplosion().getDirectSourceEntity()) || repels(event.getExplosion().getIndirectSourceEntity())) {
            event.getAffectedBlocks().removeIf(pos -> covers(event.getLevel(), pos));
        }
    }

    public Component describe() {
        if (!getBlockState().getValue(Running.LIT)) return Component.literal("Needs power to keep mobs away");
        return Component.literal("Keeps away within " + RANGE + " blocks: " + StreamSupport.stream(BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(REPELLED).spliterator(), false)
                .map(type -> type.value().getDescription().getString()).collect(Collectors.joining(", ")));
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level instanceof ServerLevel) WORKING.remove(this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
    }
}
