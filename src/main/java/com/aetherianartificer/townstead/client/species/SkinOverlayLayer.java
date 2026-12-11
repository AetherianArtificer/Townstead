package com.aetherianartificer.townstead.client.species;

import com.aetherianartificer.townstead.client.attachment.AttachmentClient;
import com.aetherianartificer.townstead.client.root.RootCatalogClient;
import com.aetherianartificer.townstead.client.root.RootClientStore;
import com.aetherianartificer.townstead.data.DataPackLang;
import com.aetherianartificer.townstead.root.GeneCatalogEntry;
import com.aetherianartificer.townstead.root.RootCatalogEntry;
import com.aetherianartificer.townstead.root.gene.AllelePayload;
import com.mojang.blaze3d.vertex.PoseStack;
import net.conczin.mca.client.render.layer.VillagerLayer;
//? if neoforge {
import com.aetherianartificer.townstead.compat.mca.McaClientCompat;
import net.conczin.mca.client.model.MCAModelGeometry;
import net.conczin.mca.client.model.VillagerOverlayModel;
import net.conczin.mca.client.render.VillagerLikeEntityMCARenderer;
import net.conczin.mca.entity.VillagerLike;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
//?}
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Renders an entity's expressed {@code skin_overlay} genes: player-format textures
 * painted onto the body between MCA's skin and face layers, so the detail sits ON
 * the skin and UNDER the eyes, clothing, and hair — orcish brows and noses,
 * wrinkles, freckles, scars, war paint. Textures are data-pack-synced (the same
 * named-texture pipeline rigs use); each overlay is optionally tinted flat, by the
 * bearer's resolved skin tone, or by their rendered hair colour. Inserted before
 * MCA's {@code FaceLayer} on a shell dilated between the skin and face layers.
 */
//? if neoforge {
public class SkinOverlayLayer<T extends LivingEntity> extends VillagerLayer<T> {
    // A second instance sits after MCA's FaceLayer for overlays declared {@code "layer":"over_face"}.
    private final boolean overFace;
    private final boolean slim;
    private final RenderLayerParent<T, PlayerModel<T>> renderer;

    public SkinOverlayLayer(RenderLayerParent<T, PlayerModel<T>> renderer, float dilation, boolean slim, boolean overFace) {
        super(renderer, new VillagerOverlayModel<>(LayerDefinition.create(
                MCAModelGeometry.overlayData(new CubeDeformation(dilation), slim), 64, 64).bakeRoot(), slim));
        this.renderer = renderer;
        this.slim = slim;
        this.overFace = overFace;
    }

    @Override
    public void render(PoseStack transform, MultiBufferSource provider, int light, T entity, float limbAngle,
                       float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        // MCA villagers swap between a wide and a slim body; only the matching shell draws.
        if (renderer instanceof VillagerLikeEntityMCARenderer<?> villagerRenderer
                && villagerRenderer.isUsingSlimModel() != slim) return;
        super.render(transform, provider, light, entity, limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch);
    }

    @Override
    protected void configureModel(T entity) {
        VillagerLike<?> villager = McaClientCompat.villager(entity);
        if (villager != null) model.applyMorphology(villager);
    }

    @Override
    protected boolean isTranslucent() {
        return true;
    }

    @Override
    protected void renderFinal(PoseStack transform, MultiBufferSource provider, int light, T entity,
                               float tickDelta, Visibility visibility) {
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
        // Fade with the body under it (pheno:opacity, invisibility), so marks don't float solid on a ghost.
        float fade = InvisFade.alpha(entity, tickDelta);
        for (String geneId : orderedOverlayGenes(entity)) {
            GeneCatalogEntry gene = RootCatalogClient.gene(geneId);
            if (gene.skinOverlayOverFace() != overFace) continue;
            Material material = materialFor(entity, gene);
            if (material == null) continue;
            if (gene.skinOverlayGlow()) {
                if (visibility.visible()) drawGlow(transform, provider, material.texture(), material.color());
                continue;
            }
            renderModel(transform, provider, light,
                    HandFade.color(0xFF000000 | (material.color() & 0xFFFFFF), fade),
                    material.texture(), overlay, visibility);
        }
    }

