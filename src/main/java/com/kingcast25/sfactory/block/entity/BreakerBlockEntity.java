package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.BreakerBlock;
import com.kingcast25.sfactory.block.BreakerBlock.Position;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.BreakerMenu;
import com.kingcast25.sfactory.world.Overview;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A pole that joins its wires only while it is on. While the machines of a line take more than its generators make, its breakers
 * trip one after another, the lowest priority first ({@link #watch}), until the rest has enough.
 */
public class BreakerBlockEntity extends PowerPoleBlockEntity implements MenuProvider {

    public static final int MOST = 9;
    /** Ticks a line has to be short before a breaker trips. */
    public static final int PATIENCE = 100;
    /** Ticks after one is switched on in which none on its line trips, because empty machines fill up first. */
    private static final int START = 300;
    /** Ticks a tripped one waits before it looks for spare power, and how much longer for each step of lower priority. */
    private static final int WAIT = 300, WAIT_STEP = 100;

    private int priority = 5;
    private boolean resets;
    private int shortFor, starting, waited;
    /** What was behind it, in FE per tick, when it tripped. */
    private int load;

    public BreakerBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.BREAKER.get(), pos, state); }

    @Override
    public int maxWires() { return 4; }

    @Override
    public boolean isOpen() { return position() != Position.ON; }

    public Position position() { return getBlockState().getValue(BreakerBlock.POSITION); }

    public int priority() { return priority; }

    public void setPriority(int priority) {
        this.priority = Mth.clamp(priority, 1, MOST);
        setChanged();
    }

    /** Whether it switches itself on again after it tripped. */
    public boolean resets() { return resets; }

    public void setResets(boolean resets) {
        this.resets = resets;
        waited = 0;
        setChanged();
    }

    public void set(Position to) {
        if (to == position()) return;
        shortFor = waited = 0;
        starting = to == Position.ON ? START : 0;
        level.setBlock(worldPosition, getBlockState().setValue(BreakerBlock.POSITION, to), Block.UPDATE_ALL);
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6f, to == Position.ON ? 0.7f : 0.5f);
        saveWires();
        setChanged();
    }

    /** Called once a tick for all breakers that are on in one line. {@code enough} is null while nothing makes power there. */
    static void watch(List<BreakerBlockEntity> breakers, Boolean enough) {
        boolean starting = false;
        for (BreakerBlockEntity breaker : breakers) {
            if (breaker.starting > 0) {
                breaker.starting--;
                starting = true;
            }
            if (Boolean.TRUE.equals(enough)) breaker.shortFor = 0;
        }
        if (starting || !Boolean.FALSE.equals(enough)) return;
        int lowest = breakers.stream().mapToInt(BreakerBlockEntity::priority).min().orElse(0);
        for (BreakerBlockEntity breaker : breakers) {
            // the others start counting anew once these are off
            breaker.shortFor = breaker.priority == lowest ? breaker.shortFor + 1 : 0;
            if (breaker.shortFor >= PATIENCE) breaker.set(Position.TRIPPED);
        }
    }

    @Override
    protected void serveNeighbours() {
        if (position() != Position.TRIPPED) return;
        waited++;
        if (waited == 1) load = lines().stream().filter(line -> line.power().made() == 0).mapToInt(line -> line.power().used()).sum();
        if (!resets || getBlockState().getValue(BreakerBlock.POWERED) || waited < WAIT + (MOST - priority) * WAIT_STEP) return;
        waited = 1;
        int spare = lines().stream().filter(line -> line.power().made() > 0).mapToInt(line -> line.power().mostMade() - line.power().used()).sum();
        if (spare > 0 && spare >= load) set(Position.ON);
    }

    /** The lines its wires go to while it is off, each once. */
    private List<Overview> lines() {
        Set<PowerPoleBlockEntity> seen = new HashSet<>();
        return connections.stream().filter(level::isLoaded).map(level::getBlockEntity)
                .filter(be -> be instanceof PowerPoleBlockEntity pole && !pole.isOpen() && !seen.contains(pole))
                .map(be -> {
                    seen.addAll(Overview.line((PowerPoleBlockEntity) be));
                    return Overview.of((PowerPoleBlockEntity) be);
                }).toList();
    }

    public Component describe() {
        return Component.literal(switch (position()) {
            case ON -> "On";
            case OFF -> getBlockState().getValue(BreakerBlock.POWERED) ? "Held off by redstone" : "Switched off";
            case TRIPPED -> "Tripped: not enough power";
        } + ", priority " + priority);
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) { return new BreakerMenu(id, this); }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("priority", priority);
        output.putBoolean("resets", resets);
        output.putInt("load", load);
        output.putInt("waited", waited);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        priority = Mth.clamp(input.getIntOr("priority", 5), 1, MOST);
        resets = input.getBooleanOr("resets", false);
        load = input.getIntOr("load", 0);
        waited = input.getIntOr("waited", 0);
    }
}
