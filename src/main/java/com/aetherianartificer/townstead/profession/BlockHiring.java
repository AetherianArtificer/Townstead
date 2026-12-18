package com.aetherianartificer.townstead.profession;

import com.aetherianartificer.townstead.persona.PersonaInstances;
import com.aetherianartificer.townstead.profession.def.JobSiteProvider;
import com.aetherianartificer.townstead.profession.def.ProfessionDef;
import com.aetherianartificer.townstead.profession.def.ProfessionDefs;
import com.aetherianartificer.townstead.storage.RoomOwnershipAccess;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.server.world.data.Village;
import net.conczin.mca.server.world.data.VillageManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Careers hired by their job block, as in vanilla: any jobless adult takes a free block through
 * the brain's own search, and the block's ticket is the job.
 *
 * <p>Such a career may also name buildings. A building offers the larger of its seats and the job
 * blocks inside it, so only the seats its blocks do not cover are left for {@link SeatRoll}. A
 * block the building needs and has lost leaves no seat behind. Every worker holds a block or one
 * of those seats, never both.</p>
 *
 * <p>{@link JobRetention} decides when such a worker loses the job.</p>
 */
public final class BlockHiring {

    private BlockHiring() {}

    // ---- rules ----

    /** A block only this career's own villagers claim, one worker each. */
    static boolean isPlain(JobSiteProvider provider) {
        return provider instanceof JobSiteProvider.JobBlock block
                && block.via() == null && block.sitesPerWorker() == 1;
    }

    /**
     * Whether a seated career is hired by its job block first. Careers with no block of their own
     * (Cook, Baker, Scribe) and those that share several stations per worker stay with the seats.
     */
    public static boolean hires(@Nullable ProfessionDef def) {
        if (!ProfessionAutoAssign.managesDefinition(def)) return false;
        boolean plain = false;
        for (JobSiteProvider provider : def.jobSites()) {
            if (!(provider instanceof JobSiteProvider.JobBlock block)) continue;
            if (block.sitesPerWorker() > 1) return false;
            plain |= isPlain(provider);
        }
        return plain;
    }

    /** The blocks this career hires by, without those that count only under a condition. */
    static java.util.Set<net.minecraft.resources.ResourceLocation> ownBlocks(ProfessionDef def) {
        java.util.Set<net.minecraft.resources.ResourceLocation> own = new java.util.HashSet<>();
        for (JobSiteProvider provider : def.jobSites()) {
            if (isPlain(provider) && provider instanceof JobSiteProvider.JobBlock block
                    && block.requires() == null) own.addAll(block.blocks());
        }
        return own;
    }

    /** The seats of a building that its own job blocks do not already provide. */
    static int seatsBeyondBlocks(int seats, int blocks) {
        return Math.max(0, seats - blocks);
    }

    /**
     * The jobs the job blocks of a building stand for. A building that needs such a block has none
     * to offer in its place once it is gone, or breaking the block would turn the job into a seat.
     *
     * @param required how many of these blocks the building type asks for
     * @param others   other blocks in the building that meet the same requirement
     */
    static int jobsOfBlocks(int blocks, int required, int others) {
        return Math.max(blocks, required - others);
    }

    /** A newcomer leaves enough free blocks for the workers who are owed one. */
    static boolean newcomerMayTake(int freeBlocks, int workersWithoutPlace) {
        return freeBlocks > workersWithoutPlace;
    }

    /** The block-hired career behind this profession, or null. */
    @Nullable
    public static ProfessionDef careerOf(@Nullable VillagerProfession profession) {
        if (profession == null || !JobRetention.employed(profession)) return null;
        ProfessionDef def = ProfessionDefs.byId(BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession));
        return hires(def) && ProfessionSites.countsAsStaff(profession, def) ? def : null;
    }

    private static boolean plaqueAllows(ServerLevel level, VillagerEntityMCA villager, BlockPos pos) {
        return RoomOwnershipAccess.mayWork(level, RoomOwnershipAccess.placeAt(level, pos), villager.getUUID());
    }

    // ---- the brain's search ----

    /** Whether the brain may claim the job block at {@code pos}. Any other block is not judged here. */
    public static boolean mayTake(ServerLevel level, VillagerEntityMCA villager, BlockPos pos) {
        boolean jobless = villager.getVillagerData().getProfession() == VillagerProfession.NONE;
        if (jobless && JobRetention.owedToAnother(level, villager, pos)) return false;
        Holder<PoiType> type = level.getPoiManager().getType(pos).orElse(null);
        ProfessionDef def = type == null ? null : ProfessionCarriers.blockCareer(type);
        if (def == null) return true;
        if (PersonaInstances.get(level.getServer()).isPersona(villager.getUUID())) return false;
        if (!plaqueAllows(level, villager, pos)) return false;
        // A worker looking for their own block is one of those the free blocks are kept for.
        if (!jobless) return true;
        if (!def.eligible(villager)) return false;
        VillagerProfession own = ProfessionSites.professionFor(def);
        if (own == null || !own.heldJobSite().test(type)) return true;
        PoiManager pois = level.getPoiManager();
        for (Village village : VillageManager.get(level)) {
            if (!village.isWithinBorder(pos, Village.BORDER_MARGIN)) continue;
            List<BlockPos> blocks = ProfessionCapacity.jobBlocks(level, village, def);
            // A block placed a moment ago joins the list in a few seconds.
            if (!blocks.contains(pos)) return false;
            int free = (int) blocks.stream().filter(block -> pois.getFreeTickets(block) > 0).count();
            if (!newcomerMayTake(free, ProfessionSites.withoutPlace(level, village, def))) return false;
        }
        return true;
    }
}
