package com.aetherianartificer.townstead.client.animation;

import com.aetherianartificer.townstead.compat.mca.McaClientCompat;
import net.conczin.mca.entity.VillagerLike;
import net.conczin.mca.entity.ai.relationship.AgeState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;

public record McaAnimationParameters(
        float limbAngle,
        float limbDistance,
        float headYaw
) {
    public static <T extends LivingEntity> McaAnimationParameters from(
            T entity,
            HumanoidModel<T> model,
            float limbAngle,
            float limbDistance,
            float animationProgress,
            float headYaw
    ) {
        if (McaClientCompat.isVillagerModel(model) && entity instanceof VillagerLike<?> villager) {
            if (villager.getAgeState() == AgeState.BABY && !entity.isPassenger()) {
                limbDistance = (float) Math.sin(entity.tickCount / 12.0F);
                limbAngle = (float) Math.cos(entity.tickCount / 9.0F) * 3.0F;
                headYaw += (float) Math.sin(entity.tickCount / 2.0F);
            }
            if (entity.isBaby()) {
                limbAngle /= 3.0F;
            }
            //? if neoforge {
            limbAngle /= 0.2F + villager.getVisualVerticalScaleFactor();
            //?} else {
            /*limbAngle /= 1.2F;
            *///?}
        } else if (McaClientCompat.isGeneticsPlayerModel(model, entity)) {
            VillagerLike<?> villager = com.aetherianartificer.townstead.compat.mca.McaClientCompat.villager(entity);
            if (villager.getAgeState() == AgeState.BABY && !entity.isPassenger()) {
                limbDistance = (float) Math.sin(entity.tickCount / 12.0F);
                limbAngle = (float) Math.cos(entity.tickCount / 9.0F) * 3.0F;
                headYaw += (float) Math.sin(entity.tickCount / 2.0F);
            }
        }

        return new McaAnimationParameters(limbAngle, limbDistance, headYaw);
    }
}
