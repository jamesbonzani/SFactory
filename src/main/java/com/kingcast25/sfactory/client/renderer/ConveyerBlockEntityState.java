package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.block.ConveyorShape;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.List;

public class ConveyerBlockEntityState extends BlockEntityRenderState {

    public Direction facing = Direction.NORTH;
    public ConveyorShape shape = ConveyorShape.STRAIGHT;
    public List<BeltItemState> items = new ArrayList<>();
    /** True when there is a ConveyorBlockEntity at the output position. Used to decide whether to clamp render progress. */
    public boolean hasNextBelt = false;
    /** When no belt follows, items are rendered no further than this to avoid floating in mid-air. */
    public float renderCap = 1;
    /** What a Belt Meter shows, or null on other belts. */
    public String meter;

    public record BeltItemState(ItemStackRenderState renderState, float progress) {}
}
