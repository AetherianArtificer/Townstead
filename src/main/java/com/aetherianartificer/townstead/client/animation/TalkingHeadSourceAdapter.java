package com.aetherianartificer.townstead.client.animation;

import com.aetherianartificer.townstead.client.species.TalkingFace;
import net.minecraft.Util;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The head of someone saying a line in a conversation ({@link TalkingFace}). Faces keep their mouths
 * still, so speech shows here: small nods and a sway while words come out, settling in the pauses
 * between phrases, over a posture the line's feeling sets (a sad head hangs, an angry one drops its
 * chin, a surprised one draws back, a happy one tilts, a scared one trembles). Added on top of the
 * look direction and whatever else poses the head, so the speaker still faces whoever they talk to.
 *
 * <p>Wall-clock timed, so it keeps moving while a conversation pauses the game, and phased per
 * creature so two speakers never move in step. Each creature's motion eases in and out rather than
 * snapping when a phrase starts or the line ends.</p>
 */
public final class TalkingHeadSourceAdapter implements AnimationSourceAdapter {

    private static final float TAU = (float) (Math.PI * 2);
    /** How fast the motion follows a change, per second; ~0.15 s to settle. */
    private static final float EASE = 7f;

    /** One creature's eased motion: how much it is talking, and its posture. */
    private static final class Motion {
        float talk, pitch, roll;
        long lastMs;
    }

    private static final Map<Integer, Motion> MOTION = new ConcurrentHashMap<>();

    @Override
    public String id() {
        return "talking_head";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public List<AnimationTransform> collectTransforms(AnimationSourceContext context) {
        LivingEntity entity = context.entity();
        TalkingFace.State state = TalkingFace.of(entity);
        Motion motion = MOTION.get(entity.getId());
        if (state == null && motion == null) return List.of();
        if (motion == null) {
            motion = new Motion();
            motion.lastMs = Util.getMillis();
            if (MOTION.size() > 256) MOTION.clear();
            MOTION.put(entity.getId(), motion);
        }

        TalkingFace.Mood mood = state == null ? TalkingFace.Mood.NEUTRAL : state.mood();
        float targetTalk = state != null && state.talking() ? 1f : 0f;
        // Held posture for the line, radians: +pitch looks down, +roll tilts toward the right shoulder.
        float targetPitch = state == null ? 0f : switch (mood) {
            case SAD -> 0.22f;
            case ANGRY -> 0.10f;
            case SCARED -> 0.12f;
            case SURPRISED -> -0.14f;
            default -> 0f;
        };
        float targetRoll = state != null && mood == TalkingFace.Mood.HAPPY ? 0.09f : 0f;

        long now = Util.getMillis();
        float dt = Math.min(0.25f, Math.max(0f, (now - motion.lastMs) / 1000f));
        motion.lastMs = now;
        float k = Math.min(1f, dt * EASE);
        motion.talk += (targetTalk - motion.talk) * k;
        motion.pitch += (targetPitch - motion.pitch) * k;
        motion.roll += (targetRoll - motion.roll) * k;

        if (state == null && Math.abs(motion.talk) < 0.002f && Math.abs(motion.pitch) < 0.002f
                && Math.abs(motion.roll) < 0.002f) {
            MOTION.remove(entity.getId());
            return List.of();
        }

        // Speech: a nod on the phrase's beat plus a slower sway, both scaled by how much they talk.
        float t = now / 1000f + (Math.floorMod(entity.getUUID().getLeastSignificantBits(), 1000L) / 1000f) * 7f;
        float nodHz = switch (mood) {
            case HAPPY -> 2.6f;
            case ANGRY -> 2.9f;
            case SAD -> 1.6f;
            default -> 2.2f;
        };
        float nodSize = switch (mood) {
            case ANGRY -> 0.085f;
            case HAPPY -> 0.07f;
            case SAD -> 0.035f;
            default -> 0.055f;
        };
        // Nods dip down from the posture rather than bobbing both ways: |sin| reads as emphasis.
        float nod = Math.abs((float) Math.sin(TAU * nodHz * 0.5f * t)) * nodSize;
        float sway = (float) Math.sin(TAU * 0.55f * t) * 0.045f;
        float turn = (float) Math.sin(TAU * 0.37f * t + 1.3f) * 0.035f;
        float tremble = mood == TalkingFace.Mood.SCARED ? (float) Math.sin(TAU * 9f * t) * 0.02f : 0f;

        float xRot = motion.pitch + motion.talk * nod;
        float yRot = motion.talk * (turn + tremble);
        float zRot = motion.roll + motion.talk * sway;
        return List.of(AnimationTransform.rotate("head", xRot, yRot, zRot, AnimationTransform.Operation.ADD));
    }
}
