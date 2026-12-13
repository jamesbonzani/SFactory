package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.block.entity.LiftBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Items in a lift: in over the belt at the back, up or down the shaft, and out over the belt at the front. */
public class LiftBER implements BlockEntityRenderer<LiftBlockEntity, LiftBER.State> {

    private static final float BELT_Y = 0.32f;

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        boolean up, entry, exit;
        List<ConveyerBlockEntityState.BeltItemState> items = List.of();
    }

    private final BlockEntityRendererProvider.Context context;

    public LiftBER(BlockEntityRendererProvider.Context context) { this.context = context; }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(LiftBlockEntity lift, State state, float partialTick, Vec3 camera,
                                   @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(lift, state, partialTick, camera, crumbling);
        BlockState block = lift.getBlockState();
        state.facing = block.getValue(LiftBlock.FACING);
        state.up = block.getValue(LiftBlock.UP);
        state.entry = LiftBlock.isEntry(block);
        state.exit = LiftBlock.isExit(block);
        state.items = ConveyorBER.itemStates(context, lift, partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (ConveyerBlockEntityState.BeltItemState item : state.items) {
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
            pose.pushPose();
            pose.translate(0.5 + state.facing.getStepX() * along, y, 0.5 + state.facing.getStepZ() * along);
            pose.rotateDegrees(Axis.YP, -state.facing.toYRot());
            pose.rotateDegrees(Axis.XP, 90);
            pose.scale(0.5f, 0.5f, 0.5f);
            item.renderState().submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
