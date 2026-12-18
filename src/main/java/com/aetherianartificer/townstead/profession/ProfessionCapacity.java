package com.aetherianartificer.townstead.profession;

import com.aetherianartificer.townstead.compat.mca.McaBuildings;
import com.aetherianartificer.townstead.compat.mca.McaBuildingCompat;
import com.aetherianartificer.townstead.profession.def.JobSiteProvider;
import com.aetherianartificer.townstead.profession.def.ProfessionDef;
import com.aetherianartificer.townstead.profession.def.ProfessionDefs;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.server.world.data.Building;
import net.conczin.mca.server.world.data.Village;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.VillagerProfession;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Village workplace counting for data-defined careers. Buildings and explicitly grouped
 * job blocks supply Townstead-managed seats; ordinary one-block/one-worker professions
 * retain native POI ownership. Grouped workloads without building providers include indoor
 * stations too, so adding several regulators to a room does not hire one worker per block.
 */
public final class ProfessionCapacity {

    private ProfessionCapacity() {}

    public static int capacity(ServerLevel level, Village village, ProfessionDef def) {
        return ProfessionSites.total(level, village, def);
    }

    private static final long POSTS_CACHE_TICKS = 100L;
    private record PostsCacheKey(String dimension, int villageId, ResourceLocation defId) {}
    /** One Townstead-managed standalone seat and the provider that authored it. */
    public record StandaloneSite(BlockPos post, int providerIndex) {}

    private record PostsCacheEntry(List<StandaloneSite> sites, long expiresAt) {}
    private static final java.util.concurrent.ConcurrentHashMap<PostsCacheKey, PostsCacheEntry> POSTS_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Declared job-block POIs standing OUTSIDE every building, in deterministic order. Via
     * surfaces use the named profession's POI; direct surfaces participate when the definition
     * also has building seats, forming its fallback acquisition route.
     * Indoor ones are deliberately absent: a building's own entry already seats workers by tier,
     * so counting its furniture again would put two workers on one pot. Cached per village for a
     * few seconds; eligibility asks at 20Hz and the POI query is far too heavy for that.
     */
    public static List<StandaloneSite> standaloneSites(
            ServerLevel level, Village village, ProfessionDef def) {
        PostsCacheKey key = new PostsCacheKey(
                level.dimension().location().toString(), village.getId(), def.id());
        long now = level.getGameTime();
        PostsCacheEntry cached = POSTS_CACHE.get(key);
        if (cached != null && now < cached.expiresAt()) return cached.sites();
        List<StandaloneSite> sites = collectStandaloneSites(level, village, def);
        POSTS_CACHE.put(key, new PostsCacheEntry(List.copyOf(sites), now + POSTS_CACHE_TICKS));
        return sites;
    }

    private static final java.util.concurrent.ConcurrentHashMap<PostsCacheKey, PostsCacheEntry> BLOCKS_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Every job block of a career {@link BlockHiring} handles, indoors and out, in deterministic
     * order. Each one is a whole job.
     */
    static List<BlockPos> jobBlocks(ServerLevel level, Village village, ProfessionDef def) {
        return blockSites(level, village, def).stream().map(StandaloneSite::post).toList();
    }

    static List<StandaloneSite> blockSites(ServerLevel level, Village village, ProfessionDef def) {
        PostsCacheKey key = new PostsCacheKey(
                level.dimension().location().toString(), village.getId(), def.id());
        long now = level.getGameTime();
        PostsCacheEntry cached = BLOCKS_CACHE.get(key);
        if (cached != null && now < cached.expiresAt()) return cached.sites();
        List<StandaloneSite> sites = new ArrayList<>();
        VillagerProfession profession = ProfessionSites.professionFor(def);
        if (profession != null) {
            for (BlockPos pos : positions(level, village, profession)) {
                int provider = blockProvider(level, def, pos);
                if (provider >= 0 && hasTickets(level, pos)) sites.add(new StandaloneSite(pos, provider));
            }
        }
        BLOCKS_CACHE.put(key, new PostsCacheEntry(List.copyOf(sites), now + POSTS_CACHE_TICKS));
        return sites;
    }

