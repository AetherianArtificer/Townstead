package com.aetherianartificer.townstead.client.species;

import com.aetherianartificer.townstead.client.root.RootCatalogClient;
import com.aetherianartificer.townstead.client.root.RootClientStore;
import com.aetherianartificer.townstead.root.GeneCatalogEntry;
import com.aetherianartificer.townstead.root.RootCatalogEntry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.conczin.mca.entity.ai.Genetics;
import net.conczin.mca.entity.ai.Traits;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Applies a stocky race's per-part build proportions so its model parts aren't squashed.
 *
 * <p>MCA renders the whole model with one scale {@code (width, height, width)}, applied to every
 * part — so a body that's wider than it is tall (any short, stocky build) gets flattened parts.
 * For a bearer whose origin carries the {@code townstead_roots:proportions} gene, each part the
 * gene lists has that squash <b>neutralized</b>, anchored at the geometric mean of the horizontal and
 * vertical scale ({@code mean = sqrt(horiz*vert)}), then multiplied by the gene's factor for that
 * part. {@code 1.0} = proportioned at the build's own average size (no resize, just un-squashed);
 * {@code >1}/{@code <1} = stylize.</p>
 *
 * <p>A body taller than it is wide isn't squashed: it keeps MCA's height and width, and only its
 * head is widened to the mean, so a tall thin build doesn't get a stretched face.</p>
 *
 * <p><b>Opt-in and data-driven.</b> Resolved client-side via the synced origin catalog (the same path
 * the skin-tint layer uses). A bearer with no proportions gene — every base-mod/Overworlder villager,
 * and any part a gene omits — has its part scale reset to {@code (1,1,1)} every frame: MCA's normal
 * proportions, byte-for-byte. The unconditional reset also stops a stocky body's scale leaking onto
 * the next normal one (the renderer reuses one model instance per layer). The head/limb scales
 * propagate to the skin/hair/clothing layers via {@code VillagerLayer.copyPropertiesTo}.</p>
 *
 * <p>Shared by MCA's villager model and its player model (a villager-mode player is drawn with the
 * latter, which is not a villager model), so the editor's villager preview and the player in the
 * world wear the same build.</p>
 */
public final class BuildProportions {

    private BuildProportions() {}

    /**
     * Scale {@code model}'s parts for {@code entity}'s build. {@code genetics}/{@code traits} are the
     * body's MCA genes (a player's come from MCA's stand-in villager), or null when unknown.
     */
    public static void apply(HumanoidModel<?> model, LivingEntity entity, @Nullable Genetics genetics,
                             @Nullable Traits traits) {
        GeneCatalogEntry proportions = proportionsGene(entity);

        // De-squash factors from the body's own genetics × traits build (the same factors MCA's
        // renderer scales the whole model by; gender/dimensions are skipped — minor, and absent on
        // the 1.20.1 entity API). 1.0 when uniform or when there's no proportions gene to apply.
        float xz0 = 1.0f;
        float y0 = 1.0f;
        float headXz0 = 1.0f;
        // Lean↔stout position from the individual's rolled width gene, mapped through the gene's
        // own width range (so the spread covers the race's actual roll, and MCA's width blending
        // makes bulk heritable). Only lean:stout entries read it.
        float bulk = 0.5f;
        if (proportions != null) {
            if (genetics != null && traits != null) {
                float horiz = genetics.getHorizontalScaleFactor() * traits.getHorizontalScaleFactor();
                float vert = genetics.getVerticalScaleFactor() * traits.getVerticalScaleFactor();
                float[] unsquash = unsquash(horiz, vert);
                xz0 = unsquash[0];
                y0 = unsquash[1];
                headXz0 = headWidth(horiz, vert);
            }
            if (genetics != null) {
                float width = genetics.getGene(Genetics.WIDTH);
                float[] range = proportions.proportionBulkRange();
                bulk = range != null && range[1] - range[0] > 1.0e-4f
                        ? Math.max(0f, Math.min(1f, (width - range[0]) / (range[1] - range[0])))
                        : width;
            }
        }

        scalePart(model.head, proportions, "head", headXz0, y0, bulk);
        scalePart(model.hat, proportions, "head", headXz0, y0, bulk);
        scalePart(model.rightArm, proportions, "arms", xz0, y0, bulk);
        scalePart(model.leftArm, proportions, "arms", xz0, y0, bulk);
        scalePart(model.rightLeg, proportions, "legs", xz0, y0, bulk);
        scalePart(model.leftLeg, proportions, "legs", xz0, y0, bulk);
        scalePart(model.body, proportions, "body", xz0, y0, bulk);
        attachLimbs(model);
        // the first-person hand is placed by its own pass
        Vector3f moved = FirstPersonArmPose.drawingHand() ? new Vector3f() : joinWaist(model);
        moved.y -= groundFeet(model);
        //? if forge {
        /*if (shortTorso(model)) carryChest(model, moved);
        *///?}

        // Hidden features (prevent_feature_render): zero the listed groups after proportions.
        com.aetherianartificer.townstead.client.root.HideFeatures.hide(
                model, com.aetherianartificer.townstead.client.root.HideFeatures.hiddenGroups(entity));
        // a root icon is the head alone
        if (com.aetherianartificer.townstead.client.root.IconRender.headOnly()) {
            com.aetherianartificer.townstead.client.root.HideFeatures.hide(model,
                    com.aetherianartificer.townstead.client.root.IconRender.BELOW_THE_NECK);
        }
    }

