package com.kingcast25.sfactory.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** A number and its unit on one face of a meter, lit as a screen. */
final class MeterText {

    static final int LIGHT = LightCoordsUtil.pack(15, 15), NUMBER = 0xFF34C4E0, UNIT = 0xFFB4B8C0;

    /**
     * Draws on the face {@code face}, {@code distance} blocks from the middle of the block (where the pose must be),
     * with the text's top towards {@code up}, its middle moved by {@code shift} (in blocks, along the face), and at most {@code width} blocks wide.
     */
    static void draw(PoseStack pose, SubmitNodeCollector collector, Font font, Direction face, Direction up,
                     float distance, Vector3f shift, float width, String number, String unit) {
        pose.pushPose();
        Vector3f r = turn(pose, face, up);
        pose.translate(shift.dot(r), shift.dot(vector(up)), distance + 0.002f);
        line(pose, collector, font, number, 0.09f, Math.min(1 / 48f, width / font.width(number)), NUMBER);
        line(pose, collector, font, unit, -0.1f, Math.min(1 / 128f, width / font.width(unit)), UNIT);
        pose.popPose();
    }

    /** Turns the pose so that x runs to the right on {@code face}, y towards {@code up} and z out of it. Returns which way x runs. */
    static Vector3f turn(PoseStack pose, Direction face, Direction up) {
        Vector3f d = vector(face), u = vector(up), r = new Vector3f(u).cross(d);
        pose.mulPose(new Matrix4f().set3x3(new Matrix3f(r.x, r.y, r.z, u.x, u.y, u.z, d.x, d.y, d.z)));
        return r;
    }

    private static void line(PoseStack pose, SubmitNodeCollector collector, Font font, String text, float top, float scale, int colour) {
        pose.pushPose();
        pose.translate(0, top, 0);
        pose.scale(scale, -scale, scale);
        collector.submitText(pose, -font.width(text) / 2f, 0, Component.literal(text).getVisualOrderText(), false,
                Font.DisplayMode.POLYGON_OFFSET, LIGHT, colour, 0, 0);
        pose.popPose();
    }

    private static Vector3f vector(Direction direction) { return new Vector3f(direction.getStepX(), direction.getStepY(), direction.getStepZ()); }

    private MeterText() {}
}
