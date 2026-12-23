package com.kingcast25.sfactory.block.entity.multiblock;

import net.minecraft.util.Mth;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.MachineTier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * What everything that the Build Gun builds has in common: its frames, inventory and power, saving, and coming apart.
 * The frames reach the inventory, tanks and power through {@link com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity}.
 */
public abstract class MultiblockBE extends BlockEntity implements MenuProvider {

    public boolean formed = false;
    public List<BlockPos> structurePositions = new ArrayList<>();
    public MachineTier tier = MachineTier.BASIC;

    public final SimpleContainer inventory;

    protected final Running running = new Running();
    /** Whether redstone stops it; null if that has to be looked up again. */
    private @Nullable Boolean stopped;
    /** What comparators read, from 0 to 15. */
    private int signal;
    private boolean disassembling = false;
    private boolean isChunkUnloading = false;

    protected MultiblockBE(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        inventory = new SimpleContainer(slots) {
            @Override
            public void setChanged() {
                super.setChanged();
                MultiblockBE.this.setChanged();
            }
            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) { return accepts(slot, stack); }
            @Override
            public int getMaxStackSize(ItemStack stack) { return stackLimit(stack); }
        };
    }

    public Running running() { return running; }

    public boolean isFormed() { return formed; }

    /** How many of an item one slot holds. */
    protected int stackLimit(ItemStack stack) { return Math.min(inventory.getMaxStackSize(), stack.getMaxStackSize()); }

    /** Whether belts may put this item into this slot. */
    protected abstract boolean accepts(int slot, ItemStack stack);

    public abstract SimpleEnergyHandler energy();

    /** The tank behind the fluid ports, if there is any. */
    public @Nullable FluidStacksResourceHandler tank(boolean output) { return null; }

    /** The slot that the output port empties. All slots before it are inputs. */
    public int outputSlot() { return inventory.getContainerSize(); }

    public void openMenu(Player player) { player.openMenu(this, buf -> buf.writeBlockPos(worldPosition)); }

    protected abstract void tick(BlockState state);

    /** Something changed next to one of its blocks. */
    public void neighborChanged() { stopped = null; }

    /** Whether a redstone signal reaches any of its blocks. */
    public boolean isStopped() {
        if (stopped == null) stopped = level.hasNeighborSignal(worldPosition) || structurePositions.stream().anyMatch(level::hasNeighborSignal);
        return stopped;
    }

    /** How full the output of a machine is, or the fuel of a generator, for comparators. */
    protected abstract int measure();

    public int signal() { return signal; }

    /** Signal strength as the game counts it: 0 only if empty, 15 only if full. */
    protected static int strength(double part) { return Mth.lerpDiscrete((float) part, 0, 15); }

    /** Only marks the chunk to be saved: {@link #serverTick} tells comparators when the signal changes, so they need no news on every change. */
    @Override
    public void setChanged() {
        if (level != null) level.blockEntityChanged(worldPosition);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MultiblockBE be) {
        be.tick(state);
        int now = be.measure();
        if (now == be.signal || !be.formed) return;
        be.signal = now;
        level.updateNeighbourForOutputSignal(pos, state.getBlock());
        for (BlockPos frame : be.structurePositions) level.updateNeighbourForOutputSignal(frame, level.getBlockState(frame).getBlock());
    }

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    @Override
    public void onChunkUnloaded() {
        isChunkUnloading = true;
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level == null || level.isClientSide() || !formed || isChunkUnloading) return;
        disassemble(level);
    }

    // -------------------------------------------------------------------------
    // Disassembly
    // -------------------------------------------------------------------------

    /** Drops what is not in the inventory. */
    protected void dropExtras() {}

    public void disassemble(Level level) {
        if (disassembling) return;
        disassembling = true;

        formed = false;
        List<BlockPos> posToRemove = structurePositions;
        structurePositions = new ArrayList<>();
        setChanged();

        // Drop inventory contents
        SimpleContainer inv = inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty()) Block.popResource(level, worldPosition, stack);
        }
        inv.clearContent();
        dropExtras();

        // Drop and remove frame blocks — use the actual block's item to preserve tier
        for (BlockPos framePos : posToRemove) {
            if (level.getBlockState(framePos).getBlock() instanceof MachineFrameBlock) {
                Block.popResource(level, framePos, new ItemStack(level.getBlockState(framePos).getBlock().asItem()));
                level.setBlock(framePos, Blocks.AIR.defaultBlockState(), 3);
            }
        }

        // Drop controller block if it hasn't already been removed
        Block machine = getBlockState().getBlock();
        if (level.getBlockState(worldPosition).is(machine)) {
            Block.popResource(level, worldPosition, new ItemStack(machine));
            level.setBlock(worldPosition, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    // -------------------------------------------------------------------------
    // NBT persistence
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("tier", tier.serialName());
        output.putInt("formed", formed ? 1 : 0);
        output.putInt("frame_count", structurePositions.size());
        for (int i = 0; i < structurePositions.size(); i++) {
            BlockPos p = structurePositions.get(i);
            output.putInt("fx" + i, p.getX());
            output.putInt("fy" + i, p.getY());
            output.putInt("fz" + i, p.getZ());
        }
        ContainerHelper.saveAllItems(output, inventory.getItems());
        energy().serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        tier = MachineTier.fromName(input.getStringOr("tier", "basic"));
        formed = input.getIntOr("formed", 0) != 0;
        int count = input.getIntOr("frame_count", 0);
        structurePositions = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            structurePositions.add(new BlockPos(
                    input.getIntOr("fx" + i, 0),
                    input.getIntOr("fy" + i, 0),
                    input.getIntOr("fz" + i, 0)
            ));
        }
        ContainerHelper.loadAllItems(input, inventory.getItems());
        energy().deserialize(input);
    }
}
