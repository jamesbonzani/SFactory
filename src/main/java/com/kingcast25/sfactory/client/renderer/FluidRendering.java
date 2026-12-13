package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.item.CanisterItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.color.item.ItemTintSource;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.ARGB;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import com.kingcast25.sfactory.block.entity.FluidBufferBlockEntity;
import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/** How fluids look in pipes and buffers. */
public final class FluidRendering {

    private static final int EMPTY_PIPE = 0xFF1B1E23;

    /** The average colour of each fluid's texture. Chunks are drawn on several threads. */
    private static final Map<Fluid, Integer> TEXTURE_COLORS = new ConcurrentHashMap<>();

    /**
     * The colour behind the windows of a pipe. It becomes part of the chunk, so thousands of pipes cost nothing to draw.
     */
    public static final BlockTintSource PIPE_TINT = new BlockTintSource() {
        @Override
        public int color(BlockState state) { return EMPTY_PIPE; }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            return level.getBlockEntity(pos) instanceof PipeBlockEntity pipe && pipe.shown() != Fluids.EMPTY
                    ? fluidColor(new FluidStack(pipe.shown(), 1)) : EMPTY_PIPE;
        }
    };

    /** The colour behind the window of a canister. */
    public static final ItemTintSource ITEM_TINT = new ItemTintSource() {
        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity holder) {
            FluidStack fluid = CanisterItem.fluid(stack);
            return fluid.isEmpty() ? EMPTY_PIPE : fluidColor(fluid);
        }

        @Override
        public MapCodec<? extends ItemTintSource> type() { return ITEM_TINT_CODEC; }
    };
    public static final MapCodec<ItemTintSource> ITEM_TINT_CODEC = MapCodec.unit(ITEM_TINT);

    private static FluidModel model(Fluid fluid) {
        return Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
    }

    private static int tint(FluidStack stack) {
        FluidTintSource tint = model(stack.getFluid()).fluidTintSource();
        return 0xFF000000 | (tint == null ? -1 : tint.colorAsStack(stack));
    }

    /** One colour for a whole fluid: that of its texture, such as lava, or its tint if the texture is gray, such as water. */
    public static int fluidColor(FluidStack stack) {
        int texture = TEXTURE_COLORS.computeIfAbsent(stack.getFluid(), FluidRendering::textureColor), tint = tint(stack);
        int spread = Math.max(Math.max(ARGB.red(texture), ARGB.green(texture)), ARGB.blue(texture)) - Math.min(Math.min(ARGB.red(texture), ARGB.green(texture)), ARGB.blue(texture));
        return tint == -1 ? texture : spread < 16 ? tint : ARGB.multiply(texture, tint);
    }

    private static int textureColor(Fluid fluid) {
        NativeImage image = model(fluid).stillMaterial().sprite().contents().getOriginalImage();
        long r = 0, g = 0, b = 0, n = 0;
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
            int pixel = image.getPixel(x, y);
            if (ARGB.alpha(pixel) == 0) continue;
            r += ARGB.red(pixel);
            g += ARGB.green(pixel);
            b += ARGB.blue(pixel);
            n++;
        }
        return n == 0 ? -1 : ARGB.color(255, (int) (r / n), (int) (g / n), (int) (b / n));
    }

    /** The fluid in a buffer, as high as it is full. */
    public static class Buffer implements BlockEntityRenderer<FluidBufferBlockEntity, Buffer.State> {

        private static final float IN = 1.5f / 16, BOTTOM = 2f / 16, TOP = 14f / 16;

        public static class State extends BlockEntityRenderState {
            @Nullable TextureAtlasSprite sprite;
            int color;
            float level;
        }

        public Buffer(BlockEntityRendererProvider.Context context) {}

        @Override
        public State createRenderState() { return new State(); }

        @Override
        public void extractRenderState(FluidBufferBlockEntity buffer, State state, float partialTick, Vec3 camera,
                                       @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
            BlockEntityRenderer.super.extractRenderState(buffer, state, partialTick, camera, crumbling);
            FluidStack contents = buffer.contents();
            state.sprite = contents.isEmpty() ? null : model(contents.getFluid()).stillMaterial().sprite();
            if (contents.isEmpty()) return;
            state.color = tint(contents);
            state.level = buffer.level();
        }

        @Override
        public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            TextureAtlasSprite sprite = state.sprite;
            if (sprite == null) return;
            int color = state.color, light = state.lightCoords;
            float top = BOTTOM + (TOP - BOTTOM) * state.level;
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(sprite.atlasLocation()), (entry, vc) -> {
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    // corners of this side, seen from outside
                    float nx = side.getStepX(), nz = side.getStepZ(), r = 0.5f - IN;
                    float x0 = 0.5f + nx * r + nz * -r, z0 = 0.5f + nz * r + nx * r, x1 = 0.5f + nx * r + nz * r, z1 = 0.5f + nz * r - nx * r;
                    float v = sprite.getV(1 - top);
                    vertex(vc, entry, x0, BOTTOM, z0, sprite.getU(IN), sprite.getV(1 - BOTTOM), color, light, nx, 0, nz);
                    vertex(vc, entry, x1, BOTTOM, z1, sprite.getU(1 - IN), sprite.getV(1 - BOTTOM), color, light, nx, 0, nz);
                    vertex(vc, entry, x1, top, z1, sprite.getU(1 - IN), v, color, light, nx, 0, nz);
                    vertex(vc, entry, x0, top, z0, sprite.getU(IN), v, color, light, nx, 0, nz);
                }
                vertex(vc, entry, IN, top, IN, sprite.getU(IN), sprite.getV(IN), color, light, 0, 1, 0);
                vertex(vc, entry, IN, top, 1 - IN, sprite.getU(IN), sprite.getV(1 - IN), color, light, 0, 1, 0);
                vertex(vc, entry, 1 - IN, top, 1 - IN, sprite.getU(1 - IN), sprite.getV(1 - IN), color, light, 0, 1, 0);
                vertex(vc, entry, 1 - IN, top, IN, sprite.getU(1 - IN), sprite.getV(IN), color, light, 0, 1, 0);
            });
        }

        private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color, int light,
                                   float nx, float ny, float nz) {
            vc.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }

    private FluidRendering() {}
}
