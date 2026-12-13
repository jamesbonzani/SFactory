package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.satisfactorycraft.block.entity.MachineFrameBlockEntity;
import com.kingcast25.satisfactorycraft.init.ModBlockEntities;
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
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class MachineFrameBlock extends BaseEntityBlock {

    /** Port role baked into the block state so the renderer and automation can both read it. */
    public enum PortType implements StringRepresentable {
        NONE("none"), INPUT("input"), INPUT2("input2"), OUTPUT("output"), POWER_IN("power_in");

        private final String name;
        PortType(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return name; }
    }

    public static final EnumProperty<PortType> PORT_TYPE = EnumProperty.create("port_type", PortType.class);
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    /** Part of a machine whose controller draws the whole model. */
    public static final BooleanProperty HIDDEN = BooleanProperty.create("hidden");

    private final MachineTier tier;

    public MachineFrameBlock(BlockBehaviour.Properties props, MachineTier tier) {
        super(props);
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(PORT_TYPE, PortType.NONE)
                .setValue(FORMED, false)
                .setValue(HIDDEN, false));
    }

    public MachineTier getTier() { return tier; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PORT_TYPE, FORMED, HIDDEN);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return state.getValue(HIDDEN) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    /** Hidden frames must not hide the faces or block the light of what's around them. */
    @Override
    protected VoxelShape getOcclusionShape(BlockState state) {
        return state.getValue(HIDDEN) ? Shapes.empty() : super.getOcclusionShape(state);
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
                if (cbe instanceof AbstractMultiblockControllerBE controller && controller.isFormed()) {
                    controller.openMenu(player);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

}
