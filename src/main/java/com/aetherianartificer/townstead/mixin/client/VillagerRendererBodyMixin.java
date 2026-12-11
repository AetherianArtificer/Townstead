package com.aetherianartificer.townstead.mixin.client;

//? if neoforge {
import com.aetherianartificer.townstead.client.species.InvisFade;
import com.aetherianartificer.townstead.client.species.RigModels;
import net.conczin.mca.client.render.DynamicSkinCache;
import net.conczin.mca.client.render.VillagerLikeEntityMCARenderer;
import net.conczin.mca.entity.VillagerLike;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * MCA draws a villager's skin with the renderer's own model, not a layer. Hide that body under an
 * alternate rig, where the rig layer draws the body, and keep it translucent while the villager
 * fades in or out of invisibility.
 */
@Mixin(value = VillagerLikeEntityMCARenderer.class, remap = false)
public abstract class VillagerRendererBodyMixin {

    @Inject(method = "getRenderType(Lnet/minecraft/world/entity/Mob;ZZZ)Lnet/minecraft/client/renderer/RenderType;",
            at = @At("HEAD"), cancellable = true, expect = 1)
    private void townstead$body(Mob villager, boolean showBody, boolean translucent, boolean showOutline,
                                CallbackInfoReturnable<RenderType> cir) {
        if (RigModels.isAlternate(RigModels.rigBaseFor(villager))) {
            cir.setReturnValue(null);
            return;
        }
        float fade = InvisFade.bodyPass();
        if (fade <= 0f || fade >= 1f || showOutline || !(villager instanceof VillagerLike<?> appearance)) return;
        boolean slim = ((VillagerLikeEntityMCARenderer<?>) (Object) this).isUsingSlimModel();
        ResourceLocation skin = DynamicSkinCache.getSkinTexture(appearance, slim);
        if (skin != null) cir.setReturnValue(RenderType.itemEntityTranslucentCull(skin));
    }
}
//?} else {
/*import net.conczin.mca.client.render.VillagerLikeEntityMCARenderer;
import org.spongepowered.asm.mixin.Mixin;

// MCA draws 1.20.1 villager bodies in its own layers, which VillagerBodyLayerSuppressMixin and
// VillagerLayerFadeMixin already handle.
@Mixin(value = VillagerLikeEntityMCARenderer.class, remap = false)
public abstract class VillagerRendererBodyMixin {
}
*///?}
