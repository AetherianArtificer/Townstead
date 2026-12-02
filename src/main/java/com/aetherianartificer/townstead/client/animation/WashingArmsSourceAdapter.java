package com.aetherianartificer.townstead.client.animation;

import com.aetherianartificer.townstead.client.animation.emote.loader.EmoteReflection;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Elbows bent by another mod's washing work, such as Bit of a Mess scrubbing laundry or oneself in a tub. That mod poses the arms
 * itself; this bends each forearm by what it says, so MCA's skin, clothes and sleeves bend with it instead of the arm being drawn
 * straight. Placed before emotes, so an emote still has the last word on the arms it moves.
 */
public final class WashingArmsSourceAdapter implements AnimationSourceAdapter {

    /**
     * A body's forearm bends now, right then left, in radians as a clip has them (negative bends forward), or null. Set by the link
     * to the mod doing the work, when it's installed; nothing until then.
     */
    public static volatile Function<LivingEntity, float[]> bends = body -> null;

    @Override public String id() { return "washing_arms"; }

    @Override public boolean isAvailable() { return EmoteReflection.isBendylibAvailable(); }

    @Override public List<AnimationTransform> collectTransforms(AnimationSourceContext context) {
        float[] now = bends.apply(context.entity());
        if (now == null) return List.of();
        List<AnimationTransform> out = new ArrayList<>(2);
        if (Math.abs(now[0]) > 1e-4F) out.add(bend("right_arm", now[0]));
        if (Math.abs(now[1]) > 1e-4F) out.add(bend("left_arm", now[1]));
        return out;
    }

    /** A bend at the elbow alone: the arm's own turn is the other mod's, already on the model. */
    private static AnimationTransform bend(String arm, float angle) {
        return new AnimationTransform(arm, null, null, null, null, null, null, null, null, null, angle, 0F,
                false, false, true, AnimationTransform.Operation.SET);
    }
}
