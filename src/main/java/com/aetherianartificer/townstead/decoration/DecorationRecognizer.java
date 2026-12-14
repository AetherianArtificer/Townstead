package com.aetherianartificer.townstead.decoration;

import com.aetherianartificer.townstead.recognition.WorldSnapshot;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Recognises sets as blocks land and forgets them as blocks go. Placement: every definition the
 * block could belong to is tried around every anchor within reach. Removal: every recognised set
 * the block belonged to is re-checked with that block treated as air. A completed set sparkles,
 * chimes, and names itself on the builder's action bar, the way a builder game confirms a room.
 */
public final class DecorationRecognizer {
    private DecorationRecognizer() {}

    private static final int IMPORT_Y_MARGIN = 8;

    /** Import naturally generated decorations when the player refreshes a village. */
    public static int reconcileVillage(ServerLevel level, net.conczin.mca.server.world.data.Village village) {
        Import job = prepareImport(level, village, false);
        if (job == null) return 0;
        job.compute();
        return job.apply(level);
    }

    /**
     * Gathers what an import reads, on the server thread. With {@code copy}, the import holds its own
     * copy of the world and of the recorded decorations, so {@link Import#compute} may run on any thread.
     */
    public static @Nullable Import prepareImport(ServerLevel level, net.conczin.mca.server.world.data.Village village,
                                                 boolean copy) {
        if (level == null || village == null || Decorations.isEmpty()) return null;
        BlockPos center = new BlockPos(village.getCenter().getX(), village.getCenter().getY(),
                village.getCenter().getZ());
        var box = village.getBox();
        int villageReach = Math.max(Math.max(center.getX() - box.minX(), box.maxX() - center.getX()),
                Math.max(center.getZ() - box.minZ(), box.maxZ() - center.getZ()));
        int radius = Math.min(160, Math.max(48, villageReach + 24));
        List<DecorationDefinition> definitions = new ArrayList<>();
        Decorations.all().forEach(definitions::add);
        DecorationSavedData data = DecorationSavedData.get(level);
        List<DecorationInstance> before = data.within(center, radius * 2);
        WorldSnapshot world = copy
                ? WorldSnapshot.copy(level, center, radius + Decorations.maxRadius())
                : WorldSnapshot.live(level);
        return new Import(definitions, world, copy ? DecorationSavedData.detached(before) : data, before, center,
                radius, box.minY() - IMPORT_Y_MARGIN, box.maxY() + IMPORT_Y_MARGIN);
    }

    /** One village's decoration import; see {@link #prepareImport}. */
    public static final class Import {
        private final List<DecorationDefinition> definitions;
        private final WorldSnapshot world;
        private final DecorationSavedData data;
        private final Map<Long, DecorationInstance> before = new HashMap<>();
        private final BlockPos center;
        private final int radius;
        private final int minY;
        private final int maxY;
        private final it.unimi.dsi.fastutil.longs.LongOpenHashSet touched = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();

        private Import(List<DecorationDefinition> definitions, WorldSnapshot world, DecorationSavedData data,
                       List<DecorationInstance> before, BlockPos center, int radius, int minY, int maxY) {
            this.definitions = definitions;
            this.world = world;
            this.data = data;
            for (DecorationInstance instance : before) this.before.put(instance.anchor().asLong(), instance);
            this.center = center;
            this.radius = radius;
            this.minY = minY;
            this.maxY = maxY;
        }

