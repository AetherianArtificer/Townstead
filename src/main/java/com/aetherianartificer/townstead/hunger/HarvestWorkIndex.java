package com.aetherianartificer.townstead.hunger;

import com.aetherianartificer.townstead.switchboard.Switchboard;

import com.aetherianartificer.townstead.compat.farming.FarmerCropCompatRegistry;
import com.aetherianartificer.townstead.compat.farming.FarmerRemovableWeedCompatRegistry;
import com.aetherianartificer.townstead.farming.CropProductResolver;
import com.aetherianartificer.townstead.farming.cellplan.PlannedCell;
import com.aetherianartificer.townstead.farming.cellplan.SeedAssignment;
import com.aetherianartificer.townstead.farming.cellplan.SoilType;
import com.aetherianartificer.townstead.hunger.farm.FarmBlueprint;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.aetherianartificer.townstead.storage.VillageAiBudget;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public final class HarvestWorkIndex {
    private static final long COMPOSTER_TTL_TICKS = 40L;
    private static final long FARM_TTL_TICKS = 10L;
    private static final int COMPOSTER_REFRESH_BUDGET_PER_TICK = 2;
    private static final int FARM_REFRESH_BUDGET_PER_TICK = 3;
    private static final Map<ComposterKey, ComposterSnapshot> COMPOSTER_SNAPSHOTS = new ConcurrentHashMap<>();
    private static final Map<FarmKey, FarmSnapshot> FARM_SNAPSHOTS = new ConcurrentHashMap<>();

    private HarvestWorkIndex() {}

    static @Nullable BlockPos nearestComposter(ServerLevel level, VillagerEntityMCA villager, int horizontalRadius, int verticalRadius) {
        ComposterKey key = new ComposterKey(level.dimension().location().toString(), villager.blockPosition().asLong(), horizontalRadius, verticalRadius);
        ComposterSnapshot snapshot = COMPOSTER_SNAPSHOTS.get(key);
        long gameTime = level.getGameTime();
        if (snapshot == null || !snapshot.validAt(gameTime)) {
            if (snapshot == null || VillageAiBudget.tryConsume(level, "harvest-composter:" + key.centerKey() + ":" + horizontalRadius + ":" + verticalRadius, COMPOSTER_REFRESH_BUDGET_PER_TICK)) {
                snapshot = buildComposterSnapshot(level, villager.blockPosition(), horizontalRadius, verticalRadius, gameTime);
                COMPOSTER_SNAPSHOTS.put(key, snapshot);
            }
        }
        return snapshot == null ? null : snapshot.nearestTo(villager);
    }

    static List<BlockPos> nearbyComposters(ServerLevel level, VillagerEntityMCA villager, int horizontalRadius, int verticalRadius) {
        ComposterKey key = new ComposterKey(level.dimension().location().toString(), villager.blockPosition().asLong(), horizontalRadius, verticalRadius);
        ComposterSnapshot snapshot = COMPOSTER_SNAPSHOTS.get(key);
        long gameTime = level.getGameTime();
        if (snapshot == null || !snapshot.validAt(gameTime)) {
            if (snapshot == null || VillageAiBudget.tryConsume(level, "harvest-composter:" + key.centerKey() + ":" + horizontalRadius + ":" + verticalRadius, COMPOSTER_REFRESH_BUDGET_PER_TICK)) {
                snapshot = buildComposterSnapshot(level, villager.blockPosition(), horizontalRadius, verticalRadius, gameTime);
                COMPOSTER_SNAPSHOTS.put(key, snapshot);
            }
        }
        return snapshot == null ? List.of() : snapshot.byDistanceTo(villager);
    }

    static FarmSnapshot snapshot(ServerLevel level, BlockPos farmAnchor, @Nullable FarmBlueprint farmBlueprint) {
        if (farmBlueprint == null || farmBlueprint.isEmpty()) return FarmSnapshot.EMPTY;
        long planSig = farmBlueprint.cellPlan().signature();
        FarmKey key = new FarmKey(level.dimension().location().toString(), farmAnchor.asLong(), planSig);
        FarmSnapshot snapshot = FARM_SNAPSHOTS.get(key);
        long gameTime = level.getGameTime();
        if (snapshot == null || !snapshot.validAt(gameTime)) {
            if (snapshot == null || VillageAiBudget.tryConsume(level, "harvest-farm:" + farmAnchor.asLong() + ":" + planSig, FARM_REFRESH_BUDGET_PER_TICK)) {
                snapshot = buildFarmSnapshot(level, farmBlueprint, gameTime);
                FARM_SNAPSHOTS.put(key, snapshot);
            }
        }
        return snapshot == null ? FarmSnapshot.EMPTY : snapshot;
    }

    /**
     * Drop all cached farm snapshots in the given dimension. Used when a world edit
     * (till, plant, harvest) may have changed the per-cell state so the snapshot must rebuild.
     * Cheap; snapshots rebuild lazily on next {@link #snapshot} call.
     */
    public static void invalidate(ServerLevel level, BlockPos ignored) {
        if (level == null) return;
        String dimensionId = level.dimension().location().toString();
        FARM_SNAPSHOTS.keySet().removeIf(key -> key.dimensionId().equals(dimensionId));
    }

    /** A vanilla composter, or any block another mod registers as the farmer's job site. */
    static boolean isComposter(BlockState state) {
        return state.getBlock() instanceof ComposterBlock
                || PoiTypes.forState(state).map(type -> type.is(PoiTypes.FARMER)).orElse(false);
    }

    private static ComposterSnapshot buildComposterSnapshot(ServerLevel level, BlockPos center, int horizontalRadius, int verticalRadius, long gameTime) {
        List<BlockPos> composters = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-horizontalRadius, -verticalRadius, -horizontalRadius),
                center.offset(horizontalRadius, verticalRadius, horizontalRadius))) {
            if (isComposter(level.getBlockState(pos))) {
                composters.add(pos.immutable());
            }
        }
        return new ComposterSnapshot(List.copyOf(composters), gameTime + COMPOSTER_TTL_TICKS);
    }

    /**
     * Per-cell state machine. For each {@link PlannedCell}, compute exactly the actions that
     * cell currently needs based on live world state and the cell's assigned soil/seed.
     */
    private static FarmSnapshot buildFarmSnapshot(ServerLevel level, FarmBlueprint blueprint, long gameTime) {
        List<BlockPos> harvestTargets = new ArrayList<>();
        List<BlockPos> plantTargets = new ArrayList<>();
        List<BlockPos> tillTargets = new ArrayList<>();
        List<BlockPos> hydratedTillTargets = new ArrayList<>();
        List<BlockPos> waterTargets = new ArrayList<>();
        List<BlockPos> groomTargets = new ArrayList<>();
        List<BlockPos> supportTargets = new ArrayList<>();
        List<BlockPos> ropeTargets = new ArrayList<>();
        List<BlockPos> fertilizeTargets = new ArrayList<>();
        Set<Long> groomSeen = new HashSet<>();
        // Paddy water floods its neighbours, and TFC only tills under air: flood once every
        // paddy cell is tilled.
        List<BlockPos> paddyWaterTargets = new ArrayList<>();
        boolean paddyUntilled = false;

        for (PlannedCell cell : blueprint.cells()) {
            BlockPos soilPos = cell.soilPos();
            BlockPos cropPos = cell.cropPos();
            BlockState soilState = level.getBlockState(soilPos);
            BlockState cropState = level.getBlockState(cropPos);

            // WATER-painted cells: place water if missing, plant rice etc. if seed matches,
            // harvest if a crop is there. A crop already growing on the cell is sacred — never
            // destroy it with water placement even if the waterlog state got disturbed (e.g. player
            // bucketed it).
            if (cell.desiredSoil() == com.aetherianartificer.townstead.farming.cellplan.SoilType.WATER) {
                boolean hasCrop = soilState.getBlock() instanceof CropBlock
                        || soilState.getBlock() instanceof net.minecraft.world.level.block.BushBlock;
                boolean hasWater = level.getFluidState(soilPos).is(FluidTags.WATER);

                // Harvest first. For stacked water crops (FD rice: RiceBlock at soilPos, RicePaniclesBlock
                // at soilPos+1), harvest the upper block when it matures — breaking the base early
                // destroys the whole plant while the top is still growing.
                if (hasCrop) {
                    // Dead crops (e.g. TFC's flooded dead_crop/* in rice paddies) are BushBlocks
                    // with no harvestable state — route them to groom so the cell can replant,
                    // mirroring how the land path clears dead crops via the weed scan.
                    if (isRemovableWeed(soilState)) {
                        if (groomSeen.add(soilPos.asLong()) && !blueprint.isProtected(soilPos)) {
                            groomTargets.add(soilPos.immutable());
                        }
                        continue;
                    }
                    BlockState above = level.getBlockState(soilPos.above());
                    boolean upperIsCrop = above.getBlock() instanceof CropBlock || above.getBlock() instanceof net.minecraft.world.level.block.BushBlock;

                    if (upperIsCrop) {
                        if (above.getBlock() instanceof CropBlock upperCrop && upperCrop.isMaxAge(above)) {
                            harvestTargets.add(soilPos.above().immutable());
                        } else if (FarmerCropCompatRegistry.shouldPartialHarvest(above) || isGenericMatureCrop(above)) {
                            harvestTargets.add(soilPos.above().immutable());
                        }
                        // Upper crop not mature yet — leave the whole plant alone.
                    } else {
                        // No upper block — harvest the base if it's a vanilla CropBlock at max age,
                        // or a compat partial-harvest block. BushBlocks alone are treated as "still
                        // growing" (they normally spawn an upper block at max age).
                        if (soilState.getBlock() instanceof CropBlock crop && crop.isMaxAge(soilState)) {
                            harvestTargets.add(soilPos.immutable());
                        } else if (FarmerCropCompatRegistry.shouldPartialHarvest(soilState) || isGenericMatureCrop(soilState)) {
                            harvestTargets.add(soilPos.immutable());
                        }
                    }
                    // Crop present — don't try to place water or plant over it.
                    continue;
                }

                // Surface water crops (e.g. Cobblemon's medicinal leek) sit ON the water source at
                // soilPos.above() rather than submerged at soilPos. With water present and nothing in
                // the water itself, check the block on top for a maturing/mature surface crop.
                if (hasWater) {
                    BlockState surface = level.getBlockState(soilPos.above());
                    boolean surfaceIsCrop = surface.getBlock() instanceof CropBlock
                            || surface.getBlock() instanceof net.minecraft.world.level.block.BushBlock;
                    if (surfaceIsCrop) {
                        if (isRemovableWeed(surface)) {
                            BlockPos surfacePos = soilPos.above();
                            if (groomSeen.add(surfacePos.asLong()) && !blueprint.isProtected(surfacePos)) {
                                groomTargets.add(surfacePos.immutable());
                            }
                            continue;
                        }
                        if (surface.getBlock() instanceof CropBlock crop && crop.isMaxAge(surface)) {
                            harvestTargets.add(soilPos.above().immutable());
                        } else if (FarmerCropCompatRegistry.shouldPartialHarvest(surface) || isGenericMatureCrop(surface)) {
                            harvestTargets.add(soilPos.above().immutable());
                        }
                        // Surface crop present (growing, or harvested and regrowing) — leave it be.
                        continue;
                    }
                }

                if (!hasWater) {
                    if (isWaterPlaceable(soilState)) {
                        waterTargets.add(soilPos.immutable());
                    } else if (Switchboard.get(com.aetherianartificer.townstead.TownsteadConfig.DEBUG_VILLAGER_AI)) {
                        org.slf4j.LoggerFactory.getLogger("townstead/HarvestWorkIndex").info(
                                "WATER cell {} dry but not placeable: block={}", soilPos, soilState.getBlock());
                    }
                    continue;
                }

                // Water is in place, no crop yet — try to plant the assigned seed. Submerged crops
                // (rice) plant in the water at soilPos; surface crops (medicinal leek) plant on top
                // of it at soilPos.above().
                boolean seedAllowed = !SeedAssignment.NONE.equals(cell.seedAssignment())
                        && !SeedAssignment.AUTO.equals(cell.seedAssignment())
                        && cell.seedAssignment() != null;
                BlockPos plantPos = plantsOnWaterSurface(level, cell) ? soilPos.above() : soilPos;
                boolean plantable = FarmerCropCompatRegistry.isPlantableSpot(level, plantPos);
                boolean matches = seedMatchesSoil(level, cell);
                if (seedAllowed && plantable && matches) {
                    plantTargets.add(plantPos.immutable());
                } else if (Switchboard.get(com.aetherianartificer.townstead.TownsteadConfig.DEBUG_VILLAGER_AI) && seedAllowed) {
                    org.slf4j.LoggerFactory.getLogger("townstead/HarvestWorkIndex").info(
                            "WATER cell {} has water but no plant target: seed={}, plantPos={}, blockThere={}, blockBelow={}, plantable={}, matches={}",
                            soilPos, cell.seedAssignment(), plantPos,
                            level.getBlockState(plantPos).getBlock(),
                            level.getBlockState(plantPos.below()).getBlock(),
                            plantable, matches);
                }
                continue;
            }

            // TRELLIS-painted cells: the ground stays solid, the farmer builds the support to the
            // cell's height, plants each bare segment, and picks each ripe one.
            if (cell.desiredSoil() == SoilType.TRELLIS) {
                scanTrellisCell(level, blueprint, cell, harvestTargets, plantTargets, supportTargets);
                continue;
            }

            if (cell.desiredSoil() == SoilType.PADDY) {
                int tillsBefore = tillTargets.size();
                scanPaddyCell(level, blueprint, cell, soilState, cropState, harvestTargets, plantTargets,
                        tillTargets, paddyWaterTargets, groomTargets, groomSeen);
                if (tillTargets.size() > tillsBefore) paddyUntilled = true;
                continue;
            }

            // 1. HARVEST — mature crop on this cell (vanilla) or adjacent melon/pumpkin fruit
            for (BlockPos candidate : harvestCandidatesNear(level, cropPos)) {
                BlockState candState = level.getBlockState(candidate);
                if (isHarvestTargetValid(level, candidate, candState, blueprint)) {
                    harvestTargets.add(candidate.immutable());
                }
            }

            // 1b. PLANT ON SUPPORT — bare trellis segments in this cell's column (Vinery stems).
            // The seed goes onto the support block itself, one seed per segment.
            if (!SeedAssignment.NONE.equals(cell.seedAssignment())) {
                ItemStack assignedSeed = assignedSeedStack(cell);
                BlockPos segment = cropPos;
                for (int i = 0; i < FarmerCropCompatRegistry.MAX_COLUMN_HEIGHT; i++, segment = segment.above()) {
                    BlockState segmentState = level.getBlockState(segment);
                    if (!FarmerCropCompatRegistry.isColumnBlock(segmentState)) break;
                    if (blueprint.isProtected(segment)) continue;
                    boolean accepts = assignedSeed.isEmpty()
                            ? FarmerCropCompatRegistry.isBareSupport(level, segment, segmentState)
                            : FarmerCropCompatRegistry.canPlantOnSupport(level, segment, segmentState, assignedSeed);
                    if (accepts) plantTargets.add(segment.immutable());
                }
            }

            // 1c. ROPE — the top segment of a climbing crop that has a rope block hanging above it.
            BlockPos columnTop = null;
            for (int i = 0; i < FarmerCropCompatRegistry.MAX_COLUMN_HEIGHT; i++) {
                BlockPos segment = cropPos.above(i);
                if (!FarmerCropCompatRegistry.isColumnBlock(level.getBlockState(segment))) break;
                columnTop = segment;
            }
            if (columnTop != null && !blueprint.isProtected(columnTop)
                    && FarmerCropCompatRegistry.needsRope(level, columnTop, level.getBlockState(columnTop))) {
                ropeTargets.add(columnTop.immutable());
            } else if (columnTop == null && !blueprint.isProtected(cropPos)
                    && FarmerCropCompatRegistry.needsRope(level, cropPos, cropState)) {
                // A single crop block that takes its support straight on (a TFC climbing crop's stick).
                ropeTargets.add(cropPos.immutable());
            }

            boolean soilIsFarmland = com.aetherianartificer.townstead.farming.Farmland.is(soilState);
            boolean soilIsCompat = FarmerCropCompatRegistry.isCompatibleSoil(level, soilPos);

            // 2. TILL — current soil doesn't match what the plan wants, and the current block can be turned into the target.
            // Accepts dirt-types or plain farmland (farmland gets upgraded to rich_soil_farmland if RICH_SOIL_TILLED).
            boolean currentMatchesDesired = soilMatchesDesired(level, soilPos, soilState, soilIsFarmland, soilIsCompat, cell.desiredSoil());
            boolean currentIsReshapeable = com.aetherianartificer.townstead.farming.Farmland.canTill(level, soilPos, soilState) || soilIsFarmland || soilIsCompat;
            if (!currentMatchesDesired && currentIsReshapeable && canClearTillObstruction(cropState)) {
                tillTargets.add(soilPos.immutable());
                if (hasNearbyWater(level, soilPos)) {
                    hydratedTillTargets.add(soilPos.immutable());
                }
            }

            // 2b. FERTILIZE — tilled nutrient farmland with a nutrient running low.
            if (cell.desiredSoil() == SoilType.FERTILIZED_NUTRIENTS && soilIsFarmland
                    && com.aetherianartificer.townstead.compat.farming.FarmerNutrientCompatRegistry.wantsFeeding(level, soilPos)) {
                fertilizeTargets.add(soilPos.immutable());
            }
            // 2c. FERTILIZE the crop — a cell painted Fertilized (Bone Meal) whose crop is still
            // growing, or is grown and can still grow bigger.
            if (cell.desiredSoil() == SoilType.FERTILIZED_CROP && soilIsFarmland
                    && com.aetherianartificer.townstead.farming.CropFertilizers.wantsFertilizer(level, cropPos, cropState)) {
                fertilizeTargets.add(soilPos.immutable());
            }

            // 3. PLANT — crop slot empty, seed not NONE, and either vanilla farmland OR a compat plantable spot (FD rice in water).
            // Also: the seed assignment (if specific) must be compatible with this cell's painted soil.
            // Wrong crops on the cell are not handled here — mature ones get picked up by the harvest
            // path above (any mature crop on a planned cell is a harvest target), after which the cell
            // goes empty and the planting path takes over. Growing crops are left alone.
            boolean seedAllowed = !SeedAssignment.NONE.equals(cell.seedAssignment());
            boolean matches = seedMatchesSoil(level, cell);
            boolean plantable = (soilIsFarmland && cropState.isAir() && level.getFluidState(cropPos).isEmpty())
                    || FarmerCropCompatRegistry.isPlantableSpot(level, cropPos);
            if (seedAllowed && plantable && matches) {
                plantTargets.add(cropPos.immutable());
            }

            // 5. GROOM — removable weeds in 1-block neighborhood of this cell
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos base = soilPos.offset(dx, 0, dz);
                    BlockPos top = base.above();
                    if (!groomSeen.add(top.asLong())) continue;
                    if (blueprint.isProtected(top)) continue;
                    if (isRemovableWeed(level.getBlockState(top))) {
                        groomTargets.add(top.immutable());
                    }
                }
            }
        }
        if (!paddyUntilled) waterTargets.addAll(paddyWaterTargets);

        return new FarmSnapshot(
                List.copyOf(harvestTargets),
                List.copyOf(plantTargets),
                List.copyOf(tillTargets),
                List.copyOf(hydratedTillTargets),
                List.copyOf(waterTargets),
                List.copyOf(groomTargets),
                List.copyOf(supportTargets),
                List.copyOf(ropeTargets),
                List.copyOf(fertilizeTargets),
                gameTime + FARM_TTL_TICKS
        );
    }

    /**
     * One PADDY cell: farmland at the soil, a source of fresh water standing on it, the crop
     * planted into that water. Worked in that order: till, flood, plant, harvest.
     */
    private static void scanPaddyCell(ServerLevel level, FarmBlueprint blueprint, PlannedCell cell,
                                      BlockState soilState, BlockState cropState,
                                      List<BlockPos> harvestTargets, List<BlockPos> plantTargets,
                                      List<BlockPos> tillTargets, List<BlockPos> waterTargets,
                                      List<BlockPos> groomTargets, Set<Long> groomSeen) {
        BlockPos soilPos = cell.soilPos();
        BlockPos cropPos = cell.cropPos();
        if (blueprint.isProtected(cropPos)) return;
        // A dead or wild crop standing in the water: clear it so the cell replants.
        if (isRemovableWeed(cropState)) {
            if (groomSeen.add(cropPos.asLong())) groomTargets.add(cropPos.immutable());
            return;
        }
        if (cropState.getBlock() instanceof CropBlock crop) {
            if (crop.isMaxAge(cropState)) harvestTargets.add(cropPos.immutable());
            return;
        }
        boolean flooded = cropState.is(Blocks.WATER) && level.getFluidState(cropPos).isSource()
                && level.getFluidState(cropPos).getType().isSame(net.minecraft.world.level.material.Fluids.WATER);
        if (!com.aetherianartificer.townstead.farming.Farmland.is(soilState)) {
            // Tilling works under standing water too (TFC checks for air or fluid above).
            if ((cropState.isAir() || flooded) && com.aetherianartificer.townstead.farming.Farmland.canTill(level, soilPos, soilState)) {
                tillTargets.add(soilPos.immutable());
            }
            return;
        }
        if (!flooded) {
            if (cropState.isAir() || cropState.is(Blocks.WATER)) waterTargets.add(cropPos.immutable());
            return;
        }
        if (!SeedAssignment.NONE.equals(cell.seedAssignment())
                && FarmerCropCompatRegistry.isPlantableSpot(level, cropPos) && seedMatchesSoil(level, cell)) {
            plantTargets.add(cropPos.immutable());
        }
    }

    /**
     * One TRELLIS cell. Walks up from the ground, through the support and past any air gap, so an
     * upright stack and a panel hung over the cell are both found. The next missing support
     * segment, if any, becomes a support target.
     */
    private static void scanTrellisCell(ServerLevel level, FarmBlueprint blueprint, PlannedCell cell,
                                        List<BlockPos> harvestTargets, List<BlockPos> plantTargets,
                                        List<BlockPos> supportTargets) {
        BlockPos cropPos = cell.cropPos();
        ItemStack assignedSeed = assignedSeedStack(cell);
        boolean mayPlant = !SeedAssignment.NONE.equals(cell.seedAssignment());
        com.aetherianartificer.townstead.farming.cellplan.TrellisSpec spec = cell.trellisSpec();

        int builtFromGround = 0;
        boolean contiguous = true;
        for (int dy = 0; dy < FarmerCropCompatRegistry.MAX_COLUMN_HEIGHT; dy++) {
            BlockPos segment = cropPos.above(dy);
            BlockState segmentState = level.getBlockState(segment);
            if (!FarmerCropCompatRegistry.isColumnBlock(segmentState)) {
                if (!segmentState.isAir() && !segmentState.canBeReplaced()) break;
                contiguous = false;
                continue;
            }
            if (contiguous && FarmerCropCompatRegistry.isTrellisSupportBlock(segmentState, assignedSeed)) builtFromGround++;
            if (blueprint.isProtected(segment)) continue;
            if (FarmerCropCompatRegistry.shouldPartialHarvest(segmentState)) {
                harvestTargets.add(segment.immutable());
            } else if (mayPlant) {
                boolean accepts = assignedSeed.isEmpty()
                        ? FarmerCropCompatRegistry.isBareSupport(level, segment, segmentState)
                        : FarmerCropCompatRegistry.canPlantOnSupport(level, segment, segmentState, assignedSeed);
                if (accepts) plantTargets.add(segment.immutable());
            }
        }

        BlockPos next;
        if (spec.flat()) {
            next = cropPos.above(spec.height() - 1);
            if (FarmerCropCompatRegistry.isColumnBlock(level.getBlockState(next))) return;
        } else {
            if (builtFromGround >= spec.height()) return;
            next = cropPos.above(builtFromGround);
        }
        BlockState nextState = level.getBlockState(next);
        if (blueprint.isProtected(next)) return;
        if (nextState.isAir() || (nextState.canBeReplaced() && nextState.getFluidState().isEmpty())) {
            supportTargets.add(next.immutable());
        }
    }

    /**
     * True if the current block already satisfies the cell's desired soil type.
     * Lets the state machine skip redundant tilling.
     */
    private static boolean soilMatchesDesired(ServerLevel level, BlockPos pos, BlockState soilState,
                                               boolean soilIsFarmland, boolean soilIsCompat, SoilType desired) {
        return switch (desired) {
            case FARMLAND -> soilIsFarmland
                    // Any FFB fertilized variant is "more than farmland" — don't treat those as matching plain FARMLAND.
                    && !FarmerCropCompatRegistry.isExistingSoil(SoilType.FERTILIZED_RICH, level, pos)
                    && !FarmerCropCompatRegistry.isExistingSoil(SoilType.FERTILIZED_HEALTHY, level, pos)
                    && !FarmerCropCompatRegistry.isExistingSoil(SoilType.FERTILIZED_STABLE, level, pos);
            // Tilled rich soil = compat AND farmland (FD rich_soil_farmland is a FarmBlock subclass).
            case RICH_SOIL_TILLED -> soilIsFarmland && soilIsCompat;
            // Untilled rich soil = compat AND NOT farmland (FD rich_soil is a dirt-type, not FarmBlock).
            case RICH_SOIL -> soilIsCompat && !soilIsFarmland;
            // Feeding is its own target; the soil itself only has to be tilled.
            case FERTILIZED_NUTRIENTS, FERTILIZED_CROP -> soilIsFarmland;
            // Fertilized variants — delegate to the provider (direct block identity check).
            case FERTILIZED_RICH, FERTILIZED_HEALTHY, FERTILIZED_STABLE ->
                    FarmerCropCompatRegistry.isExistingSoil(desired, level, pos);
            default -> false;
        };
    }

    /**
     * True if the cell's assigned seed is compatible with its painted soil type.
     * AUTO / NONE / PROTECTED seeds skip the check (AUTO lets the farmer pick any compatible seed at plant time).
     */
    private static boolean seedMatchesSoil(ServerLevel level, PlannedCell cell) {
        String seed = cell.seedAssignment();
        if (seed == null || SeedAssignment.AUTO.equals(seed)) return true;
        ResourceLocation rl;
        try {
            //? if >=1.21 {
            rl = ResourceLocation.parse(seed);
            //?} else {
            /*rl = new ResourceLocation(seed);
            *///?}
        } catch (Exception e) { return true; }
        Item seedItem = BuiltInRegistries.ITEM.get(rl);
        if (seedItem == null) return true;
        java.util.Set<SoilType> compatible = CropProductResolver.get(level).getCompatibleSoils(seedItem);
        return compatible.contains(cell.desiredSoil());
    }

    /** The cell's specific seed as a stack, or EMPTY for AUTO / NONE / unresolved assignments. */
    private static ItemStack assignedSeedStack(PlannedCell cell) {
        String seed = cell.seedAssignment();
        if (seed == null || SeedAssignment.AUTO.equals(seed) || SeedAssignment.NONE.equals(seed)) return ItemStack.EMPTY;
        ResourceLocation rl;
        try {
            //? if >=1.21 {
            rl = ResourceLocation.parse(seed);
            //?} else {
            /*rl = new ResourceLocation(seed);
            *///?}
        } catch (Exception e) { return ItemStack.EMPTY; }
        Item seedItem = BuiltInRegistries.ITEM.get(rl);
        return seedItem == null ? ItemStack.EMPTY : new ItemStack(seedItem);
    }

    /**
     * True if the cell's assigned seed is a surface water crop (planted on top of the water source,
     * at soilPos.above()) rather than submerged in it. AUTO / NONE / unresolved seeds are not.
     */
    private static boolean plantsOnWaterSurface(ServerLevel level, PlannedCell cell) {
        String seed = cell.seedAssignment();
        if (seed == null || SeedAssignment.AUTO.equals(seed) || SeedAssignment.NONE.equals(seed)) return false;
        ResourceLocation rl;
        try {
            //? if >=1.21 {
            rl = ResourceLocation.parse(seed);
            //?} else {
            /*rl = new ResourceLocation(seed);
            *///?}
        } catch (Exception e) { return false; }
        Item seedItem = BuiltInRegistries.ITEM.get(rl);
        if (seedItem == null) return false;
        return FarmerCropCompatRegistry.plantsOnWaterSurface(new ItemStack(seedItem));
    }

    private static Iterable<BlockPos> harvestCandidatesNear(ServerLevel level, BlockPos cropPos) {
        ArrayList<BlockPos> candidates = new ArrayList<>(6);
        candidates.add(cropPos);
        // Stacked crops: FD tomatoes grow a TomatoVineBlock (CropBlock) one block above the
        // BuddingTomatoBlock base. YH tea is a DoubleCropBlock with an upper half. Without scanning
        // up, the fruiting/perennial part is invisible to the farmer.
        candidates.add(cropPos.above());
        // Crop columns (trellis poles, climbing crops): every segment above the first two.
        for (int dy = 2; dy < FarmerCropCompatRegistry.MAX_COLUMN_HEIGHT; dy++) {
            BlockPos segment = cropPos.above(dy);
            if (!FarmerCropCompatRegistry.isColumnBlock(level.getBlockState(segment))) break;
            candidates.add(segment);
        }
        BlockState state = level.getBlockState(cropPos);
        if (state.getBlock() instanceof StemBlock || state.getBlock() instanceof AttachedStemBlock
                || FarmerCropCompatRegistry.spreadsFruit(state)) {
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                candidates.add(cropPos.relative(dir));
            }
        }
        return candidates;
    }

    private static boolean isHarvestTargetValid(ServerLevel level, BlockPos pos, BlockState state, FarmBlueprint blueprint) {
        if (blueprint.isProtected(pos)) return false;
        if (FarmerCropCompatRegistry.skipsHarvest(state)) return false;
        if (state.getBlock() instanceof CropBlock crop) {
            // Walk down up to 2 blocks to find a planned soil — catches stacked crops like FD tomato
            // vines that sit one block above the budding base (which itself sits above the soil).
            if (findPlannedSoilBelow(blueprint, pos, 2) == null) return false;
            return crop.isMaxAge(state);
        }
        if (FarmerCropCompatRegistry.shouldPartialHarvest(state)) {
            return findPlannedSoilBelow(blueprint, FarmerCropCompatRegistry.columnBase(level, pos), 2) != null;
        }
        if (isGenericMatureCrop(state)) {
            return findPlannedSoilBelow(blueprint, pos, 2) != null;
        }
        if (state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN)) {
            return isPlannedOrAdjacentSoil(blueprint, pos.below()) && hasAdjacentStem(level, pos);
        }
        if (FarmerCropCompatRegistry.isSpreadFruit(level, pos, state)) {
            return isPlannedOrAdjacentSoil(blueprint, pos.below());
        }
        return false;
    }

    /**
     * Whether a crop is ripe, by the same rules the harvest engine uses: a vanilla crop at its
     * max age, or the generic age fallback below. Excludes crops their compat provider harvests
     * some other way. Callers outside a Field Post plan should scope it to crops on farmland.
     */
    public static boolean isMatureCrop(BlockState state) {
        if (FarmerCropCompatRegistry.skipsHarvest(state)) return false;
        if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
        return isGenericMatureCrop(state);
    }

    /**
     * Generic fallback for modded crops with no compat provider (TFC, Farm & Charm, ...): any
     * block with an integer "age" property at its max value counts as a mature, fully-harvestable
     * crop. Only consulted for blocks over planned cells, so the plan scoping keeps this away from
     * wild vegetation. Blocks whose age property doesn't mean ripeness (stems, column plants,
     * fire, chorus) are excluded; vanilla CropBlocks and compat partial-harvest crops are decided
     * by their own paths before this one.
     */
    static boolean isGenericMatureCrop(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof CropBlock || block instanceof StemBlock || block instanceof AttachedStemBlock) return false;
        // Column segments are only ever picked through their compat provider, never broken.
        if (FarmerCropCompatRegistry.isColumnBlock(state)) return false;
        if (state.is(Blocks.SUGAR_CANE) || state.is(Blocks.CACTUS)
                || state.is(Blocks.BAMBOO) || state.is(Blocks.BAMBOO_SAPLING)
                || state.is(Blocks.KELP) || state.is(Blocks.TWISTING_VINES) || state.is(Blocks.WEEPING_VINES)
                || state.is(Blocks.CAVE_VINES) || state.is(Blocks.CHORUS_FLOWER)
                || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) {
            return false;
        }
        for (net.minecraft.world.level.block.state.properties.Property<?> property : state.getProperties()) {
            if (property instanceof net.minecraft.world.level.block.state.properties.IntegerProperty age
                    && "age".equals(age.getName())) {
                int max = 0;
                for (Integer v : age.getPossibleValues()) max = Math.max(max, v);
                return max > 0 && state.getValue(age) >= max;
            }
        }
        return false;
    }

    private static BlockPos findPlannedSoilBelow(FarmBlueprint blueprint, BlockPos pos, int maxDepth) {
        for (int dy = 1; dy <= maxDepth; dy++) {
            BlockPos candidate = pos.below(dy);
            if (blueprint.containsSoil(candidate)) return candidate;
        }
        return null;
    }

    private static boolean hasAdjacentStem(ServerLevel level, BlockPos fruitPos) {
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockState adjacent = level.getBlockState(fruitPos.relative(dir));
            if (adjacent.getBlock() instanceof StemBlock || adjacent.getBlock() instanceof AttachedStemBlock) return true;
        }
        return false;
    }

    private static boolean isWaterPlaceable(BlockState state) {
        // Player asked for water here — place it unless the block is physically impossible to remove
        // (bedrock, barriers, command blocks, etc.).
        if (state.isAir()) return true;
        // Destroy speed of -1 marks vanilla "unbreakable" blocks (bedrock, barrier, command_block, structure_block, ...).
        return state.getDestroySpeed(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO) >= 0;
    }

    private static boolean canClearTillObstruction(BlockState state) {
        if (state.isAir()) return true;
        if (state.getBlock() instanceof CropBlock || state.getBlock() instanceof StemBlock) return false;
        if (state.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock) return true;
        if (state.is(net.minecraft.tags.BlockTags.LOGS)) return true;
        return isRemovableWeed(state);
    }

    private static boolean hasNearbyWater(ServerLevel level, BlockPos soilPos) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if ((dx * dx + dz * dz) > 16) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = soilPos.offset(dx, dy, dz);
                    if (level.getFluidState(p).is(FluidTags.WATER)) return true;
                }
            }
        }
        return false;
    }

    private static boolean isRemovableWeed(BlockState state) {
        if (state.isAir()) return false;
        //? if >=1.21 {
        return state.is(Blocks.SHORT_GRASS)
        //?} else {
        /*return state.is(Blocks.GRASS)
        *///?}
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.DEAD_BUSH)
                || state.is(Blocks.SNOW)
                || FarmerRemovableWeedCompatRegistry.isRemovableWeed(state);
    }

    private static boolean isPlannedOrAdjacentSoil(FarmBlueprint blueprint, BlockPos pos) {
        if (blueprint.containsSoil(pos)) return true;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (blueprint.containsSoil(pos.offset(dx, 0, dz))) return true;
            }
        }
        return false;
    }

    private record ComposterKey(String dimensionId, long centerKey, int horizontalRadius, int verticalRadius) {}

    private record FarmKey(String dimensionId, long anchorKey, long cellPlanSignature) {}

    private record ComposterSnapshot(List<BlockPos> composters, long expiresAt) {
        boolean validAt(long gameTime) {
            return gameTime <= expiresAt;
        }

        @Nullable BlockPos nearestTo(VillagerEntityMCA villager) {
            return HarvestWorkIndex.nearestTo(villager, composters, pos -> true);
        }

        List<BlockPos> byDistanceTo(VillagerEntityMCA villager) {
            ArrayList<BlockPos> ordered = new ArrayList<>(composters);
            ordered.sort((a, b) -> Double.compare(
                    villager.distanceToSqr(a.getX() + 0.5, a.getY() + 0.5, a.getZ() + 0.5),
                    villager.distanceToSqr(b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5)
            ));
            return List.copyOf(ordered);
        }
    }

    static final class FarmSnapshot {
        static final FarmSnapshot EMPTY = new FarmSnapshot(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), Long.MIN_VALUE);

        private final List<BlockPos> harvestTargets;
        private final List<BlockPos> plantTargets;
        private final List<BlockPos> tillTargets;
        private final List<BlockPos> hydratedTillTargets;
        private final List<BlockPos> waterTargets;
        private final List<BlockPos> groomTargets;
        private final List<BlockPos> supportTargets;
        private final List<BlockPos> ropeTargets;
        private final List<BlockPos> fertilizeTargets;
        private final long expiresAt;

        private FarmSnapshot(List<BlockPos> harvestTargets, List<BlockPos> plantTargets,
                             List<BlockPos> tillTargets, List<BlockPos> hydratedTillTargets,
                             List<BlockPos> waterTargets, List<BlockPos> groomTargets,
                             List<BlockPos> supportTargets, List<BlockPos> ropeTargets,
                             List<BlockPos> fertilizeTargets, long expiresAt) {
            this.supportTargets = supportTargets;
            this.ropeTargets = ropeTargets;
            this.fertilizeTargets = fertilizeTargets;
            this.harvestTargets = harvestTargets;
            this.plantTargets = plantTargets;
            this.tillTargets = tillTargets;
            this.hydratedTillTargets = hydratedTillTargets;
            this.waterTargets = waterTargets;
            this.groomTargets = groomTargets;
            this.expiresAt = expiresAt;
        }

        boolean validAt(long gameTime) {
            return gameTime <= expiresAt;
        }

        @Nullable BlockPos nearestHarvestTarget(VillagerEntityMCA villager, Predicate<BlockPos> filter) {
            return nearestTo(villager, harvestTargets, filter);
        }

        @Nullable BlockPos nearestPlantTarget(VillagerEntityMCA villager, Predicate<BlockPos> filter) {
            return nearestTo(villager, plantTargets, filter);
        }

        @Nullable BlockPos nearestTillTarget(VillagerEntityMCA villager, boolean preferHydrated, Predicate<BlockPos> filter) {
            BlockPos hydrated = preferHydrated ? nearestTo(villager, hydratedTillTargets, filter) : null;
            if (hydrated != null) return hydrated;
            return nearestTo(villager, tillTargets, filter);
        }

        @Nullable BlockPos nearestWaterTarget(VillagerEntityMCA villager, Predicate<BlockPos> filter) {
            return nearestTo(villager, waterTargets, filter);
        }

        int harvestTargetCount() {
            return harvestTargets.size();
        }

        int plantTargetCount() {
            return plantTargets.size();
        }

        int tillTargetCount() {
            return tillTargets.size();
        }

        int waterTargetCount() {
            return waterTargets.size();
        }

        int groomTargetCount() {
            return groomTargets.size();
        }

        List<BlockPos> supportTargets() {
            return supportTargets;
        }

        int ropeTargetCount() {
            return ropeTargets.size();
        }

        @Nullable BlockPos nearestSupportTarget(VillagerEntityMCA villager, Predicate<BlockPos> filter) {
            return nearestTo(villager, supportTargets, filter);
        }

        @Nullable BlockPos nearestRopeTarget(VillagerEntityMCA villager, Predicate<BlockPos> filter) {
            return nearestTo(villager, ropeTargets, filter);
        }

        int fertilizeTargetCount() {
            return fertilizeTargets.size();
        }

        List<BlockPos> fertilizeTargets() {
            return fertilizeTargets;
        }

        @Nullable BlockPos nearestFertilizeTarget(VillagerEntityMCA villager, Predicate<BlockPos> filter) {
            return nearestTo(villager, fertilizeTargets, filter);
        }

        boolean hasWaterTargets() {
            return !waterTargets.isEmpty();
        }

        @Nullable BlockPos nearestGroomTarget(VillagerEntityMCA villager, Predicate<BlockPos> filter) {
            return nearestTo(villager, groomTargets, filter);
        }
    }

    private static @Nullable BlockPos nearestTo(VillagerEntityMCA villager, List<BlockPos> candidates, Predicate<BlockPos> filter) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos candidate : candidates) {
            if (!filter.test(candidate)) continue;
            double dist = villager.distanceToSqr(candidate.getX() + 0.5, candidate.getY() + 0.5, candidate.getZ() + 0.5);
            if (dist < bestDist) {
                bestDist = dist;
                best = candidate;
            }
        }
        return best;
    }
}
