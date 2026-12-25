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
import java.util.List;

/** The Conveyor Planner's twin for pipes. Its pipes only join each other and what was clicked, not other pipes along the way. */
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
        BlockPos from = player.level().getBlockState(start).canBeReplaced() ? start : start.relative(startFace);
        List<BlockPos> cells = cells(player, from, vertical, ConveyorRouter.MAX_PATH);
        return cells.isEmpty() ? null : new ConveyorRoute(cells, Collections.nCopies(cells.size(), Direction.NORTH), Collections.nCopies(cells.size(), 0));
    }

    @Override
    protected void place(Level level, ItemStack stack, ConveyorRoute route, BlockPos start, BlockPos end) {
        for (int i = 0; i < route.length(); i++) {
            BlockPos pos = route.positions().get(i);
            BlockState state = blocks().get(getTier(stack)).defaultBlockState();
            for (Direction side : Direction.values()) {
                BlockPos beside = pos.relative(side);
                boolean inRoute = i > 0 && beside.equals(route.positions().get(i - 1))
                        || i < route.length() - 1 && beside.equals(route.positions().get(i + 1));
                boolean clicked = i == 0 && beside.equals(start) || i == route.length() - 1 && beside.equals(end);
                if (inRoute || clicked && PipeBlock.fits(level, beside, side)) state = state.setValue(PipeBlock.SIDES.get(side), true);
            }
            level.setBlockAndUpdate(pos, state);
        }
    }
}
