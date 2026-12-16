package com.kingcast25.sfactory.block;

import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.Direction;
import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import com.kingcast25.sfactory.block.multiblock.MachineShapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class MachineFrameBlock extends BaseEntityBlock {

    /** Port role baked into the block state so the renderer and automation can both read it. */
    public enum PortType implements StringRepresentable {
        NONE("none"), INPUT("input"), INPUT2("input2"), OUTPUT("output"), POWER_IN("power_in"),
        FLUID_IN("fluid_in"), FLUID_OUT("fluid_out");

        private final String name;
        PortType(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return name; }
    }

    public static final EnumProperty<PortType> PORT_TYPE = EnumProperty.create("port_type", PortType.class);
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    private final MachineTier tier;

    public MachineFrameBlock(BlockBehaviour.Properties props, MachineTier tier) {
        super(props);
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(PORT_TYPE, PortType.NONE)
                .setValue(FORMED, false));
    }

    public MachineTier getTier() { return tier; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PORT_TYPE, FORMED);
    }

    /** The controller's model draws the whole machine, so the frames inside it are invisible. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame && frame.getController() != null) frame.getController().neighborChanged();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
        return level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame && frame.getController() != null ? frame.getController().signal() : 0;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return state.getValue(FORMED) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    /** Its collision shape depends on the machine, so the game must not keep one per block state. */
    @Override
    public boolean hasDynamicShape() { return true; }

    /** You stand on what the controller's model draws here, not on the whole block. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FORMED) && level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame && !frame.controllerPos.equals(BlockPos.ZERO)
                ? MachineShapes.at(level, frame.controllerPos, pos) : Shapes.block();
    }

    /** Invisible frames must not hide the faces or block the light of what's around them. */
    @Override
    protected VoxelShape getOcclusionShape(BlockState state) {
        return state.getValue(FORMED) ? Shapes.empty() : super.getOcclusionShape(state);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MachineFrameBlockEntity(pos, state);
    }

    /**
     * Output port frame blocks tick to push items onto adjacent conveyor belts.
     * All other frame types return immediately, so the cost is negligible.
     */
    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.MACHINE_FRAME.get(),
                MachineFrameBlockEntity::serverTick);
    }

    /**
     * Clicking any frame block in a formed structure opens the controller's menu,
     * matching Satisfactory's behaviour where the GUI is accessible from anywhere.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof MachineFrameBlockEntity frame
                    && !frame.controllerPos.equals(BlockPos.ZERO)) {
                BlockEntity cbe = level.getBlockEntity(frame.controllerPos);
                if (cbe instanceof MultiblockBE controller && controller.isFormed()) {
                    controller.openMenu(player);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

}
