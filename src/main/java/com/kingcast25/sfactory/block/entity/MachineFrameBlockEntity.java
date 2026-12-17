package com.kingcast25.sfactory.block.entity;

import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractGeneratorBE;
import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.stream.IntStream;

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
        if (cbe instanceof MultiblockBE controller && controller.isFormed()) {
            controller.disassemble(level);
        }
    }

    // -------------------------------------------------------------------------
    // Server tick — output port pushes items onto adjacent conveyor belts, a generator's power port pushes power
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineFrameBlockEntity be) {
        MachineFrameBlock.PortType port = state.getValue(MachineFrameBlock.PORT_TYPE);
        if (port != MachineFrameBlock.PortType.OUTPUT && port != MachineFrameBlock.PortType.POWER_IN) return;

        MultiblockBE controller = be.getController();
        if (controller == null) return;
        if (port == MachineFrameBlock.PortType.POWER_IN) {
            if (controller instanceof AbstractGeneratorBE) Transfer.pushEnergy(level, pos, controller.energy());
            return;
        }

        int outputSlot = controller.outputSlot();
        ItemStack output = controller.inventory.getItem(outputSlot);
        if (output.isEmpty()) return;

        for (Direction dir : Direction.values()) {
            BlockPos target = pos.relative(dir);
            // Belts, lifts, splitters and mergers only: pushing into any container would also feed the machine's own input ports.
            if (!level.isLoaded(target)) continue;
            BlockEntity there = level.getBlockEntity(target);
            if (!(there instanceof BeltBlockEntity || there instanceof SplitterBlockEntity || there instanceof MergerBlockEntity)) continue;
            if (Transfer.pushItem(level, target, dir, output)) {
                controller.inventory.removeItem(outputSlot, 1);
                return;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Port type helpers — read from block state
    // -------------------------------------------------------------------------

    private MachineFrameBlock.PortType port() {
        return getBlockState().getValue(MachineFrameBlock.PORT_TYPE);
    }

    private boolean isInputPort() {
        return port() == MachineFrameBlock.PortType.INPUT || port() == MachineFrameBlock.PortType.INPUT2;
    }

    /** The machine's tank if this is one of its fluid ports. */
    public @Nullable ResourceHandler<FluidResource> tank() {
        MultiblockBE c = getController();
        return c == null ? null : switch (port()) {
            case FLUID_IN -> c.tank(false);
            case FLUID_OUT -> c.tank(true);
            default -> null;
        };
    }

    private boolean isOutputPort() {
        return port() == MachineFrameBlock.PortType.OUTPUT;
    }

    // -------------------------------------------------------------------------
    // Controller lookup
    // -------------------------------------------------------------------------

    @Nullable
    public MultiblockBE getController() {
        if (level == null || controllerPos.equals(BlockPos.ZERO)) return null;
        BlockEntity be = level.getBlockEntity(controllerPos);
        return (be instanceof MultiblockBE ctrl && ctrl.isFormed()) ? ctrl : null;
    }

    // -------------------------------------------------------------------------
    // WorldlyContainer — only active on designated port blocks
    // -------------------------------------------------------------------------

    @Override
    public int[] getSlotsForFace(Direction side) {
        MultiblockBE c = getController();
        if (c == null) return new int[0];
        // Either input port takes any ingredient, so belts can't be connected the wrong way round.
        if (isInputPort())  return IntStream.range(0, c.outputSlot()).toArray();
        if (isOutputPort()) return new int[]{c.outputSlot()};
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        MultiblockBE c = getController();
        if (c == null || !isOutputPort()) return false;
        return slot == c.outputSlot();
    }

    // -------------------------------------------------------------------------
    // Container — delegates all operations to the controller's inventory
    // -------------------------------------------------------------------------

    @Override
    public int getContainerSize() {
        MultiblockBE c = getController();
        return c != null ? c.inventory.getContainerSize() : 0;
    }

    @Override
    public boolean isEmpty() {
        MultiblockBE c = getController();
        return c == null || c.inventory.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        MultiblockBE c = getController();
        return c != null ? c.inventory.getItem(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        MultiblockBE c = getController();
        return c != null ? c.inventory.removeItem(slot, count) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        MultiblockBE c = getController();
        return c != null ? c.inventory.removeItemNoUpdate(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        MultiblockBE c = getController();
        if (c != null) c.inventory.setItem(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack s) {
        MultiblockBE c = getController();
        return c != null && isInputPort() && c.inventory.canPlaceItem(slot, s);
    }

    @Override
    public void clearContent() {
        MultiblockBE c = getController();
        if (c != null) c.inventory.clearContent();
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

    // -------------------------------------------------------------------------
    // Client sync — the wire preview needs controllerPos
    // -------------------------------------------------------------------------

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }
}
