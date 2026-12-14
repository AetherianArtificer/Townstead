package com.aetherianartificer.townstead.client.catalog;

import com.aetherianartificer.townstead.Townstead;
import com.aetherianartificer.townstead.compat.BuildingIconResolver;
import com.aetherianartificer.townstead.compat.ModCompat;
import com.aetherianartificer.townstead.data.ModGate;
import com.aetherianartificer.townstead.data.TownsteadSchema;
import com.aetherianartificer.townstead.root.building.BuildingSpawnPolicies;
import com.aetherianartificer.townstead.root.building.BuildingSpawnPolicy;
import com.aetherianartificer.townstead.recognition.BuildingEnclosurePolicies;
import com.aetherianartificer.townstead.recognition.SiteRequirements;
import com.aetherianartificer.townstead.spirit.BuildingSpiritIndex;
import com.aetherianartificer.townstead.spirit.SpiritRegistry;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.conczin.mca.resources.BuildingTypes;
import net.conczin.mca.resources.data.BuildingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

public final class CatalogDataLoader extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(Townstead.MOD_ID + "/CatalogDataLoader");
    private static final Gson GSON = new Gson();
    private static final String DIRECTORY = "townstead/catalog";
    private static final ResourceLocation CLIENT_THEME =
            ResourceLocation.tryParse(Townstead.MOD_ID + ":" + DIRECTORY + "/theme.json");

    public record GroupDef(String id, String label, String matchPrefix, String layout, String tierPrefix,
                           int priority, List<String> supersedes) {
        public GroupDef {
            supersedes = supersedes == null ? List.of() : List.copyOf(supersedes);
        }
    }

    public record BuildingOverride(Optional<ResourceLocation> nodeItem, boolean hide) {
        public static final BuildingOverride EMPTY = new BuildingOverride(Optional.empty(), false);
    }

    public record Theme(Optional<ResourceLocation> backgroundTexture, int frameColor, int panelColor,
            int titleBarColor, int graphBackgroundColor, int detailsBackgroundColor, int borderColor, int gridColor,
            boolean showGrid, int nodeFillColor, int nodeHoverFillColor, int nodeSelectedFillColor,
            int nodeBorderColor, int nodeHoverBorderColor, int nodeSelectedBorderColor, int builtNodeFillColor,
            int builtNodeHoverFillColor, int builtNodeSelectedFillColor, int builtNodeBorderColor,
            int builtNodeHoverBorderColor, int builtNodeSelectedBorderColor) {
        public static final Theme DEFAULT = new Theme(Optional.empty(), 0xFFDEDEDE, 0xFF2B2F38,
                0xFF3A3F47, 0xFF1B1E24, 0xFF232A36, 0xFF8CA2BF, 0x182A2F38, true,
                0xFF2A3342, 0xFF34435A, 0xFF3A4D66, 0xFF6D7A8D, 0xFFB8C7DB, 0xFFD9E9FF,
                0xFF1F4029, 0xFF295236, 0xFF2F5C3A, 0xFF5F9466, 0xFFA8D9AE, 0xFFCDEBD0);
    }

    private static final List<GroupDef> GROUPS = new CopyOnWriteArrayList<>();
    private static final Map<String, com.aetherianartificer.townstead.temperature.ThermalStructures.Spec> THERMAL_SPECS = new HashMap<>();
    private static final Map<String, BuildingOverride> OVERRIDES = new LinkedHashMap<>();
    /** Building types that stay locked in a village until an order of this kind is based there. */
    private static final Map<String, ResourceLocation> ORDER_GATES = new java.util.concurrent.ConcurrentHashMap<>();

    /** Every building type locked behind an order, with the kind of order that unlocks it. */
    public static Map<String, ResourceLocation> orderGates() {
        return Map.copyOf(ORDER_GATES);
    }
    /**
     * Building definitions seen by Townstead's own data scan. MCA normally mirrors the same
     * definitions into {@link BuildingTypes#getBuildingTypes()}, but add-on and newly introduced
     * definitions can be absent from that client mirror for one reload. The catalog may safely
     * use these parsed definitions as a presentation fallback; recognition remains MCA-owned.
     */
    private static final java.util.concurrent.ConcurrentHashMap<String, BuildingType>
            SCANNED_BUILDING_TYPES = new java.util.concurrent.ConcurrentHashMap<>();
    /**
     * Per-buildingType cache of {@link #matchGroup} results. Cleared whenever
     * {@code GROUPS} is repopulated (data-pack reload). Negative results are
     * cached as {@link Optional#empty()}.
     */
    private static final java.util.concurrent.ConcurrentHashMap<String, Optional<GroupDef>> MATCH_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile Theme THEME = Theme.DEFAULT;
    private static volatile Theme DATA_THEME = Theme.DEFAULT;
    private static volatile ResourceManager CLIENT_THEME_RESOURCE_MANAGER = null;

    public CatalogDataLoader() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager resourceManager,
            ProfilerFiller profiler) {
        GROUPS.clear();
        MATCH_CACHE.clear();
        SUPERSEDED = null;
        synchronized (OVERRIDES) {
            OVERRIDES.clear();
        }
        SCANNED_BUILDING_TYPES.clear();
        THEME = Theme.DEFAULT;
        BuildingSpiritIndex.clear();
        ORDER_GATES.clear();
        BuildingIconResolver.beginBuildingTypeReload();

        for (Map.Entry<ResourceLocation, JsonElement> entry : entries.entrySet()) {
            ResourceLocation location = entry.getKey();
            String path = location.getPath();
            try {
                JsonObject json = GsonHelper.convertToJsonObject(entry.getValue(), "catalog entry");
                if (path.startsWith("groups/")) {
                    TownsteadSchema.validate(json, "townstead:catalog_group/v1");
                    String id = location.getNamespace() + ":" + path.substring("groups/".length());
                    loadGroup(id, json);
                } else if (path.startsWith("buildings/")) {
                    TownsteadSchema.validate(json, "townstead:catalog_building/v1");
                    String buildingType = path.substring("buildings/".length());
                    if (!ModCompat.isCompatAvailable(buildingType)) continue;
                    loadOverride(buildingType, json);
                } else if ("theme".equals(path) && Townstead.MOD_ID.equals(location.getNamespace())) {
                    TownsteadSchema.validate(json, "townstead:catalog_theme/v1");
                    loadTheme(json);
                }
            } catch (Exception ex) {
                LOGGER.warn("Rejected catalog entry '{}': {}", location, ex.getMessage());
            }
        }

        // Legacy sources first, then the canonical extended_buildings last so it wins on conflict.
        Map<String, BuildingSpawnPolicy> spawnPolicies = new HashMap<>();
        Map<String, List<ResourceLocation>> workersByType = new HashMap<>();
        Map<String, Set<ResourceLocation>> storageRolesByType = new HashMap<>();
        Map<String, Set<String>> recipeNamespacesByType = new HashMap<>();
        Map<String, Set<ResourceLocation>> servingProductsByType = new HashMap<>();
        Map<String, BuildingEnclosurePolicies.Mode> enclosurePolicies = new HashMap<>();
        Map<String, List<SiteRequirements.Requirement>> siteRequirements = new HashMap<>();
        Map<String, ResourceLocation> siteCores = new HashMap<>();
        Map<String, List<com.aetherianartificer.townstead.recognition.BuildingChecks.Check>> buildingChecks = new HashMap<>();
        Map<String, com.aetherianartificer.townstead.politics.seat.SeatBuildings.Spec> seatSpecs = new HashMap<>();
        Map<String, Set<String>> dialogueTopicsByType = new HashMap<>();
        Set<String> lodgingTypes = new java.util.HashSet<>();
        THERMAL_SPECS.clear();
        scanLegacyBuildingTypes(resourceManager, enclosurePolicies);
        scanSpiritCompanions(resourceManager);
        scanLegacyBuildingSpawn(resourceManager, spawnPolicies);
        scanExtendedBuildings(resourceManager, spawnPolicies, workersByType,
                storageRolesByType, recipeNamespacesByType, enclosurePolicies, siteRequirements, siteCores,
                dialogueTopicsByType, buildingChecks, seatSpecs, lodgingTypes);
        scanServingMenus(resourceManager, servingProductsByType);
        BuildingSpawnPolicies.replaceAll(spawnPolicies);
        com.aetherianartificer.townstead.work.site.BuildingWorkforceIndex.replaceAll(workersByType);
        com.aetherianartificer.townstead.storage.BuildingStorageRoles.replaceAll(storageRolesByType);
        com.aetherianartificer.townstead.work.order.BuildingRecipeScopes
                .replaceAll(recipeNamespacesByType);
        com.aetherianartificer.townstead.food.BuildingServingMenus.replaceAll(servingProductsByType);
        BuildingEnclosurePolicies.replaceAll(enclosurePolicies);
        SiteRequirements.replaceAll(siteRequirements, siteCores);
        com.aetherianartificer.townstead.storage.BuildingLodging.replaceAll(lodgingTypes);
        com.aetherianartificer.townstead.recognition.BuildingChecks.replaceAll(buildingChecks);
        com.aetherianartificer.townstead.politics.seat.SeatBuildings.replaceAll(seatSpecs);
        com.aetherianartificer.townstead.temperature.ThermalStructures.replaceAll(THERMAL_SPECS);
        com.aetherianartificer.townstead.work.feedback.BuildingDialogueTopics
                .replaceAll(dialogueTopicsByType);
        // The icon-to-type index and node-item overrides are now both complete.
        // Clear any negative result cached while parallel reload listeners ran.
        BuildingIconResolver.invalidate();
        // This reload listener also runs on dedicated servers; the GUI resolver links ClientLevel.
        // An unset dist (test harness, no FML boot) is not a dedicated server.
        //? if neoforge {
        if (net.neoforged.fml.loading.FMLEnvironment.dist == null || net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) RequirementNameResolver.invalidate();
        //?} else {
        /*if (net.minecraftforge.fml.loading.FMLEnvironment.dist == null || net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) RequirementNameResolver.invalidate();
        *///?}
        com.aetherianartificer.townstead.compat.mca.McaBuildingDiscovery.invalidateSignatures();
        com.aetherianartificer.townstead.recognition.EnclosureWatcher.invalidateShapes();
        DATA_THEME = THEME;
        CLIENT_THEME_RESOURCE_MANAGER = null;

        GROUPS.sort(Comparator.comparingInt(GroupDef::priority).reversed()
                .thenComparing(g -> -g.matchPrefix().length()));

        if (LOGGER.isInfoEnabled()) {
            StringBuilder groupList = new StringBuilder();
            for (GroupDef g : GROUPS) {
                if (groupList.length() > 0) groupList.append(", ");
                groupList.append(g.id()).append("[label='").append(g.label())
                        .append("',prefix='").append(g.matchPrefix())
                        .append("',layout=").append(g.layout()).append("]");
            }
            LOGGER.info("Catalog reload: groups={} ({}), building overrides={}, building-spirits={}",
                    GROUPS.size(), groupList, OVERRIDES.size(), BuildingSpiritIndex.size());
        }
    }

    private static void loadGroup(String id, JsonObject json) {
        String label = GsonHelper.getAsString(json, "label");
        String matchPrefix = GsonHelper.getAsString(json, "match_prefix", "");
        String layout = GsonHelper.getAsString(json, "layout", "grid");
        String tierPrefix = GsonHelper.getAsString(json, "tier_prefix", matchPrefix);
        int priority = GsonHelper.getAsInt(json, "priority", 0);
        List<String> supersedes = new java.util.ArrayList<>();
        if (json.has("supersedes") && json.get("supersedes").isJsonArray()) {
            for (JsonElement element : json.getAsJsonArray("supersedes")) {
                if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) continue;
                String buildingType = element.getAsString().trim();
                if (!buildingType.isEmpty() && !supersedes.contains(buildingType)) supersedes.add(buildingType);
            }
        }
        GROUPS.add(new GroupDef(id, label, matchPrefix, layout, tierPrefix, priority, supersedes));
    }

    private static void loadOverride(String buildingType, JsonObject json) {
        Optional<ResourceLocation> nodeItem = json.has("node_item")
                ? resolveNodeItem(json.get("node_item")) : Optional.empty();
        boolean hide = GsonHelper.getAsBoolean(json, "hide", false)
                || (json.has("node_item") && nodeItem.isEmpty());
        putOverride(buildingType, new BuildingOverride(nodeItem, hide), true);
        if (json.has("townsteadSpirit")) {
            Map<String, Integer> spirit = parseSpiritMap(json.getAsJsonObject("townsteadSpirit"), null);
            if (!spirit.isEmpty()) BuildingSpiritIndex.put(buildingType, spirit);
        }
    }

    /**
     * Resolves {@code node_item}: a single item id or a list of candidates, first one present
     * in the item registry wins (so per-mod icon variants degrade gracefully). Empty when
     * nothing resolves — callers treat a specified-but-unresolvable icon as {@code hide},
     * since a building whose signature item doesn't exist shouldn't be offered.
     */
    private static Optional<ResourceLocation> resolveNodeItem(JsonElement element) {
        List<JsonElement> candidates = element.isJsonArray()
                ? element.getAsJsonArray().asList() : List.of(element);
        for (JsonElement candidate : candidates) {
            ResourceLocation id = ResourceLocation.tryParse(GsonHelper.convertToString(candidate, "node_item"));
            if (id != null && BuiltInRegistries.ITEM.containsKey(id)) return Optional.of(id);
        }
        return Optional.empty();
    }

    private static void loadTheme(JsonObject json) {
        Theme base = THEME;
        Optional<ResourceLocation> backgroundTexture = base.backgroundTexture();
        if (json.has("background_texture")) {
            ResourceLocation parsed = ResourceLocation.tryParse(GsonHelper.getAsString(json, "background_texture"));
            if (parsed != null)
                backgroundTexture = Optional.of(parsed);
        }
        THEME = new Theme(backgroundTexture,
                color(json, "frame_color", base.frameColor()),
                color(json, "panel_color", base.panelColor()),
                color(json, "title_bar_color", base.titleBarColor()),
                color(json, "graph_background_color", base.graphBackgroundColor()),
                color(json, "details_background_color", base.detailsBackgroundColor()),
                color(json, "border_color", base.borderColor()),
                color(json, "grid_color", base.gridColor()),
                GsonHelper.getAsBoolean(json, "show_grid", base.showGrid()),
                color(json, "node_fill_color", base.nodeFillColor()),
                color(json, "node_hover_fill_color", base.nodeHoverFillColor()),
                color(json, "node_selected_fill_color", base.nodeSelectedFillColor()),
                color(json, "node_border_color", base.nodeBorderColor()),
                color(json, "node_hover_border_color", base.nodeHoverBorderColor()),
                color(json, "node_selected_border_color", base.nodeSelectedBorderColor()),
                color(json, "built_node_fill_color", base.builtNodeFillColor()),
                color(json, "built_node_hover_fill_color", base.builtNodeHoverFillColor()),
                color(json, "built_node_selected_fill_color", base.builtNodeSelectedFillColor()),
                color(json, "built_node_border_color", base.builtNodeBorderColor()),
                color(json, "built_node_hover_border_color", base.builtNodeHoverBorderColor()),
                color(json, "built_node_selected_border_color", base.builtNodeSelectedBorderColor()));
    }

    private static int color(JsonObject json, String key, int fallback) {
        if (!json.has(key))
            return fallback;
        String raw = GsonHelper.getAsString(json, key).trim();
        if (raw.startsWith("#"))
            raw = raw.substring(1);
        try {
            long parsed = Long.parseLong(raw, 16);
            if (raw.length() <= 6)
                parsed |= 0xFF000000L;
            return (int) parsed;
        } catch (NumberFormatException ex) {
            LOGGER.warn("Invalid catalog theme color '{}': '{}'", key, raw);
            return fallback;
        }
    }

    private static void putOverride(String buildingType, BuildingOverride incoming, boolean preferIncoming) {
        synchronized (OVERRIDES) {
            BuildingOverride existing = OVERRIDES.get(buildingType);
            if (existing == null) {
                OVERRIDES.put(buildingType, incoming);
                return;
            }
            Optional<ResourceLocation> mergedItem = preferIncoming
                    ? incoming.nodeItem().or(existing::nodeItem)
                    : existing.nodeItem().or(incoming::nodeItem);
            boolean mergedHide = preferIncoming ? incoming.hide() || existing.hide()
                    : existing.hide() || incoming.hide();
            OVERRIDES.put(buildingType, new BuildingOverride(mergedItem, mergedHide));
        }
    }

    private static void scanLegacyBuildingTypes(ResourceManager resourceManager,
            Map<String, BuildingEnclosurePolicies.Mode> enclosurePolicies) {
        Map<ResourceLocation, Resource> resources = resourceManager.listResources("building_types",
                id -> id.getPath().endsWith(".json"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation location = entry.getKey();
            String path = location.getPath();
            if (!path.startsWith("building_types/") || !path.endsWith(".json"))
                continue;
            String buildingType = path.substring("building_types/".length(), path.length() - ".json".length());
            try (InputStream in = entry.getValue().open();
                    InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json == null) continue;
                SCANNED_BUILDING_TYPES.put(buildingType, new BuildingType(buildingType, json));
                int iconU = GsonHelper.getAsInt(json, "iconU", 0);
                int iconV = GsonHelper.getAsInt(json, "iconV", 0);
                if (GsonHelper.getAsBoolean(json, "icon", false) || iconU != 0 || iconV != 0) {
                    // MCA 1.20 exposes these coordinates after applying its atlas scale factors.
                    BuildingIconResolver.registerBuildingTypeIcon(buildingType, iconU * 20, iconV * 60);
                }
                // Legacy inline townstead* fields (deprecated; extended_buildings is canonical and
                // overrides these). Kept so MCA building_types from older packs still feed our systems.
                if (json.has("townsteadNodeItem")) {
                    ResourceLocation parsed = ResourceLocation.tryParse(
                            GsonHelper.getAsString(json, "townsteadNodeItem"));
                    if (parsed != null) {
                        putOverride(buildingType, new BuildingOverride(Optional.of(parsed), false), false);
                    }
                }
                if (json.has("townsteadSpirit")) {
                    Map<String, Integer> spirit = parseSpiritMap(json.getAsJsonObject("townsteadSpirit"), location);
                    if (!spirit.isEmpty()) BuildingSpiritIndex.put(buildingType, spirit);
                }
                // Older packs marked fenced pens with this key. They are ordinary open-air
                // buildings now.
                if (json.has("townsteadEnclosure")) {
                    enclosurePolicies.put(buildingType, BuildingEnclosurePolicies.Mode.OPTIONAL);
                }
            } catch (Exception ex) {
                LOGGER.debug("Skipped legacy building_type scan for '{}': {}", location, ex.getMessage());
            }
        }
    }

    /**
     * Load spirit contributions for vanilla MCA building types via companion
     * JSONs under {@code data/<ns>/spirit/<building_type>.json}. The path is
     * namespace-rooted (not nested inside another "townstead/" prefix) so
     * companion files live at {@code data/townstead/spirit/...} in our jar
     * and any add-on mod can drop {@code data/<their-ns>/spirit/...} too.
     */
    private static void scanSpiritCompanions(ResourceManager resourceManager) {
        Map<ResourceLocation, Resource> resources = resourceManager.listResources("spirit",
                id -> id.getPath().endsWith(".json"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation location = entry.getKey();
            String path = location.getPath();
            if (!path.startsWith("spirit/") || !path.endsWith(".json")) continue;
            String buildingType = path.substring("spirit/".length(),
                    path.length() - ".json".length());
            if (!ModCompat.isCompatAvailable(buildingType)) continue;
            try (InputStream in = entry.getValue().open();
                    InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json == null || !json.has("townsteadSpirit")) continue;
                TownsteadSchema.validate(json, "townstead:building_spirit/v1");
                Map<String, Integer> spirit = parseSpiritMap(json.getAsJsonObject("townsteadSpirit"), location);
                if (!spirit.isEmpty()) BuildingSpiritIndex.put(buildingType, spirit);
            } catch (Exception ex) {
                LOGGER.debug("Skipped spirit companion scan for '{}': {}", location, ex.getMessage());
            }
        }
    }

    /**
     * Legacy {@code data/<ns>/building_spawn/<type>.json} reader (deprecated; superseded by the
     * {@code spawn} block of {@code extended_buildings}). Kept so older packs still feed spawn policy.
     */
    private static void scanLegacyBuildingSpawn(ResourceManager resourceManager,
            Map<String, BuildingSpawnPolicy> out) {
        Map<ResourceLocation, Resource> resources = resourceManager.listResources("building_spawn",
                id -> id.getPath().endsWith(".json"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            String path = entry.getKey().getPath();
            if (!path.startsWith("building_spawn/") || !path.endsWith(".json")) continue;
            String buildingType = path.substring("building_spawn/".length(), path.length() - ".json".length());
            if (!ModCompat.isCompatAvailable(buildingType)) continue;
            try (InputStream in = entry.getValue().open();
                    InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json != null) out.put(buildingType, BuildingSpawnPolicy.parse(json));
            } catch (Exception ex) {
                LOGGER.debug("Skipped legacy building_spawn scan for '{}': {}", entry.getKey(), ex.getMessage());
            }
        }
    }

    /**
     * Canonical {@code data/<ns>/extended_buildings/<building_type>.json}: all Townstead per-building
     * data in one file, keyed by MCA building-type id, so MCA's own {@code building_types} JSON stays
     * vanilla. Blocks: {@code catalog} (node_item/hide), {@code spirit}, {@code spawn}; the concise
     * {@code enclosure} string selects required/optional/none physical enclosure, and
     * {@code dialogue.topics} declares the village-life subjects this place makes available. {@code requires}
     * lists the {@link SiteRequirements} an open-air site must satisfy. The legacy object form of
     * {@code enclosure} (the old fenced-pen classifier) reads as {@code optional}.
     */
    private static void scanExtendedBuildings(ResourceManager resourceManager,
            Map<String, BuildingSpawnPolicy> spawnPolicies,
            Map<String, List<ResourceLocation>> workersByType,
            Map<String, Set<ResourceLocation>> storageRolesByType,
            Map<String, Set<String>> recipeNamespacesByType,
            Map<String, BuildingEnclosurePolicies.Mode> enclosurePolicies,
            Map<String, List<SiteRequirements.Requirement>> siteRequirements,
            Map<String, ResourceLocation> siteCores,
            Map<String, Set<String>> dialogueTopicsByType,
            Map<String, List<com.aetherianartificer.townstead.recognition.BuildingChecks.Check>> buildingChecks,
            Map<String, com.aetherianartificer.townstead.politics.seat.SeatBuildings.Spec> seatSpecs,
            Set<String> lodgingTypes) {
        Map<ResourceLocation, Resource> resources = resourceManager.listResources("extended_buildings",
                id -> id.getPath().endsWith(".json"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation location = entry.getKey();
            String path = location.getPath();
            if (!path.startsWith("extended_buildings/") || !path.endsWith(".json")) continue;
            String buildingType = path.substring("extended_buildings/".length(), path.length() - ".json".length());
            // compat/<mod>/ sidecars ship ungated in the jar (only the mca building_types are
            // served conditionally), so gate here or absent-mod buildings still register data —
            // worst case an enclosure spec with an empty blocks map that matches any pen.
            if (!ModCompat.isCompatAvailable(buildingType)) continue;
            try (InputStream in = entry.getValue().open();
                    InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json == null) continue;
                TownsteadSchema.validate(json, "townstead:extended_building/v1");
                if (json.has("mods") && !Boolean.TRUE.equals(ModGate.evaluate(json.get("mods")))) {
                    // The MCA building type can still exist with optional/empty block tags, but it
                    // must not leak into Townstead's catalog or workforce when its provider is absent.
                    putOverride(buildingType, new BuildingOverride(Optional.empty(), true), true);
                    continue;
                }

                if (json.has("catalog") && json.get("catalog").isJsonObject()) {
                    JsonObject cat = json.getAsJsonObject("catalog");
                    Optional<ResourceLocation> nodeItem = cat.has("node_item")
                            ? resolveNodeItem(cat.get("node_item")) : Optional.empty();
                    boolean hide = GsonHelper.getAsBoolean(cat, "hide", false)
                            || (cat.has("node_item") && nodeItem.isEmpty());
                    if (cat.has("requires_order")) {
                        ResourceLocation kind = ResourceLocation.tryParse(GsonHelper.getAsString(cat, "requires_order"));
                        if (kind != null) ORDER_GATES.put(buildingType, kind);
                    }
                    putOverride(buildingType, new BuildingOverride(nodeItem, hide), true);
                }
                if (json.has("spirit") && json.get("spirit").isJsonObject()) {
                    Map<String, Integer> spirit = parseSpiritMap(json.getAsJsonObject("spirit"), location);
                    if (!spirit.isEmpty()) BuildingSpiritIndex.put(buildingType, spirit);
                }
                if (json.has("spawn") && json.get("spawn").isJsonObject()) {
                    spawnPolicies.put(buildingType, BuildingSpawnPolicy.parse(json.getAsJsonObject("spawn")));
                }
                if (json.has("workers") && json.get("workers").isJsonArray()) {
                    List<ResourceLocation> workers = new java.util.ArrayList<>();
                    for (JsonElement element : json.getAsJsonArray("workers")) {
                        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) continue;
                        ResourceLocation profession = ResourceLocation.tryParse(element.getAsString());
                        if (profession != null && !workers.contains(profession)) workers.add(profession);
                    }
                    workersByType.put(buildingType, List.copyOf(workers));
                }
                if (json.has("storage_roles")) {
                    storageRolesByType.put(buildingType, readStringSet(
                            json, "storage_roles", "resource ids", CatalogDataLoader::parseStorageRole));
                }
                if (json.has("orders")) {
                    JsonObject orders = requireObject(json, "orders");
                    if (orders.has("recipe_namespaces")) {
                        recipeNamespacesByType.put(buildingType, readStringSet(
                                orders, "recipe_namespaces", "orders.recipe_namespaces", "strings",
                                CatalogDataLoader::parseRecipeNamespace));
                    }
                }
                if (json.has("dialogue")) {
                    JsonObject dialogue = requireObject(json, "dialogue");
                    if (dialogue.has("topics")) {
                        Set<String> topics = readStringSet(
                                dialogue, "topics", "dialogue.topics", "non-empty strings",
                                CatalogDataLoader::requireNonBlankTopic);
                        if (!topics.isEmpty()) dialogueTopicsByType.put(buildingType, topics);
                    }
                }
                if (json.has("thermal") && json.get("thermal").isJsonObject()) {
                    var spec = com.aetherianartificer.townstead.temperature.ThermalStructures.parse(
                            buildingType, json.getAsJsonObject("thermal"));
                    if (spec == null) throw new IllegalArgumentException("'thermal.kind' must be warming or cooling");
                    THERMAL_SPECS.put(buildingType, spec);
                }
                if (json.has("enclosure")) {
                    JsonElement enclosure = json.get("enclosure");
                    if (enclosure.isJsonPrimitive() && enclosure.getAsJsonPrimitive().isString()) {
                        BuildingEnclosurePolicies.Mode mode = BuildingEnclosurePolicies.Mode.parse(
                                enclosure.getAsString());
                        if (mode != BuildingEnclosurePolicies.Mode.REQUIRED) {
                            enclosurePolicies.put(buildingType, mode);
                        }
                    } else if (enclosure.isJsonObject()) {
                        // The old fenced-pen classifier. Pens are ordinary open-air buildings now.
                        enclosurePolicies.put(buildingType, BuildingEnclosurePolicies.Mode.OPTIONAL);
                    } else {
                        throw new IllegalArgumentException("'enclosure' must be a policy string or an object");
                    }
                }
                if (json.has("core")) {
                    siteCores.put(buildingType, SiteRequirements.parseCore(GsonHelper.getAsString(json, "core")));
                }
                if (json.has("requires")) {
                    JsonArray requires = GsonHelper.getAsJsonArray(json, "requires");
                    siteRequirements.put(buildingType, SiteRequirements.parse(requires));
                    buildingChecks.put(buildingType,
                            com.aetherianartificer.townstead.recognition.BuildingChecks.parse(requires));
                }
                if (GsonHelper.getAsBoolean(json, "lodging", false)) lodgingTypes.add(buildingType);
                if (json.has("seat")) {
                    seatSpecs.put(buildingType, com.aetherianartificer.townstead.politics.seat.SeatBuildings
                            .parse(GsonHelper.getAsJsonObject(json, "seat")));
                }
            } catch (Exception ex) {
                LOGGER.warn("Rejected extended_buildings entry '{}': {}", location, ex.getMessage());
            }
        }
    }

    /**
     * Additive serving menus live outside building definitions so independent datapacks can
     * contribute foods to the same venue without replacing its workforce or catalog sidecar.
     */
    private static void scanServingMenus(ResourceManager resourceManager,
            Map<String, Set<ResourceLocation>> productsByBuilding) {
        Map<ResourceLocation, Resource> resources = resourceManager.listResources("serving_menu",
                id -> id.getPath().endsWith(".json"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation location = entry.getKey();
            try (InputStream in = entry.getValue().open();
                    InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json == null) continue;
                TownsteadSchema.validate(json, "townstead:serving_menu/v1");
                if (json.has("mods") && !Boolean.TRUE.equals(ModGate.evaluate(json.get("mods")))) {
                    continue;
                }
                Set<String> buildings = readStringSet(json, "buildings", "non-empty strings",
                        CatalogDataLoader::requireNonBlankBuildingType);
                Set<ResourceLocation> products = readStringSet(json, "products", "resource ids",
                        CatalogDataLoader::parseServingProduct);
                mergeServingMenu(productsByBuilding, buildings, products);
            } catch (Exception ex) {
                LOGGER.warn("Rejected serving_menu entry '{}': {}", location, ex.getMessage());
            }
        }
    }

    static void mergeServingMenu(Map<String, Set<ResourceLocation>> productsByBuilding,
            Set<String> buildings, Set<ResourceLocation> products) {
        for (String building : buildings) {
            productsByBuilding.computeIfAbsent(building, ignored -> new LinkedHashSet<>())
                    .addAll(products);
        }
    }

    private static JsonObject requireObject(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        if (!value.isJsonObject()) {
            throw new IllegalArgumentException("'" + key + "' must be an object");
        }
        return value.getAsJsonObject();
    }

    private static ResourceLocation parseStorageRole(String value) {
        ResourceLocation role = ResourceLocation.tryParse(value);
        if (role == null) {
            throw new IllegalArgumentException("Invalid storage role '" + value + "'");
        }
        return role;
    }

    private static ResourceLocation parseServingProduct(String value) {
        ResourceLocation product = ResourceLocation.tryParse(value);
        if (product == null) {
            throw new IllegalArgumentException("Invalid serving product '" + value + "'");
        }
        return product;
    }

    private static String requireNonBlankBuildingType(String value) {
        String buildingType = value.trim();
        if (buildingType.isEmpty()) {
            throw new IllegalArgumentException("'buildings' entries must be non-empty strings");
        }
        return buildingType;
    }

    private static String parseRecipeNamespace(String value) {
        String namespace = value.trim();
        if (!namespace.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid recipe namespace '" + namespace + "'");
        }
        return namespace;
    }

    private static String requireNonBlankTopic(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("'dialogue.topics' entries must be non-empty strings");
        }
        return value;
    }

    private static <T> Set<T> readStringSet(JsonObject parent, String key, String entryType,
            Function<String, T> parser) {
        return readStringSet(parent, key, key, entryType, parser);
    }

    private static <T> Set<T> readStringSet(JsonObject parent, String key, String path, String entryType,
            Function<String, T> parser) {
        JsonElement value = parent.get(key);
        if (!value.isJsonArray()) {
            throw new IllegalArgumentException("'" + path + "' must be an array");
        }

        Set<T> result = new LinkedHashSet<>();
        for (JsonElement element : value.getAsJsonArray()) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("'" + path + "' entries must be " + entryType);
            }
            result.add(parser.apply(element.getAsString()));
        }
        return Set.copyOf(result);
    }

    /**
     * Parse a {@code townsteadSpirit} JSON object into an immutable int-valued
     * map. Unknown spirit ids warn-log and are dropped. Non-positive values
     * are dropped silently (a "0" entry is a no-op).
     */
    private static Map<String, Integer> parseSpiritMap(JsonObject obj, ResourceLocation source) {
        if (obj == null || obj.size() == 0) return Map.of();
        Map<String, Integer> out = new HashMap<>();
        for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
            String spiritId = e.getKey();
            if (!SpiritRegistry.contains(spiritId)) {
                LOGGER.warn("Unknown spirit id '{}' in {}; ignored", spiritId, source);
                continue;
            }
            try {
                int pts = e.getValue().getAsInt();
                if (pts > 0) out.put(spiritId, pts);
            } catch (Exception ex) {
                LOGGER.warn("Invalid spirit value for '{}' in {}: {}", spiritId, source, ex.getMessage());
            }
        }
        return out;
    }

    public static List<GroupDef> groups() {
        return GROUPS;
    }

    public static BuildingOverride overrideFor(String buildingType) {
        synchronized (OVERRIDES) {
            return OVERRIDES.getOrDefault(buildingType, BuildingOverride.EMPTY);
        }
    }

    /** Copy of the override map, for the catalog sync packet. */
    public static Map<String, BuildingOverride> overridesSnapshot() {
        synchronized (OVERRIDES) {
            return new LinkedHashMap<>(OVERRIDES);
        }
    }

    /** Data-scanned building definitions missing from MCA's current client mirror. */
    public static Map<String, BuildingType> scannedBuildingTypes() {
        return Map.copyOf(SCANNED_BUILDING_TYPES);
    }

    /** The datapack-provided theme, before any client resource-pack theme is merged in. */
    public static Theme dataTheme() {
        return DATA_THEME;
    }

    /**
     * Client-side entry point for {@link CatalogSyncS2CPayload}: replace everything the
     * server's datapack reload produced. On a dedicated server the client never runs
     * {@link #apply}, so groups, overrides, theme, and spirits stay empty without this.
     */
    private static volatile Set<String> hangoutBuildings = Set.of();
    private static int syncRevision;
    public static boolean isHangout(String building) { return hangoutBuildings.contains(building); }
    public static int syncRevision() { return syncRevision; }

    public static void applySynced(CatalogSyncS2CPayload payload) {
        hangoutBuildings = Set.copyOf(payload.hangoutBuildings());
        syncRevision++;
        GROUPS.clear();
        GROUPS.addAll(payload.groups());
        MATCH_CACHE.clear();
        SUPERSEDED = null;
        synchronized (OVERRIDES) {
            OVERRIDES.clear();
            OVERRIDES.putAll(payload.overrides());
        }
        DATA_THEME = payload.theme();
        THEME = payload.theme();
        CLIENT_THEME_RESOURCE_MANAGER = null;
        BuildingSpiritIndex.replaceAll(payload.spirits());
        DecorationCatalogClientStore.replaceAll(payload.decorations());
        com.aetherianartificer.townstead.recognition.BuildingChecks.replaceAll(payload.checks());
        com.aetherianartificer.townstead.politics.seat.SeatBuildings.replaceAll(payload.seats());
        BuildingEnclosurePolicies.replaceAll(payload.enclosure());
        BuildingIconResolver.invalidate();
        // This reload listener also runs on dedicated servers; the GUI resolver links ClientLevel.
        // An unset dist (test harness, no FML boot) is not a dedicated server.
        //? if neoforge {
        if (net.neoforged.fml.loading.FMLEnvironment.dist == null || net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) RequirementNameResolver.invalidate();
        //?} else {
        /*if (net.minecraftforge.fml.loading.FMLEnvironment.dist == null || net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) RequirementNameResolver.invalidate();
        *///?}
        com.aetherianartificer.townstead.compat.mca.McaBuildingDiscovery.invalidateSignatures();
        com.aetherianartificer.townstead.recognition.EnclosureWatcher.invalidateShapes();
    }

    public static Theme theme() {
        return THEME;
    }

    public static void refreshClientTheme(ResourceManager resourceManager) {
        if (resourceManager == null || resourceManager == CLIENT_THEME_RESOURCE_MANAGER)
            return;
        CLIENT_THEME_RESOURCE_MANAGER = resourceManager;
        THEME = DATA_THEME;
        Optional<Resource> resource = resourceManager.getResource(CLIENT_THEME);
        if (resource.isEmpty())
            return;
        try (InputStream in = resource.get().open();
                InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            if (json != null)
                loadTheme(json);
        } catch (Exception ex) {
            LOGGER.warn("Rejected client catalog theme '{}': {}", CLIENT_THEME, ex.getMessage());
        }
    }

    public static Optional<GroupDef> matchGroup(String buildingType) {
        if (buildingType == null) return Optional.empty();
        Optional<GroupDef> cached = MATCH_CACHE.get(buildingType);
        if (cached != null) return cached;
        Optional<GroupDef> resolved = Optional.empty();
        for (GroupDef g : GROUPS) {
            if (!g.matchPrefix().isEmpty() && buildingType.startsWith(g.matchPrefix())) {
                resolved = Optional.of(g);
                break;
            }
        }
        MATCH_CACHE.put(buildingType, resolved);
        return resolved;
    }

    /**
     * Fallback building types hidden by groups that actually have at least one available member.
     * Recognition and saved village buildings are deliberately unaffected; this is presentation
     * substitution, not destructive migration.
     */
    public static Set<String> activeSupersededBuildingTypes(Collection<String> availableBuildingTypes) {
        return activeSupersededBuildingTypes(availableBuildingTypes, GROUPS);
    }

    /** True when an installed provider currently replaces this fallback building type. */
    public static boolean isActiveSupersededBuildingType(String buildingType) {
        return buildingType != null && activeSuperseded().contains(buildingType);
    }

    private record SupersededMemo(Map<String, BuildingType> types, int stamp, Set<String> superseded) {}

    /** Asked for every type of every building on each reconcile, so kept until the catalog or MCA's types change. */
    private static volatile SupersededMemo SUPERSEDED;

    private static Set<String> activeSuperseded() {
        Map<String, BuildingType> types = BuildingTypes.getInstance().getBuildingTypes();
        int stamp = types.size();
        for (BuildingType type : types.values()) stamp = 31 * stamp + System.identityHashCode(type);
        SupersededMemo memo = SUPERSEDED;
        if (memo != null && memo.types() == types && memo.stamp() == stamp) return memo.superseded();
        Set<String> superseded = Set.copyOf(activeSupersededBuildingTypes(availableBuildingTypeNames()));
        SUPERSEDED = new SupersededMemo(types, stamp, superseded);
        return superseded;
    }

    /**
     * Removes building types superseded by an installed provider while preserving MCA's
     * original candidate order. This is shared by MCA surfaces outside Townstead's catalog,
     * such as the building-polymorph chooser.
     */
    public static List<String> withoutActiveSupersededBuildingTypes(Collection<String> candidates) {
        if (candidates == null || candidates.isEmpty()) return List.of();
        List<String> available = availableBuildingTypeNames();
        return withoutActiveSupersededBuildingTypes(candidates, available, GROUPS);
    }

    /**
     * Authoritative recognition filter. Unlike the polymorph-screen helper, this deliberately
     * permits an empty result: if only a superseded fallback matches the room, MCA must reject
     * the room instead of silently creating the obsolete building type.
     */
    public static List<String> withoutActiveSupersededBuildingTypesForRecognition(
            Collection<String> candidates) {
        if (candidates == null || candidates.isEmpty()) return List.of();
        return withoutActiveSupersededBuildingTypesStrict(candidates, availableBuildingTypeNames(), GROUPS);
    }

    private static List<String> availableBuildingTypeNames() {
        return BuildingTypes.getInstance().getBuildingTypes().values().stream()
                .filter(BuildingType::visible)
                .filter(type -> ModCompat.isCompatAvailable(type.name()))
                .filter(type -> !overrideFor(type.name()).hide())
                .map(BuildingType::name)
                .toList();
    }

    static List<String> withoutActiveSupersededBuildingTypes(
            Collection<String> candidates,
            Collection<String> availableBuildingTypes,
            Collection<GroupDef> groups) {
        if (candidates == null || candidates.isEmpty()) return List.of();
        Set<String> superseded = activeSupersededBuildingTypes(availableBuildingTypes, groups);
        if (superseded.isEmpty()) return List.copyOf(candidates);
        List<String> filtered = candidates.stream()
                .filter(type -> !superseded.contains(type))
                .toList();
        // Never turn MCA's chooser into an unusable empty screen if a malformed data pack
        // declares every matching type superseded.
        return filtered.isEmpty() ? List.copyOf(candidates) : filtered;
    }

    static List<String> withoutActiveSupersededBuildingTypesStrict(
            Collection<String> candidates,
            Collection<String> availableBuildingTypes,
            Collection<GroupDef> groups) {
        if (candidates == null || candidates.isEmpty()) return List.of();
        Set<String> superseded = activeSupersededBuildingTypes(availableBuildingTypes, groups);
        if (superseded.isEmpty()) return List.copyOf(candidates);
        return candidates.stream()
                .filter(type -> !superseded.contains(type))
                .toList();
    }

    static Set<String> activeSupersededBuildingTypes(
            Collection<String> availableBuildingTypes,
            Collection<GroupDef> groups) {
        if (availableBuildingTypes == null || availableBuildingTypes.isEmpty()
                || groups == null || groups.isEmpty()) return Set.of();
        Set<String> superseded = new HashSet<>();
        for (GroupDef group : groups) {
            if (group.supersedes().isEmpty() || group.matchPrefix().isEmpty()) continue;
            boolean active = false;
            for (String buildingType : availableBuildingTypes) {
                if (buildingType != null && buildingType.startsWith(group.matchPrefix())) {
                    active = true;
                    break;
                }
            }
            if (active) superseded.addAll(group.supersedes());
        }
        return superseded.isEmpty() ? Set.of() : Set.copyOf(superseded);
    }
}
