package com.kingcast25.satisfactorycraft.block.multiblock;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import org.jetbrains.annotations.Nullable;
import com.kingcast25.satisfactorycraft.block.MachineTier;
import com.kingcast25.satisfactorycraft.block.MachineFrameBlock;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplate;
import com.kingcast25.satisfactorycraft.block.entity.MachineFrameBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 *  - newBlockEntity()
 *  - getTemplate() — the MultiblockTemplate for this machine
 *  - getFormedMessage() / getIncompleteMessage() — player feedback text
 */
public abstract class AbstractMultiblockControllerBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final EnumProperty<MachineTier> TIER = EnumProperty.create("tier", MachineTier.class);

    protected AbstractMultiblockControllerBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(FORMED, false)
                .setValue(TIER, MachineTier.BASIC));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FORMED, TIER);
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

    /** True if this block's model draws the whole machine, so the frames inside it are hidden. */
    protected boolean hasFullModel() { return false; }

    public MachineTier getMinTier() { return MachineTier.BASIC; }

    protected abstract Component getFormedMessage();

    protected abstract Component getIncompleteMessage();

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return (l, p, s, be) ->
                AbstractMultiblockControllerBE.serverTick(l, p, s, (AbstractMultiblockControllerBE) be);
    }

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
                    machine.openMenu(player);
                } else if (tryForm(level, pos, facing, machine)) {
                    player.sendOverlayMessage(getFormedMessage());
                    machine.openMenu(player);
                } else {
                    player.sendOverlayMessage(getIncompleteMessage());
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
                            .setValue(MachineFrameBlock.FORMED, true)
                            .setValue(MachineFrameBlock.HIDDEN, hasFullModel()), 3);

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
                level.getBlockState(controllerPos).setValue(FORMED, true).setValue(TIER, frameTier), 3);

        return true;
    }
}
