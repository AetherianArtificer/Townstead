package com.aetherianartificer.townstead.mixin.accessor;

import net.conczin.mca.MCAClient;
import net.conczin.mca.entity.VillagerLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.UUID;

/** MCA's synced player stand-ins, private since MCA 7.8 on 1.21.1. */
@Mixin(value = MCAClient.class, remap = false)
public interface McaClientPlayerDataAccessor {
    @Accessor("playerData")
    static Map<UUID, VillagerLike<?>> townstead$playerData() {
        throw new AssertionError();
    }
}
