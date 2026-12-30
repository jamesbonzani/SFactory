package com.kingcast25.sfactory.client.renderer;

import static com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity.*;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.world.AlienTrade;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.jspecify.annotations.Nullable;

/**
 * Draws everything of a Launch Pad that its block model has no room for: the plates, the tower with its arms, and the rocket wherever it is.
 * Parts are models of up to three blocks, from {@code generate_machine_models.py}, stacked here. North is the front.
 */
public class LaunchPadRenderer implements BlockEntityRenderer<LaunchPadBlockEntity, LaunchPadRenderer.State> {

    private static final StandaloneModelKey<BlockStateModelPart> CORNER = key("launch_corner"), PORT_IN = key("launch_port_in"), PORT_OUT = key("launch_port_out"),
            PORT_FLUID = key("launch_port_fluid"), BASE = key("launch_base"), TOWER = key("launch_tower"), ARM = key("launch_arm"), LAMP = key("launch_lamp"), LAMP_LIT = key("launch_lamp_lit"),
            ENGINE = key("rocket_engine"), BODY = key("rocket_body"), NOSE = key("rocket_nose"), BOOSTER = key("rocket_booster"), BOOSTER_TOP = key("rocket_booster_top");
    /** Middle of a booster beside the middle of the rocket, in blocks. */
    private static final float BESIDE = 1.25f;
    /** The satellite crosses the sky once in this time. */
    private static final int ORBIT = 2_400;

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        boolean mirrored, formed, boosters;
        /** Time of the flight, or -1 while it stands. */
        double t;
        float time;
        int light;
    }

    public LaunchPadRenderer(BlockEntityRendererProvider.Context context) {}

    private static StandaloneModelKey<BlockStateModelPart> key(String name) { return new StandaloneModelKey<>(() -> SFactory.MODID + ":" + name); }

    public static void registerModels(ModelEvent.RegisterStandalone event) {
        for (StandaloneModelKey<BlockStateModelPart> key : List.of(CORNER, PORT_IN, PORT_OUT, PORT_FLUID, BASE, TOWER, ARM, LAMP, LAMP_LIT, ENGINE, BODY, NOSE, BOOSTER, BOOSTER_TOP)) {
            event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(Identifier.parse(key.getName()).withPrefix("block/")));
        }
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public boolean shouldRenderOffScreen() { return true; }

    @Override
    public int getViewDistance() { return 512; }

    @Override
    public AABB getRenderBoundingBox(LaunchPadBlockEntity pad) { return AABB.INFINITE; }

    @Override
    public void extractRenderState(LaunchPadBlockEntity pad, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(pad, state, partialTick, camera, crumbling);
        state.facing = pad.getBlockState().getValue(AbstractMultiblockControllerBlock.FACING);
        state.mirrored = pad.getBlockState().getValue(AbstractMultiblockControllerBlock.MIRRORED);
        state.formed = pad.getBlockState().getValue(AbstractMultiblockControllerBlock.FORMED);
        state.t = pad.flight(partialTick);
        state.boosters = state.t < 0 ? pad.isFueled() : state.t < BOOSTERS_DROP;
        state.time = pad.getLevel().getGameTime() % 24_000 + partialTick;
        state.light = LightCoordsUtil.getLightCoords(pad.getLevel(), pad.getBlockPos().above());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        if (!state.formed) return;
        double t = state.t;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.rotateDegrees(Axis.YP, 180 - state.facing.toYRot());

        boolean blink = t >= 0 && (t < GONE || t > IN_SIGHT) && state.time % 10 < 5;
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.rotateDegrees(Axis.YP, 90 * i);
            part(state, pose, out, CORNER, 0.5f, 0, 0.5f, state.light);
            part(state, pose, out, blink ? LAMP_LIT : LAMP, 0.5f, 0, 0.5f, blink ? LightCoordsUtil.FULL_BRIGHT : state.light);
            pose.popPose();
        }
        int side = state.mirrored ? -1 : 1;
        part(state, pose, out, PORT_IN, -2.5f * side - 0.5f + 0.5f * side, 0, -2.5f, state.light);
        part(state, pose, out, PORT_FLUID, -0.5f, 0, -2.5f, state.light);
        part(state, pose, out, PORT_OUT, 1.5f * side - 0.5f + 0.5f * side, 0, -2.5f, state.light);
        part(state, pose, out, BASE, -0.5f, 0, 2.5f, state.light);
        for (int y = 2; y < 12; y++) part(state, pose, out, TOWER, -0.5f, y, 2.5f, state.light);

        // the arms swing away before the engines start, and come back once it stands
        double open = t < 0 ? 0 : t < STANDS ? Mth.clamp((t - 100) / 50, 0, 1) : 1 - Mth.clamp((t - STANDS) / 50, 0, 1);
        for (int y : new int[]{5, 9}) {
            pose.pushPose();
            pose.translate(0, y, 2.5);
            pose.rotateDegrees(Axis.YP, 100 * Mth.smoothstep((float) open));
            part(state, pose, out, ARM, -0.5f, 0, -1.65f, state.light);
            pose.popPose();
        }

        double height = height(t);
        if (!Double.isNaN(height)) {
            float burn = LaunchEffects.burn(t);
            int light = height > 4 ? LightCoordsUtil.withBlock(LightCoordsUtil.FULL_SKY, LightCoordsUtil.block(state.light)) : state.light;
            pose.pushPose();
            float tremble = burn > 0 && height < 20 ? 0.02f : 0;
            pose.translate(tremble * Mth.sin(state.time * 5), 1 + height, tremble * Mth.cos(state.time * 7));
            part(state, pose, out, ENGINE, -0.5f, 1, -0.5f, light);
            part(state, pose, out, BODY, -0.5f, 4, -0.5f, light);
            part(state, pose, out, BODY, -0.5f, 7, -0.5f, light);
            part(state, pose, out, NOSE, -0.5f, 10, -0.5f, light);
            if (burn > 0) flame(state, pose, out, 0, 0.55f, burn * (t < GONE ? 7 : 4));
            for (int x = -1; x <= 1 && state.boosters; x += 2) {
                booster(state, pose, out, x * BESIDE, 0, light);
                if (burn > 0) flame(state, pose, out, x * BESIDE, 0.28f, burn * 4);
            }
            pose.popPose();
        }
        // the boosters tumble down beside the pad
        double fall = t - BOOSTERS_DROP;
        if (fall >= 0 && fall < 120) {
            double up = 0.0007 * (2 * (BOOSTERS_DROP - LIFTOFF) + 3 * Mth.square(BOOSTERS_DROP - LIFTOFF) / 80.0), y = height(BOOSTERS_DROP) + up * fall - 0.02 * fall * fall;
            for (int x = -1; x <= 1 && y > -4; x += 2) {
                pose.pushPose();
                pose.translate(x * (BESIDE + 0.14 * fall), 1 + y + 3, 0);
                pose.rotateDegrees(Axis.ZP, (float) (-x * 2.2 * fall));
                pose.translate(0, -3, 0);
                booster(state, pose, out, 0, 0, LightCoordsUtil.FULL_SKY);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    private static void booster(State state, PoseStack pose, SubmitNodeCollector out, float x, float y, int light) {
        part(state, pose, out, BOOSTER, x - 0.5f, y + 1, -0.5f, light);
        part(state, pose, out, BOOSTER_TOP, x - 0.5f, y + 4, -0.5f, light);
    }

    /** x, y and z are where the corner of the model's own block goes. */
    private static void part(State state, PoseStack pose, SubmitNodeCollector out, StandaloneModelKey<BlockStateModelPart> key, float x, float y, float z, int light) {
        BlockStateModelPart model = Minecraft.getInstance().getModelManager().getStandaloneModel(key);
        if (model == null) return;
        pose.pushPose();
        pose.translate(x, y, z);
        out.submitBlockModel(pose, Sheets.cutoutBlockItemSheet(), List.of(model), BlockModelRenderState.EMPTY_TINTS, light, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    /** Four cones inside each other below a nozzle, orange outside and white inside, that flicker. */
    private static void flame(State state, PoseStack pose, SubmitNodeCollector out, float x, float radius, float length) {
        int[] colors = {0x50FF5A14, 0x70FF8C28, 0x90FFC850, 0xC0FFF5DC};
        out.submitCustomGeometry(pose, RenderTypes.debugQuads(), (last, vc) -> {
            for (int layer = 0; layer < colors.length; layer++) {
                float part = 1 - 0.23f * layer, flicker = 1 + 0.12f * Mth.sin(state.time * (3 + layer) + x);
                float top = radius * part, wide = radius * part * 1.5f, middle = -length * part * 0.3f, bottom = -length * part * flicker;
                for (int i = 0; i < 8; i++) {
                    float a = Mth.TWO_PI * i / 8, b = Mth.TWO_PI * (i + 1) / 8;
                    quad(last, vc, x, top, 0.1f, wide, middle, a, b, colors[layer], colors[layer]);
                    quad(last, vc, x, wide, middle, 0.02f, bottom, a, b, colors[layer], colors[layer] & 0xFFFFFF);
                }
            }
        });
    }

    /** One side of a cone. */
    private static void quad(PoseStack.Pose last, VertexConsumer vc, float x, float r0, float y0, float r1, float y1, float a, float b, int c0, int c1) {
        float[][] corners = {{r0, y0, a}, {r0, y0, b}, {r1, y1, b}, {r1, y1, a}};
        for (float[] corner : corners) {
            vc.addVertex(last, x + corner[0] * Mth.cos(corner[2]), corner[1], corner[0] * Mth.sin(corner[2])).setColor(corner[0] == r0 && corner[1] == y0 ? c0 : c1);
        }
    }

    // ---------------------------------------------------------------- around the player

    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        double shake = LaunchEffects.shakeAt(mc.level, mc.player.position()) * mc.options.screenEffectScale().get(), time = mc.level.getGameTime() % 24_000 + event.getPartialTick();
        if (shake <= 0) return;
        event.setPitch(event.getPitch() + (float) (shake * 1.2 * Math.sin(time * 2.9)));
        event.setYaw(event.getYaw() + (float) (shake * 0.9 * Math.sin(time * 3.7)));
        event.setRoll(event.getRoll() + (float) (shake * 1.4 * Math.sin(time * 2.3)));
    }

    /** A bright point with two wings that crosses the night sky, once somebody has launched a satellite. */
    public static void onSubmitGeometry(SubmitCustomGeometryEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || level.dimension() != Level.OVERWORLD || !level.getData(AlienTrade.SATELLITE.get())) return;
        float night = event.getLevelRenderState().skyRenderState.starBrightness * 2;
        double way = (level.getGameTime() % ORBIT + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)) / ORBIT * Math.PI;
        if (night <= 0.05f) return;
        // close to the end of what is drawn, so that hills hide it, but before the fog
        double far = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16 * 0.8, size = far * 0.006;
        Vec3 to = new Vec3(Math.cos(way), Math.sin(way) * 0.9, 0.45 * Math.sin(way) + 0.1).normalize(), along = new Vec3(0, 0, 1).cross(to).normalize(), across = along.cross(to);
        int alpha = (int) (255 * Math.min(1, night) * (0.85 + 0.15 * Math.sin(level.getGameTime() * 0.4)));
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), RenderTypes.lightning(), (last, vc) -> {
            spot(last, vc, to.scale(far), along.scale(size), across.scale(size), alpha << 24 | 0xFFFFFF);
            spot(last, vc, to.scale(far), along.scale(size * 0.5), across.scale(size * 3), alpha / 2 << 24 | 0x9CC8FF);
        });
    }

    private static void spot(PoseStack.Pose last, VertexConsumer vc, Vec3 middle, Vec3 a, Vec3 b, int color) {
        Vec3[] corners = {middle.add(a).add(b), middle.add(a).subtract(b), middle.subtract(a).subtract(b), middle.subtract(a).add(b)};
        for (int i = 0; i < 8; i++) {
            Vec3 at = corners[i < 4 ? i : 7 - i];
            vc.addVertex(last, (float) at.x, (float) at.y, (float) at.z).setColor(color);
        }
    }
}