    /** Emissive, full-bright pass (glowing eyes), the same render type vanilla uses for spider eyes. */
    private void drawGlow(PoseStack transform, MultiBufferSource provider, ResourceLocation texture, int color) {
        com.mojang.blaze3d.vertex.VertexConsumer buffer = provider.getBuffer(RenderType.eyes(texture));
        model.renderToBuffer(transform, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFF000000 | (color & 0xFFFFFF));
    }
//?} else {
/*public class SkinOverlayLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends VillagerLayer<T, M> {
    // A second instance sits after MCA's FaceLayer for overlays declared "layer":"over_face".
    private final boolean overFace;

    public SkinOverlayLayer(RenderLayerParent<T, M> renderer, M model) {
        this(renderer, model, false);
    }

    public SkinOverlayLayer(RenderLayerParent<T, M> renderer, M model, boolean overFace) {
        super(renderer, model);
        this.overFace = overFace;
    }

    @Override
    protected boolean isTranslucent() {
        return true;
    }

    @Override
    public void renderFinal(PoseStack transform, MultiBufferSource provider, int light, T entity,
                            float tickDelta, boolean visible, boolean glowing) {
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
        // Fade with the body under it (pheno:opacity, invisibility), so marks don't float solid on a ghost.
        float fade = InvisFade.alpha(entity, tickDelta);
        for (String geneId : orderedOverlayGenes(entity)) {
            GeneCatalogEntry gene = RootCatalogClient.gene(geneId);
            if (gene.skinOverlayOverFace() != overFace) continue;
            Material material = materialFor(entity, gene);
            if (material == null) continue;
            if (gene.skinOverlayGlow()) {
                if (visible) drawGlow(transform, provider, material.texture(), material.color());
                continue;
            }
            draw(transform, provider, light, overlay, material.texture(),
                    HandFade.color(0xFF000000 | (material.color() & 0xFFFFFF), fade), visible, glowing);
        }
    }

    // Emissive, full-bright pass (glowing eyes), the same render type vanilla uses for spider eyes.
    private void drawGlow(PoseStack transform, MultiBufferSource provider, ResourceLocation texture, int color) {
        com.mojang.blaze3d.vertex.VertexConsumer buffer = provider.getBuffer(RenderType.eyes(texture));
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        model.renderToBuffer(transform, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b, 1f);
    }

    // Drawn by hand (the shipped MCA jars have no renderModel helper).
    private void draw(PoseStack transform, MultiBufferSource provider, int light, int overlayCoords,
                      ResourceLocation texture, int color, boolean visible, boolean glowing) {
        net.minecraft.client.renderer.RenderType layer =
                getRenderLayer(texture, visible, isTranslucent(), glowing);
        if (layer == null) return;
        com.mojang.blaze3d.vertex.VertexConsumer buffer = provider.getBuffer(layer);
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        model.renderToBuffer(transform, buffer, light, overlayCoords, r, g, b, ((color >>> 24) & 0xFF) / 255f);
    }
*///?}

    /** The gene ids the entity could paint from: its expressed set, else its origin's grant list. */
    private static Set<String> overlayGenes(LivingEntity entity) {
        Set<String> expressed = RootClientStore.expressedGenes(entity);
        if (RootClientStore.hasExpressionSync(entity) || !expressed.isEmpty()) return expressed;
        String rootId = RootClientStore.resolve(entity);
        if (rootId.isEmpty()) return Set.of();
        RootCatalogEntry origin = RootCatalogClient.origin(rootId);
        if (origin == null) return Set.of();
        Set<String> out = new LinkedHashSet<>();
        for (RootCatalogEntry.Inherited inherited : origin.inheritedGenes()) out.add(inherited.geneId());
        return out;
    }

