package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.block.InlinePipeBlock;
import com.kingcast25.sfactory.block.entity.PipeMeterBlockEntity;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** The flow through a Pipe Meter, on its sides and top. */
public class PipeMeterRenderer implements BlockEntityRenderer<PipeMeterBlockEntity, PipeMeterRenderer.State> {

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        String number = "";
    }

    private final BlockEntityRendererProvider.Context context;

    public PipeMeterRenderer(BlockEntityRendererProvider.Context context) { this.context = context; }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(PipeMeterBlockEntity meter, State state, float partialTick, Vec3 camera, @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(meter, state, partialTick, camera, crumbling);
        state.facing = meter.getBlockState().getValue(InlinePipeBlock.FACING);
        state.number = RecipeInfo.number(meter.flow(), true);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        String unit = RecipeInfo.unit(true).trim();
        Vector3f body = new Vector3f(state.facing.getStepX(), state.facing.getStepY(), state.facing.getStepZ()).mul(-1.5f / 16); // the body sits towards the inlet
        for (Direction face : Direction.values()) {
            if (face.getAxis() == state.facing.getAxis() || face == Direction.DOWN) continue;
            Direction up = face.getAxis().isHorizontal() ? Direction.UP : state.facing;
            MeterText.draw(pose, collector, context.font(), face, up, 5 / 16f, body, up == state.facing ? 0.55f : 0.4f, state.number, unit);
        }
        pose.popPose();
    }
}
