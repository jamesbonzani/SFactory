package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.entity.Truck;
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
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the truck's item model, which generate_machine_models.py makes at full size, centred on the truck. */
public class TruckRenderer extends EntityRenderer<Truck, TruckRenderer.State> {

    public static class State extends EntityRenderState {
        float yRot, hurtTime, damage;
        int hurtDir;
        final ItemStackRenderState body = new ItemStackRenderState();
    }

    private final EntityRendererProvider.Context context;

    public TruckRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
        shadowRadius = 1.2f;
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(Truck truck, State state, float partialTicks) {
        super.extractRenderState(truck, state, partialTicks);
        state.yRot = truck.getYRot(partialTicks);
        state.hurtTime = truck.getHurtTime() - partialTicks;
        state.hurtDir = truck.getHurtDir();
        state.damage = Math.max(0, truck.getDamage() - partialTicks);
        context.getItemModelResolver().updateForTopItem(state.body, new ItemStack(ModItems.TRUCK.get()), ItemDisplayContext.NONE, truck.level(), null, truck.getId());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, -state.yRot); // the model's front is +z, where a truck with no turn drives
        if (state.hurtTime > 0) pose.rotateDegrees(Axis.ZP, Mth.sin(state.hurtTime) * state.hurtTime * state.damage / 10 * state.hurtDir);
        pose.translate(0, 0.5, 0); // item models are drawn around their middle
        state.body.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
