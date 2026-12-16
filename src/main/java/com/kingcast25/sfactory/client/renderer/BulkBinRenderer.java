package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.block.BulkBinBlock;
import com.kingcast25.sfactory.block.entity.BulkBinBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** The item a Bulk Bin holds and how many, on its front. */
public class BulkBinRenderer implements BlockEntityRenderer<BulkBinBlockEntity, BulkBinRenderer.State> {

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        final ItemStackRenderState item = new ItemStackRenderState();
        String count = "";
    }

    private final BlockEntityRendererProvider.Context context;

    public BulkBinRenderer(BlockEntityRendererProvider.Context context) { this.context = context; }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(BulkBinBlockEntity bin, State state, float partialTick, Vec3 camera, @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(bin, state, partialTick, camera, crumbling);
        state.facing = bin.getBlockState().getValue(BulkBinBlock.FACING);
        BlockPos front = bin.getBlockPos().relative(state.facing); // the bin itself is dark inside
        state.lightCoords = LightCoordsUtil.pack(bin.getLevel().getBrightness(LightLayer.BLOCK, front), bin.getLevel().getBrightness(LightLayer.SKY, front));
        context.itemModelResolver().updateForTopItem(state.item, bin.item(), ItemDisplayContext.FIXED, bin.getLevel(), null, 0);
        state.count = bin.count() == 0 ? "" : String.valueOf(bin.count());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.count.isEmpty()) return;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.rotateDegrees(Axis.YP, -state.facing.toYRot()); // +z is out of the front now
        pose.translate(0, 0.08, 0.505);
        pose.pushPose();
        pose.scale(0.5f, 0.5f, 0.02f);
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
        Font font = context.font();
        pose.translate(0, -0.3, 0.01);
        pose.scale(1 / 64f, -1 / 64f, 1 / 64f);
        collector.submitText(pose, -font.width(state.count) / 2f, 0, Component.literal(state.count).getVisualOrderText(), false,
                Font.DisplayMode.POLYGON_OFFSET, state.lightCoords, 0xFFFFFFFF, 0, 0);
        pose.popPose();
    }
}
