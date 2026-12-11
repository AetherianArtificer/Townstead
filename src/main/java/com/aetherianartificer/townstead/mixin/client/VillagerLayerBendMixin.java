package com.aetherianartificer.townstead.mixin.client;

import com.aetherianartificer.townstead.client.animation.BendStateRegistry;
import com.aetherianartificer.townstead.client.animation.emote.loader.EmoteReflection;
import com.mojang.blaze3d.vertex.PoseStack;
//? if neoforge {
import net.conczin.mca.client.model.VillagerOverlayModel;
import net.minecraft.client.model.PlayerModel;
//?} else {
/*import net.conczin.mca.client.model.VillagerEntityModelMCA;
*///?}
import net.conczin.mca.client.render.layer.VillagerLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies the latest bend angle (recorded by {@code McaAnimationBridge}) to
 * the layer model's wear parts right after MCA's {@code copyPropertiesTo}
 * runs in {@link VillagerLayer#render}.
 *
 * <p>Why: in theory, bendylib's {@code copyTransformExtended} mixin
 * propagates the bend mutator state through {@code ModelPart.copyFrom} which
 * MCA's {@code copyAttributes} calls for each wear-layer pair. In practice
 * the clothing-layer's separate {@code VillagerEntityModelMCA} instance was
 * still rendering its sleeves un-bent on guards with auto-equipped clothing
 * — bendylib's propagation chain has some subtle gap we couldn't pin down.
 * Applying the bend explicitly here, using values we already cached when the
 * bridge bent the main model, is a deterministic fallback.</p>
 */
@Mixin(VillagerLayer.class)
public abstract class VillagerLayerBendMixin<T extends LivingEntity, M extends HumanoidModel<T>> {

    //? if neoforge {
    @Shadow(remap = false) @Final public VillagerOverlayModel<T> model;
    //?} else {
    /*@Shadow(remap = false) @Final public M model;
    *///?}

    //? if neoforge {
    @Inject(method = "render", remap = false, at = @At(
            value = "INVOKE",
            target = "Lnet/conczin/mca/client/model/VillagerOverlayModel;copyFrom(Lnet/minecraft/client/model/PlayerModel;)V",
            shift = At.Shift.AFTER
    ))
    //?} else {
    /*@Inject(method = "render", remap = false, at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/HumanoidModel;m_102872_(Lnet/minecraft/client/model/HumanoidModel;)V",
            shift = At.Shift.AFTER
    ))
    *///?}
    private void townstead$reapplyBendToLayerModel(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            T entity,
            float limbAngle,
            float limbDistance,
            float partialTicks,
            float animationProgress,
            float headYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        // Without bendylib on the classpath, EmoteReflection.applyBend no-ops
        // — there's no real bend to re-apply, so skip the work.
        if (!EmoteReflection.isBendylibAvailable()) return;
        //? if neoforge {
        PlayerModel<T> layerModel = model;
        applyStoredBend(entity, "left_arm", layerModel.leftSleeve);
        applyStoredBend(entity, "right_arm", layerModel.rightSleeve);
        applyStoredBend(entity, "left_leg", layerModel.leftPants);
        applyStoredBend(entity, "right_leg", layerModel.rightPants);
        applyStoredBend(entity, "left_arm", layerModel.leftArm);
        applyStoredBend(entity, "right_arm", layerModel.rightArm);
        applyStoredBend(entity, "left_leg", layerModel.leftLeg);
        applyStoredBend(entity, "right_leg", layerModel.rightLeg);
        //?} else {
        /*if (model instanceof VillagerEntityModelMCA<?> mcaModel) {
            applyStoredBend(entity, "left_arm", mcaModel.leftArmwear);
            applyStoredBend(entity, "right_arm", mcaModel.rightArmwear);
            applyStoredBend(entity, "left_leg", mcaModel.leftLegwear);
            applyStoredBend(entity, "right_leg", mcaModel.rightLegwear);
            // Inner parts also need re-bend on the LAYER model because
            // copyPropertiesTo's per-part copyFrom may not have propagated bend.
            applyStoredBend(entity, "left_arm", mcaModel.leftArm);
            applyStoredBend(entity, "right_arm", mcaModel.rightArm);
            applyStoredBend(entity, "left_leg", mcaModel.leftLeg);
            applyStoredBend(entity, "right_leg", mcaModel.rightLeg);
        } else if (model instanceof net.conczin.mca.client.model.PlayerEntityExtendedModel<?> playerModel) {
            // Players in villager-render mode use PlayerEntityExtendedModel layers;
            // their wear parts need the same re-bend the villager layers get.
            applyStoredBend(entity, "left_arm", playerModel.leftSleeve);
            applyStoredBend(entity, "right_arm", playerModel.rightSleeve);
            applyStoredBend(entity, "left_leg", playerModel.leftPants);
            applyStoredBend(entity, "right_leg", playerModel.rightPants);
            applyStoredBend(entity, "left_arm", playerModel.leftArm);
            applyStoredBend(entity, "right_arm", playerModel.rightArm);
            applyStoredBend(entity, "left_leg", playerModel.leftLeg);
            applyStoredBend(entity, "right_leg", playerModel.rightLeg);
        }
        *///?}
    }

    @Unique
    private static void applyStoredBend(LivingEntity entity, String partName, Object part) {
        if (part == null) return;
        BendStateRegistry.State state = BendStateRegistry.get(entity.getUUID(), partName);
        if (state == null) {
            // No bend this frame — actively clear the layer model's bend mutator
            // instead of leaving it stale. bendylib's copyTransformExtended
            // doesn't reliably propagate cleared bend through copyPropertiesTo
            // (same gap that made us re-apply bend here in the first place),
            // so we clear explicitly. |angle|<1e-4 takes IBendHelper.bend's
            // clear path.
            EmoteReflection.applyBend(part, 0f, 0f);
            return;
        }
        EmoteReflection.applyBend(part, state.axis(), state.angle());
    }
}
