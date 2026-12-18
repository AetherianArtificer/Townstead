package com.aetherianartificer.townstead.profession;

import com.aetherianartificer.townstead.profession.def.ProfessionDef;
import com.aetherianartificer.townstead.tick.Stride;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

import java.util.Map;
import java.util.Optional;

/**
 * When a villager loses a job.
 *
 * <p>As in vanilla, a worker nobody has traded with loses the job when their job block is gone,
 * and one they have traded with keeps it. MCA reads the absence of the job-site memory as that loss,
 * but the memory also goes when a walk fails, when two villagers held one block, or when the
 * block is replaced. The villager then took the nearest other job and came back as something
 * else. So the memory alone decides nothing here: a worker without it claims their own block
 * again while it stands, or moves to a free block of the same type, and is unemployed only when
 * there is neither.</p>
 *
 * <p>A worker hired by a building's seat waits longer, since a room being rebuilt comes back.</p>
 */
public final class JobRetention {

    /** How long a job block must be gone before the job goes too, so one put back is the same job. */
    static final long BLOCK_GONE_TICKS = 600L;
    /** How long a seated worker waits for a missing seat to come back. */
    static final long SEAT_GRACE_TICKS = 3600L;

    /** The worker's own job block, remembered after the brain forgets it. */
    private static final String OWN_BLOCK = "townstead:own_job_block";
    private static final String OWN_BLOCK_DIMENSION = "townstead:own_job_block_dim";
    private static final String WORKPLACE_LOST_AT = "townstead:workplace_lost_at";
    private static final String SEAT_MISSING_AT = "townstead:seat_missing_at";
    /** As far as the brain itself looks for a job block. */
    private static final int REACH = 48;
    private static final Stride.Site STRIDE = new Stride.Site(200);

    /** Blocks whose workers may still come back to them, so nobody else is sent there meanwhile. */
    private static final Map<GlobalPos, Owed> OWED = new java.util.concurrent.ConcurrentHashMap<>();

    private record Owed(java.util.UUID worker, long until) {}

    private JobRetention() {}

    // ---- rules ----

    /** Whether a worker with nowhere to work loses the job now. */
    static boolean losesJob(boolean experienced, boolean hadBlock, long lostAt, long now) {
        return !experienced && now - lostAt >= (hadBlock ? BLOCK_GONE_TICKS : SEAT_GRACE_TICKS);
    }

    /** Only trades count. A rank earned by work also raises the merchant level. */
    static boolean experienced(int tradeXp) {
        return tradeXp != 0;
    }

    /** Whether a block the brain forgot is still this worker's. One nobody can look at counts as standing. */
    static boolean stillTheirs(boolean loaded, boolean stands, boolean takenByAnother) {
        return !loaded || stands && !takenByAnother;
    }

    static boolean seatGraceOver(long missingAt, long now) {
        return now - missingAt >= SEAT_GRACE_TICKS;
    }

    /** Whether this profession is a job, which guard drafting must leave alone. */
    public static boolean employed(VillagerProfession profession) {
        return profession != VillagerProfession.NONE && profession != VillagerProfession.NITWIT;
    }

    /** Whether MCA may take this profession for a missing job-site memory. Job blocks are judged here. */
    public static boolean mayLoseJob(VillagerProfession profession) {
        return !employed(profession) || profession.heldJobSite() == PoiType.NONE;
    }

    // ---- keeping the job ----

    public static void tick(VillagerEntityMCA villager) {
        VillagerProfession profession = villager.getVillagerData().getProfession();
        if (mayLoseJob(profession)) return;
        if (!(villager.level() instanceof ServerLevel level) || !villager.isAlive()) return;
        CompoundTag data = villager.getPersistentData();
        // Someone who lost their block this moment is looked at now, before the block is offered around.
        boolean justLost = !villager.getBrain().hasMemoryValue(MemoryModuleType.JOB_SITE)
                && data.contains(OWN_BLOCK) && !data.contains(WORKPLACE_LOST_AT);
        if (!STRIDE.due(villager, villager.tickCount) && !justLost) return;

        ProfessionDef career = BlockHiring.careerOf(profession);
        if (career == null && ProfessionCarriers.seatHired(profession)) return;
        if (com.aetherianartificer.townstead.persona.PersonaInstances.get(level.getServer())
                .isPersona(villager.getUUID())) return;

        GlobalPos memory = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).orElse(null);
        if (memory != null && (!memory.dimension().equals(level.dimension())
                || heldBlock(level, villager) != null)) {
            data.putLong(OWN_BLOCK, memory.pos().asLong());
            data.putString(OWN_BLOCK_DIMENSION, memory.dimension().location().toString());
            data.remove(WORKPLACE_LOST_AT);
            return;
        }
        // Vanilla notices a missing block only from close by.
        if (memory != null) villager.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        if (career != null && ProfessionSites.assignedSite(level, villager, career).isPresent()) {
            forget(data);
            return;
        }
        if (villager.getBrain().hasMemoryValue(MemoryModuleType.POTENTIAL_JOB_SITE)) return;

