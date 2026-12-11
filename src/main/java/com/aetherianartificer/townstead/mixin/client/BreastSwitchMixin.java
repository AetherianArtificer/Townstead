package com.aetherianartificer.townstead.mixin.client;

import com.aetherianartificer.townstead.client.species.RigModels;
import net.conczin.mca.entity.VillagerLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if neoforge {
import net.conczin.mca.client.model.MCAModelMorphology;
import net.minecraft.client.model.geom.ModelPart;
//?} else {
/*import net.conczin.mca.client.model.CommonVillagerModel;
import net.conczin.mca.client.model.VillagerEntityBaseModelMCA;
import net.minecraft.world.entity.LivingEntity;
*///?}

/**
 * Per-species breast switch. For a species whose data sets {@code "breasts": false} (e.g.
 * skeletownies) the chest MCA shows for female villagers is hidden, so the host armor renders
 * flat-chested without losing the armor. On MCA 7.8 every chest (body, clothing, armor) is sized
 * through {@code MCAModelMorphology.applyBreastDimensions}; older MCA sets it in the model's
 * {@code setupAnim}. A player's chest is sized from MCA's stand-in villager, so the player is left to
 * MCA's default for now.
 */
//? if neoforge {
@Mixin(value = MCAModelMorphology.class, remap = false)
public abstract class BreastSwitchMixin {
    @Inject(method = "applyBreastDimensions(Lnet/conczin/mca/entity/VillagerLike;Lnet/minecraft/client/model/geom/ModelPart;)V",
            at = @At("TAIL"), expect = 1)
    private static void townstead$breastSwitch(VillagerLike<?> villager, ModelPart transform, CallbackInfo ci) {
        if (!RigModels.breasts(villager.asEntity())
                || com.aetherianartificer.townstead.client.root.IconRender.headOnly()) {
            transform.visible = false;
        }
    }
}
//?} else {
/*@Mixin(VillagerEntityBaseModelMCA.class)
public abstract class BreastSwitchMixin<T extends LivingEntity & VillagerLike<T>> {
    @Inject(method = "m_6973_", remap = false, at = @At("TAIL"))
    private void townstead$breastSwitch(T entity, float limbAngle, float limbDistance, float animationProgress,
                                        float headYaw, float headPitch, CallbackInfo ci) {
        if (!RigModels.breasts(entity) || com.aetherianartificer.townstead.client.root.IconRender.headOnly()) {
            ((CommonVillagerModel<?>) (Object) this).getBreastPart().visible = false;
        }
    }
}
*///?}
