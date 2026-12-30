package com.kingcast25.sfactory.block.multiblock;

import net.minecraft.world.level.redstone.Orientation;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.block.RunningEffects;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import org.jetbrains.annotations.Nullable;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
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
 *  - useWithoutItem: open the menu
 *  - Static tryForm() logic shared by all machines
 *
 * Subclasses must implement:
 *  - newBlockEntity()
 *  - getTemplate() — the MultiblockTemplate for this machine
 */
public abstract class AbstractMultiblockControllerBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    /** Left and right are swapped, which only a mirrored Blueprint does. */
    public static final BooleanProperty MIRRORED = BooleanProperty.create("mirrored");
    public static final EnumProperty<MachineTier> TIER = EnumProperty.create("tier", MachineTier.class);

    protected AbstractMultiblockControllerBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(FORMED, false)
                .setValue(MIRRORED, false)
                .setValue(TIER, MachineTier.BASIC)
                .setValue(Running.LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FORMED, MIRRORED, TIER, Running.LIT);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (level.getBlockEntity(pos) instanceof MultiblockBE building) building.neighborChanged();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
        return level.getBlockEntity(pos) instanceof MultiblockBE building ? building.signal() : 0;
    }

    /** Its collision shape depends on the machine, so the game must not keep one per block state. */
    @Override
    public boolean hasDynamicShape() { return true; }

    /** You stand on what its model draws here, not on the whole block. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FORMED) ? MachineShapes.at(level, pos, pos) : Shapes.block();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // -------------------------------------------------------------------------
    // Abstract — subclasses must implement
    // -------------------------------------------------------------------------

    public abstract MultiblockTemplate getTemplate();

    /** The template of a machine in the world, which may be mirrored. */
    public MultiblockTemplate getTemplate(BlockState state) { return state.getValue(MIRRORED) ? getTemplate().mirrored() : getTemplate(); }

    public MachineTier getMinTier() { return MachineTier.BASIC; }

    /** Whether it can only be built with the frames of {@link #getMinTier()}. */
    public boolean hasOneTier() { return false; }

    public boolean canUse(MachineTier tier) { return hasOneTier() ? tier == getMinTier() : tier.ordinal() >= getMinTier().ordinal(); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return RunningEffects.ticker(state);
        return (l, p, s, be) ->
                MultiblockBE.serverTick(l, p, s, (MultiblockBE) be);
    }

    // -------------------------------------------------------------------------
    // Interaction
    // -------------------------------------------------------------------------

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof MultiblockBE machine && machine.formed) {
                machine.openMenu(player);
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
                              MultiblockBE controller) {
        List<MultiblockTemplate.WorldEntry> entries = getTemplate(level.getBlockState(controllerPos)).getWorldEntries(controllerPos, facing);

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
        if (!canUse(frameTier)) return false;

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
                case FLUID_IN  -> MachineFrameBlock.PortType.FLUID_IN;
                case FLUID_OUT -> MachineFrameBlock.PortType.FLUID_OUT;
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
                level.getBlockState(controllerPos).setValue(FORMED, true).setValue(TIER, frameTier), 3);

        // pipes beside the fluid ports could not join them before
        for (MultiblockTemplate.WorldEntry entry : entries) {
            if (entry.role() != MultiblockTemplate.BlockRole.FLUID_IN && entry.role() != MultiblockTemplate.BlockRole.FLUID_OUT) continue;
            level.invalidateCapabilities(entry.pos());
            level.getBlockState(entry.pos()).updateNeighbourShapes(level, entry.pos(), 3);
        }
        return true;
    }
}
