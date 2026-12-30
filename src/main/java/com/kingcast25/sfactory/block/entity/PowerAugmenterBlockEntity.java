package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

/** Adds to what the generators on its line make. {@link PowerPoleBlockEntity}'s {@code share()} does that, and listens to one per line. */
public class PowerAugmenterBlockEntity extends BlockEntity {

    /** Added for each FE a generator made. */
    public static final double BONUS = 0.2;

    /** Moves nothing, but lets a wire be attached. */
    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(0, 0, 0);
    private final Running running = new Running();
    /** What it added last, in FE per tick, and when. */
    private int added;
    private long addedAt = -1;

    public PowerAugmenterBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.POWER_AUGMENTER.get(), pos, state); }

    void added(int power) {
        added = power;
        addedAt = level.getGameTime();
    }

    private boolean works() { return added > 0 && level.getGameTime() - addedAt <= 1; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PowerAugmenterBlockEntity be) {
        be.running.tick(level, pos, state, be.works() ? null : Running.Stop.NOT_NEEDED);
    }

    public String describe() {
        if (works()) return "Adds " + added + " FE/t to its line";
        return level.getGameTime() - addedAt <= 1 ? "The generators on its line make nothing now" : "Wire it to a line with generators and no other Power Augmenter";
    }
}
