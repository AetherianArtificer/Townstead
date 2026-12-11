package com.aetherianartificer.townstead.mixin.client;

import com.aetherianartificer.townstead.client.skin.SkinBlend;
import com.aetherianartificer.townstead.client.skin.SkinTintRegistry;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if neoforge {
import com.aetherianartificer.townstead.compat.mca.McaClientCompat;
import net.conczin.mca.client.resources.VillagerAppearance;
import net.conczin.mca.entity.VillagerLike;
//?} else {
/*import net.conczin.mca.client.render.layer.SkinLayer;
import net.minecraft.client.model.HumanoidModel;
*///?}

import java.util.OptionalInt;

/**
 * Tints MCA's skin colour by a Townstead origin tint when one resolves for the
 * villager ({@link SkinTintRegistry}). MCA computes the exact vanilla skin from its
 * melanin×hemoglobin colour-map ({@code SkinLayer#getColor}); we <b>multiply</b> that
 * result by the origin tint (like a coloured lens), so the full vanilla gradient is
 * preserved and merely shifted toward the race's palette (dark elf grey, orc green,
 * …). A white tint is the identity, so vanilla skin stays pixel-exact. {@code getColor}
 * is MCA's own method ({@code remap = false}); its return type differs by version —
 * a packed ARGB {@code int} on NeoForge, a {@code float[]} r/g/b/a on Forge. MCA 7.8 has no skin
 * layer: the colour comes from {@code VillagerAppearance.skinColor}, which tints a villager's skin
 * draw and is baked into a villager-mode player's skin, so the tint goes there.
 */
//? if neoforge {
@Mixin(value = VillagerAppearance.class, remap = false)
public abstract class SkinLayerTintMixin {
    @Inject(method = "skinColor", at = @At("RETURN"), cancellable = true, expect = 1)
    private static void townstead$tintSkin(VillagerLike<?> villager, CallbackInfoReturnable<Integer> cir) {
        // A player's appearance is MCA's stand-in villager; the tint and its capture belong to the player.
        LivingEntity entity = McaClientCompat.drawnEntity(villager);
        if (entity == null) return;
        OptionalInt tint = SkinTintRegistry.resolve(entity);
        if (tint.isPresent()) {
            int base = cir.getReturnValue();
            int blended = SkinBlend.blend(base & 0xFFFFFF, tint.getAsInt());
            cir.setReturnValue((base & 0xFF000000) | blended);
        }
        // The FINAL rendered skin multiplier (tinted or vanilla): captured so
        // skin-tinted attachments match the face exactly, not approximately.
        com.aetherianartificer.townstead.client.species.RigSkinColor.put(
                entity.getId(), cir.getReturnValue() & 0xFFFFFF);
    }
}
//?} else {
/*@Mixin(SkinLayer.class)
public abstract class SkinLayerTintMixin<T extends LivingEntity, M extends HumanoidModel<T>> {
    @Inject(method = "getColor", remap = false, at = @At("RETURN"), cancellable = true, expect = 1)
    private void townstead$tintSkin(T entity, float partialTick, CallbackInfoReturnable<float[]> cir) {
        OptionalInt tint = SkinTintRegistry.resolve(entity);
        if (tint.isPresent()) {
            float[] base = cir.getReturnValue();
            int baseRgb = (Math.round(base[0] * 255f) << 16)
                    | (Math.round(base[1] * 255f) << 8)
                    | Math.round(base[2] * 255f);
            int blended = SkinBlend.blend(baseRgb, tint.getAsInt());
            cir.setReturnValue(new float[]{
                    ((blended >> 16) & 0xFF) / 255f,
                    ((blended >> 8) & 0xFF) / 255f,
                    (blended & 0xFF) / 255f,
                    base.length > 3 ? base[3] : 1.0f
            });
        }
        // The FINAL rendered skin multiplier (tinted or vanilla): captured so
        // skin-tinted attachments match the face exactly, not approximately.
        float[] out = cir.getReturnValue();
        com.aetherianartificer.townstead.client.species.RigSkinColor.put(entity.getId(),
                (Math.round(Math.max(0f, Math.min(1f, out[0])) * 255f) << 16)
                        | (Math.round(Math.max(0f, Math.min(1f, out[1])) * 255f) << 8)
                        | Math.round(Math.max(0f, Math.min(1f, out[2])) * 255f));
    }
}
*///?}
