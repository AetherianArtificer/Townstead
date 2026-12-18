package com.aetherianartificer.townstead.profession;

import com.aetherianartificer.townstead.compat.mca.McaBuildings;
import com.aetherianartificer.townstead.compat.mca.McaBuildingCompat;
import com.aetherianartificer.townstead.profession.def.JobSiteProvider;
import com.aetherianartificer.townstead.profession.def.ProfessionDef;

import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.server.world.data.Building;
import net.conczin.mca.server.world.data.Village;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiPredicate;

/**
 * Every place a career can be worked in one village, in a stable order.
 *
 * <p>This was the cook's private machinery ({@code buildCookSites} and friends) until a second
 * tiered trade needed it and a third was obviously coming. Nothing here knows what a kitchen is:
 * a def's {@code poi} entries say which buildings seat workers and how many, and the same walk
 * answers for a café, a smithy or anything a pack declares.</p>
 *
 * <h2>The list is an ordered claiming hierarchy</h2>
 *
 * <p>{@link JobSiteProvider}'s contract already called the {@code poi} list "an ordered
 * acquisition hierarchy"; this is where that becomes true. Entries claim sites in list order and
 * <strong>a place already claimed by an earlier entry is never counted again</strong>. Precedence
 * is positional rather than a web of "this one cancels that one" rules, because pairwise
 * exclusions are what rot as trades are added.</p>
 *
 * <p>The rule that falls out: <strong>a station inside a building is not a site.</strong> A
 * building's own entry already priced the room by tier, so counting the pot standing in it too
 * would seat two cooks on one pot and make the tier ladder bypassable by placing pots. A station
 * inside someone's <em>house</em> is not a workplace either — nobody should be able to hire a
 * villager into your kitchen at home. Only stations standing outside every building are posts.</p>
 */
public final class ProfessionSites {

    /**
     * Site assignment is village metadata, not a per-brain-tick calculation. Keep its lifetime
     * aligned with the shared worksite extent cache: changes still settle quickly, while a row of
     * villagers no longer rebuilds and re-sorts the same village on every Behavior probe.
     */
    private static final long SITE_FRESH_TICKS =
            com.aetherianartificer.townstead.work.site.Worksites.EXTENT_FRESH_TICKS;
    private static final Map<VillagerEntityMCA, CachedAssignment> ASSIGNMENTS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<net.minecraft.server.MinecraftServer, Map<SiteCacheKey, CachedSites>> SITE_LISTS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private record CachedAssignment(net.minecraft.resources.ResourceLocation dimension,
                                    net.minecraft.resources.ResourceLocation profession,
                                    int villageId, long expiresAt, Optional<Site> site,
                                    @Nullable BlockPos block) {}

    private record SiteCacheKey(net.minecraft.resources.ResourceLocation dimension,
                                int villageId,
                                net.minecraft.resources.ResourceLocation profession) {}

    private record CachedSites(long expiresAt, List<Site> sites) {}

    private ProfessionSites() {}

    /**
     * One unit of employment: a seat in a building, or a standalone post. Exactly one of the two
     * is set. {@code providerIndex} records which {@code poi} entry granted it, which assignment
     * needs (to know what kind of place a worker was sent to) and counting does not.
     */
    public record Site(@Nullable Building building, @Nullable BlockPos post, int providerIndex,
                       Set<net.minecraft.resources.ResourceLocation> requiredProfessions) {

        public Site {
            requiredProfessions = requiredProfessions == null
                    ? Set.of() : Set.copyOf(requiredProfessions);
        }

        public Site(@Nullable Building building, @Nullable BlockPos post, int providerIndex) {
            this(building, post, providerIndex, Set.of());
        }

        public boolean isBuilding() {
            return building != null;
        }

        /** Empty means an ordinary Career seat; otherwise the worker must retain one listed id. */
        public boolean accepts(@Nullable net.minecraft.resources.ResourceLocation rawProfession) {
            return requiredProfessions.isEmpty()
                    || rawProfession != null && requiredProfessions.contains(rawProfession);
        }

        public boolean isProprietorSeat() {
            return !requiredProfessions.isEmpty();
        }
    }

    /**
     * How many workers this career employs in this village, counting those not loaded. A job block
     * someone from elsewhere holds counts too, since nobody here can have it.
     */
    public static int staffCount(ServerLevel level, Village village, ProfessionDef def) {
        SeatRoll roll = roll(level, village, def, null);
        int count = roll.staff().size();
        if (!BlockHiring.hires(def)) return count;
        Set<Long> held = heldBlocks(roll);
        for (BlockPos pos : ProfessionCapacity.jobBlocks(level, village, def)) {
            if (!held.contains(pos.asLong()) && level.getPoiManager().getFreeTickets(pos) <= 0
                    && JobRetention.newcomerBoundFor(level, pos) == null) count++;
        }
        return count;
    }

    /** How many workers this career can employ in this village. */
    public static int total(ServerLevel level, Village village, @Nullable ProfessionDef def) {
        int count = sites(level, village, def).size();
        if (!BlockHiring.hires(def)) return count;
        // A resident's own block beyond the border is a place too, though only for them.
        Set<Long> elsewhere = heldBlocks(roll(level, village, def, null));
        for (BlockPos pos : ProfessionCapacity.jobBlocks(level, village, def)) elsewhere.remove(pos.asLong());
        return count + elsewhere.size();
    }