    /**
     * The entry that names this block, or -1 when its own condition rules the block out. A block
     * another mod added to the same job counts under the first entry, as it does for vanilla.
     */
    private static int blockProvider(ServerLevel level, ProfessionDef def, BlockPos pos) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock());
        int first = -1;
        for (int i = 0; i < def.jobSites().size(); i++) {
            if (!BlockHiring.isPlain(def.jobSites().get(i))) continue;
            JobSiteProvider.JobBlock block = (JobSiteProvider.JobBlock) def.jobSites().get(i);
            if (block.blocks().contains(id)) return block.counts(level, pos) ? i : -1;
            if (first < 0) first = i;
        }
        return first;
    }

    /** Some feature blocks, such as hives, are points of interest nobody can claim. */
    private static boolean hasTickets(ServerLevel level, BlockPos pos) {
        return level.getPoiManager().getType(pos).map(type -> type.value().maxTickets() > 0).orElse(false);
    }

    private static List<BlockPos> positions(ServerLevel level, Village village, VillagerProfession surface) {
        return level.getPoiManager().findAll(
                surface.heldJobSite(),
                p -> village.isWithinBorder(p, Village.BORDER_MARGIN),
                new BlockPos(village.getCenter()),
                128, PoiManager.Occupancy.ANY)
                .map(BlockPos::immutable)
                .sorted(java.util.Comparator.<BlockPos>comparingInt(BlockPos::getY)
                        .thenComparingInt(BlockPos::getZ)
                        .thenComparingInt(BlockPos::getX))
                .toList();
    }

    /**
     * Residents holding this career, or a profession that resolves to it. Shared task types do
     * not count: most careers declare {@code craft}, so a mason is not a librarian.
     */
    public static int employed(ServerLevel level, Village village, ProfessionDef def) {
        // Seats are held on the roll, so a worker in an unloaded chunk still counts.
        if (ProfessionAutoAssign.managesDefinition(def)) {
            return ProfessionSites.staffCount(level, village, def);
        }
        int count = 0;
        for (VillagerEntityMCA resident : village.getResidents(level)) {
            ResourceLocation id = BuiltInRegistries.VILLAGER_PROFESSION
                    .getKey(resident.getVillagerData().getProfession());
            if (id != null && def.id().equals(ProfessionDefs.canonicalId(id))) count++;
        }
        return count;
    }

    public static Optional<Village> resolveVillage(VillagerEntityMCA villager) {
        Optional<Village> home = villager.getResidency().getHomeVillage();
        if (home.isPresent() && home.get().isWithinBorder(villager)) return home;
        Optional<Village> nearest = Village.findNearest(villager);
        if (nearest.isPresent() && nearest.get().isWithinBorder(villager)) return nearest;
        return Optional.empty();
    }

    /** The village's buildings whose type this def claims by prefix, in MCA iteration order. */
    public static List<Building> countedBuildings(Village village, ProfessionDef def) {
        List<JobSiteProvider.Building> providers = new ArrayList<>();
        for (JobSiteProvider provider : def.jobSites()) {
            if (provider instanceof JobSiteProvider.Building building) {
                providers.add(building);
            }
        }
        if (providers.isEmpty()) return List.of();
        List<Building> counted = new ArrayList<>();
        java.util.Map<Integer, String> effectiveTypes = McaBuildingCompat.effectiveTypes(village);
        for (Building building : McaBuildings.all(village)) {
            String type = effectiveTypes.get(building.getId());
            if (type != null && providers.stream().anyMatch(provider -> provider.matches(type))) {
                counted.add(building);
            }
        }
        return counted;
    }

    private static List<StandaloneSite> collectStandaloneSites(
            ServerLevel level, Village village, ProfessionDef def) {
        List<StandaloneSite> sites = new ArrayList<>();
        boolean hiresByBlock = BlockHiring.hires(def);
        boolean hasBuildingProvider = def.jobSites().stream()
                .anyMatch(JobSiteProvider.Building.class::isInstance);
        // Two surfaces sharing a POI type must not double count the same physical block.
        Set<BlockPos> seen = new HashSet<>();
        for (int providerIndex = 0; providerIndex < def.jobSites().size(); providerIndex++) {
            JobSiteProvider provider = def.jobSites().get(providerIndex);
            if (!(provider instanceof JobSiteProvider.JobBlock block)) continue;

            // A plain job-block-only profession remains vanilla/MCA-owned. A direct block in a
            // building hierarchy is different: it is the standalone fallback after the building
            // seats, including feature POIs such as beehives whose max ticket count is zero.
            if (block.via() == null && !hasBuildingProvider && !block.ownsSeats()) continue;
            // The other profession holds that block itself, one worker each.
            if (hiresByBlock && block.via() != null) continue;
            VillagerProfession surface = professionById(
                    block.via() == null ? def.id() : block.via());
            if (surface == null || surface == VillagerProfession.NONE) continue;

            List<BlockPos> positions = positions(level, village, surface).stream()
                    .filter(pos -> !hiresByBlock || !hasTickets(level, pos))
                    .filter(pos -> block.blocks().contains(BuiltInRegistries.BLOCK.getKey(
                            level.getBlockState(pos).getBlock())))
                    .filter(pos -> block.counts(level, pos))
                    .filter(pos -> (block.ownsSeats() && !hasBuildingProvider)
                            || !insideAnyBuilding(level, village, pos))
                    .filter(seen::add)
                    .toList();

            for (BlockPos post : groupedAnchors(positions, block.sitesPerWorker())) {
                sites.add(new StandaloneSite(post.immutable(), providerIndex));
            }
        }
        return sites;
    }

    /** First physical post in each authored sites-per-worker group becomes the seat anchor. */
    static List<BlockPos> groupedAnchors(List<BlockPos> positions, int sitesPerWorker) {
        if (positions == null || positions.isEmpty()) return List.of();
        int groupSize = Math.max(1, sitesPerWorker);
        List<BlockPos> anchors = new ArrayList<>((positions.size() + groupSize - 1) / groupSize);
        for (int i = 0; i < positions.size(); i += groupSize) anchors.add(positions.get(i));
        return List.copyOf(anchors);
    }

    /**
     * Whether this position stands inside one of the village's buildings — the one question that
     * separates a workplace from someone's kitchen furniture.
     */
    static boolean insideAnyBuilding(ServerLevel level, Village village, BlockPos pos) {
        return McaBuildingCompat.buildingAt(level, village, pos) != null;
    }

    private static VillagerProfession professionById(ResourceLocation id) {
        if (!BuiltInRegistries.VILLAGER_PROFESSION.containsKey(id)) return null;
        return BuiltInRegistries.VILLAGER_PROFESSION.get(id);
    }
}
