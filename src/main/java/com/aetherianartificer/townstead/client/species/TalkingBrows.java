package com.aetherianartificer.townstead.client.species;

import com.aetherianartificer.townstead.Townstead;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Brows on MCA's face shell for a villager saying a line in a conversation ({@link TalkingFace}):
 * drawn down for anger, raised in the middle for sadness and fear, lifted for surprise. MCA faces
 * have no mouth, and none is drawn on them: a painted mouth looks wrong on these faces. Each brow
 * shape is a small skin-format canvas drawn on the face layer's own model, like {@link HumanoidEyes},
 * so it wraps the head through scaling and poses. Called from {@code FaceLayerCustomEyesMixin}; a
 * custom rig (whose face is {@link SpeciesFace}) is left alone.
 *
 * <p>Head-front coordinates: column 0..7 left to right, row 0..7 top to bottom. MCA eyes sit on
 * columns 1-2 and 5-6 of rows 3-5; the brows go on rows 1-2 above them.</p>
 */
public final class TalkingBrows {

    private TalkingBrows() {}

    private static final int FACE_X = 8;
    private static final int FACE_Y = 8;
    private static final int CANVAS = 64;

    // ABGR, as NativeImage packs it. Translucent so the skin's own tone shows through.
    private static final int BROW = abgr(0x33, 0x24, 0x1C, 0xC8);

    private static final Map<TalkingFace.Mood, ResourceLocation> BAKED = new ConcurrentHashMap<>();

    /** Draws the brows on MCA's face model; nothing when this creature isn't talking with feeling. */
    public static void render(HumanoidModel<?> model, PoseStack transform, MultiBufferSource provider,
                              int light, LivingEntity entity, boolean visible) {
        if (!visible || entity == null) return;
        if (RigModels.isAlternate(RigModels.rigBaseFor(entity))) return;
        TalkingFace.State state = TalkingFace.of(entity);
        if (state == null) return;
        ResourceLocation texture = texture(state.mood());
        if (texture == null) return;
        VertexConsumer buffer = provider.getBuffer(RenderType.entityTranslucent(texture));
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
        //? if neoforge {
        model.renderToBuffer(transform, buffer, light, overlay, 0xFFFFFFFF);
        //?} else {
        /*model.renderToBuffer(transform, buffer, light, overlay, 1f, 1f, 1f, 1f);
        *///?}
    }

    /** The baked brows for a mood; null for a mood that leaves the brows as they are. */
    private static ResourceLocation texture(TalkingFace.Mood mood) {
        if (mood != TalkingFace.Mood.ANGRY && mood != TalkingFace.Mood.SAD
                && mood != TalkingFace.Mood.SCARED && mood != TalkingFace.Mood.SURPRISED) return null;
        ResourceLocation cached = BAKED.get(mood);
        if (cached != null) return cached;
        ResourceLocation id = ResourceLocation.tryParse(
                Townstead.MOD_ID + ":talking_brows/" + mood.name().toLowerCase(Locale.ROOT));
        if (id == null) return null;
        try {
            NativeImage canvas = new NativeImage(CANVAS, CANVAS, true);
            paint(canvas, mood);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(canvas));
            BAKED.put(mood, id);
            return id;
        } catch (Exception e) {
            Townstead.LOGGER.error("Failed to bake talking brows {}", mood, e);
            return null;
        }
    }

    private static void paint(NativeImage c, TalkingFace.Mood mood) {
        switch (mood) {
            case ANGRY -> {   // drawn down toward the nose
                px(c, 1, 1); px(c, 2, 2); px(c, 6, 1); px(c, 5, 2);
            }
            case SAD, SCARED -> {   // raised in the middle
                px(c, 1, 2); px(c, 2, 1); px(c, 6, 2); px(c, 5, 1);
            }
            case SURPRISED -> {   // lifted high
                px(c, 1, 1); px(c, 2, 1); px(c, 5, 1); px(c, 6, 1);
            }
            default -> {}
        }
    }

    private static void px(NativeImage c, int x, int y) {
        c.setPixelRGBA(FACE_X + x, FACE_Y + y, BROW);
    }

    private static int abgr(int r, int g, int b, int a) {
        return (a << 24) | (b << 16) | (g << 8) | r;
    }
}
