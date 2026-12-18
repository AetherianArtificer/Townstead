package com.aetherianartificer.townstead.profession;

import com.aetherianartificer.townstead.Townstead;
import com.aetherianartificer.townstead.TownsteadConfig;
import com.aetherianartificer.townstead.switchboard.Switchboard;
import com.aetherianartificer.townstead.profession.def.ProfessionDef;

import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.VillagerProfession;

/**
 * Hiring and firing a career whose workplaces Townstead counts.
 *
 * <p>One rule for every such trade, because there was never more than one: an idle villager in a
 * village with a free seat takes the job, and a villager holding the job with no seat left loses
 * it. Capacity is not a suggestion — if it were, the count a player is shown would drift from the
 * number of workers actually standing in the room.</p>
 *
 * <p>Demotes what Townstead seats: the career's own profession and every registered carrier of
 * it (see {@link ProfessionCarriers}). A profession anchored to some other mod's job-site POI
 * that means nothing to Townstead is hired and fired by that mod's rules, and stripping it here
 * would fight the brain's claim in an endless flap.</p>
 */
public final class ProfessionAutoAssign {

    private static final ResourceLocation COOK = ResourceLocation.tryParse("townstead:cook");

    private ProfessionAutoAssign() {}

    /** Whether this career hires at all right now: its mods are present and its toggle is on. */
    public static boolean enabled(ProfessionDef def) {
        if (def == null) return false;
        return !COOK.equals(def.id()) || TownsteadConfig.isTownsteadCookEnabled();
    }

    /**
     * One pass for one villager and one career.
     *
     * @param taskType the work task that identifies the career
     * @param enabled  whether this trade is available at all (mods installed, config on)
     * @param interval how often to ask, in ticks — the whole check walks the village
     */
    public static void tick(VillagerEntityMCA villager, ResourceLocation taskType,
                            boolean enabled, int interval) {
        tick(villager, ProfessionSites.defForTask(taskType), enabled, interval);
    }

    /** One pass for a concrete data-defined career, without using a shared task id as identity. */
    public static void tick(VillagerEntityMCA villager, ProfessionDef def,
                            boolean enabled, int interval) {
        if (!enabled) return;
        if (interval > 0 && villager.tickCount % interval != 0) return;
        if (!(villager.level() instanceof ServerLevel level)) return;
        if (villager.isBaby() || !villager.isAlive() || villager.isSleeping()) return;
        // A Persona's job comes from who they are, not from a free seat.
        if (com.aetherianartificer.townstead.persona.PersonaInstances.get(level.getServer()).isPersona(villager.getUUID())) return;

        if (def == null) return;
        VillagerProfession assignable = ProfessionSites.professionFor(def);
        if (assignable == null) return;
        // Native professions with grouped workloads retain their identity/trades, but their
        // seat has no vanilla POI ticket. MCA must leave retention to this allocator.
        //? if neoforge {
        if (managesDefinition(def)) net.conczin.mca.registry.ProfessionsMCA.IS_IMPORTANT.add(assignable);
        //?} else {
        /*if (managesDefinition(def)) net.conczin.mca.ProfessionsMCA.isImportant.add(assignable);
        *///?}
        VillagerProfession current = villager.getVillagerData().getProfession();

        if (current == assignable || ProfessionCarriers.carries(current, def)) {
            // A career with a job block keeps and releases its workers by JobRetention's rules.
            if (BlockHiring.hires(def)) return;
            // Already doing this work: keep it while a seat is theirs, and for a short grace
            // after it goes missing, since a building being rescanned or renovated comes back.
            // A carrier arrived holding its own job block; hand that back on release.
            if (ProfessionSites.assignedSite(level, villager, def).isPresent()) {
                JobRetention.seatFound(villager);
            } else if (JobRetention.seatMissingTooLong(villager, level.getGameTime())) {
                JobRetention.seatFound(villager);
                release(level, villager, "no seat left");
            }
            return;
        }
        if (current != VillagerProfession.NONE) return;
        if (!def.eligible(villager)) return;
        VillagerProfession hired = ProfessionSites.professionForAvailableSite(
                level, villager, def);
        if (hired == null) return;
        narrate(level, villager, "SEAT:hired into "
                + ProfessionSlotRules.professionKey(hired) + " for " + def.id());
        // They may be walking to another job's block; keeping that claim too would be two jobs.
        releaseJobSite(villager);
        ProfessionTradeLedger.change(villager, hired);
        ProfessionSites.seatChanged(villager, true);
        // Puts the hire on the seat roll now, so the seat stays theirs if they unload first.
        ProfessionSites.assignedSite(level, villager, def);
        Townstead.townstead$broadcastProfessionTier(villager);
    }

    /** Takes the job away, with every claim that came with it. */
    static void release(ServerLevel level, VillagerEntityMCA villager, String why) {
        narrate(level, villager, "SEAT:released "
                + ProfessionSlotRules.professionKey(villager.getVillagerData().getProfession())
                + ": " + why);
        releaseJobSite(villager);
        ProfessionTradeLedger.change(villager, VillagerProfession.NONE);
        ProfessionSites.seatChanged(villager, false);
        Townstead.townstead$broadcastProfessionTier(villager);
    }

    /** Narrates a hire or release to the nearest player when villager-AI debugging is on. */
    private static void narrate(ServerLevel level, VillagerEntityMCA villager, String message) {
        if (!Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) return;
        if (!(level.getNearestPlayer(villager, 24)
                instanceof net.minecraft.server.level.ServerPlayer player)) return;
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "[Seats:" + villager.getName().getString() + "] " + message));
    }

    private static void releaseJobSite(VillagerEntityMCA villager) {
        villager.releasePoi(MemoryModuleType.JOB_SITE);
        villager.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
        villager.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        villager.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
    }

    /** Practiced building careers are hired and fired by Townstead's seat resolver. */
    public static boolean managesDefinition(ProfessionDef def) {
        if (def == null || !def.isRoot()) return false;
        return def.jobSites().stream().anyMatch(
                com.aetherianartificer.townstead.profession.def.JobSiteProvider::ownsSeats);
    }
}
