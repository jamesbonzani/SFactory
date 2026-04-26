package com.kingcast25.satisfactorycraft.block.entity.multiblock;

import com.kingcast25.satisfactorycraft.block.MachineTier;
import com.kingcast25.satisfactorycraft.block.MachineFrameBlock;
import com.kingcast25.satisfactorycraft.block.entity.IMultiblockController;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for multiblock controller block entities (Smelter, Constructor, etc.).
 *
 * Handles:
 *  - formed / structurePositions / disassembling / isChunkUnloading lifecycle
 *  - onChunkUnloaded() and setRemoved() with chunk-unload guard
 *  - disassemble(): drops inventory, drops frame blocks, drops controller if still present
 *  - NBT for formed + structurePositions; subclasses add machine-specific data via
 *    saveMachineData / loadMachineData hooks
 */
public abstract class AbstractMultiblockControllerBE extends BlockEntity implements IMultiblockController {

    public boolean formed = false;
    public List<BlockPos> structurePositions = new ArrayList<>();
    public MachineTier tier = MachineTier.BASIC;

    private boolean disassembling = false;
    private boolean isChunkUnloading = false;

    protected AbstractMultiblockControllerBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    // -------------------------------------------------------------------------
    // Abstract — subclasses must implement
    // -------------------------------------------------------------------------

    /** @return true if the block at worldPosition is still this controller's block type. */
    protected abstract boolean isControllerBlock(BlockState state);

    /** @return the ItemStack to drop when the controller block is removed during disassembly. */
    protected abstract ItemStack getControllerDrop();

    // -------------------------------------------------------------------------
    // IMultiblockController
    // -------------------------------------------------------------------------

    @Override
    public boolean isFormed() { return formed; }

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

    @Override
    public void disassemble(Level level) {
        if (disassembling) return;
        disassembling = true;

        formed = false;
        List<BlockPos> posToRemove = structurePositions;
        structurePositions = new ArrayList<>();
        setChanged();

        // Drop inventory contents
        SimpleContainer inv = getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty()) Block.popResource(level, worldPosition, stack);
        }
        inv.clearContent();

        // Drop and remove frame blocks — use the actual block's item to preserve tier
        for (BlockPos framePos : posToRemove) {
            if (level.getBlockState(framePos).getBlock() instanceof MachineFrameBlock) {
                Block.popResource(level, framePos, new ItemStack(level.getBlockState(framePos).getBlock().asItem()));
                level.setBlock(framePos, Blocks.AIR.defaultBlockState(), 3);
            }
        }

        // Drop controller block if it hasn't already been removed
        if (isControllerBlock(level.getBlockState(worldPosition))) {
            Block.popResource(level, worldPosition, getControllerDrop());
            level.setBlock(worldPosition, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    // -------------------------------------------------------------------------
    // NBT persistence — formed + structurePositions; machine data via hooks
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
        saveMachineData(output);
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
        loadMachineData(input);
    }

    /** Override to save machine-specific data (inventory, progress, etc.). */
    protected void saveMachineData(ValueOutput output) {}

    /** Override to load machine-specific data (inventory, progress, etc.). */
    protected void loadMachineData(ValueInput input) {}
}
