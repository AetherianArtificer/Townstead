package com.aetherianartificer.townstead.mixin.client;

import com.aetherianartificer.townstead.profession.ProfessionClothing;
import com.aetherianartificer.townstead.profession.def.ClothingChoice;
import com.mojang.blaze3d.vertex.PoseStack;
import net.conczin.mca.client.render.layer.HairLayer;
import net.conczin.mca.client.render.layer.VillagerLayer;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.client.model.HumanoidModel;
//? if neoforge {
import net.conczin.mca.client.model.VillagerOverlayModel;
import net.conczin.mca.entity.VillagerLike;
import net.minecraft.client.model.PlayerModel;
//?}
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies an outfit's opt-in hair coverage after MCA has copied parent-model visibility. */
@Mixin(HairLayer.class)
//? if neoforge {
public abstract class HairLayerCoveredClothingMixin<T extends LivingEntity> extends VillagerLayer<T> {

    protected HairLayerCoveredClothingMixin(RenderLayerParent<T, PlayerModel<T>> parent, VillagerOverlayModel<T> model) {
        super(parent, model);
    }

    // MCA sets the hair model's visibility and morphology at the top of renderLayer, just before drawing.
    @Inject(method = "renderLayer", remap = false, expect = 1, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/conczin/mca/client/model/VillagerOverlayModel;applyMorphology(Lnet/conczin/mca/entity/VillagerLike;)V"))
    private void townstead$applyClothingHairCoverage(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                                                      T entity, VillagerLike<?> appearance, float partialTick,
                                                      Visibility visibility, CallbackInfo ci) {
    //?} else {
    /*public abstract class HairLayerCoveredClothingMixin<T extends LivingEntity, M extends HumanoidModel<T>>
        extends VillagerLayer<T, M> {

    protected HairLayerCoveredClothingMixin(RenderLayerParent<T, M> parent, M model) {
        super(parent, model);
    }

    @Inject(method = "renderFinal", remap = false, at = @At("HEAD"), expect = 1)
    private void townstead$applyClothingHairCoverage(PoseStack poseStack,
                                                      MultiBufferSource buffers,
                                                      int packedLight,
                                                      T entity,
                                                      float partialTick,
                                                      boolean visible,
                                                      boolean glowing,
                                                      CallbackInfo ci) {
    *///?}
        // The rendered entity carries the hair sync: for a player that's the player, not MCA's stand-in
        // villager (a separate, never-synced entity whose hair read always defaulted to on).
        if (!com.aetherianartificer.townstead.client.root.RootClientStore.usesHair(entity)) {
            this.model.setAllVisible(false);
            return;
        }
        if (!(com.aetherianartificer.townstead.compat.mca.McaClientCompat.villager(entity) instanceof VillagerEntityMCA villager)) return;
        ClothingChoice.HairPolicy policy = ProfessionClothing.hairPolicy(villager);
        if (policy == ClothingChoice.HairPolicy.HIDDEN) {
            this.model.setAllVisible(false);
        } else if (policy == ClothingChoice.HairPolicy.COVERED) {
            // MCA renders head hair on both a close-fitting cube and a larger outer shell.
            // A complete hat must suppress both, while body and arm parts remain available
            // for hairstyles that hang below the headwear.
            this.model.head.visible = false;
            this.model.hat.visible = false;
        }
    }
}
