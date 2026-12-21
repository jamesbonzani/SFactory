package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.ConveyorShape;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;


public class ConveyorBlockEntity extends BeltBlockEntity {

    private static final int IMPORT_COOLDOWN = 0; // the belt only takes an item when the last one has moved far enough, which sets the rate

    private int importCooldown = 0;
    private boolean isChunkUnloading = false;

    public ConveyorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONVEYOR.get(), pos, state);
    }

    @Override
    public void onChunkUnloaded() {
        isChunkUnloading = true;
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (!isChunkUnloading && level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            // Skip if the block at this position is still a ConveyorBlock (shape change, not true removal)
            if (!level.getBlockState(worldPosition).is(state.getBlock())) {
                notifyDiagonalBelts(level, worldPosition, state);
            }
        }
    }

    private static void notifyDiagonalBelts(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(ConveyorBlock.FACING);
        BlockPos behindAbove = pos.relative(facing.getOpposite()).above();
        BlockPos behindBelow = pos.relative(facing.getOpposite()).below();
        BlockPos forwardBelow = pos.relative(facing).below();
        for (BlockPos diag : new BlockPos[]{behindAbove, behindBelow, forwardBelow}) {
            BlockState diagState = level.getBlockState(diag);
            if (diagState.getBlock() instanceof ConveyorBlock) {
                BlockState fitted = ConveyorBlock.fitted(level, diag, diagState);
                if (fitted != diagState) level.setBlockAndUpdate(diag, fitted);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Ticks
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        boolean importing = state.getValue(ConveyorBlock.IMPORTING);
        BeltMeterBlockEntity meter = be instanceof BeltMeterBlockEntity m ? m : null;
        if (meter != null) meter.count();

        // Fast path: nothing to do for empty non-importing belts.
        if (be.items.isEmpty() && !importing) return;

        if (state.getValue(ConveyorBlock.POWERED)) {
            be.stand();
            return;
        }

        be.advance();
        boolean changed = be.handOff(() -> pushFront(level, pos, state, be), PUSH_RETRY_TICKS);
        if (changed && meter != null) meter.passed();

        // Import mode: pull items from the container behind this belt.
        if (importing) {
            if (be.importCooldown > 0) {
                be.importCooldown--;
            } else if (be.canAcceptItem()) {
                if (pullFromBehind(level, pos, state, be)) {
                    be.importCooldown = IMPORT_COOLDOWN;
                    changed = true;
                }
            }
        }

        if (changed) be.sync();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        if (state.getValue(ConveyorBlock.POWERED)) be.stand();
        else if (!be.items.isEmpty()) be.advance();
    }

    /** Returns the block position that items are pushed OUT to, accounting for slopes. */
    private static BlockPos getOutputPos(BlockPos pos, BlockState state) {
        Direction facing = state.getValue(ConveyorBlock.FACING);
        ConveyorShape shape = state.getValue(ConveyorBlock.SHAPE);
        return switch (shape) {
            case ASCENDING -> pos.relative(facing).above();
            default        -> pos.relative(facing);
        };
    }

    @Override
    public ConveyorBlock.Tier tier() { return ((ConveyorBlock) getBlockState().getBlock()).tier(getBlockState()); }

    /** Matches {@link #pushFront}. */
    @Override
    protected @Nullable BeltBlockEntity next() {
        BlockState state = getBlockState();
        Direction facing = state.getValue(ConveyorBlock.FACING);
        if (beltAt(getOutputPos(worldPosition, state)) instanceof BeltBlockEntity next
                && next.getInputFace() == facing.getOpposite()) return next;
        if (state.getValue(ConveyorBlock.SHAPE) != ConveyorShape.ASCENDING
                && beltAt(worldPosition.relative(facing).below()) instanceof ConveyorBlockEntity next
                && next.getBlockState().getValue(ConveyorBlock.SHAPE) == ConveyorShape.DESCENDING
                && next.getBlockState().getValue(ConveyorBlock.FACING) == facing) return next;
        return null;
    }

    private static boolean pushFront(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        Direction facing = state.getValue(ConveyorBlock.FACING);

        // Primary output position (accounts for slope shapes).
        ItemStack stack = be.items.get(0).stack;
        if (Transfer.pushItem(level, getOutputPos(pos, state), facing, stack)) return true;

        // Unless going up, also try one block below the front so items can hand off
        // to a DESCENDING belt whose entry is one Y level lower.
        if (state.getValue(ConveyorBlock.SHAPE) != ConveyorShape.ASCENDING) {
            BlockPos belowFront = pos.relative(facing).below();
            BlockEntity belowFrontBE = level.isLoaded(belowFront) ? level.getBlockEntity(belowFront) : null;
            if (belowFrontBE instanceof ConveyorBlockEntity tc) {
                BlockState ts = tc.getBlockState();
                if (ts.getValue(ConveyorBlock.SHAPE) == ConveyorShape.DESCENDING
                        && ts.getValue(ConveyorBlock.FACING) == facing) {
                    return Transfer.pushItem(level, belowFront, facing, stack);
                }
            }
        }

        return false;
    }

    private static boolean pullFromBehind(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        Direction facing = state.getValue(ConveyorBlock.FACING);
        BlockPos behindPos = pos.relative(facing.getOpposite());
        if (!level.isLoaded(behindPos)) return false;
        BlockEntity behindBE = level.getBlockEntity(behindPos);
        if (behindBE == null || behindBE instanceof ConveyorBlockEntity) return false;

        // Direction from the container toward the belt is the belt's facing direction
        Direction pullFace = facing;

        if (behindBE instanceof WorldlyContainer worldly) {
            for (int slot : worldly.getSlotsForFace(pullFace)) {
                ItemStack stack = worldly.getItem(slot);
                if (stack.isEmpty()) continue;
                if (!worldly.canTakeItemThroughFace(slot, stack, pullFace)) continue;
                ItemStack taken = worldly.removeItem(slot, 1);
                if (!taken.isEmpty()) {
                    worldly.setChanged();
                    be.insertSorted(taken, 0.0f);
                    return true;
                }
            }
            return false;
        }

        if (behindBE instanceof Container container) {
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                if (stack.isEmpty()) continue;
                ItemStack taken = container.removeItem(slot, 1);
                if (!taken.isEmpty()) {
                    container.setChanged();
                    be.insertSorted(taken, 0.0f);
                    return true;
                }
            }
            return false;
        }

        return false;
    }

    // Inserts a new item in the correct sorted position (items kept highest→lowest progress)
    private void insertSorted(ItemStack stack, float progress) {
        int insertAt = items.size();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).progress < progress) {
                insertAt = i;
                break;
            }
        }
        items.add(insertAt, new BeltItem(stack.copy(), progress));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("importCooldown", importCooldown);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        importCooldown = input.getIntOr("importCooldown", 0);
    }

    /** The face through which items are inserted (depends on shape). */
    @Override
    public Direction getInputFace() {
        BlockState state = getBlockState();
        Direction facing = state.getValue(ConveyorBlock.FACING);
        ConveyorShape shape = state.getValue(ConveyorBlock.SHAPE);
        return switch (shape) {
            case CORNER_LEFT  -> facing.getCounterClockWise();
            case CORNER_RIGHT -> facing.getClockWise();
            default           -> facing.getOpposite();
        };
    }
}
