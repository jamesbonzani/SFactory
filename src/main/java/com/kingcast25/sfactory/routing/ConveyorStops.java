package com.kingcast25.sfactory.routing;

import com.kingcast25.sfactory.block.MarketBlock;
import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.block.BeltJunctionBlock;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.ConveyorShape;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.routing.ConveyorRouter.Stop;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Works out where a belt can connect to the block a player clicked. Works on both sides. */
public final class ConveyorStops {

    /**
     * Where a belt can leave ({@code out}) or enter the clicked block. Empty if items never go that way,
     * such as into a miner. Clicking one particular port picks only that port.
     */
    public static List<Stop> of(Level level, BlockPos pos, Direction face, boolean out) {
        BlockState state = level.getBlockState(pos);
        List<Stop> stops = new ArrayList<>();

        BlockPos controller = level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame ? frame.controllerPos : pos;
        BlockState machine = level.getBlockState(controller);
        if (machine.getBlock() instanceof AbstractMultiblockControllerBlock block
                && machine.getValue(AbstractMultiblockControllerBlock.FORMED)) {
            MachineFrameBlock.PortType clicked = state.getBlock() instanceof MachineFrameBlock
                    ? state.getValue(MachineFrameBlock.PORT_TYPE) : MachineFrameBlock.PortType.NONE;
            boolean onItemPort = clicked != MachineFrameBlock.PortType.NONE && clicked != MachineFrameBlock.PortType.POWER_IN;
            Direction facing = machine.getValue(AbstractMultiblockControllerBlock.FACING);
            for (MultiblockTemplate.Entry entry : block.getTemplate(machine).entries()) {
                boolean output = entry.role() == MultiblockTemplate.BlockRole.OUTPUT;
                boolean input = entry.role() == MultiblockTemplate.BlockRole.INPUT || entry.role() == MultiblockTemplate.BlockRole.INPUT2;
                if (!(out ? output : input)) continue;
                BlockPos port = controller.offset(MultiblockTemplate.rotateOffset(entry.offset(), facing));
                if (onItemPort && !port.equals(pos)) continue;
                // item ports are on the machine's left and right sides
                BlockPos side = MultiblockTemplate.rotateOffset(new BlockPos(Integer.signum(entry.offset().getX()), 0, 0), facing);
                Direction away = Direction.getApproximateNearest(side.getX(), 0, side.getZ());
                if (out) stops.addAll(outOf(level, port, away));
                else stops.add(beside(port, away, false));
            }
            return stops;
        }
        if (state.getBlock() instanceof MinerBlock) {
            if (out) stops.add(beside(pos, state.getValue(MinerBlock.FACING), true));
            return stops;
        }
        if (state.getBlock() instanceof MarketBlock) {
            Direction front = state.getValue(MarketBlock.FACING);
            if (face.getAxis().isHorizontal() && (face == front) == out) return List.of(beside(pos, face, out));
            for (Direction side : Direction.Plane.HORIZONTAL) if ((side == front) == out) stops.add(beside(pos, side, out));
            return stops;
        }
        if (state.is(ModBlocks.BELT_LINK)) {
            Direction facing = state.getValue(LinkBlock.FACING);
            stops.add(beside(pos, out ? facing : facing.getOpposite(), out));
            return stops;
        }
        if (state.getBlock() instanceof LiftBlock) {
            BlockPos end = LiftBlock.end(level, pos, state.getValue(LiftBlock.UP) == out);
            stops.add(beside(end, level.getBlockState(end).getValue(out ? LiftBlock.FACING : LiftBlock.IN), out));
            return stops;
        }
        if (state.getBlock() instanceof BeltJunctionBlock junction) {
            Direction facing = state.getValue(BeltJunctionBlock.FACING);
            if (face.getAxis().isHorizontal() && junction.isOutput(facing, face) == out) return out ? outOf(level, pos, face) : List.of(beside(pos, face, false));
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (junction.isOutput(facing, side) != out) continue;
                if (out) stops.addAll(outOf(level, pos, side));
                else stops.add(beside(pos, side, false));
            }
            return stops;
        }
        if (state.getBlock() instanceof ConveyorBlock) {
            Direction facing = state.getValue(ConveyorBlock.FACING), left = facing.getCounterClockWise(), right = facing.getClockWise();
            if (out) {
                BlockPos front = pos.relative(facing);
                return List.of(new Stop(front, facing), new Stop(front, left, true), new Stop(front, right, true));
            }
            stops.add(beside(pos, facing.getOpposite(), false));
            // a belt that nothing feeds yet can also be joined from the side, which makes it a corner
            if (state.getValue(ConveyorBlock.SHAPE) == ConveyorShape.STRAIGHT && level.getBlockState(stops.getFirst().pos()).canBeReplaced()) {
                stops.add(beside(pos, left, false));
                stops.add(beside(pos, right, false));
            }
            return stops;
        }
        if (isStorage(level, pos)) {
            if (face.getAxis().isHorizontal()) return List.of(beside(pos, face, out));
            for (Direction side : Direction.Plane.HORIZONTAL) stops.add(beside(pos, side, out));
            return stops;
        }
        // anywhere else: the clicked space, lined up with a port beside it or else in whichever direction suits the route
        List<Stop> port = besidePort(level, pos, face, out);
        if (!port.isEmpty()) return port;
        BlockPos space = space(level, pos, face);
        for (Direction facing : Direction.Plane.HORIZONTAL) stops.add(new Stop(space, facing));
        return stops;
    }

    /** For a click on open ground: how a belt there would connect to the machine, miner, splitter, merger or belt next to it. */
    public static List<Stop> besidePort(Level level, BlockPos pos, Direction face, boolean out) {
        if (!isOpenGround(level, pos)) return List.of();
        BlockPos space = space(level, pos, face);
        List<Stop> stops = new ArrayList<>();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = space.relative(side);
            if (isOpenGround(level, neighbor) || isStorage(level, neighbor)) continue;
            for (Stop stop : of(level, neighbor, side.getOpposite(), out)) if (stop.pos().equals(space)) stops.add(stop);
        }
        return stops;
    }

    private static BlockPos space(Level level, BlockPos pos, Direction face) {
        return level.getBlockState(pos).canBeReplaced() ? pos : pos.relative(face);
    }

    private static boolean isOpenGround(Level level, BlockPos pos) {
        Block block = level.getBlockState(pos).getBlock();
        return !(block instanceof MachineFrameBlock || block instanceof AbstractMultiblockControllerBlock || block instanceof MinerBlock
                || block instanceof BeltJunctionBlock || block instanceof ConveyorBlock || block instanceof LiftBlock) && !isStorage(level, pos);
    }

    /** A chest or similar: it doesn't push items out by itself, so a belt leaving it has to import. */
    public static boolean isStorage(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof Container
                && !(level.getBlockState(pos).getBlock() instanceof MachineFrameBlock || level.getBlockState(pos).getBlock() instanceof MinerBlock
                || level.getBlockState(pos).getBlock() instanceof BeltJunctionBlock || level.getBlockState(pos).getBlock() instanceof ConveyorBlock || level.getBlockState(pos).getBlock() instanceof LiftBlock);
    }

    /** Out of a splitter, merger or machine port: straight on, or turning at once where the belt there would turn by itself. */
    private static List<Stop> outOf(Level level, BlockPos pos, Direction side) {
        BlockPos space = pos.relative(side);
        List<Stop> stops = new ArrayList<>(List.of(new Stop(space, side)));
        for (Direction facing : new Direction[]{side.getClockWise(), side.getCounterClockWise()}) {
            ConveyorShape shape = ConveyorBlock.determineShape(level, space, facing);
            if (shape == ConveyorShape.CORNER_LEFT || shape == ConveyorShape.CORNER_RIGHT) stops.add(new Stop(space, facing, true));
        }
        return stops;
    }

    private static Stop beside(BlockPos pos, Direction side, boolean out) {
        return new Stop(pos.relative(side), out ? side : side.getOpposite());
    }

    private ConveyorStops() {}
}
