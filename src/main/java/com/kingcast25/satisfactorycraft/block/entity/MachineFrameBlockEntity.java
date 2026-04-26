package com.kingcast25.satisfactorycraft.block.entity;

import com.kingcast25.satisfactorycraft.block.MachineFrameBlock;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for a machine frame block.
 *
 * Every frame stores the controller position so it can delegate inventory
 * access and GUI opening back to the controller.
 *
 * Port type (INPUT / OUTPUT / NONE) is stored in the block state (PORT_TYPE),
 * not in NBT, so it drives both rendering and automation from a single source
 * of truth.
 */
public class MachineFrameBlockEntity extends BlockEntity implements WorldlyContainer {

    public BlockPos controllerPos = BlockPos.ZERO;
    private boolean isChunkUnloading = false;

    public MachineFrameBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MACHINE_FRAME.get(), pos, state);
    }

    // -------------------------------------------------------------------------
    // Lifecycle — trigger disassembly when a frame BE is invalidated
    // -------------------------------------------------------------------------

    /**
     * Called while the BE is still in the chunk map, so controllerPos is usable
     * and the controller's BE is still reachable.
     */
    @Override
    public void onChunkUnloaded() {
        isChunkUnloading = true;
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level == null || level.isClientSide() || controllerPos.equals(BlockPos.ZERO) || isChunkUnloading) return;
        BlockEntity cbe = level.getBlockEntity(controllerPos);
        if (cbe instanceof IMultiblockController controller && controller.isFormed()) {
            controller.disassemble(level);
        }
    }

    // -------------------------------------------------------------------------
    // Server tick — output port pushes items onto adjacent conveyor belts
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineFrameBlockEntity be) {
        if (state.getValue(MachineFrameBlock.PORT_TYPE) != MachineFrameBlock.PortType.OUTPUT) return;

        IMultiblockController controller = be.getController();
        if (controller == null) return;

        int outputSlot = controller.getInventory().getContainerSize() - 1;
        ItemStack output = controller.getInventory().getItem(outputSlot);
        if (output.isEmpty()) return;

        for (Direction dir : Direction.values()) {
            BlockEntity neighbor = level.getBlockEntity(pos.relative(dir));
            if (!(neighbor instanceof ConveyorBlockEntity conveyor)) continue;

            int nextSlot = conveyor.items.size();
            if (!conveyor.canPlaceItemThroughFace(nextSlot, output, dir.getOpposite())) continue;

            conveyor.setItem(nextSlot, output.copyWithCount(1));
            controller.getInventory().removeItem(outputSlot, 1);
            return;
        }
    }

    // -------------------------------------------------------------------------
    // Port type helpers — read from block state
    // -------------------------------------------------------------------------

    private boolean isInputPort() {
        if (level == null) return false;
        BlockState state = level.getBlockState(worldPosition);
        return state.getBlock() instanceof MachineFrameBlock
                && state.getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.INPUT;
    }

    private boolean isInput2Port() {
        if (level == null) return false;
        BlockState state = level.getBlockState(worldPosition);
        return state.getBlock() instanceof MachineFrameBlock
                && state.getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.INPUT2;
    }

    private boolean isOutputPort() {
        if (level == null) return false;
        BlockState state = level.getBlockState(worldPosition);
        return state.getBlock() instanceof MachineFrameBlock
                && state.getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.OUTPUT;
    }

    // -------------------------------------------------------------------------
    // Controller lookup
    // -------------------------------------------------------------------------

    @Nullable
    private IMultiblockController getController() {
        if (level == null || controllerPos.equals(BlockPos.ZERO)) return null;
        BlockEntity be = level.getBlockEntity(controllerPos);
        return (be instanceof IMultiblockController ctrl && ctrl.isFormed()) ? ctrl : null;
    }

    // -------------------------------------------------------------------------
    // WorldlyContainer — only active on designated port blocks
    // -------------------------------------------------------------------------

    @Override
    public int[] getSlotsForFace(Direction side) {
        IMultiblockController c = getController();
        if (c == null) return new int[0];
        if (isInputPort())  return new int[]{0};
        if (isInput2Port()) return new int[]{1};
        if (isOutputPort()) return new int[]{c.getInventory().getContainerSize() - 1};
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
        if (getController() == null) return false;
        if (isInputPort())  return slot == 0;
        if (isInput2Port()) return slot == 1;
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        IMultiblockController c = getController();
        if (c == null || !isOutputPort()) return false;
        return slot == c.getInventory().getContainerSize() - 1;
    }

    // -------------------------------------------------------------------------
    // Container — delegates all operations to the controller's inventory
    // -------------------------------------------------------------------------

    @Override
    public int getContainerSize() {
        IMultiblockController c = getController();
        return c != null ? c.getInventory().getContainerSize() : 0;
    }

    @Override
    public boolean isEmpty() {
        IMultiblockController c = getController();
        return c == null || c.getInventory().isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        IMultiblockController c = getController();
        return c != null ? c.getInventory().getItem(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        IMultiblockController c = getController();
        return c != null ? c.getInventory().removeItem(slot, count) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        IMultiblockController c = getController();
        return c != null ? c.getInventory().removeItemNoUpdate(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        IMultiblockController c = getController();
        if (c != null) c.getInventory().setItem(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack s) {
        if (getController() == null) return false;
        if (isInputPort())  return slot == 0;
        if (isInput2Port()) return slot == 1;
        return false;
    }

    @Override
    public void clearContent() {
        IMultiblockController c = getController();
        if (c != null) c.getInventory().clearContent();
    }

    @Override
    public boolean stillValid(Player player) {
        return false; // frame blocks are not player-openable as containers
    }

    // -------------------------------------------------------------------------
    // NBT persistence — only controller position; port type lives in block state
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("cx", controllerPos.getX());
        output.putInt("cy", controllerPos.getY());
        output.putInt("cz", controllerPos.getZ());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        controllerPos = new BlockPos(
                input.getIntOr("cx", 0),
                input.getIntOr("cy", 0),
                input.getIntOr("cz", 0)
        );
    }
}
