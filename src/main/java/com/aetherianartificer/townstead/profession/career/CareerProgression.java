package com.aetherianartificer.townstead.profession.career;

import com.aetherianartificer.townstead.chronicle.emit.ChronicleTaps;
import com.aetherianartificer.townstead.pheno.capability.Capabilities;
import com.aetherianartificer.townstead.pheno.capability.CapabilityKey;
import com.aetherianartificer.townstead.pheno.capability.CapabilityView;
import com.aetherianartificer.townstead.profession.def.ProfessionDef;
import com.aetherianartificer.townstead.profession.def.ProfessionDefs;
import com.aetherianartificer.townstead.villager.ProfessionProgress;
import com.aetherianartificer.townstead.villager.ProfessionXpStore;
import com.aetherianartificer.townstead.villager.TownsteadVillagers;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * One work-completion path for player and NPC Career progression: XP (with skill-granted
 * capability bonuses), the semantic chronicle tap, and the acquisition sweep. Careers are keyed
 * by profession registry id; every work engine routes through here so all careers get the same
 * treatment. Careers are FLAT: work advances exactly the career it belongs to — a Baker
 * baking levels Baker, and any relationship between careers is expressed laterally
 * (Combo Skills, requirements), never through a parent graph.
 */
public final class CareerProgression {
    private CareerProgression() {}

    public static ProfessionProgress.GainResult completeWork(
            LivingEntity worker, ResourceLocation career, int baseXp, long gameTime,
            String chronicleVerb, ResourceLocation objectId, String paramName, float magnitude) {
        return completeWork(worker, career, baseXp, gameTime, chronicleVerb, objectId,
                paramName, magnitude, Map.of());
    }

    public static ProfessionProgress.GainResult completeWork(
            LivingEntity worker, ResourceLocation career, int baseXp, long gameTime,
            String chronicleVerb, ResourceLocation objectId, String paramName, float magnitude,
            Map<String, String> semanticParams) {
        return completeWork(worker, career, baseXp, gameTime, chronicleVerb, objectId, paramName,
                magnitude, semanticParams, null, net.minecraft.world.item.ItemStack.EMPTY);
    }

    /** Work at a known block, with a known output: what {@code when_work} skills act on. */
    public static ProfessionProgress.GainResult completeWork(
            LivingEntity worker, ResourceLocation career, int baseXp, long gameTime,
            String chronicleVerb, ResourceLocation objectId, String paramName, float magnitude,
            @org.jetbrains.annotations.Nullable net.minecraft.core.BlockPos workPos,
            net.minecraft.world.item.ItemStack output) {
        return completeWork(worker, career, baseXp, gameTime, chronicleVerb, objectId, paramName,
                magnitude, Map.of(), workPos, output);
    }

