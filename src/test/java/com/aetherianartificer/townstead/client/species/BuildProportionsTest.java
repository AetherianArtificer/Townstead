package com.aetherianartificer.townstead.client.species;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BuildProportionsTest {
    private static final float HIP = 12f;

    /** MCA's scale for a Size or Width slider position, 0 to 1. */
    private static float scale(float slider) { return .75f + slider / 2f; }

    /** Where the torso's bottom centre lands, measured from a neck at the origin. */
    private static Vector3f waist(float xRot, float yRot, float preXz, float preY, float yScale) {
        return new Vector3f(0f, 12f * yScale, 0f).rotate(new Quaternionf().rotationZYX(0f, yRot, xRot))
                .mul(preXz, preY, preXz);
    }

    /**
     * Drawn height over vanilla's: feet on the ground, a short torso lowered onto the hips, a long one
     * overlapping the legs; {@code torso}, {@code legs} and {@code head} are the gene's height factors.
     */
    private static float height(float h, float v, float torso, float legs, float head) {
        float y = BuildProportions.unsquash(h, v)[1];
        return v * (12f * y * legs + 12f * Math.min(1f, y * torso) + 8f * y * head) / 32f;
    }

    @Test void tallBuildIsAsTallAsTheSizeSliderSaysAtEveryWidth() {
        int tall = 0;
        for (int s = 0; s <= 20; s++) for (int w = 0; w <= s; w++) {
            float h = scale(w / 20f), v = scale(s / 20f);
            String at = "size " + s / 20f + " width " + w / 20f;
            assertEquals(v, height(h, v, 1f, 1f, 1f), 1e-4f, at);
            for (float factor : new float[]{.8f, 1.2f}) {
                assertEquals(height(v, v, factor, factor, factor), height(h, v, factor, factor, factor), 1e-4f, at);
            }
            assertEquals(1f, BuildProportions.unsquash(h, v)[0], 1e-4f, at + " body is as wide as MCA draws it");
            tall++;
        }
        assertEquals(231, tall);
    }

    @Test void sizeAlwaysAddsHeightAndWidthNeverJumps() {
        for (int w = 0; w <= 100; w++) for (int s = 0; s < 100; s++) {
            float h = scale(w / 100f), low = height(h, scale(s / 100f), 1f, 1f, 1f);
            float high = height(h, scale((s + 1) / 100f), 1f, 1f, 1f);
            assertTrue(high > low, "size " + s + " width " + w);
            assertTrue(high - low < .02f, "size " + s + " width " + w);
        }
        for (int s = 0; s <= 100; s++) for (int w = 0; w < 100; w++) {
            float v = scale(s / 100f);
            float step = height(scale((w + 1) / 100f), v, 1f, 1f, 1f) - height(scale(w / 100f), v, 1f, 1f, 1f);
            assertTrue(step > -1e-5f && step < .02f, "size " + s + " width " + w);
        }
    }

    @Test void shortBuildKeepsItsLook() {
        for (int s = 0; s < 20; s++) for (int w = s + 1; w <= 20; w++) {
            float h = scale(w / 20f), v = scale(s / 20f), mean = (float) Math.sqrt(h * v);
            float[] pre = BuildProportions.unsquash(h, v);
            assertEquals(mean, h * pre[0], 1e-4f);
            assertEquals(mean, v * pre[1], 1e-4f);
            assertEquals(mean, h * BuildProportions.headWidth(h, v), 1e-4f);
        }
    }

    @Test void tallBuildsHeadIsWidenedAndMeetsTheOldLookWhenEven() {
        assertEquals(Math.sqrt(1.25f * .75f), .75f * BuildProportions.headWidth(.75f, 1.25f), 1e-4f);
        assertEquals(1f, BuildProportions.headWidth(1.1f, 1.1f), 1e-4f);
        assertEquals(1f, BuildProportions.headWidth(0f, 0f), 1e-4f);
    }

    @Test void torsoMeetsTheHipsAtEverySizeAndWidth() {
        float widest = 0f;
        for (int s = 0; s <= 20; s++) for (int w = 0; w <= 20; w++) {
            float[] pre = BuildProportions.unsquash(scale(w / 20f), scale(s / 20f));
            for (float factor : new float[]{.8f, 1f, 1.2f}) {
                String at = "size " + s / 20f + " width " + w / 20f + " factor " + factor;
                float bottom = waist(0f, 0f, pre[0], pre[1], factor).y;
                if (pre[1] * factor >= 1f) {
                    assertTrue(bottom >= HIP - 1e-3f, at + " overlaps the legs and stays put");
                    continue;
                }
                widest = Math.max(widest, HIP - bottom);
                assertEquals(HIP, bottom + BuildProportions.waistDrop(0f, 0f, 0f, pre[0], pre[1], factor).y, 1e-3f, at);
            }
        }
        assertTrue(widest > 2f, "the range must include torsos drawn short");
    }

    @Test void crouchedWaistStaysOnTheLegs() {
        float[] pre = BuildProportions.unsquash(scale(0f), scale(1f));
        Vector3f posed = waist(.5f, .2f, 1f, 1f, 1f);
        Vector3f joined = waist(.5f, .2f, pre[0], pre[1], .8f)
                .add(BuildProportions.waistDrop(.5f, .2f, 0f, pre[0], pre[1], .8f));
        assertEquals(0f, posed.distance(joined), 1e-3f);
    }

    @Test void evenBuildIsNotMoved() {
        float[] pre = BuildProportions.unsquash(1.1f, 1.1f);
        assertEquals(0f, BuildProportions.waistDrop(.5f, .2f, 0f, pre[0], pre[1], 1f).length(), 1e-4f);
    }
}
