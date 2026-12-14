package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.HypertubeGateBlock;
import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.world.Links;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Keeps the power for a few trips. It is in the lower half of the gate. */
public class HypertubeGateBlockEntity extends BlockEntity implements LinkEnd {

    public static final int FE_PER_TRIP = 10_000;
    private static final float LAUNCH_SPEED = 1.2f;

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);

    public HypertubeGateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HYPERTUBE_GATE.get(), pos, state);
        energyCap.fit(FE_PER_TRIP);
    }

    private int cost() { return Math.min(energyCap.getCapacityAsInt(), Config.powerUse(FE_PER_TRIP)); }

    @Override
    public void tick() { Transfer.pullEnergy(level, worldPosition, energyCap); }

    @Override
    public @Nullable String problem() { return energyCap.getAmountAsInt() < cost() ? "needs power" : null; }

    /** Shoots the player out of the front of the other gate. Its chunk doesn't have to be loaded for that. */
    public void send(ServerPlayer player) {
        ServerLevel here = (ServerLevel) level;
        GlobalPos at = Links.partner(here, worldPosition);
        ServerLevel there = at == null ? null : here.getServer().getLevel(at.dimension());
        BlockState other = there == null ? null : there.getBlockState(at.pos());
        String problem = other == null || !(other.getBlock() instanceof HypertubeGateBlock) ? "This gate leads nowhere, place a second one" : problem();
        if (problem != null) {
            player.sendOverlayMessage(Component.literal(problem.equals("needs power") ? "The gate needs power" : problem));
            return;
        }
        energyCap.set(energyCap.getAmountAsInt() - cost());
        Direction front = other.getValue(LinkBlock.FACING);
        Vec3 speed = new Vec3(front.getStepX() * LAUNCH_SPEED, 0.35, front.getStepZ() * LAUNCH_SPEED);
        here.playSound(null, worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 1.4f);
        player.resetFallDistance();
        player.teleport(new TeleportTransition(there, Vec3.atBottomCenterOf(at.pos()), speed, front.toYRot(), 0, TeleportTransition.DO_NOTHING));
        player.setPortalCooldown(HypertubeGateBlock.COOLDOWN);
        there.playSound(null, at.pos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 1.4f);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) Links.remove(server, pos);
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
