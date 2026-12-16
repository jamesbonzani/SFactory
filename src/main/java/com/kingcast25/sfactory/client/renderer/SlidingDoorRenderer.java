package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.building.SlidingDoorBlock;
import com.kingcast25.sfactory.block.entity.SlidingDoorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Draws a Factory Door while it slides, from closed to open on its hinge side or back. */
public class SlidingDoorRenderer implements BlockEntityRenderer<SlidingDoorBlockEntity, SlidingDoorRenderer.State> {

    private static final StandaloneModelKey<BlockStateModelPart> BOTTOM = key("factory_door_bottom_closed"), TOP = key("factory_door_top_closed");

    public static class State extends BlockEntityRenderState {
        boolean moving, upper;
        Direction facing = Direction.NORTH;
        /** Pixels to the side, as the door was placed facing north. */
        float shift;
    }

    public SlidingDoorRenderer(BlockEntityRendererProvider.Context context) {}

    private static StandaloneModelKey<BlockStateModelPart> key(String name) {
        return new StandaloneModelKey<>(() -> SFactory.MODID + ":block/building/" + name);
    }

    public static void registerModels(ModelEvent.RegisterStandalone event) {
        for (StandaloneModelKey<BlockStateModelPart> key : List.of(BOTTOM, TOP)) {
            event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(Identifier.parse(key.getName())));
        }
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(SlidingDoorBlockEntity door, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(door, state, partialTick, camera, crumbling);
        BlockState block = door.getBlockState();
        state.moving = block.getValue(SlidingDoorBlock.MOVING);
        if (!state.moving) return;
        long now = door.getLevel().getGameTime();
        if (door.since == Long.MIN_VALUE) door.since = now;
        float slid = Mth.clamp((now - door.since + partialTick) / SlidingDoorBlock.SLIDE, 0, 1);
        float open = block.getValue(DoorBlock.OPEN) ? slid : 1 - slid;
        state.shift = (block.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT ? -14 : 14) * open;
        state.upper = block.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER;
        state.facing = block.getValue(DoorBlock.FACING);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.moving) return;
        BlockStateModelPart model = Minecraft.getInstance().getModelManager().getStandaloneModel(state.upper ? TOP : BOTTOM);
        if (model == null) return;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.rotateDegrees(Axis.YP, 180 - state.facing.toYRot());
        pose.translate(-0.5 + state.shift / 16, 0, -0.5);
        collector.submitBlockModel(pose, state.upper ? Sheets.translucentBlockItemSheet() : Sheets.cutoutBlockItemSheet(), List.of(model),
                BlockModelRenderState.EMPTY_TINTS, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
