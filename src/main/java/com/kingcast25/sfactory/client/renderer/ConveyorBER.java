package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.block.entity.BeltMeterBlockEntity;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.ConveyorShape;
import com.kingcast25.sfactory.block.entity.BeltBlockEntity;
import com.kingcast25.sfactory.block.entity.ConveyorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class ConveyorBER implements BlockEntityRenderer<ConveyorBlockEntity, ConveyerBlockEntityState> {

    private final BlockEntityRendererProvider.Context context;

    public ConveyorBER(BlockEntityRendererProvider.Context ctx) {
        this.context = ctx;
    }

    @Override
    public ConveyerBlockEntityState createRenderState() {
        return new ConveyerBlockEntityState();
    }

    @Override
    public void extractRenderState(ConveyorBlockEntity be, ConveyerBlockEntityState state,
                                   float partialTick, Vec3 cameraPos,
                                   @Nullable ModelFeatureRenderer.CrumblingOverlay crumbleOverlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, crumbleOverlay);

        state.facing = be.getBlockState().getValue(ConveyorBlock.FACING);
        state.shape  = be.getBlockState().getValue(ConveyorBlock.SHAPE);
        state.items  = itemStates(context, be, partialTick);
        state.meter  = be instanceof BeltMeterBlockEntity meter ? RecipeInfo.number(meter.perMinute(), false) : null;

        // Determine whether there is a conveyor at the output so the render cap is only applied
        // when items would otherwise float in mid-air at the end of a belt line.
        Direction facing = state.facing;
        ConveyorShape shape = state.shape;
        BlockPos outputPos = switch (shape) {
            case ASCENDING -> be.getBlockPos().relative(facing).above();
            default        -> be.getBlockPos().relative(facing);
        };
        Level level = be.getLevel();
        state.renderCap = 1 - be.tier().spacing() / 2;
        state.hasNextBelt = level != null && (level.getBlockEntity(outputPos) instanceof BeltBlockEntity
                || level.getBlockState(outputPos.below()).getBlock() instanceof ConveyorBlock
                && level.getBlockState(outputPos.below()).getValue(ConveyorBlock.SHAPE) == ConveyorShape.DESCENDING);
    }

    static List<ConveyerBlockEntityState.BeltItemState> itemStates(BlockEntityRendererProvider.Context context, BeltBlockEntity be, float partialTick) {
        List<ConveyerBlockEntityState.BeltItemState> items = new ArrayList<>();
        int seed = (int) be.getBlockPos().asLong();

        for (int i = 0; i < be.items.size(); i++) {
            BeltBlockEntity.BeltItem beltItem = be.items.get(i);
            ItemStack stack = beltItem.stack;
            if (stack.isEmpty()) continue;

            float progress = Mth.lerp(partialTick, beltItem.prevProgress, beltItem.progress);

            ItemStackRenderState itemState = new ItemStackRenderState();
            context.itemModelResolver().updateForTopItem(
                    itemState, stack, ItemDisplayContext.GROUND,
                    be.getLevel(), null, seed + i
            );

            items.add(new ConveyerBlockEntityState.BeltItemState(itemState, progress));
        }
        return items;
    }

    @Override
    public void submit(ConveyerBlockEntityState state, PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (state.meter != null) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            String unit = RecipeInfo.unit(false).trim();
            for (Direction side : List.of(state.facing.getClockWise(), state.facing.getCounterClockWise())) {
                MeterText.draw(poseStack, collector, context.font(), side, Direction.UP, 0.5f, new Vector3f(0, -1 / 16f, 0), 0.45f, state.meter, unit);
            }
            MeterText.draw(poseStack, collector, context.font(), Direction.UP, state.facing, 6 / 16f, new Vector3f(), 0.55f, state.meter, unit);
            poseStack.popPose();
        }

        Direction facing = state.facing;
        ConveyorShape shape = state.shape;

        for (ConveyerBlockEntityState.BeltItemState beltItem : state.items) {
            // When a next belt exists, use the true progress so transfers are seamless (no jump).
            // When the line ends, cap so items don't visually float past the block face.
            float progress = state.hasNextBelt
                    ? beltItem.progress()
                    : Math.min(beltItem.progress(), state.renderCap);

            float dx, dz, dy;
            float baseY = 0.32f;

            // Yaw angle: corner shapes interpolate between entry and exit direction.
            // Negative, because toYRot turns clockwise seen from above and YP turns the other way.
            float yaw;
            if (shape == ConveyorShape.CORNER_LEFT || shape == ConveyorShape.CORNER_RIGHT) {
                Direction entryDir = (shape == ConveyorShape.CORNER_LEFT)
                        ? facing.getCounterClockWise()
                        : facing.getClockWise();
                float entryYaw = -entryDir.getOpposite().toYRot(); // entryDir is where items come from
                float delta = Mth.wrapDegrees(-facing.toYRot() - entryYaw);
                yaw = entryYaw + delta * progress;
            } else {
                yaw = -facing.toYRot();
            }

            switch (shape) {
                case CORNER_LEFT, CORNER_RIGHT -> {
                    Direction entryDir = (shape == ConveyorShape.CORNER_LEFT)
                            ? facing.getCounterClockWise()
                            : facing.getClockWise();

                    // Full block traversal: entry face → center → exit face
                    float entryDx = entryDir.getStepX() * 0.5f;
                    float entryDz = entryDir.getStepZ() * 0.5f;
                    float exitDx  = facing.getStepX()   * 0.5f;
                    float exitDz  = facing.getStepZ()   * 0.5f;

                    if (progress <= 0.5f) {
                        float t = progress * 2f;
                        dx = Mth.lerp(t, entryDx, 0f);
                        dz = Mth.lerp(t, entryDz, 0f);
                    } else {
                        float t = (progress - 0.5f) * 2f;
                        dx = Mth.lerp(t, 0f, exitDx);
                        dz = Mth.lerp(t, 0f, exitDz);
                    }
                    dy = 0f;
                }
                case ASCENDING -> {
                    float pos = progress - 0.5f;
                    dx = facing.getStepX() * pos;
                    dz = facing.getStepZ() * pos;
                    dy = progress;   // tracks step surface: Y 0.25→1.25
                    baseY = 0.34f;           // raised slightly to account for 45° tilt
                }
                case DESCENDING -> {
                    float pos = progress - 0.5f;
                    dx = facing.getStepX() * pos;
                    dz = facing.getStepZ() * pos;
                    dy = (1f - progress);  // tracks step surface: Y 1.25→0.25
                    baseY = 0.34f;
                }
                default -> {  // STRAIGHT
                    float pos = progress - 0.5f;
                    dx = facing.getStepX() * pos;
                    dz = facing.getStepZ() * pos;
                    dy = 0f;
                }
            }

            poseStack.pushPose();
            poseStack.translate(0.5 + dx, baseY + dy, 0.5 + dz);
            // Transform order (last mulPose = innermost = applied first to vertex):
            //   XP(90°)   → lay item flat
            //   XP(±45°)  → tilt along slope (ascending/descending only)
            //   YP(yaw)   → turn so that +z, the item's far end, points in the travel direction
            poseStack.rotateDegrees(Axis.YP, yaw);
            if (shape == ConveyorShape.ASCENDING) {
                poseStack.rotateDegrees(Axis.XP, -45.0f);
            } else if (shape == ConveyorShape.DESCENDING) {
                poseStack.rotateDegrees(Axis.XP, 45.0f);
            }
            poseStack.rotateDegrees(Axis.XP, 90.0f);

            // Scale to 50% of GROUND context size — so that four fit on a block
            poseStack.scale(0.5f, 0.5f, 0.5f);

            beltItem.renderState().submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }
}
