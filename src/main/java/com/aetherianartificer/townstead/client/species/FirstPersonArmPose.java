package com.aetherianartificer.townstead.client.species;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Quaternionf;

/**
 * The first-person arm's pose before and after it is drawn. Model mods (EMF) animate the hand while it
 * draws, after the arm render event has passed, so things drawn in that event sit on the resting arm.
 * While the arm is animated, the hand is drawn before the event, and the change carries them onto it.
 */
public final class FirstPersonArmPose {
    private static final long STALE_NANOS = 250_000_000L;
    private static final Side LEFT = new Side();
    private static final Side RIGHT = new Side();

    /** Takes draws and keeps nothing: for asking the arm event whether it replaces the arm. */
    public static final MultiBufferSource DISCARD = type -> Discard.INSTANCE;

    private static boolean drawingHand;

    private FirstPersonArmPose() {}

    /** The first-person hand pass is posing and drawing the arm. */
    public static boolean drawingHand() {
        return drawingHand;
    }

    public static void drawingHand(boolean drawing) {
        drawingHand = drawing;
    }

    private static final class Side {
        final float[] rest = new float[9];
        final float[] drawn = new float[9];
        long at;
        boolean moved;
    }

    public static void before(ModelPart arm, boolean left) {
        read(arm, (left ? LEFT : RIGHT).rest);
    }

    public static void after(ModelPart arm, boolean left) {
        Side side = left ? LEFT : RIGHT;
        read(arm, side.drawn);
        side.moved = !java.util.Arrays.equals(side.rest, side.drawn);
        side.at = System.nanoTime();
    }

    /** A model mod moved this arm on a recent frame. */
    public static boolean animated(boolean left) {
        Side side = left ? LEFT : RIGHT;
        return side.moved && System.nanoTime() - side.at <= STALE_NANOS;
    }

    /** Moves the pose from the resting arm onto the drawn one; false when there is nothing to move. */
    public static boolean apply(PoseStack pose, boolean left) {
        Side side = left ? LEFT : RIGHT;
        if (!side.moved || System.nanoTime() - side.at > STALE_NANOS) return false;
        float[] d = side.drawn;
        float[] r = side.rest;
        if (r[6] == 0f || r[7] == 0f || r[8] == 0f) return false;
        pose.translate(d[0] / 16f, d[1] / 16f, d[2] / 16f);
        pose.mulPose(new Quaternionf().rotationZYX(d[5], d[4], d[3]));
        pose.scale(d[6], d[7], d[8]);
        pose.scale(1f / r[6], 1f / r[7], 1f / r[8]);
        pose.mulPose(new Quaternionf().rotationZYX(r[5], r[4], r[3]).invert());
        pose.translate(-r[0] / 16f, -r[1] / 16f, -r[2] / 16f);
        return true;
    }

    private static void read(ModelPart part, float[] into) {
        into[0] = part.x;
        into[1] = part.y;
        into[2] = part.z;
        into[3] = part.xRot;
        into[4] = part.yRot;
        into[5] = part.zRot;
        into[6] = part.xScale;
        into[7] = part.yScale;
        into[8] = part.zScale;
    }

    private static final class Discard implements VertexConsumer {
        static final Discard INSTANCE = new Discard();

        //? if neoforge {
        @Override public VertexConsumer addVertex(float x, float y, float z) { return this; }
        @Override public VertexConsumer setColor(int r, int g, int b, int a) { return this; }
        @Override public VertexConsumer setUv(float u, float v) { return this; }
        @Override public VertexConsumer setUv1(int u, int v) { return this; }
        @Override public VertexConsumer setUv2(int u, int v) { return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { return this; }
        //?} else {
        /*@Override public VertexConsumer vertex(double x, double y, double z) { return this; }
        @Override public VertexConsumer color(int r, int g, int b, int a) { return this; }
        @Override public VertexConsumer uv(float u, float v) { return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { return this; }
        @Override public VertexConsumer uv2(int u, int v) { return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { return this; }
        @Override public void endVertex() {}
        @Override public void defaultColor(int r, int g, int b, int a) {}
        @Override public void unsetDefaultColor() {}
        *///?}
    }
}
