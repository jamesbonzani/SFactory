package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.block.entity.LiftBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Items in a lift: in over the belt on the side IN, up or down the shaft on a platform for two, and out over the belt on the side FACING. */
public class LiftBER implements BlockEntityRenderer<LiftBlockEntity, LiftBER.State> {

    private static final float BELT_Y = 0.32f;
    /** How far the middle of an item is above what it lies on. */
    private static final float ITEM_HEIGHT = 0.07f;
    /** The two items of a pair lie this far before and behind the middle. */
    private static final float PAIR_OFFSET = 0.125f;

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH, in = Direction.SOUTH;
        boolean up, entry, exit;
        List<ConveyerBlockEntityState.BeltItemState> items = List.of();
        final ItemStackRenderState platform = new ItemStackRenderState();
    }

    private final BlockEntityRendererProvider.Context context;

    /** Not a real item, only a way to draw the platform's model. Made on first use: renderers load before items have components. */
    private @Nullable ItemStack platform;

    public LiftBER(BlockEntityRendererProvider.Context context) { this.context = context; }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(LiftBlockEntity lift, State state, float partialTick, Vec3 camera,
                                   @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(lift, state, partialTick, camera, crumbling);
        BlockState block = lift.getBlockState();
        state.facing = block.getValue(LiftBlock.FACING);
        state.in = block.getValue(LiftBlock.IN);
        state.up = block.getValue(LiftBlock.UP);
        state.entry = LiftBlock.isEntry(block);
        state.exit = LiftBlock.isExit(block);
        state.items = ConveyorBER.itemStates(context, lift, partialTick);
        if (platform == null) {
            platform = new ItemStack(Items.STONE);
            platform.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(SFactory.MODID, "lift_platform"));
        }
        context.itemModelResolver().updateForTopItem(state.platform, platform, ItemDisplayContext.NONE, lift.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int i = 0; i < state.items.size(); i++) {
            ConveyerBlockEntityState.BeltItemState item = state.items.get(i);
            boolean second = i > 0 && state.items.get(i - 1).progress() == item.progress();
            float p = item.progress(), along = 0, y = state.up ? p : 1 - p;
            if (state.entry && (state.exit || p < 0.5f)) {
                along = p - 0.5f;
                y = BELT_Y;
            } else if (state.entry) {
                y = Mth.lerp(p * 2 - 1, BELT_Y, state.up ? 1 : 0);
            } else if (state.exit) {
                along = Math.max(0, p - 0.5f);
                y = Mth.lerp(Math.min(1, p * 2), state.up ? 0 : 1, BELT_Y);
            }
            boolean inShaft = along == 0 && !(state.entry && state.exit);
            if (inShaft && !second) {
                pose.pushPose();
                pose.translate(0.5, y - ITEM_HEIGHT, 0.5);
                pose.rotateDegrees(Axis.YP, 180 - state.facing.toYRot());
                state.platform.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
            pose.pushPose();
            along += second ? -PAIR_OFFSET : PAIR_OFFSET;
            // before the middle it comes from the side IN, after it goes to the side FACING
            Direction side = along < 0 ? state.in : state.facing, travel = along < 0 ? state.in.getOpposite() : state.facing;
            float off = Math.abs(along);
            pose.translate(0.5 + side.getStepX() * off, y, 0.5 + side.getStepZ() * off);
            pose.rotateDegrees(Axis.YP, -travel.toYRot());
            pose.rotateDegrees(Axis.XP, 90);
            pose.scale(0.5f, 0.5f, 0.5f);
            item.renderState().submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