    public static ProfessionProgress.GainResult completeWork(
            LivingEntity worker, ResourceLocation career, int baseXp, long gameTime,
            String chronicleVerb, ResourceLocation objectId, String paramName, float magnitude,
            Map<String, String> semanticParams,
            @org.jetbrains.annotations.Nullable net.minecraft.core.BlockPos workPos,
            net.minecraft.world.item.ItemStack output) {
        career = ProfessionDefs.canonicalId(career);
        ProfessionXpStore store = store(worker);
        if (store == null) return new ProfessionProgress.GainResult(0, 1, 1, false);
        setPrimaryIfAbsent(worker, career);
        int xp = withSkillBonus(worker, career, baseXp, magnitude);
        Set<ResourceLocation> combosBefore = comboIds(worker);
        int xpBefore = ProfessionProgress.getXp(store, career);
        com.aetherianartificer.townstead.rebirth.Relearning.Boost boost = worker instanceof Player player
                ? com.aetherianartificer.townstead.rebirth.Relearning.boost(player, career, xp)
                : new com.aetherianartificer.townstead.rebirth.Relearning.Boost(xp, 1);
        ProfessionProgress.GainResult result = ProfessionProgress.addXp(store, career, boost.xp(), gameTime,
                true, boost.capScale());
        syncMerchantLevel(worker, career, result);
        Set<ResourceLocation> affected = Set.of(career);
        Map<ResourceLocation, ProfessionProgress.GainResult> gains = new java.util.LinkedHashMap<>();
        gains.put(career, result);
        notifyTierUps(worker, gains);
        int insight = insightGained(worker, career, xpBefore, ProfessionProgress.getXp(store, career));
        notifyInsight(worker, career, insight, result.tierUp());
        if (result.tierUp()) {
            notifyComboUnlocks(worker, combosBefore);
        }
        ChronicleTaps.work(worker, chronicleVerb, objectId, paramName, magnitude, semanticParams);
        com.aetherianartificer.townstead.api.impl.v1.ApiEvents.workCompleted(worker, career, chronicleVerb, objectId,
                magnitude, result.appliedXp(), result.tierBefore(), result.tierAfter(), workPos);
        for (ResourceLocation acquired : CareerAcquisitions.acquireEligible(
                worker, "self_discovery", affected)) {
            if (worker instanceof Player player) {
                ProfessionDef def = ProfessionDefs.byId(acquired);
                player.displayClientMessage(Component.translatable(
                        "townstead.career.acquired",
                        def == null ? Component.literal(acquired.toString()) : def.displayName()), false);
            }
        }
        if (insight > 0 && worker instanceof VillagerEntityMCA) {
            SkillPoints.autoSpend(worker, affected);
        }
        respendAfterRespec(worker);
        if ((insight > 0 || boost.capScale() > 1) && worker instanceof net.minecraft.server.level.ServerPlayer player) {
            com.aetherianartificer.townstead.rebirth.Relearning.restore(player);
        }
        if (chronicleVerb != null) {
            com.aetherianartificer.townstead.root.trigger.GeneTriggers.onWork(worker, chronicleVerb,
                    workPos, output == null ? net.minecraft.world.item.ItemStack.EMPTY : output);
        }
        return result;
    }

    /** A villager whose skills were reset by a respec spends its Insight again, in every career. */
    private static void respendAfterRespec(LivingEntity worker) {
        if (!(worker instanceof VillagerEntityMCA)) return;
        CareerProfile profile = CareerProfiles.of(worker);
        if (profile == null || !profile.takeRespecPending()) return;
        SkillPoints.autoSpend(worker, ProfessionDefs.all().keySet());
    }

    /**
     * An award that is not work: the same XP path and tier-up bookkeeping as {@link #completeWork},
     * minus the work-verb chronicle tap, since nothing was made. {@code respectDailyCap} false
     * ignores the track's daily allowance. This is what the public API awards through.
     */
    public static ProfessionProgress.GainResult award(LivingEntity worker, ResourceLocation career, int amount,
                                                      long gameTime, boolean respectDailyCap) {
        career = ProfessionDefs.canonicalId(career);
        ProfessionXpStore store = store(worker);
        if (store == null) return new ProfessionProgress.GainResult(0, 1, 1, false);
        setPrimaryIfAbsent(worker, career);
        Set<ResourceLocation> combosBefore = comboIds(worker);
        int xpBefore = ProfessionProgress.getXp(store, career);
        com.aetherianartificer.townstead.rebirth.Relearning.Boost boost = worker instanceof Player player
                ? com.aetherianartificer.townstead.rebirth.Relearning.boost(player, career, amount)
                : new com.aetherianartificer.townstead.rebirth.Relearning.Boost(amount, 1);
        ProfessionProgress.GainResult result = ProfessionProgress.addXp(store, career, boost.xp(), gameTime,
                respectDailyCap, boost.capScale());
        syncMerchantLevel(worker, career, result);
        Map<ResourceLocation, ProfessionProgress.GainResult> gains = new java.util.LinkedHashMap<>();
        gains.put(career, result);
        notifyTierUps(worker, gains);
        int insight = insightGained(worker, career, xpBefore, ProfessionProgress.getXp(store, career));
        notifyInsight(worker, career, insight, result.tierUp());
        if (result.tierUp()) notifyComboUnlocks(worker, combosBefore);
        if (insight > 0 && worker instanceof VillagerEntityMCA) SkillPoints.autoSpend(worker, Set.of(career));
        respendAfterRespec(worker);
        if ((insight > 0 || boost.capScale() > 1) && worker instanceof net.minecraft.server.level.ServerPlayer player) {
            com.aetherianartificer.townstead.rebirth.Relearning.restore(player);
        }
        return result;
    }

