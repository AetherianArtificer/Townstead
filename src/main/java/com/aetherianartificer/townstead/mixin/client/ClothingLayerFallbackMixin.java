package com.aetherianartificer.townstead.mixin.client;

import com.aetherianartificer.townstead.profession.ClientProfessionClothing;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if neoforge {
import com.mojang.blaze3d.vertex.PoseStack;
import net.conczin.mca.client.render.VillagerLikeEntityMCARenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Mob;
//?} else {
/*import net.conczin.mca.client.render.layer.ClothingLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

/**
 * Applies per-client clothing fallbacks before MCA resolves its clothing texture. On 1.21.1 MCA
 * resolves it once per frame at the start of the renderer's {@code render}, before any layer.
 */
//? if neoforge {
@Mixin(value = VillagerLikeEntityMCARenderer.class, remap = false)
public abstract class ClothingLayerFallbackMixin<T extends Mob> {

    @Inject(method = "render(Lnet/minecraft/world/entity/Mob;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            remap = false, at = @At("HEAD"), expect = 1)
    private void townstead$avoidMissingClothingTexture(T entity, float yaw, float tickDelta, PoseStack transform,
                                                       MultiBufferSource buffers, int light, CallbackInfo ci) {
    //?} else {
/*@Mixin(ClothingLayer.class)
public abstract class ClothingLayerFallbackMixin<T extends LivingEntity, M extends HumanoidModel<T>> {

    @Inject(method = "getSkin", remap = false, at = @At("HEAD"), expect = 1)
    private void townstead$avoidMissingClothingTexture(T entity,
            CallbackInfoReturnable<ResourceLocation> cir) {
    *///?}
        if (com.aetherianartificer.townstead.compat.mca.McaClientCompat.villager(entity) instanceof VillagerEntityMCA villager) {
            ClientProfessionClothing.ensureRenderable(villager);
        }
    }
}
