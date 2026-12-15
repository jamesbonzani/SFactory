package com.kingcast25.sfactory.entity;

import com.kingcast25.sfactory.init.ModEntities;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;

/** Sticks where it lands and waits for its thrower's Detonator. Then it breaks the blocks around it, and every one of them drops. */
public class BlastCharge extends ThrowableItemProjectile {

    public static final float RADIUS = 2.5f;
    /** It breaks what this could dig, and drops what this would get. */
    private static final ItemStack TOOL = new ItemStack(Items.IRON_PICKAXE);

    /** The block it sticks to, or null while it flies or falls. */
    private BlockPos stuck;

    public BlastCharge(EntityType<? extends BlastCharge> type, Level level) { super(type, level); }

    public BlastCharge(Level level, LivingEntity owner, ItemStack stack) { super(ModEntities.BLAST_CHARGE.get(), owner, level, stack); }

    @Override
    protected Item getDefaultItem() { return ModItems.BLAST_CHARGE.get(); }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        stuck = hit.getBlockPos();
        setPos(hit.getLocation());
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
    }

    @Override
    public void tick() {
        if (stuck != null && !level().isClientSide() && level().getBlockState(stuck).isAir()) { // what it stuck to is gone
            stuck = null;
            setNoGravity(false);
        }
        if (stuck == null) super.tick();
        else setDeltaMovement(Vec3.ZERO); // the tick it landed in slowed it down after it stopped
    }

    /** Breaks the blocks within {@link #RADIUS} as its thrower would, and hurts what is around. */
    public void explode(ServerPlayer owner) {
        ServerLevel level = (ServerLevel) level();
        discard();
        level.explode(this, getX(), getY(), getZ(), RADIUS, Level.ExplosionInteraction.NONE); // first, or it would destroy the drops
        BlockPos center = BlockPos.containing(position());
        int r = (int) Math.ceil(RADIUS);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            if (pos.distToCenterSqr(position()) > RADIUS * RADIUS) continue;
            BlockState state = level.getBlockState(pos);
            // nothing that holds something, such as a machine or a chest; nothing an iron pickaxe can't take, such as obsidian or bedrock
            if (state.isAir() || state.hasBlockEntity() || state.getDestroySpeed(level, pos) < 0 || !state.getFluidState().isEmpty() && state.canBeReplaced()
                    || state.requiresCorrectToolForDrops() && !TOOL.isCorrectToolForDrops(state)
                    || CommonHooks.fireBlockBreak(level, owner.gameMode.getGameModeForPlayer(), owner, pos, state).isCanceled()) continue;
            Block.dropResources(state, level, pos, null, owner, TOOL);
            level.setBlock(pos, state.getFluidState().createLegacyBlock(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (stuck != null) output.putLong("stuck", stuck.asLong());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        stuck = input.getLong("stuck").map(BlockPos::of).orElse(null);
    }
}