    /**
     * The factors {@code {sideways, vertical}} that bring a squashed body's width and height to their
     * mean. A body at least as tall as it is wide is left at MCA's own height and width.
     */
    static float[] unsquash(float horiz, float vert) {
        if (horiz <= 1.0e-4f || vert <= 1.0e-4f || vert >= horiz) return new float[]{1f, 1f};
        float mean = (float) Math.sqrt(horiz * vert);
        return new float[]{mean / horiz, mean / vert};
    }

    /** The head's sideways factor: the mean for every build, so a tall one only ever gains width. */
    static float headWidth(float horiz, float vert) {
        if (horiz <= 1.0e-4f || vert <= 1.0e-4f) return 1f;
        return (float) Math.sqrt(vert / horiz);
    }

    /** Every part back to MCA's own scale (a body drawn without a build, on a reused model). */
    public static void reset(HumanoidModel<?> model) {
        for (ModelPart part : new ModelPart[]{model.head, model.hat, model.rightArm, model.leftArm,
                model.rightLeg, model.leftLeg, model.body}) {
            scalePart(part, null, "", 1f, 1f, 0.5f);
        }
        attachLimbs(model);
    }

    // The player mesh MCA draws with: arms pivot 5 px out with their inner face 1 px in from the
    // pivot, on a torso 4 px either side of centre; legs pivot 1.9 px out.
    private static final float ARM_PIVOT = 5.0f;
    private static final float ARM_INNER = 1.0f;
    private static final float TORSO_HALF = 4.0f;
    private static final float LEG_PIVOT = 1.9f;
    private static final float LEG_LENGTH = 12.0f;
    private static final float TORSO_LENGTH = 12.0f;
    private static final float CROUCHED_NECK = 3.2f;

    /**
     * Each part scales about its own pivot, so a narrowed torso pulls in from its sides while a
     * narrowed arm shrinks out toward its shoulder pivot, and the two come apart. Draw the arms
     * back in until their inner faces meet the torso (only ever inward: a stout build that already
     * overlaps keeps its look). The hips spread with the legs' width either way, so legs scaled
     * like the torso sit exactly as vanilla's do, resized: every layer's shell then keeps vanilla's
     * spacing where torso and legs overlap at the waist, instead of one layer's torso landing on
     * another's legs and z-fighting.
     */
    private static void attachLimbs(HumanoidModel<?> model) {
        // vanilla setupAnim sets the arm pivots (±5, or swung round by an attack) every frame, so
        // scaling them here never compounds
        float torso = PartPreScale.totalX(model.body);
        float arm = Math.min(ARM_PIVOT, TORSO_HALF * torso + ARM_INNER * PartPreScale.totalX(model.rightArm)) / ARM_PIVOT;
        model.rightArm.x *= arm;
        model.rightArm.z *= arm;
        arm = Math.min(ARM_PIVOT, TORSO_HALF * torso + ARM_INNER * PartPreScale.totalX(model.leftArm)) / ARM_PIVOT;
        model.leftArm.x *= arm;
        model.leftArm.z *= arm;
        // nothing else moves a leg pivot sideways, so these are set outright (and put back by reset())
        model.rightLeg.x = -LEG_PIVOT * PartPreScale.totalX(model.rightLeg);
        model.leftLeg.x = LEG_PIVOT * PartPreScale.totalX(model.leftLeg);
    }

    /**
     * The torso scales about the neck, so one drawn shorter than MCA's pulls its waist up off the
     * hips. Move everything above the hips by the missing length, so the waist stays where the pose
     * put it. A torso drawn longer overlaps the legs and is left alone. Returns the move.
     */
    private static Vector3f joinWaist(HumanoidModel<?> model) {
        if (!shortTorso(model)) return new Vector3f();
        PartPreScale scale = (PartPreScale) (Object) model.body;
        Vector3f drop = waistDrop(model.body.xRot, model.body.yRot, model.body.zRot,
                scale.townstead$preScaleX(), scale.townstead$preScaleY(), model.body.yScale);
        for (ModelPart part : new ModelPart[]{model.head, model.hat, model.rightArm, model.leftArm, model.body}) {
            part.x += drop.x;
            part.y += drop.y;
            part.z += drop.z;
        }
        return drop;
    }

