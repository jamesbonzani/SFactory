package com.kingcast25.satisfactorycraft.client.renderer;

import com.kingcast25.satisfactorycraft.block.BeltJunctionBlock;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplate;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplates;
import com.kingcast25.satisfactorycraft.item.BeltJunctionItem;
import com.kingcast25.satisfactorycraft.item.BuildGunItem;
import com.kingcast25.satisfactorycraft.item.ConveyorPlannerItem;
import com.kingcast25.satisfactorycraft.screen.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** World-space outlines for the Build Gun, Splitter, Merger and Conveyor Planner. */
public class ClientEvents {

    private static final VoxelShape PORT_BOX = Shapes.box(0.04, 0.04, 0.04, 0.96, 0.96, 0.96);
    private static final VoxelShape BELT_X = Shapes.box(0.04, 0.01, 0.25, 0.96, 0.3, 0.75);
    private static final VoxelShape BELT_Z = Shapes.box(0.25, 0.01, 0.04, 0.75, 0.3, 0.96);

    public static void onSubmitGeometry(SubmitCustomGeometryEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        PoseStack pose = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        Vec3 camPos = event.getLevelRenderState().cameraRenderState.pos;
        ItemStack held = player.getMainHandItem();

        // Build Gun: white box around the machine (red if it doesn't fit), ports and their belts in colour
        if (held.getItem() instanceof BuildGunItem
                && player.pick(20.0, 0.0f, false) instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            MultiblockTemplate template = MultiblockTemplates.ALL.get(BuildGunItem.getTemplateIndex(held));
            Direction facing = player.getDirection().getOpposite();
            BlockPos controllerPos = template.controllerPosFor(hit.getBlockPos().relative(hit.getDirection()), facing);

            boolean fits = true;
            AABB bounds = new AABB(controllerPos);
            for (MultiblockTemplate.Entry entry : template.entries()) {
                BlockPos pos = controllerPos.offset(MultiblockTemplate.rotateOffset(entry.offset(), facing));
                fits &= player.level().getBlockState(pos).canBeReplaced();
                bounds = bounds.minmax(new AABB(pos));
                switch (entry.role()) {
                    case POWER_IN -> submitOutline(pose, collector, pos, PORT_BOX, camPos, Theme.POWER, 3.0f);
                    case INPUT, INPUT2, OUTPUT -> {
                        boolean in = entry.role() != MultiblockTemplate.BlockRole.OUTPUT;
                        int color = in ? Theme.INPUT : Theme.OUTPUT;
                        // item ports are on the machine's left and right sides; belts connect straight out
                        BlockPos out = MultiblockTemplate.rotateOffset(
                                new BlockPos(Integer.signum(entry.offset().getX()), 0, 0), facing);
                        submitOutline(pose, collector, pos, PORT_BOX, camPos, color, 3.0f);
                        submitBeltHint(pose, collector, pos, out, !in, camPos);
                    }
                    default -> { }
                }
            }
            submitOutline(pose, collector, BlockPos.containing(bounds.getMinPosition()),
                    Shapes.box(0, 0, 0, bounds.getXsize(), bounds.getYsize(), bounds.getZsize()),
                    camPos, fits ? 0xFFFFFFFF : 0xFFFF0000, 2.0f);
        }

        // Splitter and Merger: where they would go, and which way each side's belt would run
        if (held.getItem() instanceof BeltJunctionItem item && item.getBlock() instanceof BeltJunctionBlock junction
                && Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPlaceContext ctx = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, held, hit);
            BlockPos pos = ctx.getClickedPos();
            submitOutline(pose, collector, pos, Shapes.block(), camPos, ctx.canPlace() ? 0xFFFFFFFF : 0xFFFF0000, 2.0f);
            if (ctx.canPlace()) {
                Direction facing = junction.getStateForPlacement(ctx).getValue(BeltJunctionBlock.FACING);
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    submitBeltHint(pose, collector, pos, BlockPos.ZERO.relative(side), junction.isOutput(facing, side), camPos);
                }
            }
        }

        // Conveyor Planner: green outline at stored start position
        if (held.getItem() instanceof ConveyorPlannerItem && ConveyorPlannerItem.hasStart(held)) {
            submitOutline(pose, collector, ConveyorPlannerItem.getStartPos(held), Shapes.block(), camPos, 0xFF00FF00, 3.0f);
        }
    }

    /** Outline and arrow of a belt next to {@code pos}, on the side {@code out} points to. */
    private static void submitBeltHint(PoseStack pose, SubmitNodeCollector collector, BlockPos pos, BlockPos out,
                                       boolean output, Vec3 camera) {
        int color = output ? Theme.OUTPUT : Theme.INPUT;
        submitOutline(pose, collector, pos.offset(out), out.getX() != 0 ? BELT_X : BELT_Z, camera, color, 3.0f);
        submitArrow(pose, collector, pos.offset(out), output ? out : out.multiply(-1), camera, color);
    }

    static void submitOutline(PoseStack pose, SubmitNodeCollector collector, BlockPos pos,
                                      VoxelShape shape, Vec3 camera, int color, float lineWidth) {
        pose.pushPose();
        pose.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
        collector.submitShapeOutline(pose, shape, RenderTypes.lines(), color, lineWidth, true);
        pose.popPose();
    }

    /** Arrow lying on top of the belt box, pointing along {@code dir}. */
    private static void submitArrow(PoseStack pose, SubmitNodeCollector collector, BlockPos pos, BlockPos dir,
                                    Vec3 camera, int color) {
        Vec3 d = Vec3.atLowerCornerOf(dir).scale(0.3), side = new Vec3(-d.z, 0, d.x).scale(0.65);
        Vec3 centre = Vec3.atLowerCornerWithOffset(pos, 0.5, 0.31, 0.5).subtract(camera);
        Vec3 tip = centre.add(d);
        Vec3[] lines = {centre.subtract(d), tip, centre.add(side), tip, centre.subtract(side), tip};
        collector.submitCustomGeometry(pose, RenderTypes.lines(), (entry, vc) -> {
            for (int i = 0; i < lines.length; i++) {
                Vec3 n = lines[i | 1].subtract(lines[i & ~1]).normalize();
                vc.addVertex(entry, (float) lines[i].x, (float) lines[i].y, (float) lines[i].z)
                        .setColor(color)
                        .setNormal(entry, (float) n.x, (float) n.y, (float) n.z)
                        .setLineWidth(4.0f);
            }
        });
    }
}
