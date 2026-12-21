package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Items ride in pairs: two on one tray have the same progress. The trays are twice as far apart as items on a belt of the same Mk. */
public class LiftBlockEntity extends BeltBlockEntity {

    public LiftBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONVEYOR_LIFT.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LiftBlockEntity lift) {
        if (lift.items.isEmpty()) return;
        lift.advance();
        if (level.isClientSide()) return;
        boolean moved = false;
        while (lift.handOff(lift::push, 0)) moved = true; // both items of a tray at once; a belt takes the second as soon as it can
        if (moved) lift.sync();
    }

    @Override
    public ConveyorBlock.Tier tier() { return ConveyorBlock.Tier.values()[getBlockState().getValue(LiftBlock.SPEED) - 1]; }

    /** Whether item {@code i} lies on the same tray as the one before it. */
    public boolean sharesTray(int i) {
        return i > 0 && i < items.size() && items.get(i).progress == items.get(i - 1).progress;
    }

    private float traySpacing() { return 2 * tier().spacing(); }

    @Override
    protected float gap(int i) {
        if (items.get(i).progress == items.get(i - 1).prevProgress) return 0;
        // one item of the first tray has left: close up while the other follows, or every tray would lose time here
        return i == 1 && items.getFirst().progress >= 1 - ROUNDING ? tier().spacing() : traySpacing();
    }

    private boolean roomForTray() { return items.isEmpty() || items.getLast().progress >= traySpacing() - ROUNDING; }

    @Override
    public boolean canAcceptItem() {
        return items.size() < tier().itemsPerBlock && (roomForTray() || !sharesTray(items.size() - 1));
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (stack.isEmpty() || !canAcceptItem()) return;
        items.add(new BeltItem(stack, roomForTray() ? 0 : items.getLast().progress));
        sync();
    }

    private boolean push() {
        BlockState state = getBlockState();
        if (LiftBlock.isExit(state)) {
            Direction facing = state.getValue(LiftBlock.FACING);
            return Transfer.pushItem(level, worldPosition.relative(facing), facing, items.getFirst().stack);
        }
        BeltBlockEntity next = next();
        if (next == null || !next.canAcceptItem()) return false;
        next.setItem(next.items.size(), items.getFirst().stack);
        return true;
    }

    @Override
    protected @Nullable BeltBlockEntity next() {
        BlockState state = getBlockState();
        if (!LiftBlock.isExit(state)) return beltAt(state.getValue(LiftBlock.UP) ? worldPosition.above() : worldPosition.below());
        Direction facing = state.getValue(LiftBlock.FACING);
        BeltBlockEntity belt = beltAt(worldPosition.relative(facing));
        return belt != null && belt.getInputFace() == facing.getOpposite() ? belt : null;
    }

    @Override
    public @Nullable Direction getInputFace() {
        BlockState state = getBlockState();
        return LiftBlock.isEntry(state) ? state.getValue(LiftBlock.IN) : null;
    }
}
