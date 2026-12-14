package com.aetherianartificer.townstead.api.v1.event;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * A worker finished a unit of work and its career took the XP. {@code verb} is the chronicle verb
 * ({@code townstead:cooked}), {@code objectId} what was made when known, and {@code pos} the block
 * worked when known, such as the harvested crop. {@code pos} was added in API revision 2.
 */
public record WorkCompletedEvent(
        LivingEntity worker,
        UUID uuid,
        String professionId,
        String verb,
        Optional<ResourceLocation> objectId,
        float magnitude,
        int appliedXp,
        int tierBefore,
        int tierAfter,
        Optional<BlockPos> pos
) implements TownsteadEvent {
    public WorkCompletedEvent(LivingEntity worker, UUID uuid, String professionId, String verb,
                              Optional<ResourceLocation> objectId, float magnitude, int appliedXp,
                              int tierBefore, int tierAfter) {
        this(worker, uuid, professionId, verb, objectId, magnitude, appliedXp, tierBefore, tierAfter, Optional.empty());
    }
}
