package com.kingcast25.sfactory.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Arrays;

/** Counts the items that leave it, in steps of 5 seconds, and shows the sum of the last 12. */
public class BeltMeterBlockEntity extends ConveyorBlockEntity implements DataPort.End {

    private static final int STEP = 100, STEPS = 12;

    private final int[] passed = new int[STEPS];
    private int perMinute;
    private final DataPort port = new DataPort(this);

    public BeltMeterBlockEntity(BlockPos pos, BlockState state) { super(pos, state); }

    public int perMinute() { return perMinute; }

    @Override
    public DataPort port() { return port; }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        port.removed();
    }

    void passed() { passed[(int) (level.getGameTime() / STEP % STEPS)]++; }

    /** Every server tick, also while it is empty. */
    void count() {
        long time = level.getGameTime();
        if (time % STEP != 0) return;
        int sum = Arrays.stream(passed).sum(); // the step about to start is the oldest, so this is exactly the last minute
        passed[(int) (time / STEP % STEPS)] = 0;
        if (sum == perMinute) return;
        perMinute = sum;
        sync();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("per_minute", perMinute);
        port.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        perMinute = input.getIntOr("per_minute", 0);
        port.load(input);
    }
}
