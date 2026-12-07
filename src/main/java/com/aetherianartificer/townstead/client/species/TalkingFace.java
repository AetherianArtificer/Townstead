package com.aetherianartificer.townstead.client.species;

import com.aetherianartificer.townstead.Townstead;
import com.aetherianartificer.townstead.compat.ModCompat;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * The face someone makes while they talk in a conversation, for the face paths Townstead draws: a
 * custom rig's eye and mouth strips ({@link SpeciesFace}), a humanoid root's own eyes
 * ({@link HumanoidEyes}) and MCA's face shell ({@link TalkingBrows}, brows only). A dialogue mod says what face to
 * make through a {@link Source}; with none installed {@link #of} is always null and every face keeps
 * its usual blink and mood reactions.
 *
 * <p>The source is Let's Talk when it is present ({@code compat.letstalk.LetsTalkFaces}), looked up
 * once, on the first face drawn, so nothing of it loads without the mod.</p>
 */
public final class TalkingFace {

    private TalkingFace() {}

    /** The feelings a face can show; a line's emotion folds onto one of these. */
    public enum Mood { NEUTRAL, HAPPY, SAD, ANGRY, SCARED, SURPRISED }

    /**
     * What a face shows this frame.
     *
     * @param mood    the feeling to show
     * @param talking words are coming out now, so the head moves with them; false between phrases
     */
    public record State(Mood mood, boolean talking) {
        /** The eye frame of a strip ordered {@code [open, blink, happy, unhappy]}. */
        public int eyeFrame() {
            return switch (mood) {
                case HAPPY -> FaceExpression.EYES_HAPPY;
                case SAD, ANGRY, SCARED -> FaceExpression.EYES_UNHAPPY;
                default -> FaceExpression.EYES_OPEN;
            };
        }

        /** The mouth frame of a strip ordered {@code [neutral, happy, unhappy]}. */
        public int mouthFrame() {
            return switch (mood) {
                case HAPPY -> FaceExpression.MOUTH_HAPPY;
                case SAD, ANGRY, SCARED -> FaceExpression.MOUTH_UNHAPPY;
                default -> FaceExpression.MOUTH_NEUTRAL;
            };
        }
    }

    /** Where faces come from: null when this creature is not in a conversation. */
    public interface Source {
        @Nullable State read(LivingEntity entity);
    }

    private static volatile Source source;
    private static volatile boolean probed;

    public static void setSource(@Nullable Source next) {
        source = next;
    }

    /** The face this creature makes now, or null to leave its face to its usual animation. */
    public static @Nullable State of(LivingEntity entity) {
        if (!probed) probe();
        Source current = source;
        if (current == null || entity == null) return null;
        try {
            return current.read(entity);
        } catch (RuntimeException | LinkageError e) {
            Townstead.LOGGER.warn("Talking faces turned off: the dialogue mod's face source failed", e);
            source = null;
            return null;
        }
    }

    /**
     * Whether Townstead animates this creature's face: an MCA villager, whose face shell gets
     * brows, or a creature whose rig has a face of its own.
     */
    public static boolean animates(Entity entity) {
        if (entity instanceof VillagerEntityMCA) return true;
        if (!(entity instanceof LivingEntity living)) return false;
        String rigBase = RigModels.rigBaseFor(living);
        if (!RigModels.isAlternate(rigBase)) return false;
        var def = RigModels.definition(rigBase);
        return def != null && def.face() != null;
    }

    /** A line's emotion as a mood; anything unknown is neutral. */
    public static Mood mood(@Nullable String emotion) {
        if (emotion == null) return Mood.NEUTRAL;
        return switch (emotion.toLowerCase(Locale.ROOT)) {
            case "happy", "excited", "flirty", "joyful", "glad", "amused", "laugh", "laughing" -> Mood.HAPPY;
            case "sad", "sorrow", "grief", "hurt", "tired" -> Mood.SAD;
            case "angry", "yell", "mad", "furious", "annoyed" -> Mood.ANGRY;
            case "scared", "nervous", "afraid", "fear", "worried", "anxious" -> Mood.SCARED;
            case "surprised", "shocked", "astonished" -> Mood.SURPRISED;
            default -> Mood.NEUTRAL;
        };
    }

    private static synchronized void probe() {
        if (probed) return;
        probed = true;
        if (!ModCompat.isLoaded("letstalk")) return;
        try {
            com.aetherianartificer.townstead.compat.letstalk.LetsTalkFaces.install();
        } catch (LinkageError e) {
            // A Let's Talk from before its face API: faces stay as they are.
            Townstead.LOGGER.info("Let's Talk has no face API here; talking faces are off");
        }
    }
}
