package com.aetherianartificer.townstead.tick;

import com.aetherianartificer.townstead.profession.ProfessionTradeLedger;
import com.aetherianartificer.townstead.villager.TownsteadVillager;
import com.aetherianartificer.townstead.villager.TownsteadVillagers;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;

public final class ProfessionProgressMemoryTicker {
    private static final int CHECK_INTERVAL_TICKS = 20;
    private static final com.aetherianartificer.townstead.tick.Stride.Site STRIDE = new com.aetherianartificer.townstead.tick.Stride.Site(CHECK_INTERVAL_TICKS);
    private ProfessionProgressMemoryTicker() {}

    public static void tick(VillagerEntityMCA villager) {
        if (!STRIDE.due(villager, villager.level().getGameTime() + villager.getId())) return;
        TownsteadVillager.ProfessionMemory memory = TownsteadVillagers.get(villager).professionMemory();
        String currentKey = professionKey(villager.getVillagerData().getProfession());
        if (currentKey == null) return;

        String lastKey = memory.lastProfession();
        boolean changed = !lastKey.isBlank() && !lastKey.equals(currentKey);
        if (changed) {
            com.aetherianartificer.townstead.api.impl.v1.ApiEvents.professionChanged(villager,
                    canonical(lastKey), canonical(currentKey));
        }

        TownsteadVillager.ProfessionMemory.Progress saved = memory.progress(currentKey);
        if (changed && isTrackable(currentKey) && saved != null) {
            if (returns(saved.level(), saved.xp(), villager.getVillagerData().getLevel(), villager.getVillagerXp())) {
                // With their offers: the level alone would leave only the trades of that one level.
                ProfessionTradeLedger.activate(villager, villager.getVillagerData().getProfession());
            }
        }

        if (isTrackable(currentKey)) {
            memory.putProgress(currentKey, villager.getVillagerData().getLevel(), villager.getVillagerXp());
        }

        memory.setLastProfession(currentKey);
    }

    /** Whether a job taken up again brings back what was saved. A novice who never traded gets new offers. */
    static boolean returns(int savedLevel, int savedXp, int level, int xp) {
        return savedLevel > 1 || savedXp != 0 || savedLevel != level || savedXp != xp;
    }

    private static String canonical(String key) {
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(key);
        if (id == null) return key;
        return com.aetherianartificer.townstead.profession.def.ProfessionDefs.canonicalId(id).toString();
    }

    private static boolean isTrackable(String key) {
        return key != null && !key.isBlank() && !"minecraft:none".equals(key);
    }

    private static String professionKey(VillagerProfession profession) {
        if (profession == null) return null;
        ResourceLocation id = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession);
        return id == null ? null : id.toString();
    }
}