        long now = level.getGameTime();
        GlobalPos own = ownBlock(level, data);
        if (own != null && !own.dimension().equals(level.dimension())) {
            data.putLong(WORKPLACE_LOST_AT, now);
            return;
        }
        if (own != null) {
            boolean loaded = loaded(level, own.pos());
            boolean stands = loaded && isJobBlock(level, profession, own.pos());
            if (stands) dismissNewcomer(level, own.pos());
            if (stands && claim(level, villager, profession, own.pos())) return;
            if (stillTheirs(loaded, stands, stands && takenByAnother(level, villager, own))) {
                // With nobody in sight to hold it, the claim on it is the one their brain forgot.
                if (stands) work(level, villager, own.pos());
                else data.putLong(WORKPLACE_LOST_AT, now);
                return;
            }
        }
        BlockPos free = freeBlock(level, villager, profession, career);
        if (free != null && claim(level, villager, profession, free)) return;
        if (career != null && takeFromNewcomer(level, villager, profession, career)) return;

        if (!data.contains(WORKPLACE_LOST_AT)) {
            data.putLong(WORKPLACE_LOST_AT, now);
            if (own != null) {
                OWED.values().removeIf(owed -> owed.until() < now);
                OWED.put(own, new Owed(villager.getUUID(), now + BLOCK_GONE_TICKS + 200L));
            }
            return;
        }
        if (!canLose(villager, career)
                || !losesJob(experienced(villager), own != null || career == null,
                data.getLong(WORKPLACE_LOST_AT), now)) return;
        if (own != null) OWED.remove(own);
        forget(data);
        ProfessionAutoAssign.release(level, villager, "no job block or seat left");
        // The level came from work in the old job, and would leave the next one without its novice trades.
        villager.setVillagerData(villager.getVillagerData().setLevel(1));
    }

    /** The job block this worker holds, or null. One in an unloaded chunk is still held. */
    @org.jetbrains.annotations.Nullable
    static BlockPos heldBlock(ServerLevel level, VillagerEntityMCA villager) {
        GlobalPos site = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).orElse(null);
        if (site == null || !site.dimension().equals(level.dimension())) return null;
        return !loaded(level, site.pos())
                || isJobBlock(level, villager.getVillagerData().getProfession(), site.pos())
                ? site.pos() : null;
    }

    /** Whether someone else's worker is expected back at this block. */
    static boolean owedToAnother(ServerLevel level, VillagerEntityMCA villager, BlockPos pos) {
        if (OWED.isEmpty()) return false;
        Owed owed = OWED.get(GlobalPos.of(level.dimension(), pos));
        long left = owed == null ? 0 : owed.until() - level.getGameTime();
        // A longer wait than one ever set belongs to a world that was open before this one.
        return left > 0 && left <= BLOCK_GONE_TICKS + 200L && !owed.worker().equals(villager.getUUID());
    }

    private static boolean loaded(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    private static boolean isJobBlock(ServerLevel level, VillagerProfession profession, BlockPos pos) {
        return level.getPoiManager().getType(pos).filter(profession.heldJobSite()).isPresent();
    }

    private static boolean experienced(VillagerEntityMCA villager) {
        return experienced(villager.getVillagerXp());
    }

    /** MCA's own exceptions. Townstead marks its seated careers important too, which is not one. */
    private static boolean canLose(VillagerEntityMCA villager,
                                   @org.jetbrains.annotations.Nullable ProfessionDef career) {
        //? if neoforge {
        if (!net.conczin.mca.Config.getServerConfig().villagersChangeProfession) return false;
        //?}
        return career != null || !villager.isProfessionImportant();
    }

    @org.jetbrains.annotations.Nullable
    private static GlobalPos ownBlock(ServerLevel level, CompoundTag data) {
        if (!data.contains(OWN_BLOCK)) return null;
        net.minecraft.resources.ResourceLocation dimension =
                net.minecraft.resources.ResourceLocation.tryParse(data.getString(OWN_BLOCK_DIMENSION));
        if (dimension == null) return null;
        return GlobalPos.of(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.DIMENSION, dimension), BlockPos.of(data.getLong(OWN_BLOCK)));
    }

    private static void forget(CompoundTag data) {
        data.remove(OWN_BLOCK);
        data.remove(OWN_BLOCK_DIMENSION);
        data.remove(WORKPLACE_LOST_AT);
    }

    private static boolean takenByAnother(ServerLevel level, VillagerEntityMCA villager, GlobalPos block) {
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (!(entity instanceof Villager other) || other == villager || !other.isAlive()) continue;
            if (block.equals(other.getBrain().getMemory(MemoryModuleType.JOB_SITE).orElse(null))
                    || block.equals(other.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).orElse(null))) {
                return true;
            }
        }
        return false;
    }

    /** The nearest free block of this type in reach, or anywhere in the village for its own staff. */
    @org.jetbrains.annotations.Nullable
    private static BlockPos freeBlock(ServerLevel level, VillagerEntityMCA villager, VillagerProfession profession,
                                      @org.jetbrains.annotations.Nullable ProfessionDef career) {
        PoiManager pois = level.getPoiManager();
        Optional<BlockPos> near = pois.findClosest(profession.heldJobSite(),
                pos -> BlockHiring.mayTake(level, villager, pos),
                villager.blockPosition(), REACH, PoiManager.Occupancy.HAS_SPACE);
        if (near.isPresent() || career == null) return near.orElse(null);
        return ProfessionSites.villageOnBooks(villager)
                .flatMap(village -> ProfessionCapacity.jobBlocks(level, village, career).stream()
                        .filter(pos -> pois.getFreeTickets(pos) > 0 && BlockHiring.mayTake(level, villager, pos))
                        .min(java.util.Comparator.comparingDouble(pos -> pos.distSqr(villager.blockPosition()))))
                .orElse(null);
    }

    /** The jobless villager on the way to this block, who has reserved it but does not work there. */
    @org.jetbrains.annotations.Nullable
    static Villager newcomerBoundFor(ServerLevel level, BlockPos pos) {
        GlobalPos block = GlobalPos.of(level.dimension(), pos);
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (entity instanceof Villager other && other.isAlive()
                    && other.getVillagerData().getProfession() == VillagerProfession.NONE
                    && block.equals(other.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).orElse(null))) {
                return other;
            }
        }
        return null;
    }

    /** Someone who has the job, such as one a player picked, goes before someone still walking to it. */
    private static boolean takeFromNewcomer(ServerLevel level, VillagerEntityMCA villager,
                                            VillagerProfession profession, ProfessionDef career) {
        net.conczin.mca.server.world.data.Village village = ProfessionSites.villageOnBooks(villager).orElse(null);
        if (village == null) return false;
        for (BlockPos pos : ProfessionCapacity.jobBlocks(level, village, career)) {
            if (!BlockHiring.mayTake(level, villager, pos)) continue;
            if (dismissNewcomer(level, pos)) return claim(level, villager, profession, pos);
        }
        return false;
    }

    private static boolean dismissNewcomer(ServerLevel level, BlockPos pos) {
        Villager newcomer = newcomerBoundFor(level, pos);
        if (newcomer == null) return false;
        newcomer.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
        newcomer.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
        return true;
    }

    private static boolean claim(ServerLevel level, VillagerEntityMCA villager,
                                 VillagerProfession profession, BlockPos pos) {
        if (level.getPoiManager().take(profession.heldJobSite(), (type, at) -> at.equals(pos), pos, 1).isEmpty()) {
            return false;
        }
        work(level, villager, pos);
        return true;
    }

    private static void work(ServerLevel level, VillagerEntityMCA villager, BlockPos pos) {
        GlobalPos block = GlobalPos.of(level.dimension(), pos.immutable());
        villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, block);
        villager.getPersistentData().putLong(OWN_BLOCK, pos.asLong());
        villager.getPersistentData().putString(OWN_BLOCK_DIMENSION, level.dimension().location().toString());
        villager.getPersistentData().remove(WORKPLACE_LOST_AT);
        OWED.values().removeIf(owed -> owed.worker().equals(villager.getUUID()));
        ProfessionSites.forget(villager);
    }

    // ---- seats ----

    /** Whether a seated worker's seat has been missing long enough to release them. */
    public static boolean seatMissingTooLong(VillagerEntityMCA villager, long now) {
        CompoundTag data = villager.getPersistentData();
        if (!data.contains(SEAT_MISSING_AT)) data.putLong(SEAT_MISSING_AT, now);
        return seatGraceOver(data.getLong(SEAT_MISSING_AT), now);
    }

    public static void seatFound(VillagerEntityMCA villager) {
        CompoundTag data = villager.getPersistentData();
        if (data.contains(SEAT_MISSING_AT)) data.remove(SEAT_MISSING_AT);
    }

    // ---- what the Professions page shows ----

    public static final int WORKING = 0;
    /** Employed with no job block or seat. */
    public static final int LOOKING = 1;
    /** The job ends when the count reaches zero. */
    public static final int ENDING = 2;

    /** Where a worker stands. {@code endsInTicks} is -1 unless the job is ending. */
    public record Status(int state, int endsInTicks, boolean seat) {
        public static final Status WORKING_NOW = new Status(WORKING, -1, false);
    }

    static Status seatStatus(boolean missing, long missingAt, long now) {
        if (!missing) return Status.WORKING_NOW;
        return new Status(ENDING, remaining(SEAT_GRACE_TICKS, missingAt, now), true);
    }

    private static int remaining(long grace, long since, long now) {
        return (int) Math.max(0L, Math.min(grace, grace - (now - since)));
    }

    public static Status status(ServerLevel level, VillagerEntityMCA villager) {
        VillagerProfession profession = villager.getVillagerData().getProfession();
        if (!employed(profession)) return Status.WORKING_NOW;
        long now = level.getGameTime();
        CompoundTag data = villager.getPersistentData();
        if (ProfessionCarriers.seatHired(profession) && BlockHiring.careerOf(profession) == null) {
            return seatStatus(data.contains(SEAT_MISSING_AT), data.getLong(SEAT_MISSING_AT), now);
        }
        ProfessionDef career = BlockHiring.careerOf(profession);
        if (career == null && !ProfessionSlotRules.requiresJobSite(profession)) return Status.WORKING_NOW;
        if (career != null ? ProfessionSites.assignedSite(level, villager, career).isPresent()
                : villager.getBrain().hasMemoryValue(MemoryModuleType.JOB_SITE)) return Status.WORKING_NOW;
        boolean seatGone = career != null && data.contains(WORKPLACE_LOST_AT) && !data.contains(OWN_BLOCK)
                && !experienced(villager) && canLose(villager, career);
        return seatGone ? seatStatus(true, data.getLong(WORKPLACE_LOST_AT), now)
                : new Status(LOOKING, -1, false);
    }

    /** The block this profession works at, or null when it has none or several kinds. */
    @org.jetbrains.annotations.Nullable
    public static net.minecraft.resources.ResourceLocation workstation(VillagerProfession profession) {
        if (profession.heldJobSite() == PoiType.NONE) return null;
        return WORKSTATIONS.computeIfAbsent(profession, key -> {
            java.util.Set<net.minecraft.world.level.block.Block> blocks = new java.util.HashSet<>();
            net.minecraft.core.registries.BuiltInRegistries.POINT_OF_INTEREST_TYPE.holders()
                    .filter(holder -> key.heldJobSite().test(holder))
                    .forEach(holder -> holder.value().matchingStates()
                            .forEach(state -> blocks.add(state.getBlock())));
            return blocks.size() == 1 ? Optional.of(net.minecraft.core.registries.BuiltInRegistries
                    .BLOCK.getKey(blocks.iterator().next())) : Optional.empty();
        }).orElse(null);
    }

    private static final Map<VillagerProfession, Optional<net.minecraft.resources.ResourceLocation>>
            WORKSTATIONS = new java.util.concurrent.ConcurrentHashMap<>();
}
