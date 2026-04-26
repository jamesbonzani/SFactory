package com.kingcast25.satisfactorycraft.client.renderer;

import com.kingcast25.satisfactorycraft.block.entity.PowerPoleBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WireRenderer {

    private static final int SEGMENTS   = 24;
    private static final float SAG_FACTOR = 0.15f;

    // Orange/copper color (0–255 per channel)
    private static final int R = 0xCC, G = 0x88, B = 0x20, A = 0xFF;

    /** Canonical key to deduplicate bidirectional pole–pole connections. */
    private record WirePair(long lo, long hi) {
        static WirePair of(BlockPos a, BlockPos b) {
            long la = a.asLong(), lb = b.asLong();
            return new WirePair(Math.min(la, lb), Math.max(la, lb));
        }
    }

    public static void onRenderLevel(RenderLevelStageEvent.AfterTranslucentBlocks event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        ClientLevel level = mc.level;

        Vec3 cam   = event.getLevelRenderState().cameraRenderState.pos;
        PoseStack pose = event.getPoseStack();

        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderTypes.lines());

        Set<WirePair> drawn = new HashSet<>();

        int pcx = mc.player.blockPosition().getX() >> 4;
        int pcz = mc.player.blockPosition().getZ() >> 4;
        int radius = Math.min(mc.options.renderDistance().get(), 8);

        for (int cx = pcx - radius; cx <= pcx + radius; cx++) {
            for (int cz = pcz - radius; cz <= pcz + radius; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;

                for (var entry : chunk.getBlockEntities().entrySet()) {
                    if (!(entry.getValue() instanceof PowerPoleBlockEntity pole)) continue;
                    BlockPos polePos = entry.getKey();

                    // Snapshot to avoid CME if network thread modifies connections
                    List<BlockPos> conns = List.copyOf(pole.connections);
                    for (BlockPos connPos : conns) {
                        if (!drawn.add(WirePair.of(polePos, connPos))) continue;

                        // Pole block entity sits at BOTTOM block; cap top is 3 blocks up.
                        // Machine connections attach at the connected block's top-centre.
                        boolean connIsPole = level.getBlockEntity(connPos) instanceof PowerPoleBlockEntity;
                        double x1 = polePos.getX() + 0.5 - cam.x;
                        double y1 = polePos.getY() + 3.0 - cam.y;
                        double z1 = polePos.getZ() + 0.5 - cam.z;
                        double x2 = connPos.getX() + 0.5 - cam.x;
                        double y2 = connPos.getY() + (connIsPole ? 3.0 : 1.0) - cam.y;
                        double z2 = connPos.getZ() + 0.5 - cam.z;

                        drawCatenary(pose, vc, x1, y1, z1, x2, y2, z2);
                    }
                }
            }
        }

        buffers.endBatch(RenderTypes.lines());
    }

    private static void drawCatenary(PoseStack pose, VertexConsumer vc,
                                     double x1, double y1, double z1,
                                     double x2, double y2, double z2) {
        double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        double hDist = Math.sqrt(dx * dx + dz * dz);
        double sag   = hDist * SAG_FACTOR;

        var matrix = pose.last().pose();
        PoseStack.Pose poseEntry = pose.last();

        double px = x1, py = y1, pz = z1;
        for (int i = 1; i <= SEGMENTS; i++) {
            float t  = (float) i / SEGMENTS;
            double nx = x1 + dx * t;
            double ny = y1 + dy * t - sag * Math.sin(Math.PI * t);
            double nz = z1 + dz * t;

            // Segment direction for normal
            double sdx = nx - px, sdy = ny - py, sdz = nz - pz;
            double len = Math.sqrt(sdx * sdx + sdy * sdy + sdz * sdz);
            if (len > 1e-6) { sdx /= len; sdy /= len; sdz /= len; }

            vc.addVertex(matrix, (float) px, (float) py, (float) pz)
              .setColor(R, G, B, A)
              .setNormal(poseEntry, (float) sdx, (float) sdy, (float) sdz)
              .setLineWidth(2.0f);
            vc.addVertex(matrix, (float) nx, (float) ny, (float) nz)
              .setColor(R, G, B, A)
              .setNormal(poseEntry, (float) sdx, (float) sdy, (float) sdz)
              .setLineWidth(2.0f);

            px = nx; py = ny; pz = nz;
        }
    }
}