        public void compute() {
            int minX = center.getX() - radius, maxX = center.getX() + radius;
            int minZ = center.getZ() - radius, maxZ = center.getZ() + radius;
            ImportIndex index = new ImportIndex(definitions);
            it.unimi.dsi.fastutil.longs.LongArrayList anchors = new it.unimi.dsi.fastutil.longs.LongArrayList();
            List<BlockState> anchorStates = new ArrayList<>();
            List<List<DecorationDefinition>> anchorDefinitions = new ArrayList<>();
            // Members are counted out to the largest radius past the swept box, so an anchor at its edge
            // sees everything evaluate() would.
            int margin = Decorations.maxRadius();
            for (int chunkX = (minX - margin) >> 4; chunkX <= (maxX + margin) >> 4; chunkX++) {
                for (int chunkZ = (minZ - margin) >> 4; chunkZ <= (maxZ + margin) >> 4; chunkZ++) {
                    var sections = world.sections(chunkX, chunkZ);
                    if (sections == null) continue;
                    for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                        var section = sections[sectionIndex];
                        if (section == null) continue;
                        int baseY = world.sectionBaseY(sectionIndex);
                        if (baseY + 15 < minY - margin || baseY > maxY + margin) continue;
                        for (int x = Math.max(minX - margin, chunkX << 4); x <= Math.min(maxX + margin, (chunkX << 4) + 15); x++) {
                            for (int z = Math.max(minZ - margin, chunkZ << 4); z <= Math.min(maxZ + margin, (chunkZ << 4) + 15); z++) {
                                for (int y = Math.max(0, minY - margin - baseY); y <= Math.min(15, maxY + margin - baseY); y++) {
                                    BlockState state = section.get(x & 15, y, z & 15);
                                    if (state.isAir()) continue;
                                    ImportIndex.StateInfo info = index.info(state);
                                    int worldY = baseY + y;
                                    index.count(info, state, x, worldY, z);
                                    if (info.anchorFor().isEmpty() || x < minX || x > maxX || z < minZ || z > maxZ
                                            || worldY < minY || worldY > maxY) continue;
                                    anchors.add(BlockPos.asLong(x, worldY, z));
                                    anchorStates.add(state);
                                    anchorDefinitions.add(info.anchorFor());
                                }
                            }
                        }
                    }
                }
            }

            for (DecorationInstance instance : data.within(center, radius * 2)) index.anchored.add(instance.anchor().asLong());
            Set<Long> live = new HashSet<>();
            Map<ResourceLocation, LongOpenHashSet> oversized = new HashMap<>();
            for (int i = 0; i < anchors.size(); i++) {
                BlockPos anchor = BlockPos.of(anchors.getLong(i));
                BlockState state = anchorStates.get(i);
                for (DecorationDefinition definition : anchorDefinitions.get(i)) {
                    // Most anchors (every block of a lake, for a well) cannot have the members nearby.
                    DecorationInstance instance = index.evaluate(data, definition, state, anchor);
                    if (instance == null || !anchorGroupFits(world, definition, anchor, null,
                            oversized.computeIfAbsent(definition.id(), ignored -> new LongOpenHashSet()))) continue;
                    if (duplicatesNearby(data, definition, instance)) continue;
                    live.add(anchor.asLong());
                    DecorationInstance old = data.at(anchor);
                    if (old == null || !old.equals(instance)) {
                        data.put(instance);
                        touched.add(anchor.asLong());
                        index.anchored.add(anchor.asLong());
                    }
                }
            }
            for (DecorationInstance instance : data.within(center, radius * 2)) {
                BlockPos anchor = instance.anchor();
                if (anchor.getX() < minX || anchor.getX() > maxX || anchor.getZ() < minZ || anchor.getZ() > maxZ) continue;
                if (world.isLoaded(anchor) && !live.contains(anchor.asLong())) {
                    data.remove(anchor);
                    touched.add(anchor.asLong());
                }
            }
        }

