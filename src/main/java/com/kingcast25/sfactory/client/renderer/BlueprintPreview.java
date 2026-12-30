package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.SFactoryClient;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.item.Blueprint;
import com.kingcast25.sfactory.item.BlueprintCacheItem;
import com.kingcast25.sfactory.item.BlueprintItem;
import com.kingcast25.sfactory.item.PlacementRotation;
import com.kingcast25.sfactory.screen.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** What a held Blueprint shows in the world: the area it would save, or what it would build. */
final class BlueprintPreview {

    private static final VoxelShape BLOCKED = Shapes.box(-0.01, -0.01, -0.01, 1.01, 1.01, 1.01);

    static void submit(PoseStack pose, SubmitNodeCollector collector, Player player, ItemStack stack, Vec3 camera) {
        BlockHitResult hit = BlueprintItem.aim(player);
        Blueprint blueprint = BlueprintItem.saved(stack);
        if (blueprint == null && stack.getItem() instanceof BlueprintCacheItem) return;
        if (blueprint == null) submitArea(pose, collector, player.level(), stack, hit, camera);
        else if (hit != null) submitGhost(pose, collector, player, blueprint, hit, camera);
    }

    // -------------------------------------------------------------------------
    // Saving
    // -------------------------------------------------------------------------

    private static @Nullable BoundingBox scanned;
    private static long scannedAt;
    private static List<BlockPos> leftOut = List.of();

    private static void submitArea(PoseStack pose, SubmitNodeCollector collector, Level level, ItemStack stack, @Nullable BlockHitResult hit, Vec3 camera) {
        BoundingBox marked = BlueprintItem.marked(stack, level);
        if (hit != null) {
            BoundingBox next = BlueprintItem.grown(stack, level, hit.getBlockPos());
            boolean fits = !BlueprintItem.tooLarge(next, BlueprintItem.maxSize(SFactoryClient.isUnlocked(MachineTier.ALUMINUM)));
            if (!next.equals(marked)) submitBox(pose, collector, next, camera, fits ? Theme.DIM : Theme.BAD, 2.0f);
        }
        if (marked == null) return;
        submitBox(pose, collector, marked, camera, Theme.INPUT, 4.0f);
        long now = level.getGameTime();
        if (!marked.equals(scanned) || Math.abs(now - scannedAt) >= 20) {
            scanned = marked;
            scannedAt = now;
            leftOut = Blueprint.scan(level, marked, Direction.NORTH).leftOut();
        }
        for (BlockPos pos : leftOut.subList(0, Math.min(leftOut.size(), 64))) ClientEvents.submitOutline(pose, collector, pos, BLOCKED, camera, Theme.BAD, 3.0f);
    }

    private static void submitBox(PoseStack pose, SubmitNodeCollector collector, BoundingBox box, Vec3 camera, int color, float width) {
        ClientEvents.submitOutline(pose, collector, new BlockPos(box.minX(), box.minY(), box.minZ()),
                Shapes.box(-0.01, -0.01, -0.01, box.getXSpan() + 0.01, box.getYSpan() + 0.01, box.getZSpan() + 0.01), camera, color, width);
    }

    // -------------------------------------------------------------------------
    // Building
    // -------------------------------------------------------------------------

    /** Lines and faces of a blueprint, measured from its origin. Working them out takes too long to do it for every frame. */
    private record Ghost(Blueprint blueprint, Rotation rotation, List<Vec3> lines, List<Vec3> arrows, List<Vec3> faces, Map<Integer, List<Vec3>> ports) {}

    private static @Nullable Ghost ghost;
    private static @Nullable Blueprint.Placement checked;
    private static long checkedAt;
    private static List<BlockPos> blocked = List.of();
    private static boolean affordable;