    private static Set<Long> heldBlocks(SeatRoll roll) {
        Set<Long> held = new java.util.HashSet<>();
        for (SeatRoll.Tenure worker : roll.staff()) {
            if (worker.block() != null) held.add(worker.block());
        }
        return held;
    }

    /** Workers of a block-hired career who are owed one of the village's free job blocks. */
    static int withoutPlace(ServerLevel level, Village village, ProfessionDef def) {
        return roll(level, village, def, null)
                .withoutPlace(seats(level, village, def), def.jobSites(), mayHold(level));
    }

    /**
     * The career that owns this work task, or null when none declares it.
     *
     * <p>More than one def can declare the same task — a Baker works the kitchen a Cook would —
     * so this is decided rather than taken in map order: a career anyone can simply practice
     * beats a gated one, then the lowest id wins. It has to be deterministic because it picks
     * whose building prefixes and slot ladder are read, and an unstable answer there would move
     * seats around between runs.</p>
     */
    public static @Nullable ProfessionDef defForTask(net.minecraft.resources.ResourceLocation taskType) {
        if (taskType == null) return null;
        ProfessionDef best = null;
        for (ProfessionDef def : com.aetherianartificer.townstead.profession.def.ProfessionDefs
                .all().values()) {
            boolean declares = false;
            for (com.aetherianartificer.townstead.profession.def.WorkTaskDef task : def.workTasks()) {
                if (taskType.equals(task.type())) { declares = true; break; }
            }
            if (!declares) continue;
            if (best == null || prefer(def, best)) best = def;
        }
        return best;
    }

    /** Practiced beats gated; then lowest id, so registry map order never decides. */
    private static boolean prefer(ProfessionDef candidate, ProfessionDef current) {
        if (candidate.isRoot() != current.isRoot()) return candidate.isRoot();
        return candidate.id().compareTo(current.id()) < 0;
    }

    /**
     * The registered profession an auto-promotion should assign for this work task. Null when
     * the career exists only as data — nothing to put on a villager.
     */
    public static @Nullable net.minecraft.world.entity.npc.VillagerProfession professionForTask(
            net.minecraft.resources.ResourceLocation taskType) {
        return professionFor(defForTask(taskType));
    }

    /** The registered villager profession represented by this concrete definition. */
    public static @Nullable net.minecraft.world.entity.npc.VillagerProfession professionFor(
            @Nullable ProfessionDef def) {
        if (def == null) return null;
        if (!net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.containsKey(def.id())) {
            return null;
        }
        net.minecraft.world.entity.npc.VillagerProfession profession =
                net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.get(def.id());
        return profession == net.minecraft.world.entity.npc.VillagerProfession.NONE ? null : profession;
    }

    /**
     * The site this villager works, or empty when the village has no room for them.
     *
     * <p>Sites and workers are both deterministically ordered. Workers with a committed Path
     * claim seats from providers carrying its {@code path_affinity} first; everyone else keeps
     * ordinary UUID/site order. Who counts as a worker is the def's own work tasks, which is what
     * lets a Baker fill a kitchen seat a Cook would have taken while a Beverage Artisan, declaring only
     * brewing, does not.</p>
     */
    public static Optional<Site> assignedSite(ServerLevel level, VillagerEntityMCA villager,
                                              @Nullable ProfessionDef def) {
        if (def == null) return Optional.empty();
        if (BlockHiring.hires(def)) {
            Optional<Site> block = blockSite(level, villager, def);
            if (block.isPresent()) return block;
        }
        Optional<Village> villageOpt = employingVillage(villager);
        if (villageOpt.isEmpty()) return Optional.empty();
        Village village = villageOpt.get();
        long gameTime = level.getGameTime();
        net.minecraft.resources.ResourceLocation dimension = level.dimension().location();
        CachedAssignment cached = ASSIGNMENTS.get(villager);
        if (cached != null
                && cached.dimension().equals(dimension)
                && cached.profession().equals(def.id())
                && cached.block() == null
                && cached.villageId() == village.getId()
                && gameTime <= cached.expiresAt()) {
            return cached.site();
        }
        if (!isOnBooks(village, villager)) {
            return cacheAssignment(villager, dimension, def.id(), village.getId(), gameTime,
                    Optional.empty());
        }

        List<Site> sites = seats(level, village, def);
        if (sites.isEmpty()) {
            return cacheAssignment(villager, dimension, def.id(), village.getId(), gameTime,
                    Optional.empty());
        }

        int siteIndex = roll(level, village, def, villager)
                .seatOf(villager.getUUID(), sites, def.jobSites(), mayHold(level));
        Optional<Site> result = siteIndex < 0 ? Optional.empty() : Optional.of(sites.get(siteIndex));
        return cacheAssignment(villager, dimension, def.id(), village.getId(), gameTime, result);
    }

    private static Optional<Site> cacheAssignment(
            VillagerEntityMCA villager,
            net.minecraft.resources.ResourceLocation dimension,
            net.minecraft.resources.ResourceLocation profession,
            int villageId,
            long gameTime,
            Optional<Site> result) {
        ASSIGNMENTS.put(villager, new CachedAssignment(
                dimension, profession, villageId, gameTime + SITE_FRESH_TICKS, result, null));
        return result;
    }

