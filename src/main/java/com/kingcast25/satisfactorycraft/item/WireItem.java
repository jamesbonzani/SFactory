package com.kingcast25.satisfactorycraft.item;

import com.kingcast25.satisfactorycraft.block.MachineFrameBlock;
import com.kingcast25.satisfactorycraft.block.PowerPoleBlock;
import com.kingcast25.satisfactorycraft.block.entity.IMultiblockController;
import com.kingcast25.satisfactorycraft.block.entity.MachineFrameBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.PowerPoleBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;

public class WireItem extends Item {

    private static final String TAG_HAS_PENDING  = "hasPending";
    private static final String TAG_PENDING_X    = "pendingX";
    private static final String TAG_PENDING_Y    = "pendingY";
    private static final String TAG_PENDING_Z    = "pendingZ";
    private static final String TAG_PENDING_POLE = "pendingIsPole";

    public WireItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos clickedPos = ctx.getClickedPos();
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;

        // ── Client-side early return ───────────────────────────────────────────────
        // The machine's `formed` flag is not synced to the client, so we can't do
        // full validation there. Return SUCCESS for any relevant block type so that
        // Block.useWithoutItem (menu-opening) is never triggered. All real logic runs
        // server-side and the resulting item-stack changes are synced back to the client.
        if (level.isClientSide()) {
            BlockState cs = level.getBlockState(clickedPos);
            if (cs.getBlock() instanceof PowerPoleBlock) return InteractionResult.SUCCESS;
            BlockEntity cbe = level.getBlockEntity(clickedPos);
            if (cbe instanceof PowerPoleBlockEntity
                    || cbe instanceof MachineFrameBlockEntity
                    || cbe instanceof AbstractMultiblockControllerBE) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        // ── Resolve the clicked block to either a pole or a machine controller pos ──

        // If a MIDDLE or TOP pole part was clicked, redirect to the BOTTOM block which holds the BE.
        BlockState clickedState = level.getBlockState(clickedPos);
        if (clickedState.getBlock() instanceof PowerPoleBlock) {
            clickedPos = PowerPoleBlock.bottomPosOf(clickedPos, clickedState.getValue(PowerPoleBlock.PART));
        }

        BlockEntity be = level.getBlockEntity(clickedPos);
        PowerPoleBlockEntity clickedPole = null;
        BlockPos resolvedPos = null;

        if (be instanceof PowerPoleBlockEntity ppe) {
            clickedPole = ppe;
            resolvedPos = clickedPos;
        } else if (be instanceof MachineFrameBlockEntity frame
                && !frame.controllerPos.equals(BlockPos.ZERO)) {
            // Any frame block: auto-locate the POWER_IN port on this machine.
            BlockEntity ctrlBE = level.getBlockEntity(frame.controllerPos);
            if (ctrlBE instanceof AbstractMultiblockControllerBE ctrl && ctrl.formed) {
                resolvedPos = findPowerInPort(level, ctrl);
            }
            if (resolvedPos == null) {
                if (!level.isClientSide())
                    player.displayClientMessage(Component.literal("Wire: machine has no power input port"), true);
                return InteractionResult.FAIL;
            }
        } else if (be instanceof AbstractMultiblockControllerBE ctrl && ctrl.formed) {
            // Controller block clicked: auto-locate the POWER_IN port.
            resolvedPos = findPowerInPort(level, ctrl);
            if (resolvedPos == null) {
                if (!level.isClientSide())
                    player.displayClientMessage(Component.literal("Wire: machine has no power input port"), true);
                return InteractionResult.FAIL;
            }
        } else {
            return InteractionResult.PASS;
        }

        boolean clickedIsPole = (clickedPole != null);
        ItemStack stack = ctx.getItemInHand();

        // ── Sneak + right-click: disconnect ──────────────────────────────────────
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                if (clickedIsPole) {
                    for (BlockPos connPos : new ArrayList<>(clickedPole.connections)) {
                        BlockEntity connBE = level.getBlockEntity(connPos);
                        if (connBE instanceof PowerPoleBlockEntity connPole) {
                            connPole.removeConnection(clickedPos);
                        }
                    }
                    clickedPole.clearConnections();
                    player.displayClientMessage(Component.literal("Wire: disconnected all"), true);
                } else {
                    player.displayClientMessage(
                            Component.literal("Wire: sneak-click the Power Pole to disconnect"), true);
                }
                clearPending(stack);
            }
            return InteractionResult.SUCCESS;
        }

        // ── First or second click ─────────────────────────────────────────────────
        PendingState pending = getPending(stack);

        if (pending == null) {
            // First click — record this endpoint
            if (!level.isClientSide()) {
                setPending(stack, resolvedPos, clickedIsPole);
                String kind = clickedIsPole ? "pole" : "machine";
                player.displayClientMessage(
                        Component.literal("Wire: first end set (" + kind + ") at "
                                + resolvedPos.toShortString()), true);
            }
            return InteractionResult.SUCCESS;
        }

        // Second click — attempt to connect
        if (pending.pos().equals(resolvedPos)) {
            if (!level.isClientSide()) {
                clearPending(stack);
                player.displayClientMessage(Component.literal("Wire: cancelled"), true);
            }
            return InteractionResult.SUCCESS;
        }

        if (pending.pos().distSqr(resolvedPos) > PowerPoleBlockEntity.MAX_RANGE_SQ) {
            if (!level.isClientSide()) {
                clearPending(stack);
                player.displayClientMessage(
                        Component.literal("Wire: too far apart (max 8 blocks)"), true);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            // At least one end must be a pole
            if (!pending.isPole() && !clickedIsPole) {
                clearPending(stack);
                player.displayClientMessage(
                        Component.literal("Wire: at least one end must be a Power Pole"), true);
                return InteractionResult.FAIL;
            }

            if (pending.isPole() && clickedIsPole) {
                // Pole ↔ pole (bidirectional)
                BlockEntity pendingBE = level.getBlockEntity(pending.pos());
                if (!(pendingBE instanceof PowerPoleBlockEntity pendingPole)) {
                    clearPending(stack);
                    player.displayClientMessage(
                            Component.literal("Wire: first pole no longer valid, reset"), true);
                    return InteractionResult.FAIL;
                }
                boolean ok = pendingPole.addConnection(resolvedPos)
                           & clickedPole.addConnection(pending.pos());
                clearPending(stack);
                player.displayClientMessage(ok
                        ? Component.literal("Wire: poles connected!")
                        : Component.literal("Wire: already connected or max connections reached"), true);

            } else {
                // Pole → machine (one-directional; only the pole stores the machine pos)
                BlockPos polePos    = pending.isPole() ? pending.pos() : resolvedPos;
                BlockPos machinePos = pending.isPole() ? resolvedPos   : pending.pos();

                BlockEntity poleBE = level.getBlockEntity(polePos);
                if (!(poleBE instanceof PowerPoleBlockEntity pole)) {
                    clearPending(stack);
                    player.displayClientMessage(
                            Component.literal("Wire: pole no longer valid, reset"), true);
                    return InteractionResult.FAIL;
                }
                boolean ok = pole.addConnection(machinePos);
                clearPending(stack);
                player.displayClientMessage(ok
                        ? Component.literal("Wire: pole wired to machine!")
                        : Component.literal("Wire: already connected or max connections reached"), true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Searches a formed machine's frame positions for the POWER_IN port. */
    @org.jetbrains.annotations.Nullable
    private static BlockPos findPowerInPort(Level level, AbstractMultiblockControllerBE ctrl) {
        for (BlockPos pos : ctrl.structurePositions) {
            BlockState s = level.getBlockState(pos);
            if (s.getBlock() instanceof MachineFrameBlock
                    && s.getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.POWER_IN) {
                return pos;
            }
        }
        return null;
    }

    // ── Pending state helpers ─────────────────────────────────────────────────

    private record PendingState(BlockPos pos, boolean isPole) {}

    private static PendingState getPending(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        CompoundTag tag = data.copyTag();
        if (!tag.getBooleanOr(TAG_HAS_PENDING, false)) return null;
        int x = tag.getIntOr(TAG_PENDING_X, Integer.MIN_VALUE);
        int y = tag.getIntOr(TAG_PENDING_Y, Integer.MIN_VALUE);
        int z = tag.getIntOr(TAG_PENDING_Z, Integer.MIN_VALUE);
        if (x == Integer.MIN_VALUE) return null;
        boolean isPole = tag.getBooleanOr(TAG_PENDING_POLE, false);
        return new PendingState(new BlockPos(x, y, z), isPole);
    }

    private static void setPending(ItemStack stack, BlockPos pos, boolean isPole) {
        CustomData existing = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = existing.copyTag();
        tag.putBoolean(TAG_HAS_PENDING, true);
        tag.putInt(TAG_PENDING_X, pos.getX());
        tag.putInt(TAG_PENDING_Y, pos.getY());
        tag.putInt(TAG_PENDING_Z, pos.getZ());
        tag.putBoolean(TAG_PENDING_POLE, isPole);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    private static void clearPending(ItemStack stack) {
        CustomData existing = stack.get(DataComponents.CUSTOM_DATA);
        if (existing == null) return;
        CompoundTag tag = existing.copyTag();
        tag.remove(TAG_HAS_PENDING);
        tag.remove(TAG_PENDING_X);
        tag.remove(TAG_PENDING_Y);
        tag.remove(TAG_PENDING_Z);
        tag.remove(TAG_PENDING_POLE);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
