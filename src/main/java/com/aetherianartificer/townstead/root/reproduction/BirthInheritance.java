package com.aetherianartificer.townstead.root.reproduction;

import com.aetherianartificer.townstead.root.Heredity;
import com.aetherianartificer.townstead.root.RootSpawnHandler;
import com.aetherianartificer.townstead.villager.TownsteadVillagers;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Arrays;
import java.util.List;

/**
 * Townstead's inheritance for a child MCA spawned before it assigned the parents: a baby item
 * placed by a player, or a pregnancy that ends after the conception. Parents that are not loaded
 * are read from {@link com.aetherianartificer.townstead.root.ParentSnapshots}; with none, the
 * founder seeding from the spawn stands.
 */
public final class BirthInheritance {
    private BirthInheritance() {}

    public static void afterSpawn(VillagerEntityMCA child) {
        if (child.level().isClientSide) return;
        List<Entity> parents = child.getRelationships().getParents().toList();
        // MCA hands the parents over unordered; its family tree knows which one is the mother.
        var family = child.getRelationships().getFamilyEntry();
        if (child.level().getServer() != null) {
            Heredity.inheritFromFamily(TownsteadVillagers.get(child).life(), parents,
                    Arrays.asList(family.mother(), family.father()),
                    child.level().getServer(), child.getRandom());
        }
        com.aetherianartificer.townstead.root.appearance.IrisColors.seed(child);
        LivingEntity mother = null, father = null;
        for (Entity parent : parents) {
            if (!(parent instanceof LivingEntity living)) continue;
            if (living.getUUID().equals(family.mother())) mother = living;
            else if (living.getUUID().equals(family.father())) father = living;
        }
        com.aetherianartificer.townstead.pheno.state.EntityStates.receiveAtBirth(child, mother, father);
        com.aetherianartificer.townstead.root.appearance.HairColors.inherit(child, parents);
        // Re-align stage durations to the (possibly newly inherited) origin's cycle.
        RootSpawnHandler.backfillIfMissing(child);
        // The child spawned before its parents were known, so nearby players already received
        // the founder-seeded placeholder sync; re-push the inherited state.
        RootSpawnHandler.broadcastLateInheritance(child);
        com.aetherianartificer.townstead.compat.mcacapitals.CapitalsNameBridge.recordBirth(child);
        // Both parents are in hand here, which is exactly what a family name needs.
        com.aetherianartificer.townstead.naming.Naming.settleBirth(child);
        com.aetherianartificer.townstead.naming.VillagerNames.publish(child);
        com.aetherianartificer.townstead.chronicle.emit.ChronicleTaps.birth(child);
    }
}