    private static boolean shortTorso(HumanoidModel<?> model) {
        return PartPreScale.totalY(model.body) < 1f;
    }

    /** Vanilla's elytra and cape hang from the standing neck: bring them down with a lowered torso. */
    public static void hangOnBack(PoseStack pose, HumanoidModel<?> model, LivingEntity entity) {
        if (!shortTorso(model) || RigModels.isGeneric(RigModels.rigBaseFor(entity))) return;
        ModelPart body = model.body;
        pose.translate(body.x / 16f, (body.y - (model.crouching ? CROUCHED_NECK : 0f)) / 16f, body.z / 16f);
    }

    //? if forge {
    /*// This MCA draws the chest as a part of its own, under its own scale.
    private static void carryChest(HumanoidModel<?> model, Vector3f moved) {
        if (!(model instanceof net.conczin.mca.client.model.CommonVillagerModel<?> mca)) return;
        float size = mca.getBreastSize() * mca.getDimensions().getBreasts();
        for (ModelPart part : mca.getBreastParts()) {
            part.x += moved.x / (size * 0.2f + 1.05f);
            part.y += moved.y / (size * 0.75f + 0.75f);
            part.z += moved.z / (size * 0.45f + 0.75f);
        }
    }
    *///?}

    /** From the waist of a torso posed and scaled this way to the waist of the same pose unscaled. */
    static Vector3f waistDrop(float xRot, float yRot, float zRot, float preXz, float preY, float yScale) {
        Vector3f waist = new Vector3f(0f, TORSO_LENGTH, 0f).rotate(new Quaternionf().rotationZYX(zRot, yRot, xRot));
        return new Vector3f(waist.x * (1f - preXz * yScale), waist.y * (1f - preY * yScale),
                waist.z * (1f - preXz * yScale));
    }

    /**
     * Legs scale about the hip, so a longer leg pushes the feet below the ground line and a shorter
     * one lifts them off it. Shift every part by the difference to keep the feet on the ground.
     * Vanilla setupAnim sets each part's y every frame, so the shift never compounds. Returns the lift.
     */
    private static float groundFeet(HumanoidModel<?> model) {
        float lift = LEG_LENGTH * (PartPreScale.totalY(model.rightLeg) - 1f);
        if (Math.abs(lift) < 1.0e-4f) return 0f;
        for (ModelPart part : new ModelPart[]{model.head, model.hat, model.rightArm, model.leftArm,
                model.rightLeg, model.leftLeg, model.body}) {
            part.y -= lift;
        }
        return lift;
    }

    /**
     * Set {@code part}'s scale: when the gene lists this group, the de-squash {@code (xz0,y0)} times
     * the part's per-axis factors (clamped); otherwise reset to {@code (1,1,1)} so the part keeps
     * MCA's squash. Per-axis factors stylize without stretching — thick arms that aren't longer,
     * a torso that's deep but not tall. The de-squash goes in before the part's rotation, since
     * MCA's squash is in the body's frame; the factors after it, in the part's own.
     */
    private static void scalePart(ModelPart part, @Nullable GeneCatalogEntry proportions,
                                  String group, float xz0, float y0, float bulk) {
        float[] factor = proportions == null ? null : proportions.proportionScale(group, bulk);
        if (factor == null) {
            PartPreScale.set(part, 1f, 1f, 1f);
            part.xScale = 1f;
            part.yScale = 1f;
            part.zScale = 1f;
            return;
        }
        PartPreScale.set(part, xz0, y0, xz0);
        part.xScale = Math.max(0.4f, Math.min(2.5f, xz0 * factor[0])) / xz0;
        part.yScale = Math.max(0.4f, Math.min(2.5f, y0 * factor[1])) / y0;
        part.zScale = Math.max(0.4f, Math.min(2.5f, xz0 * factor[2])) / xz0;
    }

    /** The proportions gene on the entity's applied origin (synced catalog), or {@code null}. */
    private static @Nullable GeneCatalogEntry proportionsGene(LivingEntity entity) {
        String rootId = RootClientStore.resolve(entity);
        if (rootId.isEmpty()) return null;
        RootCatalogEntry origin = RootCatalogClient.origin(rootId);
        if (origin == null) return null;
        for (RootCatalogEntry.Inherited inherited : origin.inheritedGenes()) {
            GeneCatalogEntry gene = RootCatalogClient.gene(inherited.geneId());
            if (gene != null && gene.isProportions()) return gene;
        }
        return null;
    }
}