        /**
         * Brings the recorded decorations to what {@link #compute} found and returns how many are new.
         * An anchor whose record changed while the import ran keeps the newer record. Server thread.
         */
        public int apply(ServerLevel level) {
            DecorationSavedData target = DecorationSavedData.get(level);
            int added = 0;
            var it = touched.iterator();
            while (it.hasNext()) {
                BlockPos anchor = BlockPos.of(it.nextLong());
                DecorationInstance was = before.get(anchor.asLong());
                DecorationInstance found = data.at(anchor);
                if (target != data && !java.util.Objects.equals(target.at(anchor), was)) continue;
                if (found == null) {
                    if (target != data) target.remove(anchor);
                } else {
                    if (target != data) target.put(found);
                    if (was == null) added++;
                }
            }
            return added;
        }
    }

    /**
     * The swept blocks that can fill any requirement, kept per 4-block cell with a count per
     * requirement. An anchor is only evaluated when every requirement of one of its variants could
     * be met nearby, and then only over those blocks, in evaluate()'s own order, so it finds the
     * same set evaluate() would.
     */
    private static final class ImportIndex {
        record StateInfo(int[] requirements, List<DecorationDefinition> anchorFor) {}

        private final Map<String, Integer> ids = new HashMap<>();
        private final java.util.IdentityHashMap<BlockState, StateInfo> states = new java.util.IdentityHashMap<>();
        /** The blocks of one x, y line, in rising z: the sweep's own order. */
        private static final class Row {
            final it.unimi.dsi.fastutil.ints.IntArrayList z = new it.unimi.dsi.fastutil.ints.IntArrayList();
            final List<BlockState> states = new ArrayList<>();
        }

        private final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<int[]> cells = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
        private final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<Row> rows = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
        private final List<DecorationDefinition.Requirement> requirements = new ArrayList<>();
        /** Every recorded anchor the pass can reach, so most blocks skip the saved-data lookup. */
        final it.unimi.dsi.fastutil.longs.LongOpenHashSet anchored = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
        private final java.util.IdentityHashMap<DecorationDefinition.Variant, int[]> variantIds = new java.util.IdentityHashMap<>();
        private final java.util.IdentityHashMap<DecorationDefinition.Variant,
                it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap>> fits = new java.util.IdentityHashMap<>();


        private final List<DecorationDefinition> definitions;

        ImportIndex(List<DecorationDefinition> definitions) {
            this.definitions = definitions;
            for (DecorationDefinition definition : definitions) {
                for (DecorationDefinition.Variant variant : definition.variants()) {
                    for (DecorationDefinition.Requirement requirement : variant.requires()) {
                        if (ids.putIfAbsent(requirement.raw(), requirements.size()) == null) requirements.add(requirement);
                    }
                }
            }
        }

        StateInfo info(BlockState state) {
            StateInfo info = states.get(state);
            if (info != null) return info;
            int[] matching = new int[requirements.size()];
            int n = 0;
            for (int i = 0; i < requirements.size(); i++) if (requirements.get(i).matches(state)) matching[n++] = i;
            List<DecorationDefinition> anchorFor = new ArrayList<>();
            for (DecorationDefinition definition : definitions) if (definition.isAnchor(state)) anchorFor.add(definition);
            info = new StateInfo(java.util.Arrays.copyOf(matching, n), List.copyOf(anchorFor));
            states.put(state, info);
            return info;
        }

        void count(StateInfo info, BlockState state, int x, int y, int z) {
            if (info.requirements().length == 0) return;
            int[] cell = cells.computeIfAbsent(cellKey(x >> 2, y >> 2, z >> 2), ignored -> new int[requirements.size()]);
            for (int id : info.requirements()) cell[id]++;
            Row row = rows.computeIfAbsent(rowKey(x, y), ignored -> new Row());
            row.z.add(z);
            row.states.add(state);
        }

        /** evaluate(level, definition, anchor, null) over the swept blocks, in its own y, x, z order. */
        @Nullable DecorationInstance evaluate(DecorationSavedData recognized, DecorationDefinition definition,
                                              BlockState anchorState, BlockPos anchor) {
            for (DecorationDefinition.Variant variant : definition.variants()) {
                // A variant whose members cannot all be near finds nothing; skipping it changes no result.
                if (!variant.isAnchor(anchorState) || !mayFit(variant, definition.radius(), anchor)) continue;
                DecorationInstance instance = evaluateVariant(recognized, definition, variant, anchorState, anchor);
                if (instance != null) return instance;
            }
            return null;
        }

        private @Nullable DecorationInstance evaluateVariant(DecorationSavedData recognized,
                                                             DecorationDefinition definition,
                                                             DecorationDefinition.Variant variant,
                                                             BlockState anchorState, BlockPos anchor) {
            if (!variant.isAnchor(anchorState)) return null;
            int r = definition.radius();
            int count = variant.requires().size();
            int[] found = new int[count];
            List<List<BlockPos>> matched = new ArrayList<>(count);
            for (int i = 0; i < count; i++) matched.add(new ArrayList<>());
            if (allFound(found, variant)) return instance(definition, anchor, matched);
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            int minZ = anchor.getZ() - r, maxZ = anchor.getZ() + r;
            for (int y = anchor.getY() - r; y <= anchor.getY() + r; y++) {
                for (int x = anchor.getX() - r; x <= anchor.getX() + r; x++) {
                    Row row = rows.get(rowKey(x, y));
                    if (row == null) continue;
                    int start = java.util.Arrays.binarySearch(row.z.elements(), 0, row.z.size(), minZ);
                    if (start < 0) start = -start - 1;
                    for (int j = start; j < row.z.size(); j++) {
                        int z = row.z.getInt(j);
                        if (z > maxZ) break;
                        if (x == anchor.getX() && y == anchor.getY() && z == anchor.getZ()) continue;
                        BlockState state = row.states.get(j);
                        int fills = -1;
                        for (int i = 0; i < count; i++) {
                            DecorationDefinition.Requirement requirement = variant.requires().get(i);
                            if (found[i] < requirement.count() && requirement.matches(state)) {
                                fills = i;
                                break;
                            }
                        }
                        // A block that fills nothing changes nothing, owned or not.
                        if (fills < 0) continue;
                        cursor.set(x, y, z);
                        if (anchored.contains(cursor.asLong())) {
                            DecorationInstance owner = recognized.at(cursor);
                            if (owner != null && !owner.decorationId().equals(definition.id())) continue;
                        }
                        found[fills]++;
                        matched.get(fills).add(cursor.immutable());
                        if (allFound(found, variant)) return instance(definition, anchor, matched);
                    }
                }
            }
            return null;
        }

        /**
         * Whether the cells around the anchor hold enough of every requirement. Anchors whose
         * cubes touch the same cells share the answer, so a lake of anchors is counted once per cell.
         */
        private boolean mayFit(DecorationDefinition.Variant variant, int r, BlockPos anchor) {
            int sx = (anchor.getX() - r) >> 2, sy = (anchor.getY() - r) >> 2, sz = (anchor.getZ() - r) >> 2;
            int spans = (((anchor.getX() + r) >> 2) - sx) * 64 * 64 + (((anchor.getY() + r) >> 2) - sy) * 64
                    + (((anchor.getZ() + r) >> 2) - sz);
            var byWindow = fits.computeIfAbsent(variant, ignored -> new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>())
                    .computeIfAbsent(spans, ignored -> new it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap());
            long window = cellKey(sx, sy, sz);
            if (byWindow.containsKey(window)) return byWindow.get(window);
            int[] ids = variantIds.computeIfAbsent(variant, v -> v.requires().stream()
                    .mapToInt(requirement -> this.ids.get(requirement.raw())).toArray());
            boolean fit = true;
            for (int i = 0; i < ids.length && fit; i++) {
                int need = variant.requires().get(i).count();
                if (need > 0 && nearby(ids[i], anchor, r, need) < need) fit = false;
            }
            byWindow.put(window, fit);
            return fit;
        }

        private int nearby(int id, BlockPos anchor, int r, int enough) {
            int total = 0;
            for (int cx = (anchor.getX() - r) >> 2; cx <= (anchor.getX() + r) >> 2; cx++) {
                for (int cy = (anchor.getY() - r) >> 2; cy <= (anchor.getY() + r) >> 2; cy++) {
                    for (int cz = (anchor.getZ() - r) >> 2; cz <= (anchor.getZ() + r) >> 2; cz++) {
                        int[] cell = cells.get(cellKey(cx, cy, cz));
                        if (cell == null) continue;
                        total += cell[id];
                        if (total >= enough) return total;
                    }
                }
            }
            return total;
        }

        private static long rowKey(int x, int y) {
            return ((long) x << 32) | (y & 0xFFFFFFFFL);
        }

        private static long cellKey(int cx, int cy, int cz) {
            return ((long) (cx & 0x3FFFFF) << 42) | ((long) (cz & 0x3FFFFF) << 20) | (cy & 0xFFFFF);
        }
    }

    public static void onPlaced(ServerLevel level, BlockPos pos, BlockState placed, @Nullable Entity by) {
        if (Decorations.isEmpty()) return;
        Decorations.warnOverlapsOnce();
        List<DecorationDefinition> candidates = new ArrayList<>(Decorations.touching(placed));
        if (candidates.isEmpty()) return;
        // Bigger sets first, so they take a shared anchor before the sets they include.
        candidates.sort(java.util.Comparator.comparingInt(definition -> -definition.supersedes().size()));
        DecorationSavedData data = DecorationSavedData.get(level);
        boolean changed = false;
        for (DecorationDefinition definition : candidates) {
            for (BlockPos anchor : anchorsNear(level, definition, pos, placed)) {
                DecorationInstance existing = data.at(anchor);
                if (existing != null && !definition.supersedes(existing.decorationId())) continue;
                DecorationInstance instance = evaluate(level, definition, anchor, null);
                if (instance == null) continue;
                if (duplicatesNearby(data, definition, instance)) continue;
                if (existing != null) data.remove(anchor);
                data.put(instance);
                releaseMembers(level, data, instance, by);
                changed = true;
                celebrate(level, definition, instance, by);
            }
        }
        if (changed) updateVillages(level, pos, by);
    }

    /**
     * An anchor belongs to one set. A set that counted the new anchor as one of its members
     * re-checks without it and is dismantled if it falls short.
     */
    private static void releaseMembers(ServerLevel level, DecorationSavedData data, DecorationInstance claimed,
                                       @Nullable Entity by) {
        for (DecorationInstance other : data.within(claimed.anchor(), Decorations.maxRadius())) {
            if (other.anchor().equals(claimed.anchor()) || !other.members().contains(claimed.anchor())) continue;
            DecorationDefinition definition = Decorations.definition(other.decorationId());
            DecorationInstance rechecked = definition == null ? null : evaluate(level, definition, other.anchor(), null);
            if (rechecked != null) {
                data.put(rechecked);
                continue;
            }
            data.remove(other.anchor());
            if (by instanceof ServerPlayer player && definition != null) {
                player.displayClientMessage(Component.translatable("townstead.decoration.dismantled",
                        Component.translatable(definition.translationKey())), true);
            }
        }
    }

    /** Multi-anchor assemblies (a four-lantern post or a haystack) are one set, not four. */
    private static boolean duplicatesNearby(DecorationSavedData data, DecorationDefinition definition,
                                            DecorationInstance candidate) {
        Set<Long> members = new HashSet<>();
        candidate.members().forEach(pos -> members.add(pos.asLong()));
        for (DecorationInstance existing : data.within(candidate.anchor(), definition.radius() * 2)) {
            if (!existing.decorationId().equals(candidate.decorationId())) continue;
            if (existing.anchor().equals(candidate.anchor())) return false;
            if (members.contains(existing.anchor().asLong())
                    || existing.members().stream().anyMatch(pos -> members.contains(pos.asLong()))) {
                return true;
            }
        }
        return false;
    }

    public static void onRemoved(ServerLevel level, BlockPos pos, BlockState removed, @Nullable Entity by) {
        if (Decorations.isEmpty() || Decorations.touching(removed).isEmpty()) return;
        DecorationSavedData data = DecorationSavedData.get(level);
        boolean changed = false;
        for (DecorationInstance instance : data.within(pos, Decorations.maxRadius())) {
            if (!instance.involves(pos)) continue;
            DecorationDefinition definition = Decorations.definition(instance.decorationId());
            if (definition == null || evaluate(level, definition, instance.anchor(), pos) == null) {
                data.remove(instance.anchor());
                changed = true;
                DecorationDefinition smaller = definition == null ? null : fallback(level, definition, instance.anchor(), pos, data);
                if (by instanceof ServerPlayer player && definition != null) {
                    player.displayClientMessage(smaller == null
                            ? Component.translatable("townstead.decoration.dismantled", Component.translatable(definition.translationKey()))
                            : Component.translatable("townstead.decoration.reverted", Component.translatable(definition.translationKey()),
                                    Component.translatable(smaller.translationKey())), true);
                }
            }
        }
        if (changed) updateVillages(level, pos, by);
    }

    /** A decoration can decide a building's type (a Throne makes a Keep), so rooms around it are re-checked. */
    private static void updateVillages(ServerLevel level, BlockPos changed, @Nullable Entity by) {
        for (var village : net.conczin.mca.server.world.data.VillageManager.get(level)) {
            boolean retyped = false;
            for (var building : com.aetherianartificer.townstead.compat.mca.McaBuildings.all(village)) {
                BlockPos min = building.getPos0(), max = building.getPos1();
                if (changed.getX() < min.getX() || changed.getX() > max.getX() || changed.getY() < min.getY()
                        || changed.getY() > max.getY() || changed.getZ() < min.getZ() || changed.getZ() > max.getZ()) continue;
                String before = building.getType();
                var failure = com.aetherianartificer.townstead.upgrade.BuildingTierReconciler.applyChecks(village, level, building);
                if (building.getType() != null && !building.getType().equals(before)) {
                    retyped = true;
                    if (by instanceof ServerPlayer player) {
                        player.displayClientMessage(Component.translatable("townstead.building_check.now",
                                Component.translatable("buildingType." + building.getType())), false);
                    }
                } else if (failure != null && by instanceof ServerPlayer player) {
                    player.displayClientMessage(failure.message(), false);
                }
            }
            if (retyped) village.markDirty();
        }
        updateSpirits(level, changed);
    }

    private static void updateSpirits(ServerLevel level, BlockPos changed) {
        int margin = 24 + Decorations.maxRadius();
        for (var village : net.conczin.mca.server.world.data.VillageManager.get(level)) {
            var box = village.getBox();
            if (changed.getX() < box.minX() - margin || changed.getX() > box.maxX() + margin
                    || changed.getZ() < box.minZ() - margin || changed.getZ() > box.maxZ() + margin) continue;
            com.aetherianartificer.townstead.spirit.SpiritReconciler.reconcileVillage(level, village);
        }
    }

    /** Anchor blocks of the definition within reach of the changed block; the block itself when it is one. */
    private static List<BlockPos> anchorsNear(ServerLevel level, DecorationDefinition definition, BlockPos pos, BlockState placed) {
        List<BlockPos> anchors = new ArrayList<>();
        if (definition.isAnchor(placed)) anchors.add(pos.immutable());
        // Another anchor's set only changes when the new block can be one of its members.
        if (!definition.isMember(placed)) return anchors;
        int r = definition.radius();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (definition.isAnchor(level.getBlockState(cursor))) anchors.add(cursor.immutable());
                }
            }
        }
        return anchors;
    }

    /** When a bigger set is dismantled, the smaller set it included takes its anchor back if it still stands. */
    private static @Nullable DecorationDefinition fallback(ServerLevel level, DecorationDefinition bigger, BlockPos anchor,
                                                           BlockPos removed, DecorationSavedData data) {
        for (ResourceLocation id : bigger.supersedes()) {
            DecorationDefinition smaller = Decorations.definition(id);
            DecorationInstance instance = smaller == null ? null : evaluate(level, smaller, anchor, removed);
            if (instance != null) {
                data.put(instance);
                return smaller;
            }
        }
        return null;
    }

    /**
     * The set at this anchor when every requirement is met, or null. {@code ignore} is treated as
     * air. The anchor of another set never counts as a member.
     */
    public static @Nullable DecorationInstance evaluate(ServerLevel level, DecorationDefinition definition,
                                                       BlockPos anchor, @Nullable BlockPos ignore) {
        if (!level.isLoaded(anchor) || anchor.equals(ignore)) return null;
        if (!definition.isAnchor(level.getBlockState(anchor))) return null;
        for (DecorationDefinition.Variant variant : definition.variants()) {
            DecorationInstance instance = evaluateVariant(level, definition, variant, anchor, ignore);
            if (instance != null) {
                return anchorGroupFits(WorldSnapshot.live(level), definition, anchor, ignore, null) ? instance : null;
            }
        }
        return null;
    }

    /**
     * Whether the blocks like the anchor that touch it, the anchor included, number no more than the
     * definition allows. Ground that is not loaded counts as more of them. {@code oversized} collects
     * blocks already known to be in a group that is too big.
     */
    private static boolean anchorGroupFits(WorldSnapshot world, DecorationDefinition definition, BlockPos anchor,
                                           @Nullable BlockPos ignore, @Nullable LongOpenHashSet oversized) {
        int max = definition.maxAnchorGroup();
        if (max <= 0) return true;
        if (oversized != null && oversized.contains(anchor.asLong())) return false;
        LongOpenHashSet seen = new LongOpenHashSet();
        LongArrayList queue = new LongArrayList();
        seen.add(anchor.asLong());
        queue.add(anchor.asLong());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int head = 0; head < queue.size(); head++) {
            long at = queue.getLong(head);
            for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
                cursor.set(at).move(direction);
                long next = cursor.asLong();
                if (seen.contains(next) || cursor.equals(ignore)) continue;
                boolean loaded = world.isLoaded(cursor);
                if (loaded && !definition.isAnchor(world.blockState(cursor.getX(), cursor.getY(), cursor.getZ()))) continue;
                seen.add(next);
                if (!loaded || (oversized != null && oversized.contains(next)) || seen.size() > max) {
                    if (oversized != null) oversized.addAll(seen);
                    return false;
                }
                queue.add(next);
            }
        }
        return true;
    }

    private static @Nullable DecorationInstance evaluateVariant(ServerLevel level, DecorationDefinition definition,
                                                                DecorationDefinition.Variant variant,
                                                                BlockPos anchor, @Nullable BlockPos ignore) {
        if (!variant.isAnchor(level.getBlockState(anchor))) return null;
        DecorationSavedData recognized = DecorationSavedData.get(level);
        int r = definition.radius();
        int n = variant.requires().size();
        int[] found = new int[n];
        List<List<BlockPos>> matched = new ArrayList<>(n);
        for (int i = 0; i < n; i++) matched.add(new ArrayList<>());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    cursor.set(anchor.getX() + dx, anchor.getY() + dy, anchor.getZ() + dz);
                    if (cursor.equals(anchor) || cursor.equals(ignore)) continue;
                    DecorationInstance owner = recognized.at(cursor);
                    if (owner != null && !owner.decorationId().equals(definition.id())) continue;
                    BlockState state = level.getBlockState(cursor);
                    for (int i = 0; i < n; i++) {
                        DecorationDefinition.Requirement requirement = variant.requires().get(i);
                        if (found[i] < requirement.count() && requirement.matches(state)) {
                            found[i]++;
                            matched.get(i).add(cursor.immutable());
                            break;
                        }
                    }
                    if (allFound(found, variant)) return instance(definition, anchor, matched);
                }
            }
        }
        return allFound(found, variant) ? instance(definition, anchor, matched) : null;
    }

    private static boolean allFound(int[] found, DecorationDefinition.Variant variant) {
        for (int i = 0; i < found.length; i++) {
            if (found[i] < variant.requires().get(i).count()) return false;
        }
        return true;
    }

    private static DecorationInstance instance(DecorationDefinition definition, BlockPos anchor, List<List<BlockPos>> matched) {
        List<BlockPos> members = new ArrayList<>();
        for (List<BlockPos> group : matched) members.addAll(group);
        return new DecorationInstance(definition.id(), anchor.immutable(), List.copyOf(members));
    }

    private static void celebrate(ServerLevel level, DecorationDefinition definition, DecorationInstance instance, @Nullable Entity by) {
        BlockPos anchor = instance.anchor();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, anchor.getX() + 0.5, anchor.getY() + 1.0, anchor.getZ() + 0.5,
                12, 0.6, 0.5, 0.6, 0.02);
        for (BlockPos member : instance.members()) {
            level.sendParticles(ParticleTypes.END_ROD, member.getX() + 0.5, member.getY() + 1.1, member.getZ() + 0.5,
                    2, 0.2, 0.1, 0.2, 0.01);
        }
        level.playSound(null, anchor, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 1.2f);
        if (by instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("townstead.decoration.assembled",
                    Component.translatable(definition.translationKey())), true);
        }
    }
}
