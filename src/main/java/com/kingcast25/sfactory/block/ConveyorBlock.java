package com.kingcast25.sfactory.block;

import net.minecraft.world.level.redstone.Orientation;
import com.kingcast25.sfactory.block.entity.ConveyorBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.item.BeltJunctionItem;
import com.kingcast25.sfactory.item.PlacementRotation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class ConveyorBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction>      FACING    = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<ConveyorShape>  SHAPE     = EnumProperty.create("shape", ConveyorShape.class);
    public static final BooleanProperty              IMPORTING = BooleanProperty.create("importing");
    public static final BooleanProperty              FEET      = BooleanProperty.create("feet");
    /** Stopped by redstone. */
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private final Function<BlockState, VoxelShape> outlines, slopes;

    public enum Tier {
        MK1(1.0f / 20, 2, 0xDE7A28),  // 120 items/min
        MK2(1.0f / 15, 3, 0x1E9BAF),  // 240 items/min
        MK3(1.0f / 12, 4, 0x8A5CCC),  // 400 items/min
        MK4(1.0f / 10, 5, 0x46B054),  // 600 items/min, a pure node under a Miner Mk.3
        MK5(1.0f / 6, 6, 0xD64040);   // 1200 items/min, one a tick, the most a belt can take
        /** Blocks per tick. Faster belts also carry items closer together, or they would be a blur. */
        public final float speed;
        public final int itemsPerBlock;
        /** Of its arrows and, until it is dyed, its rails; as BELTS in generate_machine_models.py. */
        public final int colour;
        Tier(float speed, int itemsPerBlock, int colour) { this.speed = speed; this.itemsPerBlock = itemsPerBlock; this.colour = colour; }
        public float spacing() { return 1.0f / itemsPerBlock; }
    }

    public final Tier tier;

    public ConveyorBlock(BlockBehaviour.Properties props, Tier tier) {
        super(props);
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SHAPE, ConveyorShape.STRAIGHT)
                .setValue(IMPORTING, false)
                .setValue(FEET, false)
                .setValue(POWERED, false));
        this.outlines = getShapeForEachState(ConveyorBlock::outline);
        this.slopes = getShapeForEachState(ConveyorBlock::steps);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHAPE, IMPORTING, FEET, POWERED);
    }

    /** How fast this belt is: its Mk., which only a Belt Wall takes from its block state. */
    public Tier tier(BlockState state) { return tier; }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS; // let the held block be placed
        if (!level.isClientSide()) {
            boolean now = !state.getValue(IMPORTING);
            level.setBlockAndUpdate(pos, state.setValue(IMPORTING, now));
            player.sendOverlayMessage(
                    Component.literal("Belt import: " + (now ? "ON" : "OFF")));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = PlacementRotation.facing(ctx);
        // placed against a splitter or merger: follow the direction of the side that was clicked
        Direction flow = BeltJunctionBlock.flowAt(ctx.getLevel(), ctx.getClickedPos(), ctx.getClickedFace().getOpposite());
        boolean chosen = ctx.getPlayer() != null && PlacementRotation.chosen(ctx.getPlayer()) != null;
        if (!chosen && flow != null) facing = flow;
        return fitted(ctx.getLevel(), ctx.getClickedPos(), this.defaultBlockState().setValue(FACING, facing));
    }

    /** A splitter, merger or belt wall can be placed right into a flat belt. Sneak to place it beside the belt instead. */
    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext ctx) {
        ConveyorShape shape = state.getValue(SHAPE);
        return !ctx.isSecondaryUseActive() && ctx.getItemInHand().getItem() instanceof BeltJunctionItem
                && shape != ConveyorShape.ASCENDING && shape != ConveyorShape.DESCENDING;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        // Only when a new belt is placed (not a shape change within same block type)
        if (!level.isClientSide() && !oldState.is(this)) {
            notifyDiagonalBelts(state, level, pos);
            neighborChanged(level.getBlockState(pos), level, pos, this, null, false);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        boolean powered = level.hasNeighborSignal(pos);
        if (!level.isClientSide() && state.is(this) && powered != state.getValue(POWERED)) level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
    }

    /**
     * setBlockAndUpdate only fires updateShape on the 6 directly adjacent blocks.
     * Belt slope relationships are diagonal (one-forward-one-down/up), so those belts
     * are missed. Notify them explicitly so their shapes update correctly.
     *
     * When a belt is placed at {@code pos}:
     *   - The belt behind-and-above may need to become DESCENDING
     *   - The belt behind-and-below may need to become ASCENDING
     *   - The belt forward-and-below may need to become SLOPE_RECEIVE
     */
    private void notifyDiagonalBelts(BlockState state, Level level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos behindAbove = pos.relative(facing.getOpposite()).above();
        BlockPos behindBelow = pos.relative(facing.getOpposite()).below();
        BlockPos forwardBelow = pos.relative(facing).below();
        for (BlockPos diag : new BlockPos[]{behindAbove, behindBelow, forwardBelow}) {
            BlockState diagState = level.getBlockState(diag);
            if (diagState.getBlock() instanceof ConveyorBlock) {
                BlockState fitted = fitted(level, diag, diagState);
                if (fitted != diagState) level.setBlockAndUpdate(diag, fitted);
            }
        }
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess,
                                  BlockPos pos, Direction direction, BlockPos neighborPos,
                                  BlockState neighborState, RandomSource random) {
        BlockState updated = super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        return fitted(level, pos, updated);
    }

    // -------------------------------------------------------------------------
    // Shape auto-detection
    // -------------------------------------------------------------------------

    /** This belt with the shape that suits its neighbours, and feet if it is a slope with ground right under it. */
    public static BlockState fitted(LevelReader level, BlockPos pos, BlockState belt) {
        if (belt.getBlock() instanceof BeltWallBlock) return belt;
        ConveyorShape shape = determineShape(level, pos, belt.getValue(FACING));
        boolean slope = shape == ConveyorShape.ASCENDING || shape == ConveyorShape.DESCENDING;
        return belt.setValue(SHAPE, shape).setValue(FEET,
                slope && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP));
    }

    public static ConveyorShape determineShape(LevelReader level, BlockPos pos, Direction facing) {
        // --- Corner detection (priority over slope) ---
        BlockState left = level.getBlockState(pos.relative(facing.getCounterClockWise()));
        if (left.getBlock() instanceof ConveyorBlock && left.getValue(FACING) == facing.getClockWise()) {
            return ConveyorShape.CORNER_LEFT;
        }
        BlockState right = level.getBlockState(pos.relative(facing.getClockWise()));
        if (right.getBlock() instanceof ConveyorBlock && right.getValue(FACING) == facing.getCounterClockWise()) {
            return ConveyorShape.CORNER_RIGHT;
        }

        // splitters, mergers and machine ports that put items out beside it, unless something already feeds it from behind
        if (!fedFromBehind(level, pos, facing)) {
            if (putsOut(level, pos, facing.getCounterClockWise())) return ConveyorShape.CORNER_LEFT;
            if (putsOut(level, pos, facing.getClockWise())) return ConveyorShape.CORNER_RIGHT;
        }

        // --- Ascending: only when the direct-front slot is free ---
        BlockState frontSame = level.getBlockState(pos.relative(facing));
        if (!(frontSame.getBlock() instanceof ConveyorBlock)) {
            BlockState frontUp = level.getBlockState(pos.relative(facing).above());
            if (frontUp.getBlock() instanceof ConveyorBlock && frontUp.getValue(FACING) == facing) {
                return ConveyorShape.ASCENDING;
            }
        }

        // --- Descending: a same-facing belt above-behind feeds into this position ---
        // Symmetric with ASCENDING: items arrive from the higher belt (Y+1 behind) and
        // exit at the same Y level as this belt.
        BlockState backUp = level.getBlockState(pos.relative(facing.getOpposite()).above());
        if (backUp.getBlock() instanceof ConveyorBlock && backUp.getValue(FACING) == facing) {
            return ConveyorShape.DESCENDING;
        }

        return ConveyorShape.STRAIGHT;
    }

    private static boolean fedFromBehind(LevelReader level, BlockPos pos, Direction facing) {
        BlockPos back = pos.relative(facing.getOpposite());
        return level.getBlockState(back).getBlock() instanceof ConveyorBlock
                || level.getBlockState(back.above()).getBlock() instanceof ConveyorBlock || putsOut(level, pos, facing.getOpposite());
    }

    /** Whether this belt takes items from {@code side}, or would turn to if something there put items out. */
    public static boolean couldTakeFrom(LevelReader level, BlockPos pos, BlockState belt, Direction side) {
        Direction facing = belt.getValue(FACING);
        ConveyorShape shape = belt.getValue(SHAPE);
        Direction entry = shape == ConveyorShape.CORNER_LEFT ? facing.getCounterClockWise() : shape == ConveyorShape.CORNER_RIGHT ? facing.getClockWise() : facing.getOpposite();
        return entry == side || shape == ConveyorShape.STRAIGHT && facing.getAxis() != side.getAxis() && !fedFromBehind(level, pos, facing);
    }

    /** Whether the splitter, merger, machine port or lift on {@code side} of {@code pos} puts items out towards it. */
    private static boolean putsOut(LevelReader level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos.relative(side));
        if (state.getBlock() instanceof LiftBlock) return LiftBlock.isExit(state) && state.getValue(LiftBlock.FACING) == side.getOpposite();
        if (state.getBlock() instanceof BeltJunctionBlock junction) return junction.isOutput(state.getValue(BeltJunctionBlock.FACING), side.getOpposite());
        return state.getBlock() instanceof MachineFrameBlock && state.getValue(MachineFrameBlock.PORT_TYPE) == MachineFrameBlock.PortType.OUTPUT;
    }

    // -------------------------------------------------------------------------
    // Collision shape
    // -------------------------------------------------------------------------

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return outlines.apply(state);
    }

    /** Half a block wide, from the side items enter to the side they leave. */
    private static VoxelShape outline(BlockState state) {
        Direction facing = state.getValue(FACING);
        ConveyorShape shape = state.getValue(SHAPE);
        Direction entry = switch (shape) {
            case CORNER_LEFT -> facing.getCounterClockWise();
            case CORNER_RIGHT -> facing.getClockWise();
            default -> facing.getOpposite();
        };
        boolean slope = shape == ConveyorShape.ASCENDING || shape == ConveyorShape.DESCENDING;
        VoxelShape outline = Shapes.empty();
        for (Direction end : new Direction[]{entry, facing}) {
            int x = end.getStepX() * 4, z = end.getStepZ() * 4;
            // from the middle out to the block's edge
            outline = Shapes.or(outline, box(4 + Math.min(x, 0), 0, 4 + Math.min(z, 0),
                    12 + Math.max(x, 0), slope ? 16 : 5, 12 + Math.max(z, 0)));
        }
        return outline;
    }

    private static boolean isSlope(BlockState state) { return state.getValue(SHAPE) == ConveyorShape.ASCENDING || state.getValue(SHAPE) == ConveyorShape.DESCENDING; }

    /** A slope is walked on and ridden as low steps, from the height of the belt below to that of the one above. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return isSlope(state) ? slopes.apply(state) : super.getCollisionShape(state, level, pos, ctx);
    }

    private static VoxelShape steps(BlockState state) {
        VoxelShape steps = Shapes.empty();
        if (!isSlope(state)) return steps;
        Direction up = state.getValue(SHAPE) == ConveyorShape.ASCENDING ? state.getValue(FACING) : state.getValue(FACING).getOpposite();
        boolean alongX = up.getAxis() == Direction.Axis.X;
        for (int i = 0; i < 4; i++) {
            int from = up.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 4 * i : 12 - 4 * i;
            steps = Shapes.or(steps, alongX ? box(from, 0, 4, from + 4, 7 + 4 * i, 12) : box(4, 0, from, 12, 7 + 4 * i, from + 4));
        }
        return steps;
    }

    /** What the ground leaves of an entity's speed each tick. */
    private static final double SLIDES = 0.6 * 0.91;

    /** Carries whoever stands on it along with the items, unless they sneak. Whoever moves the entity does this: a player's own game, or the server. */
    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!(entity instanceof LivingEntity) || state.getValue(POWERED) || entity.isShiftKeyDown() || !entity.isLocalInstanceAuthoritative()) return;
        Vec3 at = entity.position().subtract(Vec3.atBottomCenterOf(pos));
        Direction facing = state.getValue(FACING), way = switch (state.getValue(SHAPE)) {
            case CORNER_LEFT -> facing.getClockWise();
            case CORNER_RIGHT -> facing.getCounterClockWise();
            default -> facing;
        };
        if (way != facing && at.x * way.getStepX() + at.z * way.getStepZ() >= 0) way = facing; // past the middle of a corner
        double speed = tier(state).speed * (1 - SLIDES);
        // and gently to the middle, so that nobody falls off
        Vec3 aside = way.getAxis() == Direction.Axis.X ? new Vec3(0, 0, at.z) : new Vec3(at.x, 0, 0);
        entity.setDeltaMovement(entity.getDeltaMovement().add(way.getStepX() * speed, 0, way.getStepZ() * speed).subtract(aside.scale(0.1)));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // -------------------------------------------------------------------------
    // Block entity
    // -------------------------------------------------------------------------

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ConveyorBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return createTickerHelper(type, ModBlockEntities.CONVEYOR.get(), ConveyorBlockEntity::clientTick);
        }
        return createTickerHelper(type, ModBlockEntities.CONVEYOR.get(), ConveyorBlockEntity::serverTick);
    }
}
