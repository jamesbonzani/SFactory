package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.RunningEffects;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.init.ModBlocks;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The parts of a building that move while it runs. Its {@code _lit} model leaves them out; while it stands still they are in
 * its normal model and nothing is drawn here.
 */
public class MovingPartsRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, MovingPartsRenderer.State> {

    private static final StandaloneModelKey<BlockStateModelPart> RAM = key("constructor_ram"), ARM = key("assembler_arm"),
            COLLAR = key("manufacturer_collar"), DRILL = key("miner_drill"), PISTON = key("oil_extractor_piston");

    public static class State extends BlockEntityRenderState {
        @Nullable Block block;
        Direction facing = Direction.NORTH;
        /** How far the stroke is, from 0 to 1. */
        float stroke;
    }

    public MovingPartsRenderer(BlockEntityRendererProvider.Context context) {}

    private static StandaloneModelKey<BlockStateModelPart> key(String name) {
        return new StandaloneModelKey<>(() -> SFactory.MODID + ":" + name);
    }

    public static void registerModels(ModelEvent.RegisterStandalone event) {
        for (StandaloneModelKey<BlockStateModelPart> key : List.of(RAM, ARM, COLLAR, DRILL, PISTON)) {
            Identifier name = Identifier.parse(key.getName());
            event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(name.withPrefix("block/")));
        }
    }

    @Override
    public State createRenderState() { return new State(); }

    /** The parts are outside the controller's own block. */
    @Override
    public AABB getRenderBoundingBox(T be) { return new AABB(be.getBlockPos()).inflate(2); }

    @Override
    public void extractRenderState(T be, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, camera, crumbling);
        BlockState block = be.getBlockState();
        state.block = block.getValue(Running.LIT) ? block.getBlock() : null;
        state.facing = block.getValueOrElse(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        state.stroke = (RunningEffects.tickOf(be.getLevel(), be.getBlockPos(), RunningEffects.STROKE) + partialTick) / RunningEffects.STROKE;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.block == null) return;
        float wave = Mth.sin(state.stroke * Mth.TWO_PI);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.rotateDegrees(Axis.YP, 180 - state.facing.toYRot());
        pose.translate(-0.5, 0, -0.5);
        if (state.block == ModBlocks.CONSTRUCTOR_MK1.get()) {
            part(state, pose, collector, RAM, 0, -3 * press(state.stroke), 0);
        } else if (state.block == ModBlocks.ASSEMBLER_MK1.get()) {
            for (int side = -1; side <= 1; side += 2) {
                pose.pushPose();
                pose.translate((8 + 6 * side) / 16f, 21 / 16f, -3 / 16f);
                pose.rotateDegrees(Axis.ZP, side * (-22.5f - 14 * wave));
                part(state, pose, collector, ARM, 0, 0, 0);
                pose.popPose();
            }
        } else if (state.block == ModBlocks.MANUFACTURER.get()) {
            part(state, pose, collector, COLLAR, 0, 1.8f * wave, 0);
            part(state, pose, collector, COLLAR, 9, -1.8f * wave, 0);
        } else if (state.block == ModBlocks.OIL_EXTRACTOR.get()) {
            part(state, pose, collector, PISTON, 0, -0.8f + 0.8f * wave, 0);
            part(state, pose, collector, PISTON, 11, -0.8f - 0.8f * wave, 11);
        } else if (state.block instanceof MinerBlock) {
            pose.translate(0.5, 0, 10.5 / 16);
            pose.rotateDegrees(Axis.YP, -720 * state.stroke);
            part(state, pose, collector, DRILL, 0, 0, 0);
        }
        pose.popPose();
    }

    /** Falls fast, stays down for a moment and goes up slowly. 1 is down. */
    private static float press(float stroke) {
        float hit = (float) RunningEffects.HIT / RunningEffects.STROKE;
        if (stroke < hit) return Mth.square(Mth.clamp((stroke - hit + 0.1f) / 0.1f, 0, 1));
        return 1 - Mth.clamp((stroke - hit - 0.1f) / 0.35f, 0, 1);
    }

    /** x, y and z are in pixels. */
    private static void part(State state, PoseStack pose, SubmitNodeCollector collector, StandaloneModelKey<BlockStateModelPart> key, float x, float y, float z) {
        BlockStateModelPart model = Minecraft.getInstance().getModelManager().getStandaloneModel(key);
        if (model == null) return;
        pose.pushPose();
        pose.translate(x / 16, y / 16, z / 16);
        collector.submitBlockModel(pose, Sheets.cutoutBlockItemSheet(), List.of(model), BlockModelRenderState.EMPTY_TINTS, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
