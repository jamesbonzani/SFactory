package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.block.PowerConnectorBlock;
import com.kingcast25.sfactory.block.DisplayBlock;
import com.kingcast25.sfactory.block.entity.DataPort;
import com.kingcast25.sfactory.item.DataCableItem;
import com.kingcast25.sfactory.block.PowerInterfaceBlock;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.ResearchBenchBlock;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.item.WireItem;
import com.kingcast25.sfactory.screen.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WireRenderer {

    private static final int SEGMENTS   = 24;
    private static final float SAG_FACTOR = 0.15f;

    private static final int COPPER = 0xFFCC8820, STEEL = 0xFF2E3238, DATA = 0xFF3A7FE0;
    private static final int HINT_RANGE = 16;
    private static final VoxelShape POLE_BOX = Shapes.box(0.25, 0, 0.25, 0.75, 3, 0.75);

    /** Canonical key to deduplicate bidirectional pole–pole connections. */
    private record WirePair(long lo, long hi) {
        static WirePair of(BlockPos a, BlockPos b) {
            long la = a.asLong(), lb = b.asLong();
            return new WirePair(Math.min(la, lb), Math.max(la, lb));
        }
    }

    public static void onSubmitGeometry(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        ClientLevel level = mc.level;

        Vec3 cam   = event.getLevelRenderState().cameraRenderState.pos;

        ItemStack held = mc.player.getMainHandItem();
        boolean wiring = held.getItem() instanceof WireItem;
        BlockPos start = wiring ? WireItem.getStart(held) : null;
        if (wiring) submitPreview(event, mc, start, cam);
        BlockPos cableStart = held.getItem() instanceof DataCableItem ? DataCableItem.getStart(held) : null;
        if (cableStart != null) {
            BlockPos target = mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && DataPort.at(level, hit.getBlockPos()) != null ? hit.getBlockPos() : null;
            Vec3 end = target != null ? anchor(level, target, Vec3.atCenterOf(cableStart)) : mc.hitResult.getLocation();
            submitWire(event, anchor(level, cableStart, end).subtract(cam), end.subtract(cam),
                    cableStart.distSqr(BlockPos.containing(end)) <= DataPort.RANGE * DataPort.RANGE ? DATA : Theme.BAD);
        }

        Set<WirePair> drawn = new HashSet<>();

        int pcx = mc.player.blockPosition().getX() >> 4;
        int pcz = mc.player.blockPosition().getZ() >> 4;
        int radius = Math.min(mc.options.renderDistance().get(), 8);

        for (int cx = pcx - radius; cx <= pcx + radius; cx++) {
            for (int cz = pcz - radius; cz <= pcz + radius; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;

                for (var entry : chunk.getBlockEntities().entrySet()) {
                    if (wiring && !(entry.getValue() instanceof MachineFrameBlockEntity)
                            && entry.getKey().closerThan(mc.player.blockPosition(), HINT_RANGE)) {
                        submitHint(event, level, WireItem.connectionPoint(level, entry.getKey()), start, cam);
                    }
                    if (entry.getValue() instanceof DataPort.End end) {
                        for (BlockPos other : List.copyOf(end.port().cables())) {
                            if (drawn.add(WirePair.of(entry.getKey(), other))) {
                                submitWire(event, anchor(level, entry.getKey(), Vec3.atCenterOf(other)).subtract(cam), anchor(level, other, Vec3.atCenterOf(entry.getKey())).subtract(cam), DATA);
                            }
                        }
                    }
                    if (!(entry.getValue() instanceof PowerPoleBlockEntity pole)) continue;
                    BlockPos polePos = entry.getKey();

                    // Snapshot to avoid CME if network thread modifies connections
                    List<BlockPos> conns = List.copyOf(pole.connections);
                    for (BlockPos connPos : conns) {
                        if (!drawn.add(WirePair.of(polePos, connPos))) continue;

                        boolean high = WireItem.isHighVoltage(level, polePos, connPos);
                        submitWire(event, anchor(level, polePos, Vec3.atCenterOf(connPos)).subtract(cam), anchor(level, connPos, Vec3.atCenterOf(polePos)).subtract(cam), high ? STEEL : COPPER, high);
                    }
                }
            }
        }

    }

    /** Outlines a place the wire can go to: everything before the first click, only valid other ends after it. */
    private static void submitHint(SubmitCustomGeometryEvent event, ClientLevel level, @Nullable BlockPos point,
                                   @Nullable BlockPos start, Vec3 cam) {
        if (point == null || start != null && !point.equals(start) && !WireItem.canConnect(level, start, point)) return;
        boolean pole = level.getBlockState(point).getBlock() instanceof PowerPoleBlock;
        ClientEvents.submitOutline(event.getPoseStack(), event.getSubmitNodeCollector(), point,
                pole ? POLE_BOX : level.getBlockState(point).getShape(level, point),
                cam, point.equals(start) ? Theme.TEXT : Theme.POWER, 3.0f);
    }

    /**
     * The wire being placed, from its start to where the player looks: green if it can connect there, red if not.
     * On any other block it ends at the pole or connector that a click would place.
     */
    private static void submitPreview(SubmitCustomGeometryEvent event, Minecraft mc, @Nullable BlockPos start, Vec3 cam) {
        if (mc.hitResult == null) return;
        if (start != null && WireItem.connectionPoint(mc.level, start) == null) start = null;
        if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && WireItem.connectionPoint(mc.level, hit.getBlockPos()) == null) {
            Direction face = WireItem.placeFace(mc.level, hit.getBlockPos(), hit.getDirection());
            ItemStack poles = WireItem.poles(mc.player, mc.level, start, face);
            BlockPos spot = poles.isEmpty() ? null : WireItem.poleSpot(mc.level, hit.getBlockPos(), face, poles);
            if (spot != null) {
                BlockState connector = WireItem.connector(poles) instanceof PowerConnectorBlock block ? block.defaultBlockState().setValue(PowerConnectorBlock.FACING, face.getOpposite()) : null;
                int range = WireItem.placeRange(mc.level, start, poles);
                int color = start == null || start.distSqr(spot) <= range * range ? Theme.GOOD : Theme.BAD;
                ClientEvents.submitOutline(event.getPoseStack(), event.getSubmitNodeCollector(), spot, connector != null ? connector.getShape(mc.level, spot) : POLE_BOX, cam, color, 2.0f);
                Vec3 end = connector != null ? PowerConnectorBlock.anchor(connector, spot, Vec3.atCenterOf(spot)) : Vec3.atLowerCornerWithOffset(spot, 0.5, 3, 0.5);
                if (start != null) submitWire(event, anchor(mc.level, start, end).subtract(cam), end.subtract(cam), color);
                return;
            }
        }
        if (start == null) return;
        BlockPos target = mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                ? WireItem.connectionPoint(mc.level, hit.getBlockPos()) : null;
        if (start.equals(target)) return;
        Vec3 end = target != null ? anchor(mc.level, target, Vec3.atCenterOf(start)) : mc.hitResult.getLocation();
        int color = target == null && WireItem.inRange(start, BlockPos.containing(end)) ? Theme.POWER
                : target != null && WireItem.canConnect(mc.level, start, target) ? Theme.GOOD : Theme.BAD;
        submitWire(event, anchor(mc.level, start, end).subtract(cam), end.subtract(cam), color);
    }

    /** Where a wire to {@code other} touches a block: the top of a pole, a connector's socket, or the top centre of anything else. */
    private static Vec3 anchor(ClientLevel level, BlockPos pos, Vec3 other) {
        if (level.getBlockState(pos).getBlock() instanceof PowerConnectorBlock) return PowerConnectorBlock.anchor(level.getBlockState(pos), pos, other);
        if (level.getBlockState(pos).getBlock() instanceof DisplayBlock) { // the top of the screen
            return Vec3.atLowerCornerWithOffset(pos, 0.5, 1, 0.5).relative(level.getBlockState(pos).getValue(DisplayBlock.FACING), 7.0 / 16);
        }
        if (level.getBlockState(pos).getBlock() instanceof PowerPoleBlock pole) return Vec3.atLowerCornerWithOffset(pos, 0.5, pole.tower ? 3.5 : 3, 0.5);
        if (level.getBlockState(pos).getBlock() instanceof PowerInterfaceBlock) {
            return Vec3.atCenterOf(pos).relative(level.getBlockState(pos).getValue(PowerInterfaceBlock.FACING), -3.5 / 16);
        }
        if (level.getBlockState(pos).getBlock() instanceof ResearchBenchBlock) { // the socket behind its screen
            return Vec3.atLowerCornerWithOffset(pos, 0.5, 14.5 / 16, 0.5).relative(level.getBlockState(pos).getValue(ResearchBenchBlock.FACING), -6.0 / 16);
        }
        VoxelShape shape = level.getBlockState(pos).getShape(level, pos);
        return Vec3.atLowerCornerWithOffset(pos, 0.5, shape.isEmpty() ? 1 : shape.max(Direction.Axis.Y), 0.5);
    }

    private static void submitWire(SubmitCustomGeometryEvent event, Vec3 a, Vec3 b, int color) { submitWire(event, a, b, color, false); }

    /** A high voltage wire is thicker and, as it is long, sags less for its length. */
    private static void submitWire(SubmitCustomGeometryEvent event, Vec3 a, Vec3 b, int color, boolean high) {
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), RenderTypes.lines(),
                (poseEntry, vc) -> drawCatenary(poseEntry, vc, a.x, a.y, a.z, b.x, b.y, b.z, color, high));
    }

    /** Pixels wide that a cable this far from the camera (in blocks) would look, so that far wires get thin. */
    private static float width(double x, double y, double z) {
        return (float) Math.clamp(40 / Math.sqrt(x * x + y * y + z * z), 0.6, 3.0);
    }

    private static void drawCatenary(PoseStack.Pose pose, VertexConsumer vc,
                                     double x1, double y1, double z1,
                                     double x2, double y2, double z2, int color, boolean high) {
        double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        double hDist = Math.sqrt(dx * dx + dz * dz);
        double sag   = hDist * (high ? SAG_FACTOR / 2.5 : SAG_FACTOR);
        float thick  = high ? 2 : 1;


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

            vc.addVertex(pose, (float) px, (float) py, (float) pz)
              .setColor(color)
              .setNormal(pose, (float) sdx, (float) sdy, (float) sdz)
              .setLineWidth(thick * width(px, py, pz));
            vc.addVertex(pose, (float) nx, (float) ny, (float) nz)
              .setColor(color)
              .setNormal(pose, (float) sdx, (float) sdy, (float) sdz)
              .setLineWidth(thick * width(nx, ny, nz));

            px = nx; py = ny; pz = nz;
        }
    }
}