    /** Whether the entity expresses any skin overlay. */
    public static boolean paints(LivingEntity entity) {
        for (String id : overlayGenes(entity)) {
            GeneCatalogEntry gene = RootCatalogClient.gene(id);
            if (gene != null && gene.isSkinOverlay()) return true;
        }
        return false;
    }

    /** Stable back-to-front order shared by third-person bodies and first-person hands. */
    private static List<String> orderedOverlayGenes(LivingEntity entity) {
        return overlayGenes(entity).stream()
                .filter(id -> {
                    GeneCatalogEntry gene = RootCatalogClient.gene(id);
                    return gene != null && gene.isSkinOverlay();
                })
                .sorted((left, right) -> {
                    GeneCatalogEntry a = RootCatalogClient.gene(left);
                    GeneCatalogEntry b = RootCatalogClient.gene(right);
                    int byOrder = Integer.compare(a.skinOverlayOrder(), b.skinOverlayOrder());
                    return byOrder != 0 ? byOrder : left.compareTo(right);
                })
                .toList();
    }

    /** The overlay texture id: the carried variant's own style when the gene has options. */
    private static String textureFor(LivingEntity entity, GeneCatalogEntry gene) {
        if (!gene.variants().isEmpty()) {
            String carried = AllelePayload.parse(
                    RootClientStore.resolveCarriedVariant(entity, gene.id())).variant();
            for (GeneCatalogEntry.Variant variant : gene.variants()) {
                if (variant.id().equals(carried) && !variant.texture().isEmpty()) return variant.texture();
            }
            for (GeneCatalogEntry.Variant variant : gene.variants()) {
                if (!variant.texture().isEmpty()) return variant.texture();
            }
        }
        return gene.skinOverlayTexture();
    }

    /** A data-pack-synced texture id to its DynamicTexture, else a plain resource location. */
    private static ResourceLocation resolveTexture(String id) {
        if (id == null || id.isEmpty()) return null;
        ResourceLocation synced = AttachmentClient.namedTexture(id);
        return synced != null ? synced : DataPackLang.parseId(id);
    }

    private record Material(ResourceLocation texture, int color) {}

    /** Use vertex multiply for the default fast path; bake every richer blend through SkinBlend. */
    private static Material materialFor(LivingEntity entity, GeneCatalogEntry gene) {
        String textureId = textureFor(entity, gene);
        ResourceLocation texture = resolveTexture(textureId);
        if (texture == null) return null;
        int dx = gene.skinOverlayOffsetX();
        int dy = gene.skinOverlayOffsetY();
        if (dx != 0 || dy != 0) {
            ResourceLocation shifted = com.aetherianartificer.townstead.client.skin.ShiftedTextures.get(textureId, texture, dx, dy);
            if (shifted == null) return null;
            // A shifted overlay keeps vertex tinting; baked blends apply to unshifted art only.
            return new Material(shifted, resolveTint(entity, gene.skinOverlayTint()));
        }
        int color = resolveTint(entity, gene.skinOverlayTint());
        int blend = gene.skinOverlayTintBlend();
        float strength = gene.skinOverlayTintStrength();
        if (blend != 0 || strength < 1f) {
            int packed = com.aetherianartificer.townstead.client.skin.SkinBlend.pack(
                    color & 0xFFFFFF, blend, strength);
            ResourceLocation baked = AttachmentClient.blendedNamedTexture(textureId, packed);
            if (baked != null) return new Material(baked, 0xFFFFFFFF);
        }
        return new Material(texture, color);
    }

