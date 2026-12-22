package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.block.DisplayBlock;
import com.kingcast25.sfactory.block.entity.DisplayBlockEntity;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** The meters a display lists, one a row: the name on the left, the rate on the right. Rows shrink to fit. */
public class DisplayRenderer implements BlockEntityRenderer<DisplayBlockEntity, DisplayRenderer.State> {

    /** Half the width of the screen, and where its rows start, in blocks from the middle. */
    private static final float HALF = 7 / 16f;
    private static final int GAP = 6;

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        final List<String[]> rows = new ArrayList<>();
    }

    private final BlockEntityRendererProvider.Context context;

    public DisplayRenderer(BlockEntityRendererProvider.Context context) { this.context = context; }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(DisplayBlockEntity display, State state, float partialTick, Vec3 camera, @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(display, state, partialTick, camera, crumbling);
        state.facing = display.getBlockState().getValue(DisplayBlock.FACING);
        state.rows.clear();
        for (DisplayBlockEntity.Line line : display.lines()) {
            state.rows.add(new String[]{line.name().getString(), RecipeInfo.withUnit(line.perMinute(), line.fluid())});
        }
        int more = display.found() - display.lines().size();
        if (more > 0) state.rows.add(new String[]{"and " + more + " more", ""});
        if (state.rows.isEmpty()) state.rows.add(new String[]{"No meters joined", ""});
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Font font = context.font();
        int widest = state.rows.stream().mapToInt(row -> font.width(row[0]) + (row[1].isEmpty() ? 0 : GAP + font.width(row[1]))).max().orElse(1);
        float scale = Math.min(1 / 64f, Math.min(2 * HALF / widest, 2 * HALF / (state.rows.size() * (font.lineHeight + 1))));
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        MeterText.turn(pose, state.facing.getOpposite(), Direction.UP);
        pose.translate(-HALF, HALF, -6 / 16f + 0.002f); // the screen is 2 pixels from the wall
        pose.scale(scale, -scale, scale);
        float y = 0;
        for (String[] row : state.rows) {
            collector.submitText(pose, 0, y, Component.literal(row[0]).getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, MeterText.LIGHT, MeterText.UNIT, 0, 0);
            collector.submitText(pose, 2 * HALF / scale - font.width(row[1]), y, Component.literal(row[1]).getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, MeterText.LIGHT, MeterText.NUMBER, 0, 0);
            y += font.lineHeight + 1;
        }
        pose.popPose();
    }
}
