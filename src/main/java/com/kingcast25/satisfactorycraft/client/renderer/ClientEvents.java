package com.kingcast25.satisfactorycraft.client.renderer;

import com.kingcast25.satisfactorycraft.block.MultiblockTemplate;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplates;
import com.kingcast25.satisfactorycraft.item.BuildGunItem;
import com.kingcast25.satisfactorycraft.item.ConveyorPlannerItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** World-space outlines for the Build Gun and Conveyor Planner. */
public class ClientEvents {

    public static void onSubmitGeometry(SubmitCustomGeometryEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        PoseStack pose = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        Vec3 camPos = event.getLevelRenderState().cameraRenderState.pos;
        ItemStack held = player.getMainHandItem();

        // Build Gun: red multiblock preview
        if (held.getItem() instanceof BuildGunItem
                && player.pick(20.0, 0.0f, false) instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            MultiblockTemplate template = MultiblockTemplates.ALL.get(BuildGunItem.getTemplateIndex(held));
            BlockPos controllerPos = hit.getBlockPos().relative(hit.getDirection());
            int minY = template.entries().stream().mapToInt(e -> e.offset().getY()).min().orElse(0);
            if (minY < 0) controllerPos = controllerPos.above(-minY);
            Direction facing = player.getDirection().getOpposite();
            for (MultiblockTemplate.WorldEntry entry : template.getWorldEntries(controllerPos, facing)) {
                submitBlockOutline(pose, collector, entry.pos(), camPos, 0xFFFF0000, 2.0f);
            }
        }

        // Conveyor Planner: green outline at stored start position
        if (held.getItem() instanceof ConveyorPlannerItem && ConveyorPlannerItem.hasStart(held)) {
            submitBlockOutline(pose, collector, ConveyorPlannerItem.getStartPos(held), camPos, 0xFF00FF00, 3.0f);
        }
    }

    private static void submitBlockOutline(PoseStack pose, SubmitNodeCollector collector, BlockPos pos,
                                           Vec3 camera, int color, float lineWidth) {
        pose.pushPose();
        pose.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
        collector.submitShapeOutline(pose, Shapes.block(), RenderTypes.lines(), color, lineWidth, true);
        pose.popPose();
    }
}
