package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.block.entity.IMultiblockController;
import com.kingcast25.satisfactorycraft.block.entity.MachineFrameBlockEntity;
import com.mojang.serialization.MapCodec;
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

    public static final MapCodec<MachineFrameBlock> CODEC_BASIC      = simpleCodec(p -> new MachineFrameBlock(p, MachineTier.BASIC));
    public static final MapCodec<MachineFrameBlock> CODEC_REINFORCED = simpleCodec(p -> new MachineFrameBlock(p, MachineTier.REINFORCED));
    public static final MapCodec<MachineFrameBlock> CODEC_STEEL      = simpleCodec(p -> new MachineFrameBlock(p, MachineTier.STEEL));
    public static final MapCodec<MachineFrameBlock> CODEC_ALUMINUM   = simpleCodec(p -> new MachineFrameBlock(p, MachineTier.ALUMINUM));

    public static final EnumProperty<PortType> PORT_TYPE = EnumProperty.create("port_type", PortType.class);
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    private final MachineTier tier;
    private final MapCodec<MachineFrameBlock> codec;

    public MachineFrameBlock(BlockBehaviour.Properties props, MachineTier tier) {
        super(props);
        this.tier = tier;
        this.codec = switch (tier) {
            case BASIC      -> CODEC_BASIC;
            case REINFORCED -> CODEC_REINFORCED;
            case STEEL      -> CODEC_STEEL;
            case ALUMINUM   -> CODEC_ALUMINUM;
        };
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(PORT_TYPE, PortType.NONE)
                .setValue(FORMED, false));
    }

    public MachineTier getTier() { return tier; }

    @Override
    protected MapCodec<MachineFrameBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PORT_TYPE, FORMED);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return state.getValue(FORMED) ? RenderShape.INVISIBLE : RenderShape.MODEL;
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
                if (cbe instanceof IMultiblockController controller && controller.isFormed()) {
                    BlockPos cp = frame.controllerPos;
                    player.openMenu(controller, buf -> {
                        buf.writeBlockPos(cp);
                        controller.writeMenuOpenData(buf, level);
                    });
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

}
