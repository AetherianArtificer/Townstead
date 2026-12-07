package com.aetherianartificer.townstead.compat.letstalk;

import com.aetherianartificer.letstalk.api.v1.client.DialogueExpression;
import com.aetherianartificer.letstalk.api.v1.client.LetsTalkClient;
import com.aetherianartificer.townstead.client.species.TalkingFace;

/**
 * Let's Talk says what face each creature in a conversation makes; Townstead makes it on MCA
 * villagers and on roots with a face of their own. The only class that touches Let's Talk, loaded
 * from {@link TalkingFace} when the mod is present.
 */
public final class LetsTalkFaces {

    private LetsTalkFaces() {}

    public static void install() {
        TalkingFace.setSource(entity -> {
            DialogueExpression face = LetsTalkClient.expression(entity);
            if (face == null) return null;
            TalkingFace.Mood mood = TalkingFace.mood(face.emotion());
            // A listener keeps their own face; Let's Talk calls a listener neutral. Mouths stay still
            // (a moving mouth looks wrong on these faces): speech shows in the head instead.
            if (!face.speaking() && mood == TalkingFace.Mood.NEUTRAL) return null;
            return new TalkingFace.State(mood, face.speaking() && face.talking());
        });
        // Townstead owns these faces, so Let's Talk's stand-in jaw must not move them either.
        LetsTalkClient.registerFaces(TalkingFace::animates);
    }
}
