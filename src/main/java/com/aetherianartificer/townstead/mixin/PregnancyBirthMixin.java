package com.aetherianartificer.townstead.mixin;

//? if neoforge {
import com.aetherianartificer.townstead.root.ParentSnapshots;
import com.aetherianartificer.townstead.root.reproduction.BirthInheritance;
import com.aetherianartificer.townstead.root.reproduction.DirectBirth;
import com.aetherianartificer.townstead.root.reproduction.LitterSize;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.EyeGenetics;
import net.conczin.mca.entity.ai.relationship.Gender;
import net.conczin.mca.server.world.data.FamilyTree;
import net.conczin.mca.util.WorldUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;
//?}
import net.conczin.mca.entity.ai.Pregnancy;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Inheritance and litters for a villager pregnancy that MCA ends from its conception record. That
 * birth builds the child without {@code createChild}, so {@link PregnancyInheritanceMixin} and
 * {@link LitterGestationMixin} never see it, and spawns it before {@code recordBirth} assigns the
 * parents. Both parents' heredity is saved at conception, since the father can be unloaded by the
 * birth.
 *
 * <p>Empty on 1.20.1: MCA still ends a pregnancy through {@code createChild} there.</p>
 */
@Mixin(value = Pregnancy.class, remap = false)
public abstract class PregnancyBirthMixin {
    //? if neoforge {
    @Shadow private VillagerEntityMCA mother;

    @Shadow
    private VillagerEntityMCA newChild(Gender gender) {
        throw new AssertionError();
    }

    @Inject(method = "tryStartGestation", at = @At("RETURN"))
    private void townstead$rememberParents(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || mother.level().getServer() == null) return;
        ParentSnapshots snapshots = ParentSnapshots.get(mother.level().getServer());
        snapshots.remember(mother, mother.getRandom());
        mother.getRelationships().getPartner().ifPresent(partner -> snapshots.remember(partner, mother.getRandom()));
    }

    @WrapOperation(method = "tick", expect = 1, at = @At(value = "INVOKE",
            target = "Lnet/conczin/mca/entity/ai/Pregnancy;recordBirth(Lnet/conczin/mca/entity/VillagerEntityMCA;Ljava/util/UUID;)V"))
    private void townstead$birth(Pregnancy self, VillagerEntityMCA child, UUID otherParent, Operation<Void> original) {
        original.call(self, child, otherParent);
        BirthInheritance.afterSpawn(child);
        // The direct-birth path spawns the whole clutch itself.
        if (DirectBirth.spawning() || !(mother.level() instanceof ServerLevel level)) return;
        int litter = LitterSize.roll(mother, mother.getRandom());
        VillagerEntityMCA father = level.getEntity(otherParent) instanceof VillagerEntityMCA loaded ? loaded : null;
        for (int i = 1; i < litter; i++) {
            VillagerEntityMCA extra = newChild(mother.getRandom().nextBoolean() ? Gender.MALE : Gender.FEMALE);
            if (father != null) {
                extra.getGenetics().combine(father.getGenetics(), mother.getGenetics());
                extra.getTraits().inherit(father.getTraits());
                extra.getTraits().inherit(mother.getTraits());
            } else {
                // The first child's genes came from the conception record, which holds the father's half.
                extra.getGenetics().combine(child.getGenetics(), child.getGenetics());
                extra.getTraits().inherit(child.getTraits());
            }
            extra.getGenetics().finishEyeExpression(EyeGenetics.seed(extra.getUUID(), 0));
            DirectBirth.scatterAround(extra, mother, mother.getRandom());
            if (!WorldUtils.trySpawnEntity(level, extra, MobSpawnType.BREEDING)) {
                FamilyTree.get(level).removeUnspawnedChild(extra.getUUID());
                continue;
            }
            extra.getRelationships().getFamilyEntry().clearParentsAndDiscardPlaceholders();
            original.call(self, extra, otherParent);
            BirthInheritance.afterSpawn(extra);
            extra.moveToSafePositionIfSuffocating();
        }
    }
    //?}
}
