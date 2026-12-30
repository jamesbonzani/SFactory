package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.CatcherBlock;
import com.kingcast25.sfactory.block.LauncherBlock;
import com.kingcast25.sfactory.entity.LaunchRide;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.world.Catchers;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.jetbrains.annotations.Nullable;

/** Keeps the power for one throw of full length, and where it aims. */
public class LauncherBlockEntity extends BlockEntity {

    /** The least it throws, as a part of its range. */
    public static final double LEAST = 0.1;
    /** How far a Catcher may be from where the player aimed, and how far beside the line of a Mk.1. */
    private static final int CLOSE = 8, BESIDE = 1;
    /** Ticks a player has to stand on it, and ticks an empty one needs until it is full. */
    private static final int COUNTDOWN = 20, FILL = 100;

    public final Buffer energyCap = new Buffer();

    /** Where it aims, from the block itself. A Mk.1 only uses how far that is. */
    private int aimX, aimZ;
    /** Where a throw would end, and whether a Catcher is there. The client knows them too, for the preview. */
    private @Nullable Vec3 target;
    private boolean caught;
    /** Whether it only throws to a Catcher. */
    private boolean needsCatcher = true;
    private int stood;

    public class Buffer extends SimpleEnergyHandler {
        Buffer() { super(1, 1, 0); }

        private void fit(LauncherBlock block) {
            capacity = Config.powerUse(block.range * block.powerPerBlock);
            maxInsert = Math.max(1, capacity / FILL);
        }

        @Override
        protected void onEnergyChanged(int before) { setChanged(); }
    }

    public LauncherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAUNCHER.get(), pos, state);
        aim(0, 0);
        energyCap.fit(block());
    }

    /** Whoever puts a Mk.2 on it keeps the block entity. */
    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        energyCap.fit(block());
        aim(aimX, aimZ);
    }

    public LauncherBlock block() { return (LauncherBlock) getBlockState().getBlock(); }

    private Vec3 top() { return Vec3.atBottomCenterOf(worldPosition).add(0, LauncherBlock.HEIGHT / 16.0, 0); }

    /** Aims at a place this far away, as near to it as the launcher can. */
    public void aim(int x, int z) {
        LauncherBlock block = block();
        Direction front = getBlockState().getValue(LauncherBlock.FACING);
        double wanted = Math.hypot(x, z), distance = wanted == 0 ? block.range / 2.0 : Math.clamp(wanted, block.range * LEAST, block.range);
        boolean straight = !block.free || wanted == 0;
        aimX = (int) Math.round(distance * (straight ? front.getStepX() : x / wanted));
        aimZ = (int) Math.round(distance * (straight ? front.getStepZ() : z / wanted));
        if (level instanceof ServerLevel server) look(server);
    }

    public BlockPos aimed() { return worldPosition.offset(aimX, 0, aimZ); }

    public int distance() { return (int) Math.round(Math.hypot(aimX, aimZ)); }

    public int cost() { return Config.powerUse(distance() * block().powerPerBlock); }

    public boolean needsCatcher() { return needsCatcher; }

    public void setNeedsCatcher(boolean needed) {
        needsCatcher = needed;
        setChanged();
        if (level instanceof ServerLevel) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public boolean caught() { return caught; }

    /** Where a throw starts and ends. */
    public Vec3 from() { return top(); }

    public Vec3 target() { return target != null ? target : top().add(aimX, 0, aimZ); }

    /** Finds the Catcher it aims at, or the ground there. */
    private void look(ServerLevel level) {
        BlockPos aimed = aimed();
        Direction front = getBlockState().getValue(LauncherBlock.FACING);
        BlockPos catcher = Catchers.best(level, pos -> {
            BlockPos off = pos.subtract(aimed);
            int along = Math.abs(front.getAxis() == Direction.Axis.X ? off.getX() : off.getZ()), beside = Math.abs(front.getAxis() == Direction.Axis.X ? off.getZ() : off.getX());
            return along <= CLOSE && beside <= (block().free ? CLOSE : BESIDE);
        }, pos -> pos.distToCenterSqr(aimed.getX() + 0.5, pos.getY(), aimed.getZ() + 0.5));
        Vec3 found = catcher != null ? Vec3.atBottomCenterOf(catcher).add(0, CatcherBlock.HEIGHT / 16.0, 0)
                : level.isLoaded(aimed) ? Vec3.atBottomCenterOf(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, aimed)) : top().add(aimX, 0, aimZ);
        if (found.equals(target) && caught == (catcher != null)) return;
        target = found;
        caught = catcher != null;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** What stops it, or null. */
    public @Nullable String problem() {
        if (!caught && needsCatcher) return "Needs a Catcher " + distance() + " blocks away" + (block().free ? "" : ", straight ahead");
        return getBlockState().getValue(Running.LIT) ? null : "Needs power";
    }

    private boolean ready() { return (caught || !needsCatcher) && energyCap.getAmountAsInt() >= cost(); }

    /** Returns false if it can't. */
    public boolean launch(LivingEntity rider) {
        look((ServerLevel) level);
        if (!ready()) return false;
        energyCap.set(energyCap.getAmountAsInt() - cost());
        level.playSound(null, worldPosition, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 1.5f, 0.8f);
        ((ServerLevel) level).sendParticles(ParticleTypes.CLOUD, top().x, top().y, top().z, 30, 0.4, 0.1, 0.4, 0.15);
        LaunchRide.start(rider, top(), target(), caught);
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LauncherBlockEntity be) {
        Transfer.pullEnergy(level, pos, be.energyCap);
        if (level.getGameTime() % 20 == 0 || be.target == null) be.look((ServerLevel) level);
        if (state.getValue(Running.LIT) != be.ready()) level.setBlockAndUpdate(pos, state.setValue(Running.LIT, be.ready()));

        List<Player> on = level.getEntitiesOfClass(Player.class, new AABB(pos).setMinY(pos.getY() + 0.4).setMaxY(pos.getY() + 0.7).deflate(0.1, 0, 0.1),
                player -> !player.isPassenger() && !player.isSpectator() && !player.isShiftKeyDown());
        if (on.isEmpty()) {
            be.stood = 0;
            return;
        }
        if (++be.stood % COUNTDOWN == 5) level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.6f, 1.4f);
        if (be.stood % COUNTDOWN == 0 && !be.launch(on.getFirst())) on.getFirst().sendOverlayMessage(Component.literal(String.valueOf(be.problem())));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        output.putInt("aim_x", aimX);
        output.putInt("aim_z", aimZ);
        output.putBoolean("caught", caught);
        output.putBoolean("needs_catcher", needsCatcher);
        if (target != null) output.store("target", Vec3.CODEC, target);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        aimX = input.getIntOr("aim_x", aimX);
        aimZ = input.getIntOr("aim_z", aimZ);
        caught = input.getBooleanOr("caught", false);
        needsCatcher = input.getBooleanOr("needs_catcher", needsCatcher);
        target = input.read("target", Vec3.CODEC).orElse(null);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveCustomOnly(registries); }
}
