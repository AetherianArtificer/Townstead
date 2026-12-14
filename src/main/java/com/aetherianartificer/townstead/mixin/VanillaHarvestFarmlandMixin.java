package com.aetherianartificer.townstead.mixin;

import com.aetherianartificer.townstead.switchboard.Systems;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.HarvestFarmland;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla's farmer behavior harvests any ripe crop and replants it with the first seed in the
 * inventory, ignoring Field Post plans and protected cells. A Townstead villager farms through
 * Townstead's own farmer task instead, so the vanilla one never starts while farming is on.
 */
@Mixin(HarvestFarmland.class)
public abstract class VanillaHarvestFarmlandMixin {
    //? if neoforge {
    @Inject(method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/Villager;)Z",
            at = @At("HEAD"), cancellable = true)
    //?} else {
    /*@Inject(method = "m_6114_(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/Villager;)Z",
            remap = false, at = @At("HEAD"), cancellable = true)
    *///?}
    private void townstead$leaveFarmingToTownstead(ServerLevel level, Villager villager, CallbackInfoReturnable<Boolean> cir) {
        if (villager instanceof VillagerEntityMCA && Systems.on(Systems.FARMING)) cir.setReturnValue(false);
    }
}