    /** The overlay's ARGB tint: flat hex, the bearer's skin tone, their hair colour, or white. */
    private static int resolveTint(LivingEntity entity, String spec) {
        if (spec == null || spec.isEmpty()) return 0xFFFFFFFF;
        return switch (spec) {
            case "skin" -> 0xFF000000 | RigSkinColor.get(entity.getId(),
                    RigSkinTone.forEntity(entity) & 0xFFFFFF);
            case "hair" -> 0xFF000000 | (RigHairColor.get(entity.getId(), 0xFFFFFF) & 0xFFFFFF);
            default -> {
                String hex = spec.startsWith("#") ? spec.substring(1) : spec;
                try {
                    yield 0xFF000000 | (Integer.parseInt(hex, 16) & 0xFFFFFF);
                } catch (NumberFormatException e) {
                    yield 0xFFFFFFFF;
                }
            }
        };
    }

    // Set when the overlay was already painted on MCA's own visible arm this hand pass, so the
    // vanilla-arm fallback doesn't paint a second copy on the renderer's animation arm.
    private static boolean firstPersonArmPainted;

    public static void markFirstPersonArmPainted() {
        firstPersonArmPainted = true;
    }

    public static boolean consumeFirstPersonArmPainted() {
        boolean painted = firstPersonArmPainted;
        firstPersonArmPainted = false;
        return painted;
    }

    /**
     * Paint the same expressed overlay textures onto Minecraft's separate first-person hand pass.
     * Entity render layers are not invoked by {@code PlayerRenderer.renderRightHand/renderLeftHand},
     * so without this explicit pass arm pixels only appear in third person.
     */
    public static void renderFirstPersonArm(PoseStack pose, MultiBufferSource buffers, int light,
                                            AbstractClientPlayer player,
                                            HumanoidModel<AbstractClientPlayer> renderedModel,
                                            boolean left) {
        // Use the renderer's actual arm, after every animation mod has posed it. A separately baked
        // shell drifts away whenever Fresh Player Animations replaces or transforms the hand model.
        ModelPart arm = left ? renderedModel.leftArm : renderedModel.rightArm;
        renderFirstPersonPart(pose, buffers, light, player, arm);
    }

    /**
     * Paint overlays on an already-posed arm supplied by MCA's own custom-arm pass. Drawn like the
     * third-person body: faded by the bearer's opacity, glow overlays full-bright.
     */
    public static void renderFirstPersonPart(PoseStack pose, MultiBufferSource buffers, int light,
                                             AbstractClientPlayer player, ModelPart arm) {
        float fade = HandFade.alpha(player);
        if (fade <= 0f) return;
        int layerIndex = 0;
        for (String geneId : orderedOverlayGenes(player)) {
            GeneCatalogEntry gene = RootCatalogClient.gene(geneId);
            Material material = materialFor(player, gene);
            if (material == null) continue;
            boolean glow = gene.skinOverlayGlow();
            // Lifted off the arm along each face's normal, each overlay a little farther out to keep
            // stack order. Scaling around the pivot left faces near it coplanar with the arm, and
            // those z-fight once the hand is translucent.
            com.mojang.blaze3d.vertex.VertexConsumer buffer = ShellOffset.wrap(buffers.getBuffer(glow
                    ? RenderType.eyes(material.texture())
                    : RenderType.entityTranslucent(material.texture())),
                    ShellOffset.CLOTHING * 0.25f * ++layerIndex);
            int drawLight = glow ? 0xF000F0 : light;
            int color = glow ? 0xFF000000 | (material.color() & 0xFFFFFF)
                    : HandFade.color(0xFF000000 | (material.color() & 0xFFFFFF), fade);
            //? if neoforge {
            arm.render(pose, buffer, drawLight, OverlayTexture.NO_OVERLAY, color);
            //?} else {
            /*arm.render(pose, buffer, drawLight, OverlayTexture.NO_OVERLAY,
                    ((color >> 16) & 0xFF) / 255f, ((color >> 8) & 0xFF) / 255f,
                    (color & 0xFF) / 255f, ((color >>> 24) & 0xFF) / 255f);
            *///?}
        }
    }
}
