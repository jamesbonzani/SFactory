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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** The meters a screen lists, one a row: the name on the left, the rate on the right. Rows shrink to fit; a larger screen has larger text. */
public class DisplayRenderer implements BlockEntityRenderer<DisplayBlockEntity, DisplayRenderer.State> {

    /** Half the width of the screen, and where its rows start, in blocks from the middle. */
    private static final float HALF = 7 / 16f;
    private static final int GAP = 6;

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        /** Displays across and down; 0 if another display draws this one. */
        int wide, high;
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
        boolean origin = DisplayBlock.origin(display.getLevel(), display.getBlockPos()).equals(display.getBlockPos());
        List<List<net.minecraft.core.BlockPos>> screen = origin ? DisplayBlock.screen(display.getLevel(), display.getBlockPos()) : List.of();
        state.high = screen.size();
        state.wide = origin ? screen.getFirst().size() : 0;
        if (!origin) return;
        for (DisplayBlockEntity.Line line : display.lines()) {
            state.rows.add(new String[]{line.name().getString(), RecipeInfo.withUnit(line.perMinute(), line.fluid())});
        }
        int more = display.found() - display.lines().size();
        if (more > 0) state.rows.add(new String[]{"and " + more + " more", ""});
        if (state.rows.isEmpty()) state.rows.add(new String[]{"No meters joined", ""});
    }

    /** The text reaches over the other displays of the screen. */
    @Override
    public AABB getRenderBoundingBox(DisplayBlockEntity display) { return new AABB(display.getBlockPos()).inflate(DisplayBlock.MOST); }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.wide == 0) return;
        Font font = context.font();
        float width = 2 * HALF + state.wide - 1, height = 2 * HALF + state.high - 1;
        int widest = state.rows.stream().mapToInt(row -> font.width(row[0]) + (row[1].isEmpty() ? 0 : GAP + font.width(row[1]))).max().orElse(1);
        float scale = Math.min(Math.min(state.wide, state.high) / 64f, Math.min(width / widest, height / (state.rows.size() * (font.lineHeight + 1))));
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        MeterText.turn(pose, state.facing.getOpposite(), Direction.UP);
        pose.translate(-HALF, HALF, -6 / 16f + 0.002f); // the screen is 2 pixels from the wall
        pose.scale(scale, -scale, scale);
        float y = Math.max(0, (height / scale - state.rows.size() * (font.lineHeight + 1)) / 2); // in the middle of the screen
        for (String[] row : state.rows) {
            collector.submitText(pose, 0, y, Component.literal(row[0]).getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, MeterText.LIGHT, MeterText.UNIT, 0, 0);
            collector.submitText(pose, width / scale - font.width(row[1]), y, Component.literal(row[1]).getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, MeterText.LIGHT, MeterText.NUMBER, 0, 0);
            y += font.lineHeight + 1;
        }
        pose.popPose();
    }
}
