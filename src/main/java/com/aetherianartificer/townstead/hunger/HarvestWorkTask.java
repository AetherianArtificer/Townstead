package com.aetherianartificer.townstead.hunger;

import com.aetherianartificer.townstead.Townstead;
import com.aetherianartificer.townstead.TownsteadConfig;
import com.aetherianartificer.townstead.switchboard.Switchboard;
import com.aetherianartificer.townstead.work.WorkBuildingNav;
import com.aetherianartificer.townstead.work.WorkMovement;
import com.aetherianartificer.townstead.work.WorkNavigationMetrics;
import com.aetherianartificer.townstead.work.WorkNavigationResult;
import com.aetherianartificer.townstead.work.WorkSiteView;
import com.aetherianartificer.townstead.work.WorkTarget;
import com.aetherianartificer.townstead.work.WorkTaskAdapter;
import com.aetherianartificer.townstead.work.WorkTargetFailures;
import com.aetherianartificer.townstead.work.WorkPathing;
import com.aetherianartificer.townstead.work.WorkTargetProgress;
import com.aetherianartificer.townstead.fatigue.FatigueData;
import com.aetherianartificer.townstead.villager.ProfessionProgress;
import com.aetherianartificer.townstead.villager.TownsteadVillager;
import com.aetherianartificer.townstead.villager.TownsteadVillagers;
//? if forge {
/*import com.aetherianartificer.townstead.TownsteadNetwork;
*///?}
import com.aetherianartificer.townstead.compat.farming.FarmerCropCompatRegistry;
import com.aetherianartificer.townstead.compat.farming.FarmerHarvestToolCompatRegistry;
import com.aetherianartificer.townstead.compat.farming.FarmerRemovableWeedCompatRegistry;
import com.aetherianartificer.townstead.compat.farming.FarmerStockDroppableCompatRegistry;
import com.aetherianartificer.townstead.farming.cellplan.PlannedCell;
import com.aetherianartificer.townstead.hunger.farm.FarmBlueprint;
import com.google.common.collect.ImmutableMap;
import com.aetherianartificer.townstead.work.WorkTaskDeclarations;
import com.aetherianartificer.townstead.profession.def.WorkTaskTypes;
import com.aetherianartificer.townstead.profession.ProfessionSites;
import com.aetherianartificer.townstead.storage.PhysicalStorageDelivery;
import com.aetherianartificer.townstead.storage.StorageRoles;
import com.aetherianartificer.townstead.storage.StorageUse;
import com.aetherianartificer.townstead.storage.WorksiteStorageIndex;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.brain.VillagerBrain;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
//? if neoforge {
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.PacketDistributor;
//?} else if forge {
/*import net.minecraftforge.common.Tags;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

public class HarvestWorkTask extends Behavior<VillagerEntityMCA> implements WorkTaskAdapter {
    private static final Logger LOGGER = LoggerFactory.getLogger(Townstead.MOD_ID + "/HarvestWorkTask");
    private static final int ANCHOR_SEARCH_RADIUS = 24;
    private static final int VERTICAL_RADIUS = 3;
    private static final float WALK_SPEED_HARVEST = 0.66f;
    private static final float WALK_SPEED_NORMAL = 0.52f;
    private static final int CLOSE_ENOUGH = 1;
    private static final int MAX_DURATION = 1200;
    private static final int NATURAL_RETURN_PADDING = 8;
    private static final int TARGET_SCAN_INTERVAL = 20;
    private static final int HARVEST_CLUSTER_RADIUS = 6;
    private static final int HARVEST_CLUSTER_STICK_TICKS = 200;
    private static final int TARGET_STUCK_TICKS = 60;
    private static final int TARGET_BLACKLIST_TICKS = 200;
    private static final int REQUEST_RANGE = 24;
    private static final int REQUEST_INITIAL_DELAY_TICKS = 1200;
    private static final int BLUEPRINT_REPLAN_INTERVAL = 1200;
    private static final int STOCK_MIN_INTERVAL_TICKS = 400;

    private enum ActionType { NONE, RETURN, HARVEST, PLANT, TILL, GROOM, FETCH_WATER, PLACE_WATER, STOCK, BUILD_SUPPORT, ROPE, FERTILIZE }

    private ActionType actionType = ActionType.NONE;
    private BlockPos targetPos;
    private BlockPos farmAnchor;
    private com.aetherianartificer.townstead.block.FieldPostBlockEntity cachedFieldPost;
    private FarmBlueprint farmBlueprint;
    private int actionCooldown;
    private long nextAcquireTick;
    private long nextTargetScanTick;
    private long nextGroomScanTick;
    private long nextBlueprintPlanTick;
    private long lastCellPlanSignature; // forces blueprint rebuild when the cell plan changes
    private long lastStockTick = Long.MIN_VALUE;

    private BlockPos cachedHarvestTarget;
    private BlockPos cachedPlantTarget;
    private BlockPos cachedTillTarget;
    private BlockPos cachedWaterTarget;
    private BlockPos cachedGroomTarget;
    private BlockPos cachedSupportTarget;
    private BlockPos cachedRopeTarget;
    private BlockPos cachedFertilizeTarget;
    /** A trellis cell still lacks a segment and the farmer carries no support item for it. */
    private boolean cachedSupportWanted;
    private boolean cachedHasHoe;
    private boolean cachedHasSeed;
    private boolean cachedHasWaterBucket;
    private int cachedSeedCount;
    private long cachedInventoryTick;

    private final Map<Long, Long> recentlyWorkedCells = new HashMap<>();
    private final WorkTargetProgress targetProgress = new WorkTargetProgress();
    private final WorkTargetFailures targetFailures = new WorkTargetFailures();
    private final WorkTargetProgress worksiteTargetProgress = new WorkTargetProgress();
    private final WorkTargetFailures worksiteTargetFailures = new WorkTargetFailures();
    private BlockPos currentWorksiteTarget;

    private HungerData.FarmBlockedReason blockedReason = HungerData.FarmBlockedReason.NONE;
    private long nextRequestTick;
    private long nextDebugTick;
    private BlockPos lastHarvestPos;
    private long lastHarvestTick = Long.MIN_VALUE;

    public HarvestWorkTask() {
        super(ImmutableMap.of(
                MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED
        ), MAX_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, VillagerEntityMCA villager) {
        if (!Switchboard.get(TownsteadConfig.ENABLE_FARM_ASSIST)) return false;
        if (townstead$isFatigueGated(villager)) return false;
        VillagerBrain<?> brain = villager.getVillagerBrain();
        if (!WorkTaskDeclarations.permitsTask(villager, WorkTaskTypes.HARVEST)) return false;
        if (brain.isPanicking() || villager.getLastHurtByMob() != null) return false;
        if (townstead$getCurrentScheduleActivity(villager) != Activity.WORK) return false;
        BlockPos anchor = townstead$findWorkAnchor(level, villager);
        return anchor != null;
    }

    @Override
    protected void start(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (!WorkTaskDeclarations.permitsTask(villager, WorkTaskTypes.HARVEST)) return;
        actionType = ActionType.NONE;
        targetPos = null;
        farmAnchor = townstead$findWorkAnchor(level, villager);
        actionCooldown = 0;
        if (nextAcquireTick < gameTime) nextAcquireTick = 0;
        nextTargetScanTick = 0;
        nextGroomScanTick = 0;
        nextBlueprintPlanTick = 0;
        targetProgress.reset();
        townstead$resetWorksiteTargeting();
        cachedInventoryTick = -1;
        nextRequestTick = 0;
        farmBlueprint = null;
        lastHarvestPos = null;
        lastHarvestTick = Long.MIN_VALUE;
        townstead$refreshBlueprintIfNeeded(level, villager, gameTime, true);
        townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NONE);
        townstead$acquireTarget(level, villager, gameTime, true);
    }

    @Override
    protected void tick(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        debugTick(level, villager, gameTime);

        // Approach zone if far from worksite
        if (farmAnchor != null && !villager.blockPosition().closerThan(farmAnchor, townstead$farmRadius())) {
            BlockPos worksiteTarget = townstead$currentOrNewWorksiteTarget(gameTime);
            if (worksiteTarget == null) {
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.UNREACHABLE);
                nextAcquireTick = gameTime + townstead$idleBackoffTicks(villager);
                townstead$maybeAnnounceRequest(level, villager, gameTime);
                return;
            }
            WorkNavigationResult navResult = WorkMovement.tickMoveToTarget(
                    villager,
                    WorkTarget.zonePoint(worksiteTarget, farmAnchor, "approach"),
                    WALK_SPEED_NORMAL,
                    CLOSE_ENOUGH,
                    (CLOSE_ENOUGH + 1) * (CLOSE_ENOUGH + 1),
                    worksiteTargetProgress,
                    worksiteTargetFailures,
                    gameTime,
                    TARGET_STUCK_TICKS,
                    2,
                    TARGET_BLACKLIST_TICKS
            );
            if (navResult == WorkNavigationResult.MOVING) {
                townstead$maybeAnnounceRequest(level, villager, gameTime);
                return;
            }
            if (navResult == WorkNavigationResult.ARRIVED) {
                currentWorksiteTarget = null;
            } else if (navResult == WorkNavigationResult.BLOCKED) {
                currentWorksiteTarget = null;
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.UNREACHABLE);
                nextAcquireTick = gameTime + townstead$idleBackoffTicks(villager);
                townstead$maybeAnnounceRequest(level, villager, gameTime);
                return;
            }
        }

        if (!WorkTaskDeclarations.permitsTask(villager, WorkTaskTypes.HARVEST)) {
            townstead$clearMovementIntent(villager);
            return;
        }
        if (farmAnchor == null) {
            farmAnchor = townstead$findWorkAnchor(level, villager);
            if (farmAnchor == null) {
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NO_VALID_TARGET);
                return;
            }
            nextBlueprintPlanTick = 0;
        }
        townstead$refreshBlueprintIfNeeded(level, villager, gameTime, false);

        if (actionCooldown > 0) {
            actionCooldown--;
            townstead$maybeAnnounceRequest(level, villager, gameTime);
            return;
        }
        if (gameTime < nextAcquireTick) {
            townstead$maybeAnnounceRequest(level, villager, gameTime);
            return;
        }

        if (targetPos == null || !townstead$isTargetStillValid(level, villager, gameTime)) {
            townstead$acquireTarget(level, villager, gameTime, true);
            if (targetPos == null) {
                townstead$clearMovementIntent(villager);
                townstead$maybeAnnounceRequest(level, villager, gameTime);
                return;
            }
        }

        WorkNavigationResult moveResult = WorkMovement.tickMoveToTarget(
                villager,
                activeWorkTarget(level, villager),
                navigationWalkSpeed(level, villager),
                navigationCloseEnough(level, villager),
                navigationArrivalDistanceSq(level, villager),
                targetProgress,
                targetFailures,
                gameTime,
                TARGET_STUCK_TICKS,
                townstead$pathfailMaxRetries(),
                TARGET_BLACKLIST_TICKS
        );
        if (moveResult == WorkNavigationResult.MOVING) {
            townstead$maybeAnnounceRequest(level, villager, gameTime);
            return;
        }
        if (moveResult == WorkNavigationResult.BLOCKED) {
            if (targetPos != null && targetFailures.isBlacklisted(targetPos, gameTime)) {
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.UNREACHABLE);
            }
            actionType = ActionType.NONE;
            targetPos = null;
            townstead$clearMovementIntent(villager);
            nextAcquireTick = gameTime + townstead$idleBackoffTicks(villager);
            townstead$resetPathTracking();
            townstead$maybeAnnounceRequest(level, villager, gameTime);
            return;
        }

        switch (actionType) {
            case RETURN -> {}
            case HARVEST -> townstead$doHarvest(level, villager, gameTime);
            case PLANT -> townstead$doPlant(level, villager, targetPos, gameTime);
            case TILL -> townstead$doTill(level, villager, targetPos, gameTime);
            case GROOM -> townstead$doGroom(level, villager, targetPos, gameTime);
            case BUILD_SUPPORT -> townstead$doBuildSupport(level, villager, targetPos, gameTime);
            case ROPE -> townstead$doRope(level, villager, targetPos, gameTime);
            case FERTILIZE -> townstead$doFertilize(level, villager, targetPos, gameTime);
            case FETCH_WATER -> townstead$doFetchWater(level, villager, targetPos);
            case PLACE_WATER -> townstead$doPlaceWater(level, villager, targetPos, gameTime);
            case STOCK -> {
                if (townstead$doStock(level, villager, false)) {
                    lastStockTick = gameTime;
                }
            }
            default -> {}
        }

        actionCooldown = 10;
        townstead$clearTargetRetry(targetPos);
        townstead$acquireTarget(level, villager, gameTime, false);
        townstead$maybeAnnounceRequest(level, villager, gameTime);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (!Switchboard.get(TownsteadConfig.ENABLE_FARM_ASSIST)) return false;
        if (townstead$isFatigueGated(villager)) return false;
        VillagerBrain<?> brain = villager.getVillagerBrain();
        if (!WorkTaskDeclarations.permitsTask(villager, WorkTaskTypes.HARVEST)) return false;
        if (brain.isPanicking() || villager.getLastHurtByMob() != null) return false;
        if (townstead$getCurrentScheduleActivity(villager) != Activity.WORK) return false;
        if (farmAnchor != null && HarvestWorkIndex.isComposter(level.getBlockState(farmAnchor))) {
            return true;
        }
        farmAnchor = townstead$findWorkAnchor(level, villager);
        return farmAnchor != null;
    }

    @Override
    protected void stop(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (farmAnchor != null
                && Switchboard.get(TownsteadConfig.ENABLE_CONTAINER_SOURCING)
                && townstead$getCurrentScheduleActivity(villager) != Activity.WORK) {
            townstead$doStock(level, villager, true);
        }
        actionType = ActionType.NONE;
        targetPos = null;
        farmAnchor = null;
        actionCooldown = 0;
        nextAcquireTick = 0;
        nextTargetScanTick = 0;
        nextGroomScanTick = 0;
        nextBlueprintPlanTick = 0;
        cachedInventoryTick = -1;
        nextRequestTick = 0;
        farmBlueprint = null;
        lastHarvestPos = null;
        lastHarvestTick = Long.MIN_VALUE;
        recentlyWorkedCells.clear();
        targetFailures.reset();
        townstead$resetWorksiteTargeting();
        townstead$clearMovementIntent(villager);
        townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NONE);
    }

    @Override
    public WorkSiteView activeWorkSite(ServerLevel level, VillagerEntityMCA villager) {
        return farmAnchor == null ? null : WorkSiteView.zone(
                farmAnchor, townstead$farmRadius(), VERTICAL_RADIUS,
                com.aetherianartificer.townstead.work.site.Worksites.of(level, farmAnchor));
    }

    @Override
    public WorkTarget activeWorkTarget(ServerLevel level, VillagerEntityMCA villager) {
        if (currentWorksiteTarget != null && farmAnchor != null
                && !villager.blockPosition().closerThan(farmAnchor, townstead$farmRadius())) {
            return WorkTarget.zonePoint(currentWorksiteTarget, farmAnchor, "approach");
        }
        if (targetPos == null) return null;
        // A segment high on a trellis pole or climbing crop is worked from the ground.
        BlockPos standTarget = (actionType == ActionType.HARVEST || actionType == ActionType.PLANT
                || actionType == ActionType.BUILD_SUPPORT || actionType == ActionType.ROPE)
                ? FarmerCropCompatRegistry.columnBase(level, targetPos)
                : targetPos;
        return WorkTarget.zonePoint(standTarget, farmAnchor, actionType.name().toLowerCase());
    }

    @Override
    public float navigationWalkSpeed(ServerLevel level, VillagerEntityMCA villager) {
        return actionType == ActionType.HARVEST ? WALK_SPEED_HARVEST : WALK_SPEED_NORMAL;
    }

    @Override
    public int navigationCloseEnough(ServerLevel level, VillagerEntityMCA villager) {
        return CLOSE_ENOUGH;
    }

    @Override
    public double navigationArrivalDistanceSq(ServerLevel level, VillagerEntityMCA villager) {
        return (CLOSE_ENOUGH + 1) * (CLOSE_ENOUGH + 1);
    }

    @Override
    public String navigationState(ServerLevel level, VillagerEntityMCA villager) {
        return actionType.name();
    }

    @Override
    public String navigationBlockedState(ServerLevel level, VillagerEntityMCA villager) {
        return blockedReason.name();
    }

    private void townstead$acquireTarget(ServerLevel level, VillagerEntityMCA villager, long gameTime, boolean forceScan) {
        if (farmAnchor == null) {
            farmAnchor = townstead$findWorkAnchor(level, villager);
        }
        if (farmAnchor == null) {
            actionType = ActionType.NONE;
            targetPos = null;
            townstead$clearMovementIntent(villager);
            townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NO_VALID_TARGET);
            return;
        }

        townstead$restockBasics(level, villager);
        townstead$refreshBlueprintIfNeeded(level, villager, gameTime, false);
        if (cachedFieldPost == null) {
            actionType = ActionType.NONE;
            targetPos = null;
            townstead$clearMovementIntent(villager);
            townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NO_FIELD_POST);
            nextAcquireTick = gameTime + townstead$idleBackoffTicks(villager);
            return;
        }
        townstead$refreshInventoryCache(villager, gameTime);
        if (forceScan || gameTime >= nextTargetScanTick) {
            townstead$refreshTargetCache(level, villager, gameTime);
            nextTargetScanTick = gameTime + TARGET_SCAN_INTERVAL;
        }
        FarmerPersonalityProfile profile = townstead$profile(villager);

        int farmRadius = townstead$farmRadius();
        double returnDistSq = villager.distanceToSqr(farmAnchor.getX() + 0.5, farmAnchor.getY() + 0.5, farmAnchor.getZ() + 0.5);
        if (returnDistSq > (double) (farmRadius + NATURAL_RETURN_PADDING) * (farmRadius + NATURAL_RETURN_PADDING)) {
            actionType = ActionType.RETURN;
            targetPos = farmAnchor;
            townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.OUT_OF_SCOPE);
            return;
        }

        // Proximity-weighted priority. Score = distance + priority * PROX_PENALTY.
        // Priorities: harvest 0, water 1, plant 2, till 3, groom 4. The farmer prefers to finish
        // local work (even if lower priority) before walking across the farm for a higher-priority
        // task, unless that task is also reasonably close.
        final double PROX_PENALTY = 3.0;
        double bestScore = Double.MAX_VALUE;
        BlockPos bestTarget = null;
        ActionType bestAction = null;

        if (cachedHarvestTarget != null) {
            double s = villager.distanceToSqr(cachedHarvestTarget.getX() + 0.5, cachedHarvestTarget.getY() + 0.5, cachedHarvestTarget.getZ() + 0.5);
            s = Math.sqrt(s) + 0 * PROX_PENALTY;
            if (s < bestScore) { bestScore = s; bestTarget = cachedHarvestTarget; bestAction = ActionType.HARVEST; }
        }
        BlockPos fetchSource = null;
        if (cachedWaterTarget != null) {
            double s = Math.sqrt(villager.distanceToSqr(cachedWaterTarget.getX() + 0.5, cachedWaterTarget.getY() + 0.5, cachedWaterTarget.getZ() + 0.5));
            if (!cachedHasWaterBucket) {
                fetchSource = townstead$findNearestWaterSource(level, villager, gameTime);
                if (fetchSource == null || townstead$findEmptyBucketSlot(villager.getInventory()) < 0) {
                    // can't fulfill water this cycle
                } else {
                    double fs = Math.sqrt(villager.distanceToSqr(fetchSource.getX() + 0.5, fetchSource.getY() + 0.5, fetchSource.getZ() + 0.5));
                    if (fs + 1 * PROX_PENALTY < bestScore) { bestScore = fs + 1 * PROX_PENALTY; bestTarget = fetchSource; bestAction = ActionType.FETCH_WATER; }
                }
            } else {
                if (s + 1 * PROX_PENALTY < bestScore) { bestScore = s + 1 * PROX_PENALTY; bestTarget = cachedWaterTarget; bestAction = ActionType.PLACE_WATER; }
            }
        }
        if (cachedHasSeed && cachedPlantTarget != null) {
            double s = Math.sqrt(villager.distanceToSqr(cachedPlantTarget.getX() + 0.5, cachedPlantTarget.getY() + 0.5, cachedPlantTarget.getZ() + 0.5));
            if (s + 2 * PROX_PENALTY < bestScore) { bestScore = s + 2 * PROX_PENALTY; bestTarget = cachedPlantTarget; bestAction = ActionType.PLANT; }
        }
        if (cachedHasHoe && cachedTillTarget != null) {
            double s = Math.sqrt(villager.distanceToSqr(cachedTillTarget.getX() + 0.5, cachedTillTarget.getY() + 0.5, cachedTillTarget.getZ() + 0.5));
            if (s + 3 * PROX_PENALTY < bestScore) { bestScore = s + 3 * PROX_PENALTY; bestTarget = cachedTillTarget; bestAction = ActionType.TILL; }
        }
        // Support building and rope rank with tilling: ground preparation, after planting.
        if (cachedSupportTarget != null) {
            double s = Math.sqrt(villager.distanceToSqr(cachedSupportTarget.getX() + 0.5, cachedSupportTarget.getY() + 0.5, cachedSupportTarget.getZ() + 0.5));
            if (s + 3 * PROX_PENALTY < bestScore) { bestScore = s + 3 * PROX_PENALTY; bestTarget = cachedSupportTarget; bestAction = ActionType.BUILD_SUPPORT; }
        }
        if (cachedRopeTarget != null) {
            double s = Math.sqrt(villager.distanceToSqr(cachedRopeTarget.getX() + 0.5, cachedRopeTarget.getY() + 0.5, cachedRopeTarget.getZ() + 0.5));
            if (s + 3 * PROX_PENALTY < bestScore) { bestScore = s + 3 * PROX_PENALTY; bestTarget = cachedRopeTarget; bestAction = ActionType.ROPE; }
        }
        // Feeding waits until the plan is set up: a fed crop ripens beside the farmer, and harvest
        // and replant there would otherwise always outrank tilling and planting farther off.
        boolean setupPending = (cachedHasHoe && cachedTillTarget != null)
                || (cachedHasSeed && cachedPlantTarget != null);
        if (cachedFertilizeTarget != null && !setupPending) {
            double s = Math.sqrt(villager.distanceToSqr(cachedFertilizeTarget.getX() + 0.5, cachedFertilizeTarget.getY() + 0.5, cachedFertilizeTarget.getZ() + 0.5));
            if (s + 3 * PROX_PENALTY < bestScore) { bestScore = s + 3 * PROX_PENALTY; bestTarget = cachedFertilizeTarget; bestAction = ActionType.FERTILIZE; }
        }
        if (cachedGroomTarget != null) {
            double s = Math.sqrt(villager.distanceToSqr(cachedGroomTarget.getX() + 0.5, cachedGroomTarget.getY() + 0.5, cachedGroomTarget.getZ() + 0.5));
            if (s + 4 * PROX_PENALTY < bestScore) { bestScore = s + 4 * PROX_PENALTY; bestTarget = cachedGroomTarget; bestAction = ActionType.GROOM; }
        }

        if (bestAction != null) {
            actionType = bestAction;
            targetPos = bestTarget;
            townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NONE);
            return;
        }

        // Nothing we can do? Flag the most relevant blocker for dialog. Seeds missing is the most
        // common complaint players can act on, so check that first.
        if (!cachedHasSeed && cachedPlantTarget != null) {
            actionType = ActionType.NONE;
            targetPos = null;
            townstead$clearMovementIntent(villager);
            townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NO_SEEDS);
            nextAcquireTick = gameTime + townstead$idleBackoffTicks(villager);
            return;
        }
        // Seeds in hand, but every one is out of season or wrong for the weather here.
        if (cachedHasSeed && cachedPlantTarget != null
                && townstead$seedsOnlyOutOfClimate(villager.getInventory(), level, cachedPlantTarget)) {
            actionType = ActionType.NONE;
            targetPos = null;
            townstead$clearMovementIntent(villager);
            townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.OUT_OF_SEASON);
            nextAcquireTick = gameTime + townstead$idleBackoffTicks(villager);
            return;
        }
        if (cachedTillTarget != null && !cachedHasHoe) {
            actionType = ActionType.NONE;
            targetPos = null;
            townstead$clearMovementIntent(villager);
            townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NO_TOOL);
            nextAcquireTick = gameTime + townstead$idleBackoffTicks(villager);
            return;
        }

        if (townstead$isInventoryMostlyFull(villager.getInventory())
                || (townstead$hasStockableOutput(villager.getInventory()) && (gameTime - lastStockTick) >= STOCK_MIN_INTERVAL_TICKS)) {
            actionType = ActionType.STOCK;
            BlockPos destination = townstead$stockDestination(level, villager, false);
            if (destination != null) {
                targetPos = destination;
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NONE);
                return;
            }
        }

        BlockPos nextAnchor = townstead$findAlternateWorkAnchor(level, villager, farmAnchor);
        if (nextAnchor != null) {
            farmAnchor = nextAnchor;
            nextBlueprintPlanTick = 0;
            nextTargetScanTick = 0;
            nextGroomScanTick = 0;
            targetProgress.reset();
            townstead$resetWorksiteTargeting();
            townstead$refreshBlueprintIfNeeded(level, villager, gameTime, true);
            townstead$refreshTargetCache(level, villager, gameTime);

            if (cachedHarvestTarget != null) {
                actionType = ActionType.HARVEST;
                targetPos = cachedHarvestTarget;
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NONE);
                return;
            }
            if (cachedHasSeed && cachedPlantTarget != null) {
                actionType = ActionType.PLANT;
                targetPos = cachedPlantTarget;
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NONE);
                return;
            }
            if (cachedHasSeed && cachedTillTarget != null) {
                actionType = ActionType.TILL;
                targetPos = cachedTillTarget;
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NONE);
                return;
            }
            if (cachedGroomTarget != null) {
                actionType = ActionType.GROOM;
                targetPos = cachedGroomTarget;
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NONE);
                return;
            }
        }

        actionType = ActionType.NONE;
        targetPos = null;
        townstead$clearMovementIntent(villager);
        // Checked last so a farmer who waits for stems still harvests and stocks everything else.
        townstead$setBlockedReason(level, villager, cachedSupportWanted
                ? HungerData.FarmBlockedReason.NO_SUPPORT
                : HungerData.FarmBlockedReason.NO_VALID_TARGET);
        nextAcquireTick = gameTime + townstead$idleBackoffTicks(villager);
    }

    private void townstead$refreshInventoryCache(VillagerEntityMCA villager, long gameTime) {
        if (cachedInventoryTick == gameTime) return;
        SimpleContainer inv = villager.getInventory();
        cachedHasHoe = townstead$hasHoe(inv);
        cachedSeedCount = townstead$countSeeds(inv);
        cachedHasSeed = cachedSeedCount > 0;
        cachedHasWaterBucket = townstead$findWaterBucketSlot(inv) >= 0;
        cachedInventoryTick = gameTime;
    }

    private void townstead$refreshTargetCache(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        HarvestWorkIndex.FarmSnapshot snapshot = HarvestWorkIndex.snapshot(level, farmAnchor, farmBlueprint);
        cachedHarvestTarget = townstead$findNearestMatureCrop(snapshot, villager, gameTime);
        cachedPlantTarget = townstead$findNearestPlantSpot(snapshot, level, villager, gameTime);
        cachedTillTarget = townstead$findNearestTillSpot(snapshot, villager, gameTime);
        cachedWaterTarget = snapshot.nearestWaterTarget(villager, pos -> !townstead$isBlacklisted(pos, gameTime));
        SimpleContainer targetInv = villager.getInventory();
        cachedSupportTarget = snapshot.nearestSupportTarget(villager,
                pos -> !townstead$isBlacklisted(pos, gameTime) && townstead$findSupportItemSlot(targetInv, level, pos) >= 0);
        cachedSupportWanted = cachedSupportTarget == null && !snapshot.supportTargets().isEmpty();
        cachedFertilizeTarget = snapshot.nearestFertilizeTarget(villager,
                pos -> !townstead$isBlacklisted(pos, gameTime)
                        && !townstead$isRecentlyWorked(pos, gameTime)
                        && townstead$findFertilizerSlot(targetInv, level, pos) >= 0);
        cachedRopeTarget = townstead$findRopeSlot(targetInv) < 0 ? null
                : snapshot.nearestRopeTarget(villager, pos -> !townstead$isBlacklisted(pos, gameTime));
        if (gameTime >= nextGroomScanTick) {
            cachedGroomTarget = townstead$findNearestGroomSpot(snapshot, villager, gameTime);
            nextGroomScanTick = gameTime + townstead$groomScanIntervalTicks();
        } else {
            cachedGroomTarget = null;
        }
        if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
            LOGGER.info(
                    "Farmer {} target cache: snapshot[h={},p={},t={},w={},g={}] chosen[h={},p={},t={},w={},g={}] inv[seeds={},hoe={},waterBucket={}]",
                    farmAnchor,
                    snapshot.harvestTargetCount(),
                    snapshot.plantTargetCount(),
                    snapshot.tillTargetCount(),
                    snapshot.waterTargetCount(),
                    snapshot.groomTargetCount(),
                    cachedHarvestTarget,
                    cachedPlantTarget,
                    cachedTillTarget,
                    cachedWaterTarget,
                    cachedGroomTarget,
                    cachedSeedCount,
                    cachedHasHoe,
                    cachedHasWaterBucket
            );
        }
    }

    private void townstead$resetPathTracking() {
        targetProgress.reset();
    }

    private void townstead$resetWorksiteTargeting() {
        currentWorksiteTarget = null;
        worksiteTargetProgress.reset();
        worksiteTargetFailures.reset();
    }

    @Nullable
    private BlockPos townstead$currentOrNewWorksiteTarget(long gameTime) {
        if (farmAnchor == null) return null;
        if (currentWorksiteTarget != null
                && !worksiteTargetFailures.isBlacklisted(currentWorksiteTarget, gameTime)) {
            return currentWorksiteTarget;
        }
        currentWorksiteTarget = worksiteTargetFailures.isBlacklisted(farmAnchor, gameTime) ? null : farmAnchor;
        return currentWorksiteTarget;
    }

    private void townstead$clearTargetRetry(BlockPos pos) {
        targetFailures.clear(pos);
    }

    private void townstead$clearMovementIntent(VillagerEntityMCA villager) {
        WorkPathing.clearMovementIntent(villager);
    }

    private boolean townstead$isTargetStillValid(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (targetPos == null || farmAnchor == null) return false;
        if (townstead$isBlacklisted(targetPos, gameTime)) return false;

        BlockState state = level.getBlockState(targetPos);
        return switch (actionType) {
            case RETURN -> townstead$isInsideFarmRadius(targetPos);
            case HARVEST -> townstead$isHarvestTargetValid(level, targetPos, state);
            case PLANT -> townstead$isPlantTargetValid(level, targetPos, state);
            case TILL -> townstead$isPlannedSoil(targetPos) && townstead$isTillable(level, targetPos, gameTime);
            // Weeds usually stand on a planned cell (check below), but a dead water crop sits IN
            // the planned WATER cell itself — accept both placements.
            case GROOM -> (townstead$isPlannedOrAdjacentSoil(targetPos.below()) || townstead$isPlannedSoil(targetPos))
                    && isRemovableWeed(state);
            case BUILD_SUPPORT -> townstead$isSupportTargetValid(level, targetPos, state)
                    && townstead$findSupportItemSlot(villager.getInventory(), level, targetPos) >= 0;
            case ROPE -> townstead$columnCell(level, targetPos) != null
                    && FarmerCropCompatRegistry.needsRope(level, targetPos, state)
                    && townstead$findRopeSlot(villager.getInventory()) >= 0;
            case FERTILIZE -> townstead$isPlannedSoil(targetPos)
                    && townstead$findFertilizerSlot(villager.getInventory(), level, targetPos) >= 0;
            case FETCH_WATER -> level.getFluidState(targetPos).is(FluidTags.WATER)
                    && townstead$findEmptyBucketSlot(villager.getInventory()) >= 0;
            case PLACE_WATER -> townstead$canPlaceWaterAt(level, targetPos);
            case STOCK -> StorageRoles.isStorageCandidate(
                    level, targetPos, level.getBlockEntity(targetPos), villager, StorageUse.OUTPUT)
                    && townstead$hasStockableOutput(villager.getInventory());
            default -> false;
        };
    }

    private BlockPos townstead$findNearestMatureCrop(HarvestWorkIndex.FarmSnapshot snapshot, VillagerEntityMCA villager, long gameTime) {
        if (snapshot == HarvestWorkIndex.FarmSnapshot.EMPTY) return null;
        if (lastHarvestPos != null && gameTime - lastHarvestTick <= HARVEST_CLUSTER_STICK_TICKS) {
            BlockPos clustered = snapshot.nearestHarvestTarget(
                    villager,
                    pos -> !townstead$isBlacklisted(pos, gameTime) && pos.distManhattan(lastHarvestPos) <= HARVEST_CLUSTER_RADIUS
            );
            if (clustered != null) return clustered;
        }
        return snapshot.nearestHarvestTarget(villager, pos -> !townstead$isBlacklisted(pos, gameTime)
                && !townstead$growingBigger(villager, pos));
    }

    /**
     * A grown crop on a Fertilized (Bone Meal) cell that the farmer is trying to grow bigger: they
     * feed it instead of harvesting it while they have a fertilizer that can, and harvest it once
     * it is giant or they run out.
     */
    private boolean townstead$growingBigger(VillagerEntityMCA villager, BlockPos cropPos) {
        if (!(villager.level() instanceof ServerLevel level) || !townstead$feedsCrop(cropPos.below())) return false;
        BlockState state = level.getBlockState(cropPos);
        if (!com.aetherianartificer.townstead.farming.CropFertilizers.canGrowBigger(level, cropPos, state)) return false;
        SimpleContainer inv = villager.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (com.aetherianartificer.townstead.farming.CropFertilizers.wouldHelp(level, cropPos, state, inv.getItem(i))) return true;
        }
        return false;
    }

    private BlockPos townstead$findNearestPlantSpot(HarvestWorkIndex.FarmSnapshot snapshot, ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (snapshot == HarvestWorkIndex.FarmSnapshot.EMPTY) return null;
        SimpleContainer inv = villager.getInventory();
        return snapshot.nearestPlantTarget(
                villager,
                pos -> !townstead$isBlacklisted(pos, gameTime)
                        && townstead$findSeedSlot(inv, villager, level, pos) >= 0
        );
    }

    private boolean townstead$hasCompatSeed(SimpleContainer inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (FarmerCropCompatRegistry.isSeed(inv.getItem(i))) return true;
        }
        return false;
    }

    private BlockPos townstead$findNearestTillSpot(HarvestWorkIndex.FarmSnapshot snapshot, VillagerEntityMCA villager, long gameTime) {
        if (snapshot == HarvestWorkIndex.FarmSnapshot.EMPTY) return null;
        return snapshot.nearestTillTarget(villager, true, pos -> !townstead$isBlacklisted(pos, gameTime) && !townstead$isRecentlyWorked(pos, gameTime));
    }

    private BlockPos townstead$findNearestGroomSpot(HarvestWorkIndex.FarmSnapshot snapshot, VillagerEntityMCA villager, long gameTime) {
        if (snapshot == HarvestWorkIndex.FarmSnapshot.EMPTY) return null;
        return snapshot.nearestGroomTarget(villager, pos -> !townstead$isBlacklisted(pos, gameTime) && !townstead$isRecentlyWorked(pos, gameTime));
    }

    private void townstead$doHarvest(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (targetPos == null) return;
        BlockState state = level.getBlockState(targetPos);
        if (!townstead$isHarvestTargetValid(level, targetPos, state)) return;

        if (FarmerCropCompatRegistry.shouldPartialHarvest(state)) {
            List<ItemStack> drops = FarmerCropCompatRegistry.doPartialHarvest(level, targetPos, state);
            for (ItemStack drop : drops) {
                if (!drop.isEmpty()) villager.getInventory().addItem(drop);
            }
            villager.swing(villager.getDominantHand());
            townstead$markWorked(targetPos, gameTime);
            HarvestWorkIndex.invalidate(level, targetPos);
            lastHarvestPos = targetPos.immutable();
            lastHarvestTick = gameTime;
            nextTargetScanTick = 0;
            townstead$awardFarmerXp(level, villager, gameTime, 3, "harvest", townstead$harvestProduct(drops, state), targetPos);
            return;
        }

        boolean isMatureCrop = (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state))
                || HarvestWorkIndex.isGenericMatureCrop(state);
        ItemStack tool = townstead$getPreferredHarvestTool(villager.getInventory(), state);
        // Pass the block entity: BE-backed crops (TFC) compute yield from it in their loot
        // functions — with null they roll the minimum, which is zero product.
        List<ItemStack> drops = Block.getDrops(state, level, targetPos, level.getBlockEntity(targetPos), villager, tool);
        level.destroyBlock(targetPos, false, villager);
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) villager.getInventory().addItem(drop);
        }
        villager.swing(villager.getDominantHand());
        townstead$markWorked(targetPos, gameTime);
        HarvestWorkIndex.invalidate(level, targetPos);
        lastHarvestPos = targetPos.immutable();
        lastHarvestTick = gameTime;
        nextTargetScanTick = 0;
        // A crop grown big or giant is that much more harvest.
        townstead$awardFarmerXp(level, villager, gameTime, 3 * com.aetherianartificer.townstead.farming.CropFertilizers.size(state), "harvest",
                townstead$harvestProduct(drops, state), targetPos);

        if (isMatureCrop && townstead$findSeedSlot(villager.getInventory(), villager, level, targetPos) >= 0) {
            townstead$doPlant(level, villager, targetPos, gameTime);
        }
    }

    private boolean townstead$isHarvestTargetValid(ServerLevel level, BlockPos pos, BlockState state) {
        // A crop column counts as its lowest segment, so a tall pole stays inside the farm's
        // vertical radius and resolves to the planned cell under it.
        BlockPos base = FarmerCropCompatRegistry.columnBase(level, pos);
        if (!townstead$isInsideFarmRadius(base)) return false;
        if (FarmerCropCompatRegistry.skipsHarvest(state)) return false;
        if (state.getBlock() instanceof CropBlock crop) {
            // Allow the candidate to be up to 2 blocks above planned soil — catches FD tomato vines.
            return townstead$hasPlannedSoilBelow(pos, 2) && crop.isMaxAge(state);
        }
        if (FarmerCropCompatRegistry.shouldPartialHarvest(state)) {
            return townstead$hasPlannedSoilBelow(base, 2);
        }
        if (HarvestWorkIndex.isGenericMatureCrop(state)) {
            return townstead$hasPlannedSoilBelow(pos, 2);
        }
        if (state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN)) {
            return townstead$isPlannedOrAdjacentSoil(pos.below()) && townstead$hasAdjacentStem(level, pos);
        }
        if (FarmerCropCompatRegistry.isSpreadFruit(level, pos, state)) {
            return townstead$isPlannedOrAdjacentSoil(pos.below());
        }
        return false;
    }

    private boolean townstead$hasPlannedSoilBelow(BlockPos pos, int maxDepth) {
        for (int dy = 1; dy <= maxDepth; dy++) {
            if (townstead$isPlannedSoil(pos.below(dy))) return true;
        }
        return false;
    }

    private boolean townstead$isPlantTargetValid(ServerLevel level, BlockPos pos, BlockState state) {
        if (farmBlueprint == null) return false;
        if (FarmerCropCompatRegistry.isBareSupport(level, pos, state)) {
            PlannedCell supportCell = townstead$columnCell(level, pos);
            return supportCell != null
                    && !com.aetherianartificer.townstead.farming.cellplan.SeedAssignment.NONE.equals(supportCell.seedAssignment());
        }
        // Two valid cases:
        //  (a) pos.below() is a planned FARMLAND/RICH_SOIL cell, seed plants ABOVE the soil
        //  (b) pos IS a planned WATER cell, seed plants INTO the water (rice-type crops)
        PlannedCell cellBelow = farmBlueprint.cellAt(pos.below());
        PlannedCell cellHere = farmBlueprint.cellAt(pos);
        PlannedCell cell = cellBelow != null ? cellBelow : cellHere;
        if (cell == null) return false;
        if (com.aetherianartificer.townstead.farming.cellplan.SeedAssignment.NONE.equals(cell.seedAssignment())) return false;
        if (FarmerCropCompatRegistry.isPlantableSpot(level, pos)) return true;
        return state.isAir()
                && level.getFluidState(pos).isEmpty()
                && level.getFluidState(pos.above()).isEmpty()
                && com.aetherianartificer.townstead.farming.Farmland.is(level.getBlockState(pos.below()));
    }

    private boolean townstead$canPlantSeedAt(ServerLevel level, BlockPos pos, ItemStack stack) {
        if (stack.isEmpty() || !townstead$isSeed(stack)) return false;
        boolean waterPlanting = FarmerCropCompatRegistry.isPlantableSpot(level, pos);
        String hint = FarmerCropCompatRegistry.patternHintForSeed(stack);
        if (waterPlanting) {
            return "rice_paddy".equals(hint) || "paddy".equals(hint);
        }
        if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(pos.above()).isEmpty()) {
            return false;
        }
        return true;
    }

    private Iterable<BlockPos> townstead$harvestCandidatesNear(ServerLevel level, BlockPos cropPos) {
        java.util.ArrayList<BlockPos> candidates = new java.util.ArrayList<>(8);
        candidates.add(cropPos);
        // Stacked perennials: FD tomato vine sits one above the budding base, YH tea is double-tall,
        // and Farm & Charm tomatoes can climb several blocks when rope-supported.
        candidates.add(cropPos.above());
        candidates.add(cropPos.above(2));
        candidates.add(cropPos.above(3));
        for (int dy = 4; dy < FarmerCropCompatRegistry.MAX_COLUMN_HEIGHT; dy++) {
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

    private boolean townstead$hasAdjacentStem(ServerLevel level, BlockPos fruitPos) {
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockState adjacent = level.getBlockState(fruitPos.relative(dir));
            if (adjacent.getBlock() instanceof StemBlock || adjacent.getBlock() instanceof AttachedStemBlock) return true;
        }
        return false;
    }

    private List<BlockPos> townstead$collectHarvestCandidates(ServerLevel level, long gameTime) {
        List<BlockPos> candidates = new java.util.ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (BlockPos soilPos : townstead$iterateSoilCells(level)) {
            BlockPos cropPos = soilPos.above();
            for (BlockPos candidate : townstead$harvestCandidatesNear(level, cropPos)) {
                long key = candidate.asLong();
                if (!seen.add(key)) continue;
                if (townstead$isBlacklisted(candidate, gameTime)) continue;
                BlockState state = level.getBlockState(candidate);
                if (!townstead$isHarvestTargetValid(level, candidate, state)) continue;
                candidates.add(candidate.immutable());
            }
        }
        return candidates;
    }

    private BlockPos townstead$nearestCandidateToVillager(
            VillagerEntityMCA villager,
            List<BlockPos> candidates,
            java.util.function.Predicate<BlockPos> filter
    ) {
        BlockPos bestPos = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos candidate : candidates) {
            if (!filter.test(candidate)) continue;
            double dist = villager.distanceToSqr(candidate.getX() + 0.5, candidate.getY() + 0.5, candidate.getZ() + 0.5);
            if (dist < bestDist) {
                bestDist = dist;
                bestPos = candidate;
            }
        }
        return bestPos;
    }

    private void townstead$rejectCurrentTarget(BlockPos pos, long gameTime) {
        if (pos == null) return;
        targetFailures.recordFailure(pos, gameTime, 1, TARGET_BLACKLIST_TICKS);
        nextTargetScanTick = 0;
        if (pos.equals(targetPos)) {
            targetPos = null;
            actionType = ActionType.NONE;
        }
    }

    private void townstead$doPlant(ServerLevel level, VillagerEntityMCA villager, BlockPos pos, long gameTime) {
        if (!townstead$isPlantTargetValid(level, pos, level.getBlockState(pos))) {
            townstead$rejectCurrentTarget(pos, gameTime);
            return;
        }
        int slot = townstead$findSeedSlot(villager.getInventory(), villager, level, pos);
        if (slot < 0) {
            townstead$rejectCurrentTarget(pos, gameTime);
            return;
        }
        ItemStack seed = villager.getInventory().getItem(slot);
        BlockState supportState = level.getBlockState(pos);
        if (FarmerCropCompatRegistry.isBareSupport(level, pos, supportState)) {
            if (FarmerCropCompatRegistry.plantOnSupport(level, pos, supportState, seed)) {
                seed.shrink(1);
                villager.swing(villager.getDominantHand());
                townstead$markWorked(pos, gameTime);
                HarvestWorkIndex.invalidate(level, pos);
                townstead$awardFarmerXp(level, villager, gameTime, 2, "plant", null, pos);
            } else {
                townstead$rejectCurrentTarget(pos, gameTime);
            }
            return;
        }
        if (!townstead$canPlantSeedAt(level, pos, seed)) {
            townstead$rejectCurrentTarget(pos, gameTime);
            return;
        }
        if (!(seed.getItem() instanceof BlockItem blockItem)) {
            townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.UNSUPPORTED_CROP);
            townstead$rejectCurrentTarget(pos, gameTime);
            return;
        }
        BlockState place = townstead$placementState(level, pos, blockItem, seed);
        if (place.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED)) {
            net.minecraft.world.level.material.FluidState fluid = level.getFluidState(pos);
            place = place.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, fluid.is(FluidTags.WATER));
        }
        if (!place.canSurvive(level, pos)) {
            townstead$rejectCurrentTarget(pos, gameTime);
            return;
        }
        boolean isWaterPlanting = FarmerCropCompatRegistry.isPlantableSpot(level, pos);
        if (!isWaterPlanting && !level.getBlockState(pos).isAir()) {
            townstead$rejectCurrentTarget(pos, gameTime);
            return;
        }
        if (level.setBlock(pos, place, Block.UPDATE_ALL)) {
            seed.shrink(1);
            villager.swing(villager.getDominantHand());
            townstead$markWorked(pos, gameTime);
            HarvestWorkIndex.invalidate(level, pos);
            townstead$awardFarmerXp(level, villager, gameTime, 2, "plant", null, pos);
        } else {
            townstead$rejectCurrentTarget(pos, gameTime);
        }
    }

    /**
     * The state a player would place: the block's own placement logic sees the spot (TFC rice
     * takes on the water it is planted into), falling back to the default state.
     */
    private static BlockState townstead$placementState(ServerLevel level, BlockPos pos, BlockItem item, ItemStack seed) {
        try {
            net.minecraft.world.phys.BlockHitResult hit = new net.minecraft.world.phys.BlockHitResult(
                    net.minecraft.world.phys.Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false);
            net.minecraft.world.item.context.BlockPlaceContext context = new net.minecraft.world.item.context.BlockPlaceContext(
                    level, null, net.minecraft.world.InteractionHand.MAIN_HAND, seed.copyWithCount(1), hit) {};
            BlockState placed = item.getBlock().getStateForPlacement(context);
            if (placed != null && placed.is(item.getBlock())) return placed;
        } catch (Throwable ignored) {
        }
        return item.getBlock().defaultBlockState();
    }

    private boolean townstead$isSupportTargetValid(ServerLevel level, BlockPos pos, BlockState state) {
        PlannedCell cell = townstead$columnCell(level, pos);
        if (cell == null || cell.desiredSoil() != com.aetherianartificer.townstead.farming.cellplan.SoilType.TRELLIS) return false;
        if (farmBlueprint != null && farmBlueprint.isProtected(pos)) return false;
        return state.isAir() || (state.canBeReplaced() && state.getFluidState().isEmpty());
    }

    private ItemStack townstead$cellSeedStack(PlannedCell cell) {
        String seed = cell.seedAssignment();
        if (!com.aetherianartificer.townstead.farming.cellplan.SeedAssignment.isExplicitSeed(seed)) return ItemStack.EMPTY;
        try {
            //? if >=1.21 {
            return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(seed)));
            //?} else {
            /*return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(seed)));
            *///?}
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    /** Support item (stem, lattice) that fits the seed of the trellis cell under pos. */
    private int townstead$findSupportItemSlot(SimpleContainer inv, ServerLevel level, BlockPos pos) {
        PlannedCell cell = townstead$columnCell(level, pos);
        if (cell == null) return -1;
        ItemStack seed = townstead$cellSeedStack(cell);
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (FarmerCropCompatRegistry.isTrellisSupportItem(inv.getItem(i), seed)) return i;
        }
        return -1;
    }

    private int townstead$findRopeSlot(SimpleContainer inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (FarmerCropCompatRegistry.isRope(inv.getItem(i))) return i;
        }
        return -1;
    }

    private void townstead$doBuildSupport(ServerLevel level, VillagerEntityMCA villager, BlockPos pos, long gameTime) {
        if (!townstead$isSupportTargetValid(level, pos, level.getBlockState(pos))) {
            townstead$rejectCurrentTarget(pos, gameTime);
            return;
        }
        PlannedCell cell = townstead$columnCell(level, pos);
        int slot = townstead$findSupportItemSlot(villager.getInventory(), level, pos);
        if (cell == null || slot < 0) {
            townstead$rejectCurrentTarget(pos, gameTime);
            return;
        }
        // Supports need solid ground. A cell that used to be a crop field goes back to dirt first.
        if (pos.equals(cell.cropPos()) && level.getBlockState(cell.soilPos()).getBlock() instanceof FarmBlock) {
            level.setBlock(cell.soilPos(), Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
        }
        ItemStack support = villager.getInventory().getItem(slot);
        if (FarmerCropCompatRegistry.placeTrellisSupport(level, pos, support, townstead$cellSeedStack(cell), cell.trellisSpec())) {
            support.shrink(1);
            villager.swing(villager.getDominantHand());
            HarvestWorkIndex.invalidate(level, pos);
            nextTargetScanTick = 0;
            townstead$awardFarmerXp(level, villager, gameTime, 1, "trellis", null, cell.soilPos());
        } else {
            townstead$rejectCurrentTarget(pos, gameTime);
        }
    }

    private void townstead$doRope(ServerLevel level, VillagerEntityMCA villager, BlockPos pos, long gameTime) {
        BlockState state = level.getBlockState(pos);
        int slot = townstead$findRopeSlot(villager.getInventory());
        if (slot < 0 || !FarmerCropCompatRegistry.needsRope(level, pos, state)) {
            townstead$rejectCurrentTarget(pos, gameTime);
            return;
        }
        if (FarmerCropCompatRegistry.applyRope(level, pos, state)) {
            villager.getInventory().getItem(slot).shrink(1);
            villager.swing(villager.getDominantHand());
            HarvestWorkIndex.invalidate(level, pos);
            nextTargetScanTick = 0;
            townstead$awardFarmerXp(level, villager, gameTime, 1, "trellis", null, pos);
        } else {
            townstead$rejectCurrentTarget(pos, gameTime);
        }
    }

    private void townstead$doFertilize(ServerLevel level, VillagerEntityMCA villager, BlockPos soilPos, long gameTime) {
        int slot = townstead$findFertilizerSlot(villager.getInventory(), level, soilPos);
        if (slot < 0) {
            townstead$rejectCurrentTarget(soilPos, gameTime);
            return;
        }
        ItemStack fertilizer = villager.getInventory().getItem(slot);
        if (townstead$feedsCrop(soilPos) && com.aetherianartificer.townstead.farming.CropFertilizers.isFertilizer(fertilizer)) {
            com.aetherianartificer.townstead.farming.FarmerBlockUse.Result used = com.aetherianartificer.townstead.farming.CropFertilizers.use(level, soilPos.above(), fertilizer);
            if (used == null) {
                townstead$rejectCurrentTarget(soilPos, gameTime);
                return;
            }
            for (ItemStack back : used.returned()) {
                if (!back.isEmpty()) villager.getInventory().addItem(back);
            }
            villager.swing(villager.getDominantHand());
            townstead$markWorked(soilPos, gameTime);
            HarvestWorkIndex.invalidate(level, soilPos);
            HarvestWorkIndex.invalidate(level, soilPos.above());
            nextTargetScanTick = 0;
            townstead$awardFarmerXp(level, villager, gameTime, 1, "fertilize", null, soilPos);
            return;
        }
        if (com.aetherianartificer.townstead.compat.farming.FarmerNutrientCompatRegistry.feed(level, soilPos, fertilizer)) {
            fertilizer.shrink(1);
            villager.swing(villager.getDominantHand());
            townstead$markWorked(soilPos, gameTime);
            HarvestWorkIndex.invalidate(level, soilPos);
            nextTargetScanTick = 0;
            townstead$awardFarmerXp(level, villager, gameTime, 1, "fertilize", null, soilPos);
        } else {
            townstead$rejectCurrentTarget(soilPos, gameTime);
        }
    }

    /** Whether this soil's cell is painted Fertilized (Bone Meal): the crop gets fed, not the soil. */
    private boolean townstead$feedsCrop(BlockPos soilPos) {
        if (farmBlueprint == null) return false;
        PlannedCell cell = farmBlueprint.cellAt(soilPos);
        return cell != null && cell.desiredSoil() == com.aetherianartificer.townstead.farming.cellplan.SoilType.FERTILIZED_CROP;
    }

    private static boolean townstead$isAnyFertilizer(ItemStack stack) {
        return com.aetherianartificer.townstead.compat.farming.FarmerNutrientCompatRegistry.isFertilizer(stack)
                || com.aetherianartificer.townstead.farming.CropFertilizers.isFertilizer(stack);
    }

    private static boolean townstead$has(SimpleContainer inv, java.util.function.Predicate<ItemStack> test) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (!inv.getItem(i).isEmpty() && test.test(inv.getItem(i))) return true;
        }
        return false;
    }

    /** Whether something held suits this cell: helps its crop, or feeds its scarcest nutrient. */
    private boolean townstead$servesWell(SimpleContainer inv, ServerLevel level, BlockPos soilPos) {
        int slot = townstead$findFertilizerSlot(inv, level, soilPos);
        if (slot < 0) return false;
        ItemStack stack = inv.getItem(slot);
        if (townstead$feedsCrop(soilPos) && com.aetherianartificer.townstead.farming.CropFertilizers.isFertilizer(stack)) return true;
        return com.aetherianartificer.townstead.compat.farming.FarmerNutrientCompatRegistry.feedsLowest(level, soilPos, stack);
    }

    /** A fertilizer in the inventory that would mostly land on this cell, or -1. */
    private int townstead$findFertilizerSlot(SimpleContainer inv, ServerLevel level, BlockPos soilPos) {
        if (townstead$feedsCrop(soilPos)) {
            BlockPos cropPos = soilPos.above();
            BlockState crop = level.getBlockState(cropPos);
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (com.aetherianartificer.townstead.farming.CropFertilizers.wouldHelp(level, cropPos, crop, inv.getItem(i))) return i;
            }
            // Nutrient farmland (TFC) feeds its crop through the soil, so its own fertilizers count here too.
        }
        // The one that lands most where the soil is scarcest.
        int best = -1;
        double bestScore = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            double score = com.aetherianartificer.townstead.compat.farming.FarmerNutrientCompatRegistry.score(level, soilPos, inv.getItem(i));
            if (score > bestScore) {
                best = i;
                bestScore = score;
            }
        }
        return best;
    }

    private void townstead$doTill(ServerLevel level, VillagerEntityMCA villager, BlockPos soilPos, long gameTime) {
        if (!townstead$isTillable(level, soilPos, gameTime)) return;
        BlockPos abovePos = soilPos.above();
        BlockState aboveState = level.getBlockState(abovePos);
        if (!aboveState.isAir() && !townstead$isPaddyWater(soilPos, aboveState)) {
            if (!townstead$canClearTillObstruction(aboveState)) return;
            level.destroyBlock(abovePos, false, villager);
            if (!level.getBlockState(abovePos).isAir()) return;
        }
        PlannedCell cell = farmBlueprint == null ? null : farmBlueprint.cellAt(soilPos);
        com.aetherianartificer.townstead.farming.cellplan.SoilType desired =
                cell != null ? cell.desiredSoil() : com.aetherianartificer.townstead.farming.cellplan.SoilType.FARMLAND;

        // Rich Soil (untilled) doesn't need a hoe — it's just dirt placement.
        // Other variants (FARMLAND, RICH_SOIL_TILLED) require a hoe.
        boolean needsHoe = desired != com.aetherianartificer.townstead.farming.cellplan.SoilType.RICH_SOIL;
        if (needsHoe && !townstead$hasHoe(villager.getInventory())) return;

        // Mod soils may require a consumable (e.g., FD rich soil needs organic_compost). Look up
        // the required item for this soil type; if present, check inventory and mark for consumption.
        net.minecraft.world.item.Item costItem =
                com.aetherianartificer.townstead.compat.farming.FarmerCropCompatRegistry.soilCreationItem(desired);
        int costSlot = -1;
        if (costItem != null) {
            costSlot = townstead$findItemSlot(villager.getInventory(), costItem);
            if (costSlot < 0) {
                townstead$setBlockedReason(level, villager, HungerData.FarmBlockedReason.NO_TOOL);
                return;
            }
        }

        boolean placed;
        if (desired == com.aetherianartificer.townstead.farming.cellplan.SoilType.RICH_SOIL) {
            // Place untilled rich soil via compat. Failure leaves the cell untouched (don't fall
            // back to dirt — that would wastefully consume compost without producing rich soil).
            placed = com.aetherianartificer.townstead.compat.farming.FarmerCropCompatRegistry.placeRichSoil(level, soilPos);
        } else if (desired == com.aetherianartificer.townstead.farming.cellplan.SoilType.RICH_SOIL_TILLED) {
            // Till to farmland first, then upgrade to rich_soil_farmland.
            placed = level.setBlock(soilPos, Blocks.FARMLAND.defaultBlockState(), 3);
            if (placed) com.aetherianartificer.townstead.compat.farming.FarmerCropCompatRegistry.placeRichSoilTilled(level, soilPos);
        } else if (desired == com.aetherianartificer.townstead.farming.cellplan.SoilType.FERTILIZED_RICH
                || desired == com.aetherianartificer.townstead.farming.cellplan.SoilType.FERTILIZED_HEALTHY
                || desired == com.aetherianartificer.townstead.farming.cellplan.SoilType.FERTILIZED_STABLE) {
            // Till to vanilla farmland first (if not already), then apply the fertilizer variant via compat.
            BlockState current = level.getBlockState(soilPos);
            if (!(current.getBlock() instanceof FarmBlock)) {
                level.setBlock(soilPos, Blocks.FARMLAND.defaultBlockState(), 3);
            }
            placed = com.aetherianartificer.townstead.compat.farming.FarmerCropCompatRegistry.placeSoil(desired, level, soilPos);
        } else {
            // The block's own hoe action decides the farmland (TFC loam tills to loam farmland).
            // Modded dirt with no farmland of its own is left alone rather than turned vanilla.
            BlockState current = level.getBlockState(soilPos);
            BlockState tilled = com.aetherianartificer.townstead.farming.Farmland.tilled(level, soilPos, current, townstead$findHoe(villager.getInventory()));
            if (tilled == null && !com.aetherianartificer.townstead.farming.Farmland.isVanillaTillable(current)) {
                townstead$rejectCurrentTarget(soilPos, gameTime);
                return;
            }
            placed = level.setBlock(soilPos, tilled != null ? tilled : Blocks.FARMLAND.defaultBlockState(), 3);
        }

        if (placed) {
            if (costSlot >= 0) villager.getInventory().getItem(costSlot).shrink(1);
            villager.swing(villager.getDominantHand());
            townstead$markWorked(soilPos, gameTime);
            HarvestWorkIndex.invalidate(level, soilPos);
            townstead$awardFarmerXp(level, villager, gameTime, 1, "till", null, soilPos);
        }
    }

    private void townstead$doGroom(ServerLevel level, VillagerEntityMCA villager, BlockPos topPos, long gameTime) {
        if (!townstead$isPlannedOrAdjacentSoil(topPos.below()) && !townstead$isPlannedSoil(topPos)) return;
        BlockState state = level.getBlockState(topPos);
        if (!isRemovableWeed(state)) return;
        ItemStack tool = townstead$getPreferredHarvestTool(villager.getInventory(), state);
        List<ItemStack> drops = Block.getDrops(state, level, topPos, null, villager, tool);
        level.destroyBlock(topPos, false, villager);
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) villager.getInventory().addItem(drop);
        }
        villager.swing(villager.getDominantHand());
        townstead$markWorked(topPos, gameTime);
        HarvestWorkIndex.invalidate(level, topPos);
        townstead$awardFarmerXp(level, villager, gameTime, 1, "groom", null, topPos);
    }

    private void townstead$doPlaceWater(ServerLevel level, VillagerEntityMCA villager, BlockPos pos, long gameTime) {
        if (!Switchboard.get(TownsteadConfig.ENABLE_FARMER_WATER_PLACEMENT)) return;
        if (!townstead$canPlaceWaterAt(level, pos)) return;
        // Respect protected cells — don't place water on plots the player has marked hands-off
        if (farmBlueprint != null && farmBlueprint.isProtected(pos)) return;
        int slot = townstead$findWaterBucketSlot(villager.getInventory());
        if (slot < 0) return;

        // Whatever is at the cell (farmland, dirt, tall grass, crop, whatever) — player asked for
        // water here, so remove it first. setBlock would replace air/fluids directly, but for solids
        // we go through destroyBlock to properly drop the block and fire events.
        BlockState here = level.getBlockState(pos);
        if (!here.isAir() && !level.getFluidState(pos).isSource()) {
            level.destroyBlock(pos, true, villager);
        }
        if (!level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3)) return;

        ItemStack bucket = villager.getInventory().getItem(slot);
        ItemStack emptied = com.aetherianartificer.townstead.farming.WaterContainers.drained(bucket);
        bucket.shrink(1);
        if (emptied != null && !emptied.isEmpty()) villager.getInventory().addItem(emptied);
        villager.swing(villager.getDominantHand());
        townstead$markWorked(pos, gameTime);
        HarvestWorkIndex.invalidate(level, pos);
        townstead$awardFarmerXp(level, villager, gameTime, 4, "irrigate", null, pos);
        cachedInventoryTick = -1;
    }

    private void townstead$doFetchWater(ServerLevel level, VillagerEntityMCA villager, BlockPos sourcePos) {
        if (!level.getFluidState(sourcePos).getType().isSame(net.minecraft.world.level.material.Fluids.WATER)) return;
        int slot = townstead$findEmptyBucketSlot(villager.getInventory());
        if (slot < 0) return;
        ItemStack bucket = villager.getInventory().getItem(slot);
        ItemStack full = com.aetherianartificer.townstead.farming.WaterContainers.filled(bucket);
        if (full == null) return;
        bucket.shrink(1);
        villager.getInventory().addItem(full);
        villager.swing(villager.getDominantHand());
        cachedInventoryTick = -1;
    }

    private void townstead$markWorked(BlockPos pos, long gameTime) {
        recentlyWorkedCells.put(pos.asLong(), gameTime);
    }

    private boolean townstead$isRecentlyWorked(BlockPos pos, long gameTime) {
        Long last = recentlyWorkedCells.get(pos.asLong());
        if (last == null) return false;
        return (gameTime - last) < townstead$cellCooldownTicks();
    }

    private boolean townstead$isBlacklisted(BlockPos pos, long gameTime) {
        return targetFailures.isBlacklisted(pos, gameTime);
    }

    private boolean townstead$doStock(ServerLevel level, VillagerEntityMCA villager, boolean endOfWork) {
        if (!Switchboard.get(TownsteadConfig.ENABLE_CONTAINER_SOURCING) || farmAnchor == null) return false;
        java.util.function.Predicate<ItemStack> matcher = townstead$stockMatcher(villager, endOfWork);
        BlockPos destination = endOfWork
                ? townstead$stockDestination(level, villager, true)
                : targetPos;
        if (destination == null) return false;
        return PhysicalStorageDelivery.depositMatchingAt(
                level, villager, destination, matcher, StorageUse.OUTPUT) > 0;
    }

    private BlockPos townstead$stockDestination(ServerLevel level, VillagerEntityMCA villager,
                                                boolean endOfWork) {
        return PhysicalStorageDelivery.findDestination(
                level, villager, townstead$storageBounds(level, villager),
                townstead$stockMatcher(villager, endOfWork), Set.of(), StorageUse.OUTPUT);
    }

    private java.util.function.Predicate<ItemStack> townstead$stockMatcher(
            VillagerEntityMCA villager, boolean endOfWork) {
        SimpleContainer inventory = villager.getInventory();
        int foodSlot = townstead$findBestFoodSlot(villager, inventory);
        ItemStack keptFood = foodSlot >= 0 ? inventory.getItem(foodSlot) : ItemStack.EMPTY;
        java.util.Set<ItemStack> keptSeeds = townstead$keptSeedStacks(inventory);
        return stack -> {
            if (stack == null || stack.isEmpty()) return false;
            boolean forced = townstead$isAlwaysStockOutput(stack);
            if (stack == keptFood && !forced) return false;
            if (com.aetherianartificer.townstead.farming.Farmland.isHoe(stack)) return false;
            if (stack.getItem() instanceof net.minecraft.world.item.BoneMealItem) return false;
            if (com.aetherianartificer.townstead.farming.WaterContainers.isContainer(stack)) return false;
            if (townstead$isHarvestTool(stack)) return false;
            if (townstead$isWorkMaterial(stack)) return false;
            return forced || !keptSeeds.contains(stack);
        };
    }

    /**
     * The largest stack of each seed item, which the farmer keeps for planting. Other stacks of
     * the same item are surplus and go to storage, so crops that are their own seed (potatoes,
     * carrots) still reach the granary.
     */
    private java.util.Set<ItemStack> townstead$keptSeedStacks(SimpleContainer inv) {
        java.util.Map<net.minecraft.world.item.Item, ItemStack> largest = new java.util.HashMap<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!townstead$isSeed(stack)) continue;
            largest.merge(stack.getItem(), stack, (a, b) -> b.getCount() > a.getCount() ? b : a);
        }
        java.util.Set<ItemStack> kept = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        kept.addAll(largest.values());
        return kept;
    }

    /** The planned cell under the crop column that contains pos, or null. */
    @Nullable
    private PlannedCell townstead$columnCell(ServerLevel level, BlockPos pos) {
        if (farmBlueprint == null) return null;
        BlockPos base = FarmerCropCompatRegistry.columnBase(level, pos);
        if (!townstead$isInsideFarmRadius(base)) return null;
        for (int dy = 1; dy <= 2; dy++) {
            PlannedCell cell = farmBlueprint.cellAt(base.below(dy));
            if (cell != null) return cell;
        }
        return null;
    }

    /** Seed for a bare support segment: the cell's assigned seed, or for AUTO any seed the support accepts. */
    private int townstead$findSupportSeedSlot(SimpleContainer inv, ServerLevel level, BlockPos pos, BlockState state) {
        PlannedCell cell = townstead$columnCell(level, pos);
        if (cell == null) return -1;
        String assigned = cell.seedAssignment();
        boolean auto = assigned == null
                || com.aetherianartificer.townstead.farming.cellplan.SeedAssignment.AUTO.equals(assigned);
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            if (!auto && !townstead$matchesSeedId(stack, assigned)) continue;
            if (FarmerCropCompatRegistry.canPlantOnSupport(level, pos, state, stack)) return i;
        }
        return -1;
    }

    private int townstead$findSeedSlot(SimpleContainer inv, VillagerEntityMCA villager, ServerLevel level, BlockPos plantPos) {
        if (!townstead$isPlantTargetValid(level, plantPos, level.getBlockState(plantPos))) return -1;
        BlockState plantState = level.getBlockState(plantPos);
        if (FarmerCropCompatRegistry.isBareSupport(level, plantPos, plantState)) {
            return townstead$findSupportSeedSlot(inv, level, plantPos, plantState);
        }
        // Delegate to the blueprint's CellPlanView if a plan assigns a specific seed to this cell.
        // Falls through to the default scoring loop for null/AUTO overrides.
        if (farmBlueprint != null) {
            int slot = farmBlueprint.filterSeedSlot(inv, plantPos, (container, pos) ->
                    townstead$scoreBestSeed(container, villager, level, pos));
            // An assigned crop waits for its season rather than going in to die.
            if (slot >= 0 && !FarmerCropCompatRegistry.canPlantNow(level, plantPos, inv.getItem(slot))) return -1;
            return slot;
        }
        return townstead$scoreBestSeed(inv, villager, level, plantPos);
    }

    private int townstead$scoreBestSeed(SimpleContainer inv, VillagerEntityMCA villager, ServerLevel level, BlockPos plantPos) {
        boolean hasWater = townstead$hasNearbyWater(level, plantPos.below());
        int bestSlot = -1;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!townstead$isSeed(stack)) continue;
            if (!townstead$canPlantSeedAt(level, plantPos, stack)) continue;
            if (!(stack.getItem() instanceof BlockItem blockItem)) continue;
            BlockState place = blockItem.getBlock().defaultBlockState();
            if (!place.canSurvive(level, plantPos)) continue;
            if (!FarmerCropCompatRegistry.canPlantNow(level, plantPos, stack)) continue;
            double score = FarmerCropPreferences.scoreSeed(villager, stack, hasWater);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private boolean townstead$seedsOnlyOutOfClimate(SimpleContainer inv, ServerLevel level, BlockPos plantPos) {
        boolean anySeed = false;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!townstead$isSeed(stack)) continue;
            anySeed = true;
            if (FarmerCropCompatRegistry.climateAllows(level, plantPos, stack)) return false;
        }
        return anySeed;
    }

    private int townstead$findSeedSlot(SimpleContainer inv, VillagerEntityMCA villager) {
        int bestSlot = -1;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!townstead$isSeed(stack)) continue;
            double score = FarmerCropPreferences.scoreSeed(villager, stack, true);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private int townstead$findWaterBucketSlot(SimpleContainer inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (com.aetherianartificer.townstead.farming.WaterContainers.isFull(inv.getItem(i))) return i;
        }
        return -1;
    }

    private int townstead$findEmptyBucketSlot(SimpleContainer inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (com.aetherianartificer.townstead.farming.WaterContainers.isEmpty(inv.getItem(i))) return i;
        }
        return -1;
    }

    private int townstead$countSeeds(SimpleContainer inv) {
        int count = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (townstead$isSeed(stack)) count += stack.getCount();
        }
        return count;
    }

    private boolean townstead$isSeed(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return FarmerCropPreferences.isSeedLike(stack) || FarmerCropCompatRegistry.isSeed(stack);
    }

    private boolean townstead$hasHoe(SimpleContainer inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (com.aetherianartificer.townstead.farming.Farmland.isHoe(inv.getItem(i))) return true;
        }
        return false;
    }

    private boolean townstead$hasHarvestTool(SimpleContainer inv) {
        return FarmerHarvestToolCompatRegistry.findPreferredToolSlot(inv) >= 0;
    }

    private int townstead$findHarvestToolSlot(SimpleContainer inv) {
        return FarmerHarvestToolCompatRegistry.findPreferredToolSlot(inv);
    }

    private boolean townstead$isHarvestTool(ItemStack stack) {
        return FarmerHarvestToolCompatRegistry.isCompatibleTool(stack);
    }

    private ItemStack townstead$getPreferredHarvestTool(SimpleContainer inv, BlockState state) {
        return FarmerHarvestToolCompatRegistry.getPreferredToolForBlock(inv, state);
    }

    private boolean townstead$isTillable(ServerLevel level, BlockPos pos, long gameTime) {
        if (!townstead$isPlannedSoil(pos)) return false;
        if (townstead$isRecentlyWorked(pos, gameTime)) return false;
        BlockState above = level.getBlockState(pos.above());
        if (!above.isAir() && !townstead$isPaddyWater(pos, above) && !townstead$canClearTillObstruction(above)) return false;
        BlockState state = level.getBlockState(pos);
        return com.aetherianartificer.townstead.farming.Farmland.canTill(level, pos, state);
    }

    private static ItemStack townstead$findHoe(SimpleContainer inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (com.aetherianartificer.townstead.farming.Farmland.isHoe(inv.getItem(i))) return inv.getItem(i);
        }
        return ItemStack.EMPTY;
    }

    private boolean townstead$hasNearbyWater(ServerLevel level, BlockPos soilPos) {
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

    /** Standing water over the soil of a PADDY cell, which tilling works beneath. */
    private boolean townstead$isPaddyWater(BlockPos soilPos, BlockState above) {
        PlannedCell cell = farmBlueprint == null ? null : farmBlueprint.cellAt(soilPos);
        return cell != null && cell.desiredSoil() == com.aetherianartificer.townstead.farming.cellplan.SoilType.PADDY
                && above.is(Blocks.WATER);
    }

    private boolean townstead$canPlaceWaterAt(ServerLevel level, BlockPos soilPos) {
        // A PADDY cell floods the space above its tilled soil.
        PlannedCell paddy = farmBlueprint == null ? null : farmBlueprint.cellAt(soilPos.below());
        if (paddy != null && paddy.desiredSoil() == com.aetherianartificer.townstead.farming.cellplan.SoilType.PADDY) {
            boolean open = level.getBlockState(soilPos).isAir()
                    || (level.getBlockState(soilPos).is(Blocks.WATER) && !level.getFluidState(soilPos).isSource());
            return open && com.aetherianartificer.townstead.farming.Farmland.is(level.getBlockState(soilPos.below()));
        }
        // Only cells explicitly painted as WATER in the plan accept water placement.
        PlannedCell cell = farmBlueprint == null ? null : farmBlueprint.cellAt(soilPos);
        if (cell == null || cell.desiredSoil() != com.aetherianartificer.townstead.farming.cellplan.SoilType.WATER) return false;
        // Already water? Nothing to do.
        if (level.getFluidState(soilPos).is(FluidTags.WATER)) return false;
        // The player painted water here. Place it unless the block is physically unbreakable.
        BlockState state = level.getBlockState(soilPos);
        if (state.isAir()) return true;
        return state.getDestroySpeed(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, soilPos) >= 0;
    }

    private boolean townstead$canClearTillObstruction(BlockState state) {
        if (state.isAir()) return true;
        // Protect existing crops — don't destroy them just to till the dirt below.
        if (state.getBlock() instanceof CropBlock || state.getBlock() instanceof StemBlock) return false;
        // Trees sitting on a planned cell: leaves and logs are fair game — the player chose this
        // spot as farm soil, so the tree loses.
        if (state.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock) return true;
        if (state.is(net.minecraft.tags.BlockTags.LOGS)) return true;
        return isRemovableWeed(state);
    }

    private boolean townstead$canClearWaterPlacementObstruction(BlockState state) {
        if (state.isAir()) return true;
        if (state.getBlock() instanceof CropBlock || state.getBlock() instanceof StemBlock) return true;
        if (state.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock) return true;
        return isRemovableWeed(state);
    }

    public static boolean isRemovableWeed(BlockState state) {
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

    private boolean townstead$hasStockableOutput(SimpleContainer inv) {
        java.util.Set<ItemStack> keptSeeds = townstead$keptSeedStacks(inv);
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            if (townstead$isAlwaysStockOutput(s)) return true;
            if (com.aetherianartificer.townstead.farming.Farmland.isHoe(s)) continue;
            if (keptSeeds.contains(s)) continue;
            if (townstead$isWorkMaterial(s)) continue;
            return true;
        }
        return false;
    }

    /** Trellis supports and rope are consumed by the farmer's own work, so they are not harvest output. */
    private boolean townstead$isWorkMaterial(ItemStack stack) {
        return FarmerCropCompatRegistry.isColumnBlockItem(stack) || FarmerCropCompatRegistry.isRope(stack)
                || townstead$isAnyFertilizer(stack);
    }

    private boolean townstead$isInventoryMostlyFull(SimpleContainer inv) {
        int used = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (!inv.getItem(i).isEmpty()) used++;
        }
        return used >= Math.max(1, (int) Math.floor(inv.getContainerSize() * 0.7));
    }

    private boolean townstead$isAlwaysStockOutput(ItemStack stack) {
        return FarmerStockDroppableCompatRegistry.isForcedStockDroppable(stack);
    }

    private int townstead$findBestFoodSlot(VillagerEntityMCA villager, SimpleContainer inv) {
        int best = -1;
        int nutrition = -1;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!FoodSafety.isSafeNutritiousFood(stack, villager)) continue;
            int value = FoodSafety.nutritionFor(villager, stack);
            if (value > nutrition) {
                nutrition = value;
                best = i;
            }
        }
        return best;
    }

    private int townstead$findItemSlot(SimpleContainer inv, net.minecraft.world.item.Item item) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.getItem() == item) return i;
        }
        return -1;
    }

    private int townstead$countSpecificSeed(SimpleContainer inv, String seedId) {
        int count = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (townstead$matchesSeedId(s, seedId)) count += s.getCount();
        }
        return count;
    }

    private boolean townstead$matchesSeedId(ItemStack s, String seedId) {
        if (s.isEmpty()) return false;
        net.minecraft.resources.ResourceLocation key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem());
        return key != null && seedId.equals(key.toString());
    }

    private void townstead$restockBasics(ServerLevel level, VillagerEntityMCA villager) {
        if (!Switchboard.get(TownsteadConfig.ENABLE_CONTAINER_SOURCING) || farmAnchor == null) return;
        SimpleContainer inv = villager.getInventory();
        if (!townstead$hasHoe(inv)) {
            townstead$pullFromStorage(level, villager,
                    com.aetherianartificer.townstead.farming.Farmland::isHoe, s -> 1, StorageUse.TOOL);
        }
        if (townstead$countSeeds(inv) < 1) {
            townstead$pullFromStorage(level, villager,
                    this::townstead$isSeed, ItemStack::getCount, StorageUse.INGREDIENT);
        }
        // Plan-driven restocking: for each *specific* seed ID the blueprint requires, pull at least one
        // from chests if the inventory has none. Without this, a farmer who runs out of one specific
        // seed (say coffee_beans) can't plant the remaining cells of that crop even if more are stocked nearby.
        if (farmBlueprint != null) {
            java.util.Set<String> requiredSeeds = new java.util.HashSet<>();
            for (PlannedCell cell : farmBlueprint.cells()) {
                String seed = cell.seedAssignment();
                if (seed == null) continue;
                if (com.aetherianartificer.townstead.farming.cellplan.SeedAssignment.AUTO.equals(seed)) continue;
                if (com.aetherianartificer.townstead.farming.cellplan.SeedAssignment.NONE.equals(seed)) continue;
                if (com.aetherianartificer.townstead.farming.cellplan.SeedAssignment.PROTECTED.equals(seed)) continue;
                requiredSeeds.add(seed);
            }
            for (String seedId : requiredSeeds) {
                if (townstead$countSpecificSeed(inv, seedId) > 0) continue;
                townstead$pullFromStorage(level, villager,
                        s -> townstead$matchesSeedId(s, seedId), ItemStack::getCount,
                        StorageUse.INGREDIENT);
            }

            // Soil creation items (e.g., FD organic_compost for rich soil). Pull one of each required
            // soil-cost item if the inventory is empty of it.
            java.util.Set<net.minecraft.world.item.Item> requiredSoilItems = new java.util.HashSet<>();
            for (PlannedCell cell : farmBlueprint.cells()) {
                net.minecraft.world.item.Item item = com.aetherianartificer.townstead.compat.farming.FarmerCropCompatRegistry
                        .soilCreationItem(cell.desiredSoil());
                if (item != null) requiredSoilItems.add(item);
            }
            for (net.minecraft.world.item.Item item : requiredSoilItems) {
                if (townstead$findItemSlot(inv, item) >= 0) continue;
                townstead$pullFromStorage(level, villager,
                        s -> !s.isEmpty() && s.getItem() == item, ItemStack::getCount,
                        StorageUse.INGREDIENT);
            }
        }
        if (farmBlueprint != null) {
            HarvestWorkIndex.FarmSnapshot snapshot = HarvestWorkIndex.snapshot(level, farmAnchor, farmBlueprint);
            // One pull per kind of support still missing (stems for poles, lattices for jungle grapes).
            boolean pulledForSeededCell = false;
            boolean pulledForPlainCell = false;
            for (BlockPos supportPos : snapshot.supportTargets()) {
                if (townstead$findSupportItemSlot(inv, level, supportPos) >= 0) continue;
                PlannedCell cell = townstead$columnCell(level, supportPos);
                if (cell == null) continue;
                ItemStack seed = townstead$cellSeedStack(cell);
                if (seed.isEmpty() ? pulledForPlainCell : pulledForSeededCell) continue;
                townstead$pullFromStorage(level, villager,
                        s -> FarmerCropCompatRegistry.isTrellisSupportItem(s, seed), ItemStack::getCount,
                        StorageUse.INGREDIENT);
                if (seed.isEmpty()) pulledForPlainCell = true; else pulledForSeededCell = true;
            }
            if (snapshot.ropeTargetCount() > 0 && townstead$findRopeSlot(inv) < 0) {
                townstead$pullFromStorage(level, villager,
                        FarmerCropCompatRegistry::isRope, ItemStack::getCount, StorageUse.INGREDIENT);
            }
            // A cell the held fertilizers serve badly (bone meal on nitrogen-starved soil) sends them for one that suits it.
            java.util.List<BlockPos> underserved = new java.util.ArrayList<>();
            for (BlockPos target : snapshot.fertilizeTargets()) {
                if (!townstead$servesWell(inv, level, target)) underserved.add(target);
            }
            if (!underserved.isEmpty()) {
                townstead$pullFromStorage(level, villager, stack -> {
                    if (!townstead$isAnyFertilizer(stack)) return false;
                    SimpleContainer one = new SimpleContainer(stack);
                    for (BlockPos target : underserved) {
                        if (townstead$servesWell(one, level, target)) return true;
                    }
                    return false;
                }, ItemStack::getCount, StorageUse.INGREDIENT);
            }
            // Growing a crop giant takes a fertilizer that can; fetch one alongside plain bone meal.
            if (snapshot.fertilizeTargetCount() > 0 && !townstead$has(inv, stack -> stack.is(com.aetherianartificer.townstead.farming.CropFertilizers.GIANT))) {
                townstead$pullFromStorage(level, villager,
                        stack -> stack.is(com.aetherianartificer.townstead.farming.CropFertilizers.GIANT), ItemStack::getCount, StorageUse.INGREDIENT);
            }
        }
        if (!townstead$hasHarvestTool(inv)) {
            townstead$pullFromStorage(level, villager,
                    this::townstead$isHarvestTool, ItemStack::getCount, StorageUse.TOOL);
        }
        if (Switchboard.get(TownsteadConfig.ENABLE_FARMER_WATER_PLACEMENT) && townstead$findWaterBucketSlot(inv) < 0) {
            townstead$pullFromStorage(level, villager,
                    com.aetherianartificer.townstead.farming.WaterContainers::isFull, s -> 1, StorageUse.TOOL);
            if (townstead$findWaterBucketSlot(inv) < 0 && townstead$findEmptyBucketSlot(inv) < 0) {
                townstead$pullFromStorage(level, villager,
                        com.aetherianartificer.townstead.farming.WaterContainers::isEmpty, s -> 1, StorageUse.TOOL);
            }
        }
    }

    private boolean townstead$pullFromStorage(
            ServerLevel level,
            VillagerEntityMCA villager,
            java.util.function.Predicate<ItemStack> matcher,
            java.util.function.ToIntFunction<ItemStack> scorer,
            StorageUse use
    ) {
        WorksiteStorageIndex.Snapshot storage = WorksiteStorageIndex.snapshot(
                level, villager, townstead$storageBounds(level, villager));
        NearbyItemSources.ContainerSlot slot = storage.findBestSlot(villager, matcher, scorer, use);
        if (slot == null) return false;
        ItemStack extracted = NearbyItemSources.extractOne(level, slot);
        if (extracted.isEmpty()) return false;
        ItemStack remainder = villager.getInventory().addItem(extracted);
        if (!remainder.isEmpty()) {
            NearbyItemSources.insertIntoNearbyStorage(
                    level, villager, remainder, 0, 0, slot.pos(), use);
            if (!remainder.isEmpty()) {
                net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(
                        level, villager.getX(), villager.getY() + 0.25, villager.getZ(), remainder.copy());
                drop.setPickUpDelay(0);
                level.addFreshEntity(drop);
            }
        }
        WorksiteStorageIndex.invalidate(level, slot.pos());
        return remainder.isEmpty();
    }

    private Set<Long> townstead$storageBounds(ServerLevel level, VillagerEntityMCA villager) {
        Set<Long> assigned = ProfessionSites.extentOf(
                level, villager, ProfessionSites.defForTask(WorkTaskTypes.HARVEST));
        return assigned.isEmpty() && farmAnchor != null ? Set.of(farmAnchor.asLong()) : assigned;
    }

    private BlockPos townstead$findNearestWaterSource(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (farmAnchor == null) return null;
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        int radius = Math.max(townstead$farmRadius(), townstead$waterSourceSearchRadius());
        int vertical = townstead$waterSourceVerticalRadius();
        for (BlockPos pos : BlockPos.betweenClosed(
                farmAnchor.offset(-radius, -vertical, -radius),
                farmAnchor.offset(radius, vertical, radius))) {
            if (townstead$isBlacklisted(pos, gameTime)) continue;
            // Fresh water only: TFC's salt and river water are water-tagged but would not fill as water.
            if (!level.getFluidState(pos).getType().isSame(net.minecraft.world.level.material.Fluids.WATER)) continue;
            double dist = villager.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (dist < bestDist) {
                bestDist = dist;
                best = pos.immutable();
            }
        }
        return best;
    }

    private BlockPos townstead$findNearestComposter(ServerLevel level, VillagerEntityMCA villager) {
        return HarvestWorkIndex.nearestComposter(level, villager, ANCHOR_SEARCH_RADIUS, VERTICAL_RADIUS);
    }

    private BlockPos townstead$findWorkAnchor(ServerLevel level, VillagerEntityMCA villager) {
        if (farmAnchor != null
                && HarvestWorkIndex.isComposter(level.getBlockState(farmAnchor))
                && townstead$hasPendingWork(level, villager, farmAnchor)) {
            return farmAnchor;
        }
        return townstead$findAlternateWorkAnchor(level, villager, farmAnchor);
    }

    private BlockPos townstead$findAlternateWorkAnchor(ServerLevel level, VillagerEntityMCA villager, @Nullable BlockPos excludeAnchor) {
        List<BlockPos> composters = HarvestWorkIndex.nearbyComposters(level, villager, ANCHOR_SEARCH_RADIUS, VERTICAL_RADIUS);
        // Coverage-aware selection: if any candidate composter sits inside a Field Post's radius,
        // only covered composters may anchor. Without this, a farm with no pending work (e.g. all
        // cells occupied by still-growing crops) collapses the anchor onto whatever composter is
        // nearest — often a village-generated one with no post — and the farmer falsely requests
        // a Field Post he already has.
        boolean anyCovered = excludeAnchor != null
                && HarvestWorkIndex.isComposter(level.getBlockState(excludeAnchor))
                && townstead$isPostCovered(level, excludeAnchor);
        if (!anyCovered) {
            for (BlockPos composter : composters) {
                if (HarvestWorkIndex.isComposter(level.getBlockState(composter))
                        && townstead$isPostCovered(level, composter)) {
                    anyCovered = true;
                    break;
                }
            }
        }
        BlockPos fallback = null;
        for (BlockPos composter : composters) {
            if (excludeAnchor != null && excludeAnchor.equals(composter)) {
                continue;
            }
            if (!(HarvestWorkIndex.isComposter(level.getBlockState(composter)))) {
                continue;
            }
            if (anyCovered && !townstead$isPostCovered(level, composter)) {
                continue;
            }
            if (fallback == null) {
                fallback = composter;
            }
            if (townstead$hasPendingWork(level, villager, composter)) {
                return composter;
            }
        }
        if (excludeAnchor != null
                && HarvestWorkIndex.isComposter(level.getBlockState(excludeAnchor))
                && (!anyCovered || townstead$isPostCovered(level, excludeAnchor))) {
            return excludeAnchor;
        }
        return fallback;
    }

    private boolean townstead$isPostCovered(ServerLevel level, BlockPos anchor) {
        return com.aetherianartificer.townstead.block.FieldPostIndex.findBestForAnchor(level, anchor) != null;
    }

    private Iterable<BlockPos> townstead$iterateSoilCells(ServerLevel level) {
        if (farmAnchor == null || farmBlueprint == null || farmBlueprint.isEmpty()) return List.of();
        return farmBlueprint.soilCells();
    }

    private boolean townstead$isPlannedSoil(BlockPos pos) {
        if (!townstead$isInsideFarmRadius(pos)) return false;
        if (farmBlueprint == null || farmBlueprint.isEmpty()) return false;
        return farmBlueprint.containsSoil(pos);
    }

    private boolean townstead$isPlannedOrAdjacentSoil(BlockPos pos) {
        if (townstead$isPlannedSoil(pos)) return true;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (townstead$isPlannedSoil(pos.offset(dx, 0, dz))) return true;
            }
        }
        return false;
    }

    private boolean townstead$isPlannedCropPos(BlockPos cropPos) {
        return townstead$isPlannedSoil(cropPos.below());
    }

    private boolean townstead$isInsideFarmRadius(BlockPos pos) {
        if (farmAnchor == null) return false;
        int farmRadius = townstead$farmRadius();
        int dx = Math.abs(pos.getX() - farmAnchor.getX());
        int dz = Math.abs(pos.getZ() - farmAnchor.getZ());
        int dy = Math.abs(pos.getY() - farmAnchor.getY());
        return dx <= farmRadius && dz <= farmRadius && dy <= VERTICAL_RADIUS;
    }

    private Activity townstead$getCurrentScheduleActivity(VillagerEntityMCA self) {
        long dayTime = self.level().getDayTime() % 24000L;
        return self.getBrain().getSchedule().getActivityAt((int) dayTime);
    }

    private boolean townstead$hasPendingWork(ServerLevel level, VillagerEntityMCA villager, BlockPos anchor) {
        BlockPos prevAnchor = farmAnchor;
        FarmBlueprint prevBlueprint = farmBlueprint;
        com.aetherianartificer.townstead.block.FieldPostBlockEntity prevFieldPost = cachedFieldPost;
        long prevNextBlueprintPlanTick = nextBlueprintPlanTick;
        long prevLastCellPlanSignature = lastCellPlanSignature;
        farmAnchor = anchor;
        try {
            SimpleContainer inv = villager.getInventory();
            boolean hasSeeds = townstead$findSeedSlot(inv, villager) >= 0;
            boolean hasHoe = townstead$hasHoe(inv);
            townstead$refreshBlueprintIfNeeded(level, villager, level.getGameTime(), true);
            HarvestWorkIndex.FarmSnapshot snapshot = HarvestWorkIndex.snapshot(level, farmAnchor, farmBlueprint);
            long gameTime = level.getGameTime();
            if (townstead$findNearestMatureCrop(snapshot, villager, gameTime) != null) return true;
            BlockPos plantSpot = townstead$findNearestPlantSpot(snapshot, level, villager, gameTime);
            if (hasSeeds && plantSpot != null) return true;
            if (!hasSeeds && Switchboard.get(TownsteadConfig.ENABLE_CONTAINER_SOURCING) && plantSpot != null) return true;

            BlockPos tillSpot = townstead$findNearestTillSpot(snapshot, villager, gameTime);
            if (hasHoe && tillSpot != null) return true;
            if (!hasHoe && Switchboard.get(TownsteadConfig.ENABLE_CONTAINER_SOURCING) && tillSpot != null) return true;

            return townstead$isInventoryMostlyFull(inv);
        } finally {
            farmAnchor = prevAnchor;
            farmBlueprint = prevBlueprint;
            cachedFieldPost = prevFieldPost;
            nextBlueprintPlanTick = prevNextBlueprintPlanTick;
            lastCellPlanSignature = prevLastCellPlanSignature;
        }
    }

    private void townstead$refreshBlueprintIfNeeded(ServerLevel level, VillagerEntityMCA villager, long gameTime, boolean force) {
        if (farmAnchor == null) {
            farmBlueprint = null;
            nextBlueprintPlanTick = 0;
            return;
        }
        boolean anchorChanged = farmBlueprint == null || !farmAnchor.equals(farmBlueprint.anchor());
        // Check if the cell plan has changed since last rebuild
        com.aetherianartificer.townstead.block.FieldPostBlockEntity peekPost =
                com.aetherianartificer.townstead.block.FieldPostIndex.findBestForAnchor(level, farmAnchor);
        long currentPlanSig = peekPost != null ? peekPost.getCellPlan().signature() : 0L;
        boolean planChanged = currentPlanSig != lastCellPlanSignature;
        cachedFieldPost = peekPost;
        if (!force && !anchorChanged && !planChanged && gameTime < nextBlueprintPlanTick) return;
        lastCellPlanSignature = currentPlanSig;

        // The Field Post plan is the authoritative source of farm cells.
        // No post or empty plan → no farm work.
        if (peekPost != null && !peekPost.getCellPlan().isEmpty()) {
            com.aetherianartificer.townstead.farming.cellplan.ResolvedCellPlan resolved =
                    com.aetherianartificer.townstead.farming.cellplan.ResolvedCellPlan.resolve(
                            level, peekPost.getBlockPos(), peekPost.getCellPlan());
            farmBlueprint = FarmBlueprint.fromCellPlan(farmAnchor, peekPost.getBlockPos(), resolved);
        } else {
            farmBlueprint = FarmBlueprint.empty(farmAnchor);
        }

        if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
            LOGGER.info(
                    "Farmer {} blueprint plan: source=cell_plan, post={}, personality={}, cells={}",
                    farmAnchor,
                    peekPost != null ? peekPost.getBlockPos() : null,
                    com.aetherianartificer.townstead.compat.mca.McaPersonalityCompat.id(
                            villager.getVillagerBrain().getPersonality()),
                    farmBlueprint.soilCells().size()
            );
            StringBuilder cellDump = new StringBuilder("Farmer ").append(farmAnchor).append(" planned cells:");
            for (com.aetherianartificer.townstead.farming.cellplan.PlannedCell c : farmBlueprint.cells()) {
                cellDump.append(' ').append(c.soilPos().getX()).append(',').append(c.soilPos().getY()).append(',').append(c.soilPos().getZ())
                        .append('[').append(c.desiredSoil()).append('/').append(c.seedAssignment()).append(']');
            }
            LOGGER.info(cellDump.toString());
        }
        // Keep cadence fixed for stability; add light jitter to avoid synchronized planner spikes.
        nextBlueprintPlanTick = gameTime + BLUEPRINT_REPLAN_INTERVAL + level.random.nextInt(201);
    }

    private int townstead$patternClusterCap(String patternId, int base) {
        return switch (patternId) {
            case "compact_plots" -> Math.max(1, Math.min(base, 2));
            case "market_garden" -> Math.max(2, base);
            case "orchard_blocks" -> Math.max(1, Math.min(base, 3));
            case "dryland_rows" -> Math.max(1, base - 1);
            case "rice_paddy" -> Math.max(1, Math.min(base, 2));
            case "tomato_garden" -> Math.max(1, base);
            default -> base;
        };
    }

    private int townstead$patternPlotCap(String patternId, int base) {
        return switch (patternId) {
            case "compact_plots" -> Math.max(16, base / 2);
            case "market_garden" -> Math.max(32, base);
            case "orchard_blocks" -> Math.max(24, (base * 3) / 4);
            case "dryland_rows" -> Math.max(20, (base * 2) / 3);
            case "rice_paddy" -> Math.max(12, base / 3);
            case "tomato_garden" -> Math.max(24, (base * 3) / 4);
            default -> base;
        };
    }

    private static String townstead$chronicleFarmVerb(String source) {
        return switch (source) {
            case "harvest" -> "townstead:harvested";
            case "plant" -> "townstead:planted";
            case "till" -> "townstead:tilled";
            case "groom" -> "townstead:groomed";
            case "irrigate" -> "townstead:irrigated";
            case "fertilize" -> "townstead:fertilized";
            default -> "townstead:farmed";
        };
    }

    /** What a harvest brought in: the first drop that is not the crop's own seed, else the seed. */
    private static net.minecraft.resources.ResourceLocation townstead$harvestProduct(List<ItemStack> drops, BlockState state) {
        net.minecraft.world.item.Item seed = state.getBlock().asItem();
        for (ItemStack drop : drops) {
            if (!drop.isEmpty() && drop.getItem() != seed) return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(drop.getItem());
        }
        return seed == net.minecraft.world.item.Items.AIR ? null : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(seed);
    }

    private void townstead$awardFarmerXp(ServerLevel level, VillagerEntityMCA villager, long gameTime, int amount, String source,
                                         net.minecraft.resources.ResourceLocation objectId, BlockPos workPos) {
        if (amount <= 0) return;
        TownsteadVillager.ProfessionMemory mem = TownsteadVillagers.get(villager).professionMemory();
        ProfessionProgress.GainResult result = com.aetherianartificer.townstead.profession.career.CareerProgression
                .completeWork(villager, com.aetherianartificer.townstead.profession.career.Careers.FARMER,
                        amount, gameTime, townstead$chronicleFarmVerb(source), objectId, null, amount,
                        workPos == null ? null : workPos.immutable(), ItemStack.EMPTY);
        if (result.appliedXp() <= 0) return;
        CompoundTag hungerTag = TownsteadVillagers.get(villager).needs().hungerTag();
        //? if neoforge {
        PacketDistributor.sendToPlayersTrackingEntity(villager, Townstead.townstead$hungerSync(villager, hungerTag));
        //?} else if forge {
        /*TownsteadNetwork.sendToTrackingEntity(villager, Townstead.townstead$hungerSync(villager, hungerTag));
        *///?}

        if (result.tierUp()) {
            String chatKey = "dialogue.chat.farmer_progress.tier_up/" + (1 + level.random.nextInt(6));
            villager.sendChatToAllAround(chatKey);
            villager.getLongTermMemory().remember("townstead.farmer.tier_up");
            villager.getLongTermMemory().remember("townstead.farmer.tier." + result.tierAfter());
            villager.getLongTermMemory().remember("townstead.farmer.discovery.unlock");
            villager.getLongTermMemory().remember("townstead.farmer.discovery.tier." + result.tierAfter());
            if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
                LOGGER.info(
                        "Farmer {} tier up: {} -> {} (source={}, xp={}, next={})",
                        villager.getUUID(),
                        result.tierBefore(),
                        result.tierAfter(),
                        source,
                        ProfessionProgress.getXp(mem, com.aetherianartificer.townstead.profession.career.Careers.FARMER),
                        ProfessionProgress.getXpToNextTier(mem, com.aetherianartificer.townstead.profession.career.Careers.FARMER)
                );
            }
        }
    }

    private void townstead$setBlockedReason(ServerLevel level, VillagerEntityMCA villager, HungerData.FarmBlockedReason reason) {
        if (blockedReason == reason) return;
        HungerData.FarmBlockedReason previous = blockedReason;
        blockedReason = reason;

        TownsteadVillager.Needs needs = TownsteadVillagers.get(villager).needs();
        if (needs.farmBlockedReason() != reason) {
            needs.setFarmBlockedReason(reason);
        }
        //? if neoforge {
        PacketDistributor.sendToPlayersTrackingEntity(villager, new FarmStatusSyncPayload(villager.getId(), reason.id()));
        //?} else if forge {
        /*TownsteadNetwork.sendToTrackingEntity(villager, new FarmStatusSyncPayload(villager.getId(), reason.id()));
        *///?}
        if (reason == HungerData.FarmBlockedReason.NONE) {
            nextRequestTick = 0;
        } else {
            // Delay first request so transient states do not spam chat.
            long soonest = level.getGameTime() + REQUEST_INITIAL_DELAY_TICKS;
            if (nextRequestTick < soonest) nextRequestTick = soonest;
        }

        if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
            LOGGER.info("Farmer {} blocked state: {} -> {}", villager.getUUID(), previous.id(), reason.id());
        }
    }

    private int townstead$farmRadius() {
        // If a Field Post covers this anchor, use its radius so the farmer's zone matches the full
        // painted plan. Otherwise fall back to the config default.
        if (cachedFieldPost != null) {
            // Add a small margin over the post's radius so edge cells are pathable.
            return Math.max(Switchboard.get(TownsteadConfig.FARMER_FARM_RADIUS), cachedFieldPost.getRadius() + 4);
        }
        return Switchboard.get(TownsteadConfig.FARMER_FARM_RADIUS);
    }

    private int townstead$cellCooldownTicks() {
        return Switchboard.get(TownsteadConfig.FARMER_CELL_COOLDOWN_TICKS);
    }

    private int townstead$pathfailMaxRetries() {
        return Switchboard.get(TownsteadConfig.FARMER_PATHFAIL_MAX_RETRIES);
    }

    private int townstead$idleBackoffTicks(VillagerEntityMCA villager) {
        int base = Switchboard.get(TownsteadConfig.FARMER_IDLE_BACKOFF_TICKS);
        return townstead$scaleInt(base, townstead$profile(villager).idleBackoffScale(), 10, 200);
    }

    private String townstead$detectCropPatternHint(SimpleContainer inv) {
        if (!FarmerCropCompatRegistry.hasAnyLoadedProvider()) return null;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            String hint = FarmerCropCompatRegistry.patternHintForSeed(inv.getItem(i));
            if (hint != null) {
                if ("rice_paddy".equals(hint)
                        && !Switchboard.get(TownsteadConfig.ENABLE_FARMER_WATER_PLACEMENT)) continue;
                return hint;
            }
        }
        return null;
    }

    private int townstead$waterSourceSearchRadius() {
        return Math.max(8, Switchboard.get(TownsteadConfig.FARMER_WATER_SOURCE_SEARCH_RADIUS));
    }

    private int townstead$waterSourceVerticalRadius() {
        return Math.max(2, Switchboard.get(TownsteadConfig.FARMER_WATER_SOURCE_VERTICAL_RADIUS));
    }

    private int townstead$groomRadius() {
        if (cachedFieldPost != null) {
            if (!cachedFieldPost.isGroomEnabled()) return 0;
            return cachedFieldPost.getGroomRadius();
        }
        return Math.max(0, Switchboard.get(TownsteadConfig.FARMER_GROOM_RADIUS));
    }

    private int townstead$groomScanIntervalTicks() {
        return Math.max(20, Switchboard.get(TownsteadConfig.FARMER_GROOM_SCAN_INTERVAL_TICKS));
    }

    private void townstead$maybeAnnounceRequest(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (!com.aetherianartificer.townstead.work.feedback.WorkFeedbackTicker
                .repeatedRequestsEnabled()) return;
        if (blockedReason == HungerData.FarmBlockedReason.NONE) return;
        if (gameTime < nextRequestTick) return;
        if (level.getNearestPlayer(villager, REQUEST_RANGE) == null) {
            nextRequestTick = gameTime + 200;
            return;
        }

        String rule = switch (blockedReason) {
            case NO_FIELD_POST -> "no_field_post";
            case NO_SEEDS -> "no_seeds";
            case NO_TOOL -> "no_tool";
            case NO_WATER_PLAN -> "no_water_plan";
            case NO_SUPPORT -> "no_support";
            case UNREACHABLE -> "unreachable";
            case OUT_OF_SCOPE -> "out_of_scope";
            case NO_VALID_TARGET, UNSUPPORTED_CROP -> null;
            default -> null;
        };
        if (rule == null) return;

        if (!com.aetherianartificer.townstead.work.feedback.WorkFeedbackTicker.send(
                villager,
                com.aetherianartificer.townstead.profession.career.Careers.FARMER,
                rule, gameTime)) return;
        // Hook for MCA ChatAI/LLM context and future prompt conditioning.
        villager.getLongTermMemory().remember("townstead.farm_request.any");
        villager.getLongTermMemory().remember("townstead.farm_request." + blockedReason.id());
        long baseInterval = com.aetherianartificer.townstead.work.feedback.WorkFeedbackTicker
                .effectiveInterval(com.aetherianartificer.townstead.profession.career.Careers.FARMER);
        long personalityInterval = Math.round(baseInterval
                * townstead$profile(villager).requestIntervalScale());
        long interval = Math.max(baseInterval, Math.min(72000L, personalityInterval));
        nextRequestTick = gameTime + interval;
    }

    private FarmerPersonalityProfile townstead$profile(VillagerEntityMCA villager) {
        return FarmerPersonalityProfile.forVillager(villager);
    }

    private int townstead$scaleInt(int base, double scale, int min, int max) {
        int scaled = (int) Math.round(base * scale);
        return Math.max(min, Math.min(max, scaled));
    }

    private void debugTick(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (!Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) return;
        if (gameTime < nextDebugTick) return;
        if (!(level.getNearestPlayer(villager, REQUEST_RANGE) instanceof ServerPlayer player)) return;
        String name = villager.getName().getString();
        String id = villager.getUUID().toString();
        if (id.length() > 8) id = id.substring(0, 8);
        WorkSiteView site = activeWorkSite(level, villager);
        WorkTarget target = activeWorkTarget(level, villager);
        WorkNavigationMetrics.Snapshot navSnapshot = WorkNavigationMetrics.snapshot();
        String anchor = farmAnchor == null ? "none" : farmAnchor.getX() + "," + farmAnchor.getY() + "," + farmAnchor.getZ();
        String navMode = farmAnchor == null ? "search" : (target == null ? "search" : "zone");
        player.sendSystemMessage(Component.literal("[FarmerDBG:" + name + "#" + id + "] action=" + actionType.name()
                + " anchor=" + anchor
                + " target=" + (target == null ? "none" : target.describe())
                + " blocked=" + blockedReason.name()
                + " mode=" + navMode + " site=" + (site == null ? "none" : site.describe())
                + " nav=" + navSnapshot.snapshotRebuilds() + "/" + navSnapshot.pathAttempts()
                + "/" + navSnapshot.pathSuccesses() + "/" + navSnapshot.pathFailures()));
        nextDebugTick = gameTime + 100L;
    }

    private static boolean townstead$isFatigueGated(VillagerEntityMCA villager) {
        if (!TownsteadConfig.isVillagerFatigueEnabled()) return false;
        TownsteadVillager.Needs needs = TownsteadVillagers.get(villager).needs();
        return needs.gated() || needs.fatigue() >= FatigueData.DROWSY_THRESHOLD;
    }
}