    /** The workplace of someone who holds a job block: the building it furnishes, or the block itself. */
    private static Optional<Site> blockSite(ServerLevel level, VillagerEntityMCA villager, ProfessionDef def) {
        net.minecraft.core.GlobalPos memory = villager.getBrain()
                .getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE).orElse(null);
        if (memory == null) return Optional.empty();
        net.minecraft.resources.ResourceLocation dimension = level.dimension().location();
        long gameTime = level.getGameTime();
        CachedAssignment cached = ASSIGNMENTS.get(villager);
        if (cached != null && memory.pos().equals(cached.block())
                && cached.dimension().equals(dimension)
                && cached.profession().equals(def.id())
                && gameTime <= cached.expiresAt()) {
            return cached.site();
        }
        BlockPos held = JobRetention.heldBlock(level, villager);
        if (held == null) return Optional.empty();
        Optional<Site> site = Optional.of(siteOfBlock(level, def, held, -1));
        ASSIGNMENTS.put(villager, new CachedAssignment(
                dimension, def.id(), -1, gameTime + SITE_FRESH_TICKS, site, held));
        return site;
    }

    private static Site siteOfBlock(ServerLevel level, ProfessionDef def, BlockPos pos, int blockProvider) {
        Building building = McaBuildingCompat.buildingAt(level, pos);
        if (building != null) {
            for (int i = 0; i < def.jobSites().size(); i++) {
                if (def.jobSites().get(i) instanceof JobSiteProvider.Building provider
                        && provider.matches(building.getType())) return new Site(building, null, i);
            }
        }
        return new Site(null, pos, blockProvider);
    }

    /**
     * The site this worker should actively service. Building-authored secondary assignments with
     * pending orders take precedence; the older seat resolver remains the fallback for standalone
     * job posts that are not MCA buildings.
     */
    public static Optional<Site> serviceSite(ServerLevel level, VillagerEntityMCA villager,
                                             @Nullable ProfessionDef fallbackDef) {
        com.aetherianartificer.townstead.work.site.ProfessionWorksites.Assignment assignment =
                com.aetherianartificer.townstead.work.site.ProfessionWorksites
                        .resolveForWork(level, villager);
        if (assignment != null) return Optional.of(new Site(assignment.building(), null, -1));
        return assignedSite(level, villager, fallbackDef);
    }

    /**
     * The walkable extent of the site this villager works — the room discovered from the world,
     * not MCA's furniture-only geometry, since standing, arrival and "in stock here" all read it.
     * A standalone post anchors the same flood fill on its own block.
     */
    public static Set<Long> extentOf(ServerLevel level, VillagerEntityMCA villager,
                                     @Nullable ProfessionDef def) {
        Optional<Site> site = assignedSite(level, villager, def);
        if (site.isEmpty()) {
            // Direct vanilla-style POIs are explicitly assigned in JOB_SITE memory rather than
            // synthesized as MCA building seats. The work area around that anchor may contain
            // several authored sites, such as a group of hives serviced by one beekeeper.
            Optional<net.minecraft.core.GlobalPos> memory = villager.getBrain()
                    .getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE);
            if (def != null && memory.isPresent()
                    && memory.get().dimension().equals(level.dimension())
                    && matchesDirectJobBlock(level, memory.get().pos(), def)) {
                com.aetherianartificer.townstead.work.site.Worksite record =
                        com.aetherianartificer.townstead.work.site.Worksites.of(
                                level, memory.get().pos());
                return record != null
                        ? com.aetherianartificer.townstead.work.site.Worksites.extentOf(level, record)
                        : com.aetherianartificer.townstead.work.WorkSiteBounds
                                .workAreaAround(level, memory.get().pos());
            }
            return Set.of();
        }
        Building building = site.get().building();
        BlockPos post = site.get().post();
        com.aetherianartificer.townstead.work.site.Worksite record = building != null
                ? com.aetherianartificer.townstead.work.site.Worksites.of(level, building)
                : com.aetherianartificer.townstead.work.site.Worksites.of(level, post);
        return com.aetherianartificer.townstead.work.site.Worksites.extentOf(
                level, record, building, post);
    }

    private static boolean matchesDirectJobBlock(ServerLevel level, BlockPos pos,
                                                 ProfessionDef def) {
        net.minecraft.resources.ResourceLocation blockId = net.minecraft.core.registries
                .BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock());
        for (JobSiteProvider provider : def.jobSites()) {
            if (provider instanceof JobSiteProvider.JobBlock block
                    && block.via() == null && block.blocks().contains(blockId) && block.counts(level, pos)) return true;
        }
        return false;
    }

    /** Whether this villager's worksite contains any of these blocks. */
    public static boolean worksiteContainsAny(ServerLevel level, VillagerEntityMCA villager,
                                              @Nullable ProfessionDef def,
                                              List<net.minecraft.resources.ResourceLocation> blockIds) {
        for (long packed : extentOf(level, villager, def)) {
            BlockPos pos = BlockPos.of(packed);
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries
                    .BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock());
            if (blockIds.contains(id)) return true;
        }
        return false;
    }

    /** Whether this villager's assigned building provider favours the named local Path. */
    public static boolean worksiteHasPathAffinity(ServerLevel level, VillagerEntityMCA villager,
                                                  @Nullable ProfessionDef def, String pathId) {
        if (def == null || pathId == null) return false;
        Optional<Site> assigned = assignedSite(level, villager, def);
        if (assigned.isEmpty()) return false;
        int providerIndex = assigned.get().providerIndex();
        if (providerIndex < 0 || providerIndex >= def.jobSites().size()) return false;
        JobSiteProvider provider = def.jobSites().get(providerIndex);
        return provider instanceof JobSiteProvider.Building building
                && building.hasPathAffinity(pathId);
    }

    /** Whether this village could employ one more of this career. */
    public static boolean hasFreeSite(ServerLevel level, VillagerEntityMCA villager,
                                      @Nullable ProfessionDef def) {
        if (def == null) return false;
        Optional<Village> villageOpt = ProfessionCapacity.resolveVillage(villager);
        if (villageOpt.isEmpty()) return false;
        Village village = villageOpt.get();
        if (!isMember(village, villager)) return false;
        List<Site> sites = seats(level, village, def);
        if (sites.isEmpty()) return false;

        return hypotheticalSiteIndex(level, village, villager, def, sites, def.id()) >= 0;
    }

    /**
     * The raw profession an idle villager should receive for the next available seat. Reserved
     * proprietor vacancies are filled first with their declared foreign profession, which keeps
     * that mod's trades and presentation. Ordinary vacancies fall back to the Career's own
     * registered profession.
     */
    public static @Nullable net.minecraft.world.entity.npc.VillagerProfession
    professionForAvailableSite(ServerLevel level, VillagerEntityMCA villager,
                               @Nullable ProfessionDef def) {
        if (def == null) return null;
        Optional<Village> villageOpt = ProfessionCapacity.resolveVillage(villager);
        if (villageOpt.isEmpty() || !isMember(villageOpt.get(), villager)) return null;
        Village village = villageOpt.get();
        List<Site> sites = seats(level, village, def);
        if (sites.isEmpty()) return null;

        List<net.minecraft.resources.ResourceLocation> proprietorIds = sites.stream()
                .flatMap(site -> site.requiredProfessions().stream())
                .distinct()
                .sorted(Comparator.comparing(net.minecraft.resources.ResourceLocation::toString))
                .toList();
        for (net.minecraft.resources.ResourceLocation id : proprietorIds) {
            if (!def.id().equals(com.aetherianartificer.townstead.profession.def.ProfessionDefs
                    .canonicalId(id))) continue;
            net.minecraft.world.entity.npc.VillagerProfession profession =
                    net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION
                            .getOptional(id).orElse(null);
            if (profession == null
                    || profession == net.minecraft.world.entity.npc.VillagerProfession.NONE) continue;
            int index = hypotheticalSiteIndex(level, village, villager, def, sites, id);
            if (index >= 0 && sites.get(index).isProprietorSeat() && countsAsStaff(profession, def)) return profession;
        }

        net.minecraft.world.entity.npc.VillagerProfession career = professionFor(def);
        if (career == null || !countsAsStaff(career, def)) return null;
        return hypotheticalSiteIndex(level, village, villager, def, sites, def.id()) >= 0
                ? career : null;
    }

    private static int hypotheticalSiteIndex(
            ServerLevel level, Village village, VillagerEntityMCA villager, ProfessionDef def,
            List<Site> sites, net.minecraft.resources.ResourceLocation hypotheticalProfession) {

        String path = villager.getVillagerData().getProfession()
                == net.minecraft.world.entity.npc.VillagerProfession.NONE
                ? com.aetherianartificer.townstead.profession.def.ProfessionDefs
                        .pathId(hypotheticalProfession)
                : pathId(villager, def);
        return roll(level, village, def, villager).seatIfHired(
                villager.getUUID(), hypotheticalProfession, path, sites, def.jobSites(), mayHold(level));
    }

    /**
     * Who may hold which seat: a building under a private Ownership Plaque seats only the people
     * it lists. Each building's plaque is read once per match.
     */
    private static java.util.function.BiPredicate<java.util.UUID, Site> mayHold(ServerLevel level) {
        Map<Integer, java.util.Optional<com.aetherianartificer.townstead.storage.RoomOwnershipAccess.Place>> places = new HashMap<>();
        return (worker, site) -> {
            if (site.building() == null) return true;
            var place = places.computeIfAbsent(site.building().getId(), id -> java.util.Optional.ofNullable(
                    com.aetherianartificer.townstead.storage.RoomOwnershipAccess.placeFor(level, site.building())));
            return com.aetherianartificer.townstead.storage.RoomOwnershipAccess.mayWork(level, place.orElse(null), worker);
        };
    }

    /**
     * This career's staff, brought in line with the residents that are loaded. The asking
     * villager is folded in when they do this work, since a villager being considered for a
     * seat has to appear in the ordering that decides seats.
     */
    private static SeatRoll roll(ServerLevel level, Village village, ProfessionDef def,
                                 @Nullable VillagerEntityMCA asking) {
        SeatLedger ledger = SeatLedger.get(level.getServer());
        SeatRoll roll = ledger.roll(level.dimension().location(), village.getId(), def.id());

        Set<java.util.UUID> onBooks = village.getResidentsUUIDs()
                .collect(java.util.stream.Collectors.toCollection(java.util.HashSet::new));
        Set<java.util.UUID> loaded = new java.util.HashSet<>();
        Map<java.util.UUID, SeatRoll.Present> working = new HashMap<>();
        boolean byBlock = BlockHiring.hires(def);
        List<VillagerEntityMCA> residents = new ArrayList<>(village.getResidents(level));
        if (asking != null) residents.add(asking);
        for (VillagerEntityMCA resident : residents) {
            loaded.add(resident.getUUID());
            if (!countsAsStaff(resident.getVillagerData().getProfession(), def)) continue;
            BlockPos block = byBlock ? JobRetention.heldBlock(level, resident) : null;
            // Whoever holds a block waits at the back of the queue for seats.
            if (block != null) resident.getPersistentData().putLong(SEATED_SINCE, level.getGameTime());
            working.put(resident.getUUID(), new SeatRoll.Present(
                    rawProfession(resident), pathId(resident, def), seatedSince(resident),
                    block == null ? null : block.asLong()));
        }
        if (asking != null) onBooks.add(asking.getUUID());

        boolean changed = false;
        if (!roll.seeded()) {
            changed = seedAbsentWorkers(level, roll, def, onBooks, loaded);
            roll.markSeeded();
        }
        if (roll.sync(working, loaded, onBooks) || changed) ledger.setDirty();
        return roll;
    }

    /**
     * A roll that has never been filled starts from the last career the resident register saw
     * for each unloaded resident, so a world saved before rolls existed does not hire over them.
     */
    private static boolean seedAbsentWorkers(ServerLevel level, SeatRoll roll, ProfessionDef def,
                                             Set<java.util.UUID> onBooks,
                                             Set<java.util.UUID> loaded) {
        com.aetherianartificer.townstead.village.ResidentRegister register =
                com.aetherianartificer.townstead.village.ResidentRegister.get(level.getServer());
        String career = def.id().toString();
        boolean changed = false;
        for (java.util.UUID id : onBooks) {
            if (loaded.contains(id)) continue;
            boolean worksHere = register.record(level.getServer(), id, false)
                    .filter(record -> record.alive() && career.equals(record.professionId()))
                    .isPresent();
            if (worksHere) changed |= roll.enroll(id, def.id(), null, 0L);
        }
        return changed;
    }

    private static @Nullable String pathId(VillagerEntityMCA worker, ProfessionDef def) {
        com.aetherianartificer.townstead.profession.def.ProfessionPaths.Path path =
                ProfessionIdentity.path(worker, def.id());
        return path == null ? null : path.id();
    }

    /**
     * Stable seat matching with reciprocal Path affinity. Workers whose committed Path has an
     * affiliated provider claim those seats first; everyone else retains UUID/site order. A
     * Path is a preference, never an eligibility gate, so unmatched specialists fall back to the
     * first remaining ordinary seat.
     */
    static int assignedSiteIndex(List<@Nullable String> workerPaths, List<Site> sites,
                                 List<JobSiteProvider> providers, int askingWorkerIndex) {
        return assignedSiteIndex(workerPaths,
                java.util.Collections.nCopies(workerPaths.size(), null),
                sites, providers, askingWorkerIndex);
    }

    /**
     * Stable seat matching with raw-profession proprietor reservations before Path preferences.
     * A proprietor may fall through into an ordinary Career seat, but ordinary staff can never
     * consume the reserved seat and erase the native trade-bearing identity from the venue.
     */
    static int assignedSiteIndex(
            List<@Nullable String> workerPaths,
            List<net.minecraft.resources.ResourceLocation> workerProfessions,
            List<Site> sites, List<JobSiteProvider> providers, int askingWorkerIndex) {
        return assignedSiteIndex(workerPaths, workerProfessions, sites, providers, askingWorkerIndex, null);
    }

    /** As above, with {@code eligible(worker, site)} passing over seats a worker may not hold. */
    static int assignedSiteIndex(
            List<@Nullable String> workerPaths,
            List<net.minecraft.resources.ResourceLocation> workerProfessions,
            List<Site> sites, List<JobSiteProvider> providers, int askingWorkerIndex,
            @Nullable BiPredicate<Integer, Integer> eligible) {
        if (askingWorkerIndex < 0 || askingWorkerIndex >= workerPaths.size()) return -1;
        if (workerProfessions.size() != workerPaths.size()) return -1;
        boolean[] claimed = new boolean[sites.size()];
        int[] assignment = new int[workerPaths.size()];
        java.util.Arrays.fill(assignment, -1);

        List<Integer> workerOrder = new ArrayList<>(workerPaths.size());
        for (int i = 0; i < workerPaths.size(); i++) workerOrder.add(i);
        workerOrder.sort(Comparator
                .comparingInt((Integer i) -> workerPriority(
                        workerPaths.get(i), workerProfessions.get(i), sites, providers))
                .thenComparingInt(Integer::intValue));

        for (int worker : workerOrder) {
            String path = workerPaths.get(worker);
            net.minecraft.resources.ResourceLocation profession = workerProfessions.get(worker);
            boolean[] closed = claimed;
            if (eligible != null) {
                closed = claimed.clone();
                for (int i = 0; i < closed.length; i++) {
                    if (!closed[i] && !eligible.test(worker, i)) closed[i] = true;
                }
            }
            int chosen = firstAvailableProprietor(profession, sites, closed);
            if (chosen < 0) {
                chosen = firstAvailableAffinity(path, profession, sites, providers, closed);
            }
            if (chosen < 0) chosen = firstAvailable(profession, sites, closed);
            if (chosen < 0) continue;
            claimed[chosen] = true;
            assignment[worker] = chosen;
        }
        return assignment[askingWorkerIndex];
    }

    private static int workerPriority(
            @Nullable String path,
            @Nullable net.minecraft.resources.ResourceLocation profession,
            List<Site> sites, List<JobSiteProvider> providers) {
        if (sites.stream().anyMatch(site -> site.isProprietorSeat() && site.accepts(profession))) {
            return 0;
        }
        return hasDeclaredAffinity(path, providers) ? 1 : 2;
    }

    private static boolean hasDeclaredAffinity(@Nullable String path,
                                               List<JobSiteProvider> providers) {
        if (path == null) return false;
        for (JobSiteProvider provider : providers) {
            if (provider instanceof JobSiteProvider.Building building
                    && building.hasPathAffinity(path)) return true;
        }
        return false;
    }

    private static int firstAvailableProprietor(
            @Nullable net.minecraft.resources.ResourceLocation profession,
            List<Site> sites, boolean[] claimed) {
        if (profession == null) return -1;
        for (int i = 0; i < sites.size(); i++) {
            if (!claimed[i] && sites.get(i).isProprietorSeat()
                    && sites.get(i).accepts(profession)) return i;
        }
        return -1;
    }

    private static int firstAvailableAffinity(
                                              @Nullable String path,
                                              @Nullable net.minecraft.resources.ResourceLocation profession,
                                              List<Site> sites,
                                              List<JobSiteProvider> providers,
                                              boolean[] claimed) {
        if (path == null) return -1;
        for (int i = 0; i < sites.size(); i++) {
            if (claimed[i]) continue;
            if (!sites.get(i).accepts(profession)) continue;
            int providerIndex = sites.get(i).providerIndex();
            if (providerIndex < 0 || providerIndex >= providers.size()) continue;
            JobSiteProvider provider = providers.get(providerIndex);
            if (provider instanceof JobSiteProvider.Building building
                    && building.hasPathAffinity(path)) return i;
        }
        return -1;
    }

    private static int firstAvailable(
            @Nullable net.minecraft.resources.ResourceLocation profession,
            List<Site> sites, boolean[] claimed) {
        for (int i = 0; i < claimed.length; i++) {
            if (!claimed[i] && sites.get(i).accepts(profession)) return i;
        }
        return -1;
    }

    private static @Nullable net.minecraft.resources.ResourceLocation rawProfession(
            VillagerEntityMCA villager) {
        return net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getKey(
                villager.getVillagerData().getProfession());
    }

    /**
     * Whether holding {@code held} puts a villager on this career's seat roll. Hiring asks the same
     * question as keeping, so nobody is hired into a seat the roll would never give them, which
     * fired them after the grace and hired them again, round and round.
     *
     * <p>Only the career itself, a profession that resolves to it, or one that carries it counts.
     * Shared task types do not: most careers declare {@code craft} and every one declares
     * {@code tidy}, so a mason would fill the library.</p>
     */
    static boolean countsAsStaff(@Nullable net.minecraft.world.entity.npc.VillagerProfession held,
                                 ProfessionDef def) {
        if (held == null || def == null
                || held == net.minecraft.world.entity.npc.VillagerProfession.NONE) return false;
        net.minecraft.resources.ResourceLocation id =
                net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getKey(held);
        if (id == null) return false;
        return def.id().equals(id)
                || def.id().equals(com.aetherianartificer.townstead.profession.def.ProfessionDefs.canonicalId(id))
                || ProfessionCarriers.carries(held, def);
    }

    /**
     * Whether this villager belongs to this village — inside its border AND on its books. The
     * cook has always asked for both; a passer-by standing in the square is not staff.
     */
    private static boolean isMember(Village village, VillagerEntityMCA villager) {
        return village.isWithinBorder(villager) && isOnBooks(village, villager);
    }

    /**
     * Whether the village lists this villager. Keeping a job asks only this: a worker who walks
     * past the border is still staff. Getting hired also asks for the border, see
     * {@link #isMember}.
     */
    private static boolean isOnBooks(Village village, VillagerEntityMCA villager) {
        Optional<Village> home = villager.getResidency().getHomeVillage();
        if (home.isPresent() && home.get().getId() == village.getId()) return true;
        java.util.UUID id = villager.getUUID();
        return village.getResidentsUUIDs().anyMatch(id::equals);
    }

    /** The village that lists this villager, if any. */
    static Optional<Village> villageOnBooks(VillagerEntityMCA villager) {
        return employingVillage(villager).filter(village -> isOnBooks(village, villager));
    }

    /** The village a worker is employed by: their home village wherever they stand. */
    private static Optional<Village> employingVillage(VillagerEntityMCA villager) {
        Optional<Village> home = villager.getResidency().getHomeVillage();
        return home.isPresent() ? home : ProfessionCapacity.resolveVillage(villager);
    }

    /** Every workplace: the seats, and for a career hired by its block each job block too. */
    public static List<Site> sites(ServerLevel level, Village village, @Nullable ProfessionDef def) {
        List<Site> seats = seats(level, village, def);
        if (!BlockHiring.hires(def)) return seats;
        List<Site> all = new ArrayList<>(seats);
        for (ProfessionCapacity.StandaloneSite block : ProfessionCapacity.blockSites(level, village, def)) {
            all.add(siteOfBlock(level, def, block.post(), block.providerIndex()));
        }
        return List.copyOf(all);
    }

    /**
     * Every seat, deterministically ordered: buildings first (by height, then position), then
     * standalone posts. Order is the assignment itself — worker N takes site N — so it must not
     * depend on iteration order of anything unsorted, or villagers would swap workplaces between
     * runs.
     */
    private static List<Site> seats(ServerLevel level, Village village, @Nullable ProfessionDef def) {
        if (def == null || def.jobSites().isEmpty()) return List.of();
        net.minecraft.server.MinecraftServer server = level.getServer();
        SiteCacheKey key = new SiteCacheKey(
                level.dimension().location(), village.getId(), def.id());
        long gameTime = level.getGameTime();
        if (server != null) {
            synchronized (SITE_LISTS) {
                Map<SiteCacheKey, CachedSites> byServer = SITE_LISTS.get(server);
                CachedSites cached = byServer == null ? null : byServer.get(key);
                if (cached != null && gameTime <= cached.expiresAt()) return cached.sites();
            }
        }

        List<Site> result = buildSites(level, village, def);
        if (server != null) {
            synchronized (SITE_LISTS) {
                SITE_LISTS.computeIfAbsent(server, ignored -> new HashMap<>())
                        .put(key, new CachedSites(gameTime + SITE_FRESH_TICKS, result));
            }
        }
        return result;
    }

    private static List<Site> buildSites(ServerLevel level, Village village, ProfessionDef def) {
        List<Site> sites = new ArrayList<>();
        List<Building> claimed = new ArrayList<>();
        java.util.Map<Integer, String> effectiveTypes = McaBuildingCompat.effectiveTypes(village);
        // Job blocks by the building they stand in. Each is a job of its own and uses up a seat.
        Map<Integer, Integer> blocksInside = new HashMap<>();
        if (BlockHiring.hires(def)) {
            for (BlockPos pos : ProfessionCapacity.jobBlocks(level, village, def)) {
                Building building = McaBuildingCompat.buildingAt(level, village, pos);
                if (building != null) blocksInside.merge(building.getId(), 1, Integer::sum);
            }
        }

        // Pass one: buildings. They run first regardless of where they sit in the list, because
        // a post only knows whether it stands outside a building once every building is known.
        for (int i = 0; i < def.jobSites().size(); i++) {
            if (!(def.jobSites().get(i) instanceof JobSiteProvider.Building provider)) continue;
            for (Building building : sortedBuildings(village, provider, effectiveTypes)) {
                claimed.add(building);
                String seatType = provider.matches(effectiveTypes.get(building.getId()))
                        ? effectiveTypes.get(building.getId()) : building.getType();
                int seats = BlockHiring.seatsBeyondBlocks(seatsForBuilding(provider, building.getType(),
                        effectiveTypes.get(building.getId())),
                        jobsOfBlocks(level, def, building, seatType,
                                blocksInside.getOrDefault(building.getId(), 0)));
                for (int seat = 0; seat < seats; seat++) {
                    sites.add(new Site(building, null, i,
                            provider.requiredProfessionsForSeat(seatType, seat)));
                }
            }
        }

        // Pass two: standalone posts. The indoor ones are already gone — the posts query drops
        // anything inside a building so the answer rides its cache (see the class note on why
        // indoor stations are not sites at all). Hybrid definitions may use their own direct
        // zero-ticket POI here: a Beekeeper prefers an Apiary but can fall back to grouped hives.
        //
        // Self-declared StationPost entries contribute nothing yet: there is no cheap indexed
        // way to find arbitrary blocks in a village, and a POI type's block set is fixed at
        // registry time so it cannot be driven from a datapack tag. The shape is parsed and
        // ordered here so the data is settled ahead of that mechanism.
        for (ProfessionCapacity.StandaloneSite standalone
                : ProfessionCapacity.standaloneSites(level, village, def)) {
            sites.add(new Site(null, standalone.post(), standalone.providerIndex()));
        }
        return List.copyOf(sites);
    }

    /** {@link BlockHiring#jobsOfBlocks} for one building. A type a player forced asks for nothing. */
    private static int jobsOfBlocks(ServerLevel level, ProfessionDef def, Building building,
                                    @Nullable String type, int blocks) {
        if (!BlockHiring.hires(def) || building.isTypeForced()) return blocks;
        net.conczin.mca.resources.data.BuildingType needs = type == null ? null
                : net.conczin.mca.resources.BuildingTypes.getInstance().getBuildingTypes().get(type);
        if (needs == null) return blocks;
        Set<net.minecraft.resources.ResourceLocation> own = BlockHiring.ownBlocks(def);
        Map<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> groupOf =
                needs.getBlockToGroup();
        int jobs = blocks;
        Set<net.minecraft.resources.ResourceLocation> seen = new java.util.HashSet<>();
        for (net.minecraft.resources.ResourceLocation id : own) {
            net.minecraft.resources.ResourceLocation group = groupOf.get(id);
            if (group == null || !seen.add(group)) continue;
            int others = 0;
            for (var entry : building.getBlocks().entrySet()) {
                if (own.contains(entry.getKey()) || !group.equals(groupOf.get(entry.getKey()))) continue;
                for (BlockPos pos : entry.getValue()) {
                    var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
                    if (chunk == null || entry.getKey().equals(net.minecraft.core.registries.BuiltInRegistries
                            .BLOCK.getKey(chunk.getBlockState(pos).getBlock()))) others++;
                }
            }
            jobs = Math.max(jobs, BlockHiring.jobsOfBlocks(
                    blocks, needs.getGroups().getOrDefault(group, 0), others));
        }
        return jobs;
    }

    private static final String SEATED_SINCE = "townstead:seated_since";

    /**
     * When this worker took their seat. Whoever has held a seat longest keeps it (see
     * {@link SeatRoll}); a villager not seated yet sorts last.
     */
    private static long seatedSince(VillagerEntityMCA worker) {
        if (worker.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.NONE) {
            return Long.MAX_VALUE;
        }
        // Workers seated before this was recorded count as the most senior.
        return worker.getPersistentData().getLong(SEATED_SINCE);
    }

    /** Records a hire or a release, and drops every cached assignment since the staff changed. */
    public static void seatChanged(VillagerEntityMCA villager, boolean hired) {
        if (hired) villager.getPersistentData().putLong(SEATED_SINCE, villager.level().getGameTime());
        else {
            villager.getPersistentData().remove(SEATED_SINCE);
            if (villager.level() instanceof ServerLevel level) {
                SeatLedger.get(level.getServer()).dismissEverywhere(villager.getUUID());
            }
        }
        ASSIGNMENTS.clear();
    }

    /** Forget one unloaded villager without retaining its last assignment. */
    public static void forget(VillagerEntityMCA villager) {
        if (villager != null) ASSIGNMENTS.remove(villager);
    }

    /** Room/village topology changed; discard the short-lived derived assignment data now. */
    public static void invalidate(ServerLevel level) {
        if (level == null) return;
        net.minecraft.resources.ResourceLocation dimension = level.dimension().location();
        net.minecraft.server.MinecraftServer server = level.getServer();
        if (server != null) {
            synchronized (SITE_LISTS) {
                Map<SiteCacheKey, CachedSites> byServer = SITE_LISTS.get(server);
                if (byServer != null) byServer.keySet().removeIf(key -> key.dimension().equals(dimension));
            }
        }
        synchronized (ASSIGNMENTS) {
            ASSIGNMENTS.entrySet().removeIf(entry ->
                    entry.getValue().dimension().equals(dimension));
        }
    }

    /**
     * The buildings one entry speaks for, lowest and most north-westerly first. This ordering is
     * load-bearing: it decides which building each worker is assigned to, so changing it
     * reshuffles who works where in existing worlds.
     */
    private static List<Building> sortedBuildings(
            Village village, JobSiteProvider.Building provider,
            java.util.Map<Integer, String> effectiveTypes) {
        List<Building> matches = new ArrayList<>();
        for (Building building : McaBuildings.all(village)) {
            String type = effectiveTypes.getOrDefault(building.getId(), building.getType());
            // A floor may inherit the main room's presentation type while retaining its own
            // functional raw type. Employment belongs to either truth: a room recognised as a
            // Pizzeria still seats a Cook even when MCA presents the containing structure's type.
            if (provider.matches(type) || provider.matches(building.getType())) {
                matches.add(building);
            }
        }
        matches.sort(ProfessionSites::compareBuildings);
        return matches;
    }

    /**
     * Seats are derived from MCA's effective type, because floor rooms may inherit their
     * workplace classification from a main room while retaining a generic raw type. The raw
     * type is only the compatibility fallback for MCA versions without derived room types.
     */
    static int seatsForBuilding(JobSiteProvider.Building provider, @Nullable String rawType,
                                @Nullable String effectiveType) {
        if (provider.matches(effectiveType)) return provider.slotsFor(effectiveType);
        return provider.slotsFor(rawType);
    }

    private static int compareBuildings(Building a, Building b) {
        BlockPos ac = a.getCenter();
        BlockPos bc = b.getCenter();
        if (ac != null && bc != null) {
            if (ac.getY() != bc.getY()) return Integer.compare(ac.getY(), bc.getY());
            if (ac.getZ() != bc.getZ()) return Integer.compare(ac.getZ(), bc.getZ());
            if (ac.getX() != bc.getX()) return Integer.compare(ac.getX(), bc.getX());
        } else if (ac != null) {
            return -1;
        } else if (bc != null) {
            return 1;
        }
        return a.getType().compareTo(b.getType());
    }
}
