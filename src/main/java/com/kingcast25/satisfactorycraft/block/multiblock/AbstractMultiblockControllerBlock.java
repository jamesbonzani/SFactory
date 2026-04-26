package com.kingcast25.satisfactorycraft.block.multiblock;

import com.kingcast25.satisfactorycraft.block.MachineTier;
import com.kingcast25.satisfactorycraft.block.MachineFrameBlock;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplate;
import com.kingcast25.satisfactorycraft.block.entity.MachineFrameBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for multiblock controller blocks (Smelter, Constructor, etc.).
 *
 * Handles:
 *  - FACING block state property
 *  - useWithoutItem: form on first click, open menu when formed
 *  - Static tryForm() logic shared by all machines
 *
 * Subclasses must implement:
 *  - codec(), newBlockEntity(), getTicker() — block-entity-type specifics
 *  - getTemplate() — the MultiblockTemplate for this machine
 *  - getFormedMessage() / getIncompleteMessage() — player feedback text
 *  - writeMenuOpenData() — write extra data into the menu-open packet (default: nothing)
 */
public abstract class AbstractMultiblockControllerBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    protected AbstractMultiblockControllerBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(FORMED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FORMED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // -------------------------------------------------------------------------
    // Abstract — subclasses must implement
    // -------------------------------------------------------------------------

    public abstract MultiblockTemplate getTemplate();

    protected MachineTier getMinTier() { return MachineTier.BASIC; }

    protected abstract Component getFormedMessage();

    protected abstract Component getIncompleteMessage();

    /**
     * Write any extra data into the menu-open packet after the BlockPos.
     * Override for machines that need to send recipe lists, etc.
     */
    protected void writeMenuOpenData(FriendlyByteBuf buf, Level level) {}

    // -------------------------------------------------------------------------
    // Interaction
    // -------------------------------------------------------------------------

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AbstractMultiblockControllerBE machine) {
                Direction facing = state.getValue(FACING);
                if (machine.formed) {
                    player.openMenu(machine, buf -> {
                        buf.writeBlockPos(pos);
                        writeMenuOpenData(buf, level);
                    });
                } else if (tryForm(level, pos, facing, machine)) {
                    player.displayClientMessage(getFormedMessage(), true);
                    player.openMenu(machine, buf -> {
                        buf.writeBlockPos(pos);
                        writeMenuOpenData(buf, level);
                    });
                } else {
                    player.displayClientMessage(getIncompleteMessage(), true);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    // -------------------------------------------------------------------------
    // tryForm — shared multiblock assembly logic
    // -------------------------------------------------------------------------

    /**
     * Validates the template positions and, if all are MachineFrameBlocks,
     * wires up the block entities and marks the controller as formed.
     *
     * @return true if the structure was successfully formed
     */
    public boolean tryForm(Level level, BlockPos controllerPos, Direction facing,
                              AbstractMultiblockControllerBE controller) {
        List<MultiblockTemplate.WorldEntry> entries = getTemplate().getWorldEntries(controllerPos, facing);

        // First pass: verify every non-controller position is a Machine Frame block
        for (MultiblockTemplate.WorldEntry entry : entries) {
            if (entry.role() == MultiblockTemplate.BlockRole.CONTROLLER) continue;
            if (!(level.getBlockState(entry.pos()).getBlock() instanceof MachineFrameBlock)) {
                return false;
            }
        }

        // Tier validation: all frames must be the same tier and meet the minimum required
        MachineTier frameTier = null;
        for (MultiblockTemplate.WorldEntry entry : entries) {
            if (entry.role() == MultiblockTemplate.BlockRole.CONTROLLER) continue;
            MachineTier t = ((MachineFrameBlock) level.getBlockState(entry.pos()).getBlock()).getTier();
            if (frameTier == null) frameTier = t;
            else if (frameTier != t) return false; // mixed tiers not allowed
        }
        if (frameTier == null) frameTier = MachineTier.BASIC;
        if (frameTier.ordinal() < getMinTier().ordinal()) return false; // tier too low

        // Second pass: wire up frame block entities and bake port type into block state
        List<BlockPos> framePosns = new ArrayList<>();
        for (MultiblockTemplate.WorldEntry entry : entries) {
            if (entry.role() == MultiblockTemplate.BlockRole.CONTROLLER) continue;
            framePosns.add(entry.pos());

            MachineFrameBlock.PortType portType = switch (entry.role()) {
                case INPUT    -> MachineFrameBlock.PortType.INPUT;
                case INPUT2   -> MachineFrameBlock.PortType.INPUT2;
                case OUTPUT   -> MachineFrameBlock.PortType.OUTPUT;
                case POWER_IN -> MachineFrameBlock.PortType.POWER_IN;
                default       -> MachineFrameBlock.PortType.NONE;
            };
            level.setBlock(entry.pos(),
                    level.getBlockState(entry.pos())
                            .setValue(MachineFrameBlock.PORT_TYPE, portType)
                            .setValue(MachineFrameBlock.FORMED, true), 3);

            BlockEntity frameBE = level.getBlockEntity(entry.pos());
            if (frameBE instanceof MachineFrameBlockEntity frame) {
                frame.controllerPos = controllerPos;
                frame.setChanged();
            }
        }

        controller.tier = frameTier;
        controller.formed = true;
        controller.structurePositions = framePosns;
        controller.setChanged();

        // Update controller blockstate so clients see FORMED=true
        level.setBlock(controllerPos,
                level.getBlockState(controllerPos).setValue(FORMED, true), 3);

        return true;
    }
}
