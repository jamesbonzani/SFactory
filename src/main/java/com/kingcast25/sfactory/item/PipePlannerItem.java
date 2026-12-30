package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.PipeBlock;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.routing.ConveyorRoute;
import com.kingcast25.sfactory.routing.ConveyorRouter;
import com.kingcast25.sfactory.routing.PipeRouter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The Conveyor Planner's twin for pipes. Its pipes join each other and what is at both ends, not other pipes along the way. */
public class PipePlannerItem extends ConveyorPlannerItem {

    public PipePlannerItem(Properties props) {
        super(props);
    }

    @Override
    protected List<Block> blocks() { return List.of(ModBlocks.PIPE.get(), ModBlocks.PIPE_MK2.get()); }

    @Override
    protected String noun() { return "pipe"; }

    @Override
    protected @Nullable ConveyorRoute route(Player player, ItemStack stack, BlockPos start, Direction startFace, BlockPos end, Direction endFace) {
        return PipeRouter.route(player.level(), start, startFace, end, endFace, getMode(stack));
    }

    @Override
    protected @Nullable ConveyorRoute line(Player player, BlockPos start, Direction startFace, boolean vertical) {
        BlockPos from = PipeRouter.stops(player.level(), start, startFace, true).stream().min(Comparator.comparingInt(start.relative(startFace)::distManhattan)).orElse(null);
        if (from == null) return null;
        List<BlockPos> cells = cells(player, from, vertical, ConveyorRouter.MAX_PATH);
        return cells.isEmpty() ? null : new ConveyorRoute(cells, Collections.nCopies(cells.size(), Direction.NORTH), Collections.nCopies(cells.size(), 0));
    }

    @Override
    protected void place(Level level, ItemStack stack, ConveyorRoute route, BlockPos start, BlockPos end) {
        List<BlockPos> cells = route.positions();
        int last = cells.size() - 1;
        for (int i = 0; i <= last; i++) {
            BlockPos pos = cells.get(i);
            Set<Direction> open = new HashSet<>();
            if (i == 0) open.addAll(PipeRouter.joins(level, pos, start, last > 0 ? cells.get(1) : end));
            if (i == last) open.addAll(PipeRouter.joins(level, pos, end, last > 0 ? cells.get(last - 1) : start));
            BlockState state = blocks().get(getTier(stack)).defaultBlockState();
            for (Direction side : Direction.values()) {
                BlockPos beside = pos.relative(side);
                boolean inRoute = i > 0 && beside.equals(cells.get(i - 1)) || i < last && beside.equals(cells.get(i + 1));
                if (inRoute || open.contains(side)) state = state.setValue(PipeBlock.SIDES.get(side), true);
            }
            level.setBlockAndUpdate(pos, state);
        }
    }
}