    /**
     * A villager's Career rank and merchant level are two views of the same active Profession.
     * Keep them together here, where every kind of work completes, rather than teaching each
     * Profession integration how MCA regenerates higher-level offers.
     */
    private static void syncMerchantLevel(LivingEntity worker, ResourceLocation career,
                                          ProfessionProgress.GainResult result) {
        if (!result.tierUp() || !(worker instanceof VillagerEntityMCA villager)) return;
        ResourceLocation active = BuiltInRegistries.VILLAGER_PROFESSION.getKey(
                villager.getVillagerData().getProfession());
        if (active == null || !career.equals(ProfessionDefs.canonicalId(active))) return;

        int target = Math.min(5, Math.max(1, result.tierAfter()));
        int steps = target - villager.getVillagerData().getLevel();
        for (int i = 0; i < steps; i++) {
            villager.customLevelUp();
        }
    }

    /** Rank-up is a payoff of its own: name the new rank. Insight is announced separately. */
    private static void notifyTierUps(LivingEntity worker,
                                      Map<ResourceLocation, ProfessionProgress.GainResult> gains) {
        // Reaching a rank is a moment in the work engine, so the chronicle hears about it
        // whether or not anyone is here to be told: villagers rank up too.
        for (Map.Entry<ResourceLocation, ProfessionProgress.GainResult> entry : gains.entrySet()) {
            ProfessionProgress.GainResult gain = entry.getValue();
            if (!gain.tierUp()) continue;
            com.aetherianartificer.townstead.api.impl.v1.ApiEvents.tierChanged(worker, entry.getKey(),
                    gain.tierBefore(), gain.tierAfter(), gain.appliedXp());
            ProfessionDef def = ProfessionDefs.byId(entry.getKey());
            if (def == null) continue;
            com.aetherianartificer.townstead.chronicle.emit.ChronicleTaps.work(worker,
                    com.aetherianartificer.townstead.chronicle.emit.ChronicleTapKeys.MASTERED,
                    entry.getKey(), null, gain.tierAfter(),
                    Map.of("career", def.displayName().getString(),
                            "rank", def.levelName(gain.tierAfter()).getString()));
        }
        if (!(worker instanceof Player player)) return;
        boolean any = false;
        for (Map.Entry<ResourceLocation, ProfessionProgress.GainResult> entry : gains.entrySet()) {
            ProfessionProgress.GainResult gain = entry.getValue();
            // A player hears about ranks in the work they took up; other careers rank up quietly.
            if (!gain.tierUp() || !SkillPoints.paysInsight(worker, entry.getKey())) continue;
            ProfessionDef def = ProfessionDefs.byId(entry.getKey());
            if (def == null) continue;
            any = true;
            player.displayClientMessage(Component.translatable("townstead.career.levelup",
                    def.levelName(gain.tierAfter()), def.displayName()), false);
        }
        if (any && worker instanceof net.minecraft.server.level.ServerPlayer sp) {
            sp.playNotifySound(net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.55f, 1.15f);
        }
    }