    private static void submitGhost(PoseStack pose, SubmitNodeCollector collector, Player player, Blueprint blueprint, BlockHitResult hit, Vec3 camera) {
        Level level = player.level();
        Blueprint.Placement at = blueprint.placement(BlueprintItem.target(level, hit.getBlockPos(), hit.getDirection()), PlacementRotation.facing(player));
        long now = level.getGameTime();
        boolean changed = ghost == null || ghost.blueprint != blueprint || ghost.rotation != at.rotation();
        if (changed) ghost = ghost(blueprint, at.rotation());
        if (changed || !at.equals(checked) || Math.abs(now - checkedAt) >= 10) {
            checked = at;
            checkedAt = now;
            blocked = blueprint.blocked(level, at);
            affordable = BlueprintItem.canAfford(player, blueprint) && SFactoryClient.isUnlocked(blueprint.tier());
        }
        int color = blocked.isEmpty() && affordable ? 0xFFFFFFFF : Theme.BAD;
        pose.pushPose();
        pose.translate(at.origin().getX() - camera.x, at.origin().getY() - camera.y, at.origin().getZ() - camera.z);
        Ghost shown = ghost;
        collector.submitCustomGeometry(pose, RenderTypes.debugQuads(), (entry, vc) -> {
            for (Vec3 v : shown.faces) vc.addVertex(entry, (float) v.x, (float) v.y, (float) v.z).setColor(color & 0xFFFFFF | 0x28000000);
        });
        submitLines(pose, collector, shown.lines, color, 2.0f);
        submitLines(pose, collector, shown.arrows, color == Theme.BAD ? color : Theme.OUTPUT, 3.0f);
        shown.ports.forEach((port, edges) -> submitLines(pose, collector, edges, port, 3.0f));
        pose.popPose();
        for (BlockPos pos : blocked) ClientEvents.submitOutline(pose, collector, pos, BLOCKED, camera, Theme.BAD, 5.0f);
    }

    private static void submitLines(PoseStack pose, SubmitNodeCollector collector, List<Vec3> lines, int color, float width) {
        collector.submitCustomGeometry(pose, RenderTypes.lines(), (entry, vc) -> {
            for (int i = 0; i < lines.size(); i++) {
                Vec3 v = lines.get(i), n = lines.get(i | 1).subtract(lines.get(i & ~1)).normalize();
                vc.addVertex(entry, (float) v.x, (float) v.y, (float) v.z).setColor(color)
                        .setNormal(entry, (float) n.x, (float) n.y, (float) n.z).setLineWidth(width);
            }
        });
    }

