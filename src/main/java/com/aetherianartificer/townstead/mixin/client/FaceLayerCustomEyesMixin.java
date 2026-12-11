package com.aetherianartificer.townstead.mixin.client;

import com.aetherianartificer.townstead.client.species.HumanoidEyes;
import com.aetherianartificer.townstead.client.species.TalkingBrows;
import com.mojang.blaze3d.vertex.PoseStack;
import net.conczin.mca.client.render.layer.FaceLayer;
import net.conczin.mca.client.render.layer.VillagerLayer;
import net.minecraft.client.model.HumanoidModel;
//? if neoforge {
import net.conczin.mca.client.model.VillagerOverlayModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
//?}
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hands the face over to a root's own eyes when it has an {@code eyes} gene: MCA's eyes, blink, and
 * iris tinting are skipped and {@link HumanoidEyes} draws the bearer's eye strip on the face
 * layer's own model — MCA's face shell, already head-only and posed by the time
 * {@code renderFinal} runs, so the swap needs no second model or layer. Pass-through for everyone
 * else, so ordinary villagers keep MCA's face entirely.
 *
 * <p>Which class declares {@code renderFinal} moves between MCA builds: MCA 7.6.27+ and 1.21.1
 * override it on {@code FaceLayer}, while 7.6.15 inherits it from {@code VillagerLayer}. Both are
 * targeted at {@code require = 0} so only the declaring one binds, and {@code FaceLayer}'s override
 * never reaches {@code VillagerLayer.renderFinal}, so the two can never both fire. The face-layer
 * filter keeps the {@code VillagerLayer} case scoped. {@code renderFinal} is MCA's own method
 * either way, hence {@code remap=false}. The model field lives on the superclass, reached by cast
 * rather than a {@code @Shadow} that wouldn't traverse the hierarchy. MCA 7.8 passes the layer's
 * visibility as one record, and the mixin extends {@code VillagerLayer} to name it.</p>
 */
//? if neoforge {
@Mixin(FaceLayer.class)
public abstract class FaceLayerCustomEyesMixin<T extends LivingEntity> extends VillagerLayer<T> {

    protected FaceLayerCustomEyesMixin(RenderLayerParent<T, PlayerModel<T>> renderer, VillagerOverlayModel<T> model) {
        super(renderer, model);
    }

    @Inject(method = "renderFinal", at = @At("HEAD"), cancellable = true, remap = false, expect = 1)
    private void townstead$customEyes(PoseStack transform, MultiBufferSource provider, int light, T villager,
                                      float tickDelta, Visibility visibility, CallbackInfo ci) {
        // A line being said in a conversation: brows go on before the eyes, either kind.
        TalkingBrows.render(model, transform, provider, light, villager, visibility.visible());
        if (HumanoidEyes.render(model, transform, provider, light, villager, visibility.visible(),
                visibility.glowing())) {
            ci.cancel();
        }
    }
}
//?} else {
/*@Mixin({FaceLayer.class, VillagerLayer.class})
public abstract class FaceLayerCustomEyesMixin<T extends LivingEntity, M extends HumanoidModel<T>> {

    @Inject(method = "renderFinal", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void townstead$customEyes(PoseStack transform, MultiBufferSource provider, int light, T villager,
                                      float tickDelta, boolean visible, boolean glowing, CallbackInfo ci) {
        @SuppressWarnings("unchecked")
        VillagerLayer<T, M> self = (VillagerLayer<T, M>) (Object) this;
        if (!(self instanceof FaceLayer)) return;
        // A line being said in a conversation: brows go on before the eyes, either kind.
        TalkingBrows.render(self.model, transform, provider, light, villager, visible);
        if (HumanoidEyes.render(self.model, transform, provider, light, villager, visible, glowing)) {
            ci.cancel();
        }
    }
}
*///?}
