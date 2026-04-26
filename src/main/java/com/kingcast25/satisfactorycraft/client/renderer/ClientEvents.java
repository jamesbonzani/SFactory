package com.kingcast25.satisfactorycraft.client.renderer;

import com.kingcast25.satisfactorycraft.block.MultiblockTemplate;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplates;
import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.satisfactorycraft.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.satisfactorycraft.item.BuildGunItem;
import com.kingcast25.satisfactorycraft.item.ConveyorPlannerItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public class ClientEvents {

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent.AfterTranslucentBlocks event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        PoseStack pose = event.getPoseStack();
        Vec3 camPos = event.getLevelRenderState().cameraRenderState.pos;

        ItemStack held = player.getMainHandItem();

        // Build Gun: red multiblock preview
        if (held.getItem() instanceof BuildGunItem) {
            int idx = BuildGunItem.getTemplateIndex(held);
            MultiblockTemplate template = MultiblockTemplates.ALL.get(idx);
            if (template != null) {
                HitResult hit = player.pick(20.0, 0.0f, false);
                if (hit.getType() == HitResult.Type.BLOCK) {
                    BlockHitResult blockHit = (BlockHitResult) hit;
                    BlockPos controllerPos = blockHit.getBlockPos().relative(blockHit.getDirection());
                    int minY = template.entries().stream().mapToInt(e -> e.offset().getY()).min().orElse(0);
                    if (minY < 0) controllerPos = controllerPos.above(-minY);
                    Direction facing = player.getDirection().getOpposite();
                    renderMultiblockOutline(pose, template, controllerPos, facing, camPos);
                }
            }
        }

        // Conveyor Planner: green outline at stored start position
        if (held.getItem() instanceof ConveyorPlannerItem && ConveyorPlannerItem.hasStart(held)) {
            BlockPos startPos = ConveyorPlannerItem.getStartPos(held);
            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
            VertexConsumer consumer = bufferSource.getBuffer(RenderTypes.lines());
            renderBlockOutlineColored(pose, consumer, startPos, camPos, 0xFF00FF00, 3.0f);
            bufferSource.endBatch(RenderTypes.lines());
        }

        // Formed machine: render body segments at invisible frame positions
        renderFormedMachineBodies(mc, camPos, pose);
    }

    private static void renderFormedMachineBodies(Minecraft mc, Vec3 cam, PoseStack pose) {
        if (mc.level == null || mc.player == null) return;

        int pcx = mc.player.blockPosition().getX() >> 4;
        int pcz = mc.player.blockPosition().getZ() >> 4;
        int radius = Math.min(mc.options.renderDistance().get(), 8);

        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        boolean rendered = false;

        for (int cx = pcx - radius; cx <= pcx + radius; cx++) {
            for (int cz = pcz - radius; cz <= pcz + radius; cz++) {
                LevelChunk chunk = mc.level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;

                for (var entry : chunk.getBlockEntities().entrySet()) {
                    if (!(entry.getValue() instanceof AbstractMultiblockControllerBE)) continue;

                    BlockPos controllerPos = entry.getKey();
                    BlockState controllerState = mc.level.getBlockState(controllerPos);
                    if (!(controllerState.getBlock() instanceof AbstractMultiblockControllerBlock ctrlBlock)) continue;
                    if (!controllerState.getValue(AbstractMultiblockControllerBlock.FORMED)) continue;

                    Direction facing = controllerState.getValue(AbstractMultiblockControllerBlock.FACING);
                    MultiblockTemplate template = ctrlBlock.getTemplate();

                    for (MultiblockTemplate.WorldEntry we : template.getWorldEntries(controllerPos, facing)) {
                        if (we.role() == MultiblockTemplate.BlockRole.CONTROLLER) continue;
                        BlockPos bodyPos = we.pos();

                        pose.pushPose();
                        pose.translate(bodyPos.getX() - cam.x, bodyPos.getY() - cam.y, bodyPos.getZ() - cam.z);
                        mc.getBlockRenderer().renderSingleBlock(
                                controllerState, pose, buffers,
                                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                        pose.popPose();
                        rendered = true;
                    }
                }
            }
        }

        if (rendered) {
            buffers.endBatch();
        }
    }

    private static void renderMultiblockOutline(PoseStack pose, MultiblockTemplate template, BlockPos controllerPos, Direction facing, Vec3 camera) {
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance()
                .renderBuffers()
                .bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(RenderTypes.lines());

        for (MultiblockTemplate.WorldEntry entry : template.getWorldEntries(controllerPos, facing)) {
            renderBlockOutline(pose, consumer, entry.pos(), camera);
        }

        bufferSource.endBatch(RenderTypes.lines());
    }

    private static void renderBlockOutline(
            PoseStack poseStack,
            VertexConsumer consumer,
            BlockPos pos,
            Vec3 camera
    ) {
        renderBlockOutlineColored(poseStack, consumer, pos, camera, 0xFFFF0000, 2.0f);
    }

    private static void renderBlockOutlineColored(
            PoseStack poseStack,
            VertexConsumer consumer,
            BlockPos pos,
            Vec3 camera,
            int color,
            float lineWidth
    ) {
        double dx = pos.getX() - camera.x;
        double dy = pos.getY() - camera.y;
        double dz = pos.getZ() - camera.z;

        VoxelShape shape = Shapes.block();

        ShapeRenderer.renderShape(
                poseStack,
                consumer,
                shape,
                dx,
                dy,
                dz,
                color,
                lineWidth
        );
    }
    private static void renderOutline(
            PoseStack poseStack,
            VertexConsumer consumer,
            BlockPos pos,
            Float size,
            Vec3 camera
    ) {

        double dx = pos.getX() - camera.x;
        double dy = pos.getY() - camera.y;
        double dz = pos.getZ() - camera.z;

        VoxelShape shape = Shapes.block(); // full block outline

        int color = 0xFFFF0000; // ARGB (red)

        float lineWidth = 2.0f;

        ShapeRenderer.renderShape(
                poseStack,
                consumer,
                shape,
                dx,
                dy,
                dz,
                color,
                lineWidth
        );
    }
    public static void init() {
        NeoForge.EVENT_BUS.addListener(ClientEvents::onRenderLevel);
    }
}