    /** Work outside a player's primary vocation still banks XP; its Insight pays once they take it up. */
    private static int insightGained(LivingEntity worker, ResourceLocation career, int xpBefore, int xpAfter) {
        if (!SkillPoints.paysInsight(worker, career)) return 0;
        ProfessionDef def = ProfessionDefs.byId(career);
        return def == null ? 0 : Math.max(0, def.insightAt(xpAfter) - def.insightAt(xpBefore));
    }

    /** Checkpoints pay between ranks, so Insight is announced on its own, not only on rank-up. */
    private static void notifyInsight(LivingEntity worker, ResourceLocation career, int insight, boolean tieredUp) {
        if (insight <= 0 || !(worker instanceof Player player)) return;
        ProfessionDef def = ProfessionDefs.byId(career);
        player.displayClientMessage(Component.translatable("townstead.career.levelup.points", insight,
                def == null ? Component.literal(career.toString()) : def.displayName()), false);
        if (!tieredUp && worker instanceof net.minecraft.server.level.ServerPlayer sp) {
            sp.playNotifySound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, 0.8f);
        }
    }

    private static Set<ResourceLocation> comboIds(LivingEntity worker) {
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        for (var combo : com.aetherianartificer.townstead.profession.def.ComboSkills.computeUnlocked(worker)) {
            ids.add(combo.id());
        }
        return ids;
    }

    /** A rank-up can complete a Combo Skill's thresholds; announce what the history earned. */
    private static void notifyComboUnlocks(LivingEntity worker, Set<ResourceLocation> before) {
        com.aetherianartificer.townstead.profession.def.ComboSkills.invalidate(worker);
        for (var combo : com.aetherianartificer.townstead.profession.def.ComboSkills.computeUnlocked(worker)) {
            if (before.contains(combo.id())) continue;
            com.aetherianartificer.townstead.chronicle.emit.ChronicleTaps.work(worker,
                    com.aetherianartificer.townstead.chronicle.emit.ChronicleTapKeys.LEARNED_CRAFT,
                    combo.id(), null, 1f, Map.of("craft", combo.displayName().getString()));
            if (worker instanceof Player player) {
                player.displayClientMessage(Component.translatable(
                        "townstead.career.combo_unlocked", combo.displayName()), false);
            }
        }
    }

    /**
     * Skill-granted XP tuning, resolved through the shared capability layer per career:
     * {@code townstead:<career>_xp_flat} adds once per completion and
     * {@code townstead:<career>_xp_per_tier} adds per point of work magnitude.
     */
    private static int withSkillBonus(LivingEntity worker, ResourceLocation career,
                                      int baseXp, float magnitude) {
        CapabilityView capabilities = Capabilities.resolve(worker);
        double flat = capabilities.numeric(
                CapabilityKey.additive(id("townstead", career.getPath() + "_xp_flat")), 0d);
        double perTier = capabilities.numeric(
                CapabilityKey.additive(id("townstead", career.getPath() + "_xp_per_tier")), 0d);
        return Math.max(1, baseXp + (int) Math.floor(flat + perTier * magnitude));
    }

    private static ProfessionXpStore store(LivingEntity worker) {
        if (worker instanceof VillagerEntityMCA villager) {
            return TownsteadVillagers.get(villager).professionMemory();
        }
        if (worker instanceof Player player) return PlayerCareers.xpStore(player);
        return null;
    }

    /** A villager's first work becomes its vocation. A player takes one up at the Archives. */
    private static void setPrimaryIfAbsent(LivingEntity worker, ResourceLocation career) {
        if (worker instanceof VillagerEntityMCA villager) {
            CareerProfile profile = TownsteadVillagers.get(villager).professionMemory().careerProfile();
            if (profile.primaryVocation() == null) {
                TownsteadVillagers.get(villager).professionMemory().setPrimaryVocation(career);
            }
        }
    }

    private static ResourceLocation id(String namespace, String path) {
        //? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
        //?} else {
        /*return new ResourceLocation(namespace, path);
        *///?}
    }
}