    private static Ghost ghost(Blueprint blueprint, Rotation rotation) {
        List<Vec3> lines = new ArrayList<>(), arrows = new ArrayList<>(), faces = new ArrayList<>();
        BlockPos far = new BlockPos(blueprint.size().getX() - 1, 0, blueprint.size().getZ() - 1).rotate(rotation);
        BlockPos min = new BlockPos(Math.min(0, far.getX()), 0, Math.min(0, far.getZ()));
        Vec3 corner = Vec3.atLowerCornerOf(min);
        int x = Math.abs(far.getX()) + 1, y = blueprint.size().getY(), z = Math.abs(far.getZ()) + 1;
        // walls and floors are drawn as one, anything smaller by its own shape
        DiscreteVoxelShape walls = new BitSetDiscreteVoxelShape(x, y, z), solid = new BitSetDiscreteVoxelShape(x, y, z);
        blueprint.forEach(new Blueprint.Placement(BlockPos.ZERO, rotation), (pos, state) -> {
            BlockPos cell = pos.subtract(min);
            boolean machine = state.getBlock() instanceof AbstractMultiblockControllerBlock;
            if (!machine) {
                VoxelShape shape = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                if (shape != Shapes.block() && !shape.isEmpty()) {
                    shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
                        lines.add(Vec3.atLowerCornerOf(pos).add(x1, y1, z1));
                        lines.add(Vec3.atLowerCornerOf(pos).add(x2, y2, z2));
                    });
                    if (state.getBlock() instanceof ConveyorBlock) arrow(arrows, pos, state.getValue(ConveyorBlock.FACING));
                    return;
                }
                walls.fill(cell.getX(), cell.getY(), cell.getZ());
            }
            solid.fill(cell.getX(), cell.getY(), cell.getZ());
        });
        walls.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            lines.add(corner.add(x1, y1, z1));
            lines.add(corner.add(x2, y2, z2));
        }, true);
        Map<Integer, List<Vec3>> ports = new HashMap<>();
        machines(blueprint, rotation, lines, ports);
        solid.forAllFaces((side, fx, fy, fz) -> {
            Vec3 middle = corner.add(fx + 0.5, fy + 0.5, fz + 0.5).add(side.getUnitVec3().scale(0.5));
            Vec3 a = side.getAxis() == Direction.Axis.X ? new Vec3(0, 0.5, 0) : new Vec3(0.5, 0, 0);
            Vec3 b = side.getAxis() == Direction.Axis.Z ? new Vec3(0, 0.5, 0) : new Vec3(0, 0, 0.5);
            faces.addAll(List.of(middle.subtract(a).subtract(b), middle.add(a).subtract(b), middle.add(a).add(b), middle.subtract(a).add(b)));
        });
        return new Ghost(blueprint, rotation, lines, arrows, faces, ports);
    }

    /** A box around each machine, and one in its colour around each port. An arrow shows where a belt is still missing. */
    private static void machines(Blueprint blueprint, Rotation rotation, List<Vec3> lines, Map<Integer, List<Vec3>> ports) {
        Set<BlockPos> filled = new HashSet<>();
        blueprint.forEach(new Blueprint.Placement(BlockPos.ZERO, rotation), (pos, state) -> filled.add(pos));
        blueprint.forEachBlock(new Blueprint.Placement(BlockPos.ZERO, rotation), (pos, state) -> {
            if (!(state.getBlock() instanceof AbstractMultiblockControllerBlock machine)) return;
            AABB box = new AABB(pos);
            Direction facing = state.getValue(AbstractMultiblockControllerBlock.FACING);
            for (MultiblockTemplate.Entry entry : machine.getTemplate(state).entries()) {
                BlockPos at = pos.offset(MultiblockTemplate.rotateOffset(entry.offset(), facing));
                box = box.minmax(new AABB(at));
                boolean in = false, item = false;
                int color;
                switch (entry.role()) {
                    case INPUT, INPUT2 -> { color = Theme.INPUT; in = item = true; }
                    case OUTPUT -> { color = Theme.OUTPUT; item = true; }
                    case FLUID_IN -> color = Theme.INPUT;
                    case FLUID_OUT -> color = Theme.OUTPUT;
                    case POWER_IN -> color = Theme.POWER;
                    default -> { continue; }
                }
                List<Vec3> port = ports.computeIfAbsent(color, c -> new ArrayList<>());
                Shapes.create(new AABB(at).deflate(0.04)).forAllEdges((x1, y1, z1, x2, y2, z2) -> {
                    port.add(new Vec3(x1, y1, z1));
                    port.add(new Vec3(x2, y2, z2));
                });
                // item ports are on the machine's left and right sides
                BlockPos side = MultiblockTemplate.rotateOffset(new BlockPos(Integer.signum(entry.offset().getX()), 0, 0), facing);
                if (item && !filled.contains(at.offset(side))) {
                    Direction out = Direction.getApproximateNearest(side.getX(), 0, side.getZ());
                    arrow(port, at.offset(side), in ? out.getOpposite() : out);
                }
            }
            Shapes.create(box).forAllEdges((x1, y1, z1, x2, y2, z2) -> {
                lines.add(new Vec3(x1, y1, z1));
                lines.add(new Vec3(x2, y2, z2));
            });
        });
    }

    private static void arrow(List<Vec3> lines, BlockPos pos, Direction facing) {
        Vec3 d = Vec3.atLowerCornerOf(facing.getUnitVec3i()).scale(0.3), side = new Vec3(-d.z, 0, d.x).scale(0.65);
        Vec3 middle = Vec3.atLowerCornerWithOffset(pos, 0.5, 0.35, 0.5), tip = middle.add(d);
        lines.addAll(List.of(middle.subtract(d), tip, middle.add(side), tip, middle.subtract(side), tip));
    }

    private BlueprintPreview() {}
}
