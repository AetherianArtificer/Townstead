package com.aetherianartificer.townstead.mixin.compat.werewolves;

import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A forced Vampirism capture of a werewolf town has the Werewolves mod swap each of its villagers
 * for one of the new faction's mobs, copying only their NBT. An MCA villager stays as it is, the
 * same as in Vampirism's own captures.
 */
@Pseudo
@Mixin(targets = "de.teamlapen.werewolves.world.ModWorldEventHandler", remap = false)
public abstract class WerewolvesCaptureMixin {
    @Inject(method = "spawnEntity", at = @At("HEAD"), cancellable = true, require = 0)
    private void townstead$keepMcaVillager(Level level, Mob newEntity, Mob oldEntity, boolean replaceOld, CallbackInfo ci) {
        if (oldEntity instanceof VillagerEntityMCA) ci.cancel();
    }
}
