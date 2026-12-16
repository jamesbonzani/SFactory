package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.entity.Drone;
import com.kingcast25.sfactory.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the drone's item model, which generate_machine_models.py makes at full size. */
public class DroneRenderer extends EntityRenderer<Drone, DroneRenderer.State> {

    public static class State extends EntityRenderState {
        float yRot;
        final ItemStackRenderState body = new ItemStackRenderState();
    }

    private final EntityRendererProvider.Context context;

    public DroneRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
        shadowRadius = 0.8f;
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(Drone drone, State state, float partialTicks) {
        super.extractRenderState(drone, state, partialTicks);
        state.yRot = drone.getYRot(partialTicks);
        context.getItemModelResolver().updateForTopItem(state.body, new ItemStack(ModItems.DRONE.get()), ItemDisplayContext.NONE, drone.level(), null, drone.getId());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, -state.yRot); // the model's front is +z
        pose.translate(0, 0.5, 0); // item models are drawn around their middle
        state.body.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
