package com.aetherianartificer.townstead.mixin.client;

import com.aetherianartificer.townstead.client.species.IrisTint;
import com.mojang.blaze3d.vertex.PoseStack;
import net.conczin.mca.client.render.layer.FaceLayer;
import net.conczin.mca.client.render.layer.VillagerLayer;
import net.conczin.mca.client.resources.EyeTextureLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if neoforge {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.conczin.mca.client.model.VillagerOverlayModel;
import net.conczin.mca.entity.VillagerLike;
import net.conczin.mca.entity.ai.Genetics;
import net.conczin.mca.resources.EyeDefinition;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import org.spongepowered.asm.mixin.Unique;
//?} else {
/*import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

/**
 * An {@code iris} gene recolors MCA's own iris (every face keeps its shape, lashes and blink), and a
 * glowing one redraws the iris emissive. On MCA 7.8 the iris is drawn as shadow, primary and
 * highlight tone layers: the gene's colour replaces the colour those tones are built from, and a
 * glowing iris draws each tone layer again as {@code RenderType.eyes}. MCA's methods, hence
 * {@code remap=false}.
 */
//? if neoforge {
@Mixin(FaceLayer.class)
public abstract class FaceLayerIrisMixin<T extends LivingEntity> extends VillagerLayer<T> {
    // The entity being drawn (a player, not MCA's stand-in villager), for the eye calls below it.
    @Unique
    private LivingEntity townstead$drawn;

    protected FaceLayerIrisMixin(RenderLayerParent<T, PlayerModel<T>> renderer, VillagerOverlayModel<T> model) {
        super(renderer, model);
    }

    @Inject(method = "renderFinal", at = @At("HEAD"), remap = false)
    private void townstead$trackDrawn(PoseStack transform, MultiBufferSource provider, int light, T villager,
                                      float tickDelta, Visibility visibility, CallbackInfo ci) {
        townstead$drawn = villager;
    }

    @Inject(method = "renderFinal", at = @At("RETURN"), remap = false)
    private void townstead$clearDrawn(PoseStack transform, MultiBufferSource provider, int light, T villager,
                                      float tickDelta, Visibility visibility, CallbackInfo ci) {
        townstead$drawn = null;
    }

    @WrapOperation(method = "renderEyes", remap = false, expect = 3, at = @At(value = "INVOKE",
            target = "Lnet/conczin/mca/client/resources/EyeTextureLayers;resolveTones(Lnet/conczin/mca/resources/EyeDefinition;Lnet/conczin/mca/entity/VillagerLike;ZF)Lnet/conczin/mca/resources/EyeDefinition$Tones;"))
    private EyeDefinition.Tones townstead$irisTint(EyeDefinition definition, VillagerLike<?> villager, boolean left,
                                                   float tickDelta, Operation<EyeDefinition.Tones> original) {
        IrisTint.Tint tint = townstead$drawn == null ? null : IrisTint.of(townstead$drawn);
        if (tint == null || !tint.override()) return original.call(definition, villager, left, tickDelta);
        return EyeTextureLayers.resolveTones(definition, 0xFF000000 | tint.rgb(left),
                villager.getGenetics().getGene(Genetics.EYE_BRIGHTNESS));
    }

    @WrapOperation(method = "renderTones", remap = false, expect = 3, at = @At(value = "INVOKE",
            target = "Lnet/conczin/mca/client/render/layer/FaceLayer;renderEyeModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/resources/ResourceLocation;ILnet/conczin/mca/client/render/layer/VillagerLayer$Visibility;)V"))
    private void townstead$irisGlow(FaceLayer<?> layer, PoseStack transform, MultiBufferSource provider, int light,
                                    int color, ResourceLocation texture, int overlay, Visibility visibility,
                                    Operation<Void> original) {
        original.call(layer, transform, provider, light, color, texture, overlay, visibility);
        if (texture == null || !visibility.visible() || townstead$drawn == null) return;
        IrisTint.Tint tint = IrisTint.of(townstead$drawn);
        if (tint == null || !tint.glow()) return;
        model.renderToBuffer(transform, provider.getBuffer(RenderType.eyes(texture)), 0xF000F0,
                OverlayTexture.NO_OVERLAY, color | 0xFF000000);
    }
}
//?} else {
/*@Mixin(FaceLayer.class)
public abstract class FaceLayerIrisMixin<T extends LivingEntity, M extends HumanoidModel<T>> {

    @Shadow(remap = false)
    private ResourceLocation getOrGenerateEyeLayer(ResourceLocation original, EyeTextureLayers.Layer layer,
                                                   EyeTextureLayers.Side side) { throw new AssertionError(); }

    @Shadow(remap = false)
    private boolean isBlinking(T villager) { throw new AssertionError(); }

    @Inject(method = "getEyeColor", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void townstead$irisTint(T villager, float tickDelta, boolean left, CallbackInfoReturnable<Integer> cir) {
        IrisTint.Tint tint = IrisTint.of(villager);
        if (tint != null && tint.override()) cir.setReturnValue(0xFF000000 | tint.rgb(left));
    }

    @Inject(method = "renderFinal", at = @At("TAIL"), remap = false, require = 0)
    private void townstead$irisGlow(PoseStack transform, MultiBufferSource provider, int light, T villager,
                                    float tickDelta, boolean visible, boolean glowing, CallbackInfo ci) {
        if (!visible) return;
        IrisTint.Tint tint = IrisTint.of(villager);
        if (tint == null || !tint.glow() || isBlinking(villager)) return;
        @SuppressWarnings("unchecked")
        VillagerLayer<T, M> self = (VillagerLayer<T, M>) (Object) this;
        ResourceLocation iris = getOrGenerateEyeLayer(self.getSkin(villager),
                EyeTextureLayers.Layer.IRIS, EyeTextureLayers.Side.FULL);
        if (iris == null) return;
        var buffer = provider.getBuffer(RenderType.eyes(iris));
        // an editable iris glows in MCA's own eye colour (a player's lives on MCA's stand-in villager)
        net.conczin.mca.entity.VillagerLike<?> like = tint.override() ? null
                : com.aetherianartificer.townstead.compat.mca.McaClientCompat.villager(villager);
        int color = tint.override() ? tint.rgb()
                : like != null ? EyeTextureLayers.getStaticEyeColor(like, false) & 0xFFFFFF : 0xFFFFFF;
        self.model.renderToBuffer(transform, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY,
                ((color >> 16) & 0xFF) / 255f, ((color >> 8) & 0xFF) / 255f, (color & 0xFF) / 255f, 1f);
    }
}
*///?}
