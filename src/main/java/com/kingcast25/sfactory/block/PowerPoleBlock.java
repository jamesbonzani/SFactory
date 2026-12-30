package com.kingcast25.sfactory.block;

import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.minecraft.server.level.ServerPlayer;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class PowerPoleBlock extends BaseEntityBlock {

    // -------------------------------------------------------------------------
    // Part enum
    // -------------------------------------------------------------------------

    public enum Part implements StringRepresentable {
        BOTTOM, MIDDLE, TOP;
        @Override public String getSerializedName() { return name().toLowerCase(); }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    // -------------------------------------------------------------------------
    // VoxelShapes
    // -------------------------------------------------------------------------

    private static final VoxelShape SHAPE_PILLAR = box(6.5, 0, 6.5, 9.5, 16, 9.5);
    private static final VoxelShape SHAPE_TOP    = Shapes.or(
            box(6.5, 0, 6.5, 9.5, 16, 9.5),
            box(1, 8, 6, 15, 15, 10));

    // Prevents updateShape from cascading during playerWillDestroy cleanup
    private static final ThreadLocal<Boolean> IN_CLEANUP = ThreadLocal.withInitial(() -> false);

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /** How many wires it holds. */
    public final int maxWires;
    /** FE it holds on its way: poles pass power on, they aren't batteries. */
    public final int capacity;
    /** How far wires reach between Transmission Towers of this kind and to Transformers of the same, the only things they go to. 0 if it is no tower. */
    public final int towerRange;

    public PowerPoleBlock(BlockBehaviour.Properties props, int maxWires, int capacity) { this(props, maxWires, capacity, 0); }

    public PowerPoleBlock(BlockBehaviour.Properties props, int maxWires, int capacity, int towerRange) {
        super(props);
        this.maxWires = maxWires;
        this.capacity = capacity;
        this.towerRange = towerRange;
        registerDefaultState(stateDefinition.any().setValue(PART, Part.BOTTOM));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART);
    }

    // -------------------------------------------------------------------------
    // Shape / render
    // -------------------------------------------------------------------------

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(PART) == Part.TOP ? SHAPE_TOP : SHAPE_PILLAR;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) { return state.getValue(PART) == Part.BOTTOM; }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
        return level.getBlockEntity(pos) instanceof PowerPoleBlockEntity pole ? EnergyHandlerUtil.getRedstoneSignalFromEnergyHandler(pole.energyCap) : 0;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    // -------------------------------------------------------------------------
    // Placement: place MIDDLE and TOP above BOTTOM
    // -------------------------------------------------------------------------

    @Override
    public void onPlace(BlockState newState, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (level.isClientSide() || newState.getValue(PART) != Part.BOTTOM || oldState.getBlock() instanceof PowerPoleBlock) return;

        BlockPos midPos = pos.above(1);
        BlockPos topPos = pos.above(2);

        // a tower's model reaches one block higher still
        if (level.getBlockState(midPos).canBeReplaced() && level.getBlockState(topPos).canBeReplaced() && (towerRange == 0 || level.getBlockState(topPos.above()).canBeReplaced())) {
            level.setBlockAndUpdate(midPos, defaultBlockState().setValue(PART, Part.MIDDLE));
            level.setBlockAndUpdate(topPos, defaultBlockState().setValue(PART, Part.TOP));
        } else {
            // Not enough vertical space — pop the pole back as a dropped item
            level.removeBlock(pos, false);
            Block.popResource(level, pos, new ItemStack(this.asItem()));
        }
    }

    // -------------------------------------------------------------------------
    // Player destruction: remove the other two parts silently, drop 1 item
    // -------------------------------------------------------------------------

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            IN_CLEANUP.set(true);
            try {
                BlockPos bottom = bottomPosOf(pos, state.getValue(PART));
                for (int i = 0; i <= 2; i++) {
                    BlockPos part = bottom.above(i);
                    if (!part.equals(pos) && level.getBlockState(part).is(this)) {
                        level.destroyBlock(part, false); // silent removal, no drop
                    }
                }
            } finally {
                IN_CLEANUP.set(false);
            }
            // Drop exactly 1 item for the whole structure (no loot table needed)
            if (!player.isCreative()) {
                Block.popResource(level, pos, new ItemStack(this.asItem()));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    // -------------------------------------------------------------------------
    // Orphan cleanup: MIDDLE/TOP self-remove when their support block is gone
    // (handles explosions, pistons, /setblock, etc.)
    // No loot table = no drops when removed this way.
    // -------------------------------------------------------------------------

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        // Skip during playerWillDestroy cleanup to avoid double-removal
        if (!IN_CLEANUP.get() && direction == Direction.DOWN) {
            Part part = state.getValue(PART);
            if (part == Part.MIDDLE || part == Part.TOP) {
                Part expectedBelow = (part == Part.MIDDLE) ? Part.BOTTOM : Part.MIDDLE;
                if (!(neighborState.getBlock() instanceof PowerPoleBlock) || neighborState.getValue(PART) != expectedBelow) {
                    // Support is gone — dissolve this part (no drop since no loot table)
                    return Blocks.AIR.defaultBlockState();
                }
            }
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    // -------------------------------------------------------------------------
    // Block entity — only BOTTOM carries the PowerPoleBlockEntity
    // -------------------------------------------------------------------------

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == Part.BOTTOM ? new PowerPoleBlockEntity(pos, state) : null;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || state.getValue(PART) != Part.BOTTOM) return null;
        return createTickerHelper(type, ModBlockEntities.POWER_POLE.get(), PowerPoleBlockEntity::serverTick);
    }

    // -------------------------------------------------------------------------
    // Empty-handed click: show how everything on the power line is doing
    // -------------------------------------------------------------------------

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer server && level.getBlockEntity(bottomPosOf(pos, state.getValue(PART))) instanceof PowerPoleBlockEntity pole) {
            pole.sendOverview(server, true);
        }
        return InteractionResult.SUCCESS;
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    public static BlockPos bottomPosOf(BlockPos pos, Part part) {
        return switch (part) {
            case BOTTOM -> pos;
            case MIDDLE -> pos.below(1);
            case TOP    -> pos.below(2);
        };
    }
}
