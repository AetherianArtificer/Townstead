package com.aetherianartificer.townstead.hunger;

import com.aetherianartificer.townstead.Townstead;
import com.aetherianartificer.townstead.TownsteadConfig;
import com.aetherianartificer.townstead.switchboard.Switchboard;
import com.aetherianartificer.townstead.profession.career.PlayerFishingEvents;
import com.aetherianartificer.townstead.compat.starcatcher.StarcatcherCompat;
import com.aetherianartificer.townstead.dock.Dock;
import com.aetherianartificer.townstead.dock.DockBerthClaims;
import com.aetherianartificer.townstead.dock.DockLocationIndex;
import com.aetherianartificer.townstead.recognition.RecognitionEffects;
import com.aetherianartificer.townstead.work.WorkMovement;
import com.aetherianartificer.townstead.work.WorkNavigationMetrics;
import com.aetherianartificer.townstead.work.WorkNavigationResult;
import com.aetherianartificer.townstead.work.WorkPathing;
import com.aetherianartificer.townstead.work.WorkSiteView;
import com.aetherianartificer.townstead.work.WorkTarget;
import com.aetherianartificer.townstead.work.WorkTargetFailures;
import com.aetherianartificer.townstead.work.WorkTargetProgress;
import com.aetherianartificer.townstead.work.WorkTaskAdapter;
import com.aetherianartificer.townstead.fatigue.FatigueData;
import com.aetherianartificer.townstead.villager.TownsteadVillager;
import com.aetherianartificer.townstead.villager.TownsteadVillagers;
//? if forge {
/*import com.aetherianartificer.townstead.TownsteadNetwork;
*///?}
import com.google.common.collect.ImmutableMap;
import com.mojang.authlib.GameProfile;
import com.aetherianartificer.townstead.work.WorkTaskDeclarations;
import com.aetherianartificer.townstead.profession.def.WorkTaskTypes;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.brain.VillagerBrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
//? if >=1.21 {
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
//?}
//? if neoforge {
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.network.PacketDistributor;
//?} else if forge {
/*import net.minecraftforge.common.util.FakePlayerFactory;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Fisherman work task: villagers with a barrel POI fish from nearby water. Uses a per-level
 * FakePlayer to own a real FishingHook, rolls the vanilla fishing loot table, and deposits
 * the catch to the barrel (or nearby storage as a fallback).
 *
 * State machine:
 *   IDLE → FETCH_ROD → GO_TO_WATER → CAST → WAIT_FOR_BITE → REEL → IDLE
 *                                                                ↓ (inv ≥ threshold)
 *                                                      RETURN_TO_BARREL → DEPOSIT → IDLE
 */
public class FishermanWorkTask extends Behavior<VillagerEntityMCA> implements WorkTaskAdapter {
    private static final Logger LOGGER = LoggerFactory.getLogger(Townstead.MOD_ID + "/FishermanWorkTask");

    private static final int VERTICAL_RADIUS = 3;
    // Water bodies are usually below the barrel (ponds, shorelines at lower Y), so
    // search biased downward.
    private static final int WATER_VERTICAL_RADIUS_DOWN = 8;
    private static final int WATER_VERTICAL_RADIUS_UP = 3;
    private static final int CLOSE_ENOUGH = 1;
    private static final double ARRIVAL_DISTANCE_SQ = 1.44; // slightly farther for fishing
    private static final float WALK_SPEED = 0.52f;
    // MAX_DURATION caps how long the Behavior can run before vanilla forces a
    // restart. Bites can take up to ~45s and a full cycle (walk → aim → wait →
    // reel) can occupy most of a work shift, so give it plenty of headroom.
    private static final int MAX_DURATION = 6000;
    private static final int TARGET_STUCK_TICKS = 60;
    private static final int TARGET_BLACKLIST_TICKS = 200;
    private static final int PATHFAIL_MAX_RETRIES = 3;
    private static final int IDLE_BACKOFF_TICKS = 60;
    private static final int REQUEST_RANGE = 24;
    private static final int REQUEST_INITIAL_DELAY_TICKS = 1200;
    //? if >=1.21 {
    private static final ResourceLocation PROFESSION = ResourceLocation.parse("minecraft:fisherman");
    //?} else {
    /*private static final ResourceLocation PROFESSION = new ResourceLocation("minecraft", "fisherman");
    *///?}
    private static final int GO_TO_WATER_TIMEOUT_TICKS = 300;
    private static final int CAST_COOLDOWN_TICKS = 40;
    //? if forge {
    /*private static final int HOOK_LINK_REFRESH_TICKS = 1;
    *///?} else {
    private static final int HOOK_LINK_REFRESH_TICKS = 20;
    //?}
    // Pre-cast wind-up: face water, shift weight, brief pause so cast feels
    // deliberate rather than drive-by.
    private static final int AIM_DURATION_TICKS = 24;
    // Bite wait: 10s floor with up to 35s of patience. Lure enchant shaves
    // 5s per level like vanilla. Total: patient enough to read as "waiting."
    private static final int BITE_MIN_TICKS = 200;
    private static final int BITE_RANDOM_TICKS = 700;
    private static final int BITE_LURE_REDUCTION_TICKS = 100;
    // Pier (tier 2+) shortens the bite wait and its minimum floor by 20%.
    // Scaling the floor in lockstep keeps the low end of the range meaningful —
    // otherwise short rolls would just clip at BITE_MIN_TICKS and the player
    // wouldn't feel the bonus when lure was low.
    private static final int PIER_BITE_SPEED_PCT = 80;
    // Wharf (tier 3) rolls the fishing loot table a second time with this
    // probability per reel. Merged into the villager's inventory like the
    // primary catch; the rod is NOT damaged extra.
    private static final float WHARF_DOUBLE_CATCH_CHANCE = 0.15F;
    // Last stretch of the wait: nibble cue plays, villager leans in.
    private static final int NIBBLE_LEAD_TICKS = 30;
    // Ambient micro-actions while waiting: subtle look offsets so the villager
    // reads as alive rather than frozen.
    private static final int AMBIENT_LOOK_INTERVAL_TICKS = 80;
    private static final int AMBIENT_GLANCE_INTERVAL_TICKS = 240;
    private static final int AMBIENT_GLANCE_RADIUS = 6;
    private static final int STORAGE_DEPOSIT_RADIUS = 16;
    private static final int STORAGE_DEPOSIT_VERTICAL = 3;
    // Close-enough radius to consider the villager arrived at the barrel for
    // Wider than ARRIVAL_DISTANCE_SQ so a worker beside a large modded container does not jitter
    // while trying to occupy one exact stand block.
    private static final double RETURN_TO_STORAGE_ARRIVAL_RADIUS_SQ = 9.0; // 3 blocks

    // Derive a stable FakePlayer UUID from the villager's UUID so each fisherman gets
    // their own owner (prevents multi-fisherman state collisions) and the FakePlayer
    // persists across shifts via FakePlayerFactory's internal caching.
    private static GameProfile fishingProfileFor(VillagerEntityMCA villager) {
        UUID vUuid = villager.getUUID();
        UUID fakeUuid = UUID.nameUUIDFromBytes(("townstead:fisherman:" + vUuid).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return new GameProfile(fakeUuid, "[TownsteadFisherman]");
    }

    private enum Phase {
        IDLE,
        FETCH_ROD,
        GO_TO_WATER,
        AIM,
        CAST,
        WAIT_FOR_BITE,
        REEL,
        RETURN_TO_BARREL,
        DEPOSIT
    }

    // ── Task state ──
    private Phase phase = Phase.IDLE;
    /** While the clock reads earlier than this, the fisherman is at ease and ticks do nothing. */
    private long restUntilTick;
    private long phaseEnteredTick;
    private @Nullable BlockPos stationAnchor;
    private @Nullable FishingWaterIndex.FishingSpot currentWaterSpot;
    // Dock detected around the barrel on the most recent water-spot acquisition.
    // Drives the tier bonus applied during spawnHook: tier 2 adds +1 Luck of the Sea,
    // tier 3 adds +1 Luck and +1 Lure — but only when the chosen water spot is
    // inside the dock's bounds (i.e., the villager is actually casting from the deck).
    private @Nullable Dock currentDock;
    private long biteDeadline = Long.MAX_VALUE;
    private long nextCastReadyTick;
    private @Nullable WeakReference<FishingHook> currentHook;
    private long hookSpawnedTick;
    // Casts in a row whose bobber came to rest out of the water.
    private int castMisfires;
    private @Nullable ItemStack currentRod;
    private @Nullable BlockPos storageTarget;
    private long nextHookLinkSyncTick;
    // Set once per bite when NIBBLE_LEAD_TICKS remain — triggers the lean-in
    // look and plays a splash cue.
    private boolean nibbleTriggered;
    // Independent timers for subtle look variations during WAIT_FOR_BITE.
    private long nextAmbientLookTick;
    private long nextAmbientGlanceTick;

    // Hand visuals (rod held during work shift) are handled by WorkToolTicker,
    // which runs per-tick on the server and swaps the villager's main hand
    // to match a profession→tool rule.

    // ── Request/debug cadence ──
    private HungerData.FishermanBlockedReason blockedReason = HungerData.FishermanBlockedReason.NONE;
    private long nextRequestTick;
    private long nextDebugTick;

    // ── Navigation tracking ──
    private final WorkTargetProgress targetProgress = new WorkTargetProgress();
    private final WorkTargetFailures targetFailures = new WorkTargetFailures();

    // Nearby-barrel fallback when the vanilla JOB_SITE memory isn't populated
    // (MCA villagers don't always set it the way vanilla fishermen do).
    private static final int BARREL_SEARCH_RADIUS = 24;
    private static final int BARREL_SEARCH_VERTICAL = 4;
    private static final long BARREL_CACHE_TTL_TICKS = 60L;

    private @Nullable BlockPos cachedBarrelAnchor;
    private long cachedBarrelUntilTick;

    public FishermanWorkTask() {
        super(ImmutableMap.of(
                MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED
        ), MAX_DURATION);
    }

    // ── Lifecycle ──

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, VillagerEntityMCA villager) {
        if (townstead$isFatigueGated(villager)) return false;
        VillagerBrain<?> brain = villager.getVillagerBrain();
        if (!WorkTaskDeclarations.permitsTask(villager, WorkTaskTypes.FISH)) return false;
        if (brain.isPanicking() || villager.getLastHurtByMob() != null) return false;
        if (townstead$getCurrentScheduleActivity(villager) != Activity.WORK) return false;
        BlockPos anchor = townstead$resolveBarrelAnchor(level, villager);
        return anchor != null && townstead$orderAllowsFishing(level, villager, anchor);
    }

    @Override
    protected void start(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        phase = Phase.IDLE;
        phaseEnteredTick = gameTime;
        stationAnchor = townstead$resolveBarrelAnchor(level, villager);
        currentWaterSpot = null;
        currentDock = null;
        biteDeadline = Long.MAX_VALUE;
        nextCastReadyTick = 0L;
        currentHook = null;
        currentRod = FishermanSupplyManager.findRodInInventory(villager.getInventory());
        storageTarget = null;
        restUntilTick = 0L;
        targetProgress.reset();
        nextRequestTick = 0L;
        nibbleTriggered = false;
        nextAmbientLookTick = 0L;
        nextAmbientGlanceTick = 0L;
        townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NONE);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (townstead$isFatigueGated(villager)) return false;
        VillagerBrain<?> brain = villager.getVillagerBrain();
        if (!WorkTaskDeclarations.permitsTask(villager, WorkTaskTypes.FISH)) return false;
        if (brain.isPanicking() || villager.getLastHurtByMob() != null) return false;
        if (townstead$getCurrentScheduleActivity(villager) != Activity.WORK) return false;
        if (stationAnchor == null) {
            stationAnchor = townstead$resolveBarrelAnchor(level, villager);
        }
        return stationAnchor != null;
    }

    @Override
    protected void stop(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (townstead$getCurrentScheduleActivity(villager) != Activity.WORK) {
            townstead$depositCatchAtShiftEnd(level, villager);
        }
        discardHook(level);
        releaseCurrentWaterSpot(level, villager);
        phase = Phase.IDLE;
        currentDock = null;
        currentRod = null;
        storageTarget = null;
        biteDeadline = Long.MAX_VALUE;
        nextCastReadyTick = 0L;
        targetProgress.reset();
        targetFailures.reset();
        WorkPathing.clearMovementIntent(villager);
        townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NONE);
    }

    @Override
    protected void tick(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        debugTick(level, villager, gameTime);

        // At ease: hopelessly blocked (no rod anywhere, no water) means rest on your feet and
        // let the brain wander, not re-ask the world the same question every tick.
        if (gameTime < restUntilTick) return;

        if (stationAnchor == null) {
            stationAnchor = townstead$resolveBarrelAnchor(level, villager);
        }
        if (stationAnchor == null) {
            townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NO_BARREL);
            townstead$maybeAnnounceRequest(level, villager, gameTime);
            return;
        }

        // Refresh cached rod reference if it got removed from inventory (broken,
        // dropped, pulled out by the player, swapped via the villager editor,
        // etc.). When this happens, discard any active hook so the prior cast's
        // line disappears — otherwise a swap during WAIT_FOR_BITE leaves an
        // orphaned hook rendering alongside the new cast's line ("double line"
        // bug).
        if (currentRod != null && (currentRod.isEmpty() || !inventoryContains(villager.getInventory(), currentRod))) {
            discardHook(level);
            currentRod = FishermanSupplyManager.findRodInInventory(villager.getInventory());
            if (currentRod == null) {
                enterPhase(Phase.FETCH_ROD, gameTime);
            } else if (phase == Phase.WAIT_FOR_BITE || phase == Phase.CAST || phase == Phase.AIM) {
                // Rod swap mid-cast: restart the cast cycle cleanly instead of
                // leaving the state machine expecting the old hook to bite.
                enterPhase(Phase.IDLE, gameTime);
            }
        }

        switch (phase) {
            case IDLE -> tickIdle(level, villager, gameTime);
            case FETCH_ROD -> tickFetchRod(level, villager, gameTime);
            case GO_TO_WATER -> tickGoToWater(level, villager, gameTime);
            case AIM -> tickAim(level, villager, gameTime);
            case CAST -> tickCast(level, villager, gameTime);
            case WAIT_FOR_BITE -> tickWaitForBite(level, villager, gameTime);
            case REEL -> tickReel(level, villager, gameTime);
            case RETURN_TO_BARREL -> tickReturnToBarrel(level, villager, gameTime);
            case DEPOSIT -> tickDeposit(level, villager, gameTime);
        }

        townstead$maybeAnnounceRequest(level, villager, gameTime);
    }

    // ── Phase handlers ──

    private void tickIdle(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        int threshold = Math.max(1, Switchboard.get(TownsteadConfig.FISHERMAN_INVENTORY_FULL_THRESHOLD));
        int nonRodCount = countNonRodItems(villager.getInventory());
        // An activity line governs future casts, never a catch already in flight. Pausing while
        // the bobber is out therefore lets that cast finish; once idle, the fisherman carries
        // any result home before standing down instead of abandoning it in their pockets.
        if (stationAnchor != null && !townstead$orderAllowsFishing(level, villager, stationAnchor)) {
            if (nonRodCount > 0) {
                enterPhase(Phase.RETURN_TO_BARREL, gameTime);
            } else {
                restUntilTick = gameTime + com.aetherianartificer.townstead.work.WorkRest.REST_TICKS;
            }
            return;
        }
        if (nonRodCount >= threshold) {
            enterPhase(Phase.RETURN_TO_BARREL, gameTime);
            return;
        }

        if (currentRod == null || currentRod.isEmpty()) {
            enterPhase(Phase.FETCH_ROD, gameTime);
            return;
        }

        if (gameTime < nextCastReadyTick) {
            // short cooldown before next cast; hold position.
            return;
        }

        // Look up a water spot on-demand. Picks a random unclaimed spot; if no
        // water within the configured radius, expands the search automatically.
        if (currentWaterSpot == null) {
            if (!acquireUnclaimedWaterSpot(level, villager, gameTime)) {
                townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NO_WATER);
                // Same at-ease rest as a missing rod: the water scan is not cheap, and the
                // pond does not refill mid-stare.
                restUntilTick = gameTime + com.aetherianartificer.townstead.work.WorkRest.REST_TICKS;
                return;
            }
        }

        townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NONE);
        enterPhase(Phase.GO_TO_WATER, gameTime);
    }

    /** The Dock/Hut Order Sheet is an activity switch; the vanilla loot roll stays untouched. */
    private static boolean townstead$orderAllowsFishing(ServerLevel level,
                                                         VillagerEntityMCA villager,
                                                         BlockPos anchor) {
        return com.aetherianartificer.townstead.work.order.WorksiteOrders.allows(
                        level, anchor, WorkTaskTypes.FISH)
                && !com.aetherianartificer.townstead.work.order.WorksiteOrders.outranked(
                        level, villager, anchor, WorkTaskTypes.FISH);
    }

    private void tickFetchRod(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        ItemStack inv = FishermanSupplyManager.findRodInInventory(villager.getInventory());
        if (inv != null && !inv.isEmpty()) {
            currentRod = inv;
            townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NONE);
            enterPhase(Phase.IDLE, gameTime);
            return;
        }

        if (FishermanSupplyManager.pullRodFromStorage(
                level, villager, stationAnchor,
                STORAGE_DEPOSIT_RADIUS, STORAGE_DEPOSIT_VERTICAL)) {
            currentRod = FishermanSupplyManager.findRodInInventory(villager.getInventory());
            if (currentRod != null && !currentRod.isEmpty()) {
                townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NONE);
                enterPhase(Phase.IDLE, gameTime);
                return;
            }
        }

        // No rod on them and none in storage: at ease. Retrying every tick pinned the
        // fisherman to the barrel and hammered the storage search; a rod does not appear by
        // being stared at. The rest expires on its own and this asks again.
        townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NO_ROD);
        restUntilTick = gameTime + com.aetherianartificer.townstead.work.WorkRest.REST_TICKS;
        enterPhase(Phase.IDLE, gameTime);
    }

    private void tickGoToWater(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (currentWaterSpot == null) {
            if (!acquireUnclaimedWaterSpot(level, villager, gameTime)) {
                townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NO_WATER);
                enterPhase(Phase.IDLE, gameTime);
                return;
            }
        }

        BlockPos stand = currentWaterSpot.standPos();
        if (targetFailures.isBlacklisted(stand, gameTime)) {
            // Release this spot so other fishermen can try it and this villager looks elsewhere.
            releaseCurrentWaterSpot(level, villager);
            enterPhase(Phase.IDLE, gameTime);
            return;
        }

        // Fast path: already at the water stand (e.g. we just reeled in and
        // inventory hasn't tripped the deposit threshold, or a previous hold
        // teleport left us here). Skip a pointless nav cycle that could get
        // rejected as BLOCKED despite zero distance to travel.
        double dxs = villager.getX() - (stand.getX() + 0.5);
        double dzs = villager.getZ() - (stand.getZ() + 0.5);
        if (dxs * dxs + dzs * dzs <= ARRIVAL_DISTANCE_SQ) {
            targetProgress.reset();
            enterPhase(Phase.AIM, gameTime);
            return;
        }

        WorkNavigationResult result = WorkMovement.tickMoveToTarget(
                villager,
                WorkTarget.zonePoint(stand, stationAnchor, "water"),
                WALK_SPEED,
                CLOSE_ENOUGH,
                ARRIVAL_DISTANCE_SQ,
                targetProgress,
                targetFailures,
                gameTime,
                TARGET_STUCK_TICKS,
                PATHFAIL_MAX_RETRIES,
                TARGET_BLACKLIST_TICKS
        );
        if (result == WorkNavigationResult.MOVING) {
            if (gameTime - phaseEnteredTick > GO_TO_WATER_TIMEOUT_TICKS) {
                // Took too long; back off and retry with a different spot.
                targetFailures.recordFailure(stand, gameTime, PATHFAIL_MAX_RETRIES, TARGET_BLACKLIST_TICKS);
                releaseCurrentWaterSpot(level, villager);
                targetProgress.reset();
                enterPhase(Phase.IDLE, gameTime);
            }
            return;
        }
        if (result == WorkNavigationResult.ARRIVED) {
            targetProgress.reset();
            enterPhase(Phase.AIM, gameTime);
            return;
        }
        if (result == WorkNavigationResult.BLOCKED) {
            if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
                LOGGER.info("[Fisherman] GO_TO_WATER blocked: villager@({},{},{}) stand={} water={} anchor={}",
                        villager.getX(), villager.getY(), villager.getZ(),
                        stand, currentWaterSpot == null ? "?" : currentWaterSpot.waterPos(),
                        stationAnchor);
            }
            releaseCurrentWaterSpot(level, villager);
            targetProgress.reset();
            townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.UNREACHABLE);
            enterPhase(Phase.IDLE, gameTime);
        }
    }

    /**
     * Pre-cast wind-up. The villager stands at the water's edge, faces the
     * intended cast target, and pauses briefly so the upcoming swing reads
     * as a deliberate cast rather than a drive-by arm wave.
     */
    private void tickAim(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (currentWaterSpot == null) {
            enterPhase(Phase.IDLE, gameTime);
            return;
        }
        BlockPos waterPos = currentWaterSpot.waterPos();
        villager.getLookControl().setLookAt(
                waterPos.getX() + 0.5, waterPos.getY() + 0.5, waterPos.getZ() + 0.5);
        townstead$holdPosition(villager);
        if (gameTime - phaseEnteredTick >= AIM_DURATION_TICKS) {
            enterPhase(Phase.CAST, gameTime);
        }
    }

    /**
     * Stop the villager in place. MCA's WORK activity has concurrent behaviors
     * that can set WALK_TARGET every tick (wander, job-site drift, etc.); we
     * erase that memory, halt navigation, and kill horizontal motion. If the
     * villager has drifted noticeably off the stand spot we snap them back —
     * micro-jitter is strictly preferable to a fisherman wandering mid-wait.
     * Vertical velocity is preserved so gravity still pulls them down to the
     * ground normally.
     */
    private void townstead$holdPosition(VillagerEntityMCA villager) {
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        villager.getNavigation().stop();
        Vec3 mv = villager.getDeltaMovement();
        villager.setDeltaMovement(0.0, Math.min(mv.y, 0.0), 0.0);
        villager.setJumping(false);
        if (currentWaterSpot != null) {
            BlockPos stand = currentWaterSpot.standPos();
            double dx = villager.getX() - (stand.getX() + 0.5);
            double dz = villager.getZ() - (stand.getZ() + 0.5);
            double distSq = dx * dx + dz * dz;
            // Also snap Y back to the stand level if the villager has drifted
            // vertically — otherwise a float/fall during fishing leaves them
            // lodged at an off-Y position, which confuses the navigator when
            // the next phase tries to path anywhere.
            double dy = Math.abs(villager.getY() - stand.getY());
            if (distSq > 0.36 || dy > 0.5) {
                villager.teleportTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
            }
        }
    }

    private void tickCast(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (currentRod == null || currentRod.isEmpty()) {
            currentRod = FishermanSupplyManager.findRodInInventory(villager.getInventory());
            if (currentRod == null) {
                enterPhase(Phase.FETCH_ROD, gameTime);
                return;
            }
        }
        if (currentWaterSpot == null) {
            enterPhase(Phase.IDLE, gameTime);
            return;
        }

        townstead$holdPosition(villager);
        CastPlan plan = townstead$planCast(level, villager, currentWaterSpot.waterPos());
        if (plan == null) {
            // No arc from this stand reaches the pond: walls, the deck, or water that is
            // not part of it. Give the stand up instead of casting into the scenery.
            townstead$castMisfire(level, villager, gameTime, true);
            return;
        }
        BlockPos castTarget = plan.target();
        villager.getLookControl().setLookAt(
                castTarget.getX() + 0.5, castTarget.getY() + 0.5, castTarget.getZ() + 0.5);
        villager.swing(InteractionHand.MAIN_HAND);

        if (!spawnHook(level, villager, plan)) {
            // Owner couldn't be obtained; stay in cast and try again next tick.
            return;
        }

        level.playSound(null, villager.getX(), villager.getY(), villager.getZ(),
                net.minecraft.sounds.SoundEvents.FISHING_BOBBER_THROW,
                net.minecraft.sounds.SoundSource.NEUTRAL,
                0.5F, 0.4F / (level.random.nextFloat() * 0.4F + 0.8F));

        int lure = com.aetherianartificer.townstead.root.hook.PhenoHooks.fishingLure(villager, currentRod,
                townstead$fishingSpeedLevel(level, currentRod) + townstead$dockLureBonus());
        int wait = BITE_MIN_TICKS + level.random.nextInt(Math.max(1, BITE_RANDOM_TICKS))
                - lure * BITE_LURE_REDUCTION_TICKS;
        int floor = BITE_MIN_TICKS;
        if (townstead$dockBiteSpeedActive()) {
            wait = wait * PIER_BITE_SPEED_PCT / 100;
            floor = BITE_MIN_TICKS * PIER_BITE_SPEED_PCT / 100;
        }
        biteDeadline = gameTime + Math.max(floor, wait);
        nibbleTriggered = false;
        nextAmbientLookTick = gameTime + AMBIENT_LOOK_INTERVAL_TICKS;
        nextAmbientGlanceTick = gameTime + AMBIENT_GLANCE_INTERVAL_TICKS;
        townstead$maybeAnnounceFirstDockUse(level, villager);
        enterPhase(Phase.WAIT_FOR_BITE, gameTime);
    }

    /**
     * Sets up the FakePlayer + FishingHook. Returns false if the FakePlayer is
     * unavailable. Called from tickCast initially, and from tickWaitForBite if the
     * hook self-despawns (vanilla checks owner's hand/distance each tick).
     */
    private boolean spawnHook(ServerLevel level, VillagerEntityMCA villager, CastPlan plan) {
        if (currentRod == null || currentRod.isEmpty()) return false;
        ServerPlayer fakePlayer = getFishingActor(level, villager);
        if (fakePlayer == null) return false;

        // Yaw and pitch come from the cast simulation, so vanilla's own
        // launch math sends the bobber along the arc that was checked.
        BlockPos waterPos = plan.target();
        float yaw = plan.yaw();
        float pitch = plan.pitch();

        fakePlayer.setPos(villager.getX(), villager.getY(), villager.getZ());
        fakePlayer.setYRot(yaw);
        fakePlayer.setXRot(pitch);
        fakePlayer.setYHeadRot(yaw);
        fakePlayer.xRotO = pitch;
        fakePlayer.yRotO = yaw;
        // FakePlayer must hold a VANILLA fishing rod or vanilla's
        // FishingHook.shouldStopFishing() discards the hook every tick
        // (it does `stack.is(Items.FISHING_ROD)`, which rejects modded
        // rods like Starcatcher). The real rod in the villager's hand is
        // what we display and damage; this vanilla stand-in just satisfies
        // the owner-hand check.
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, townstead$vanillaRodProxy());

        int luck = com.aetherianartificer.townstead.root.hook.PhenoHooks.fishingLuck(villager, currentRod,
                townstead$fishingLuckLevel(level, currentRod) + townstead$dockLuckBonus());
        int lure = com.aetherianartificer.townstead.root.hook.PhenoHooks.fishingLure(villager, currentRod,
                townstead$fishingSpeedLevel(level, currentRod) + townstead$dockLureBonus());

        // Vanilla constructor places the hook 0.3 blocks forward of the
        // FakePlayer at eye height and applies the normalized look-vector
        // velocity scaled by (0.6/length + 0.5) + small jitter: the same
        // launch townstead$simulateCast checked. Do not override position
        // or deltaMovement afterwards.
        FishingHook hook = new FishingHook(fakePlayer, level, luck, lure);
        // Prime clients tracking the villager before the hook spawn packet can
        // arrive. Use the intended water target as the first cosmetic
        // position so the fallback renderer does not briefly draw a taut line
        // through the villager from the fake player's launch point.
        townstead$broadcastHookLink(level, hook, villager,
                waterPos.getX() + 0.5D, waterPos.getY() + 0.5D, waterPos.getZ() + 0.5D);
        level.addFreshEntity(hook);
        TENDED_HOOKS.put(hook, level.getGameTime());
        currentHook = new WeakReference<>(hook);
        hookSpawnedTick = level.getGameTime();
        nextHookLinkSyncTick = level.getGameTime() + HOOK_LINK_REFRESH_TICKS;
        townstead$broadcastHookLink(level, hook, villager,
                waterPos.getX() + 0.5D, waterPos.getY() + 0.5D, waterPos.getZ() + 0.5D);
        if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
            LOGGER.info("[Fisherman] cast hook id={} from ({},{},{}) yaw={} pitch={} target={} v={}",
                    hook.getId(), villager.getX(), villager.getY(), villager.getZ(),
                    yaw, pitch, waterPos, hook.getDeltaMovement());
        }
        return true;
    }

    // Cast-target tuning. The claimed spot is the water block beside the stand, so
    // aim farther out into the same pond when it has room. Every candidate arc is
    // run through townstead$simulateCast; only arcs that land in the pond count.
    private static final double CAST_TARGET_MIN_DIST = 3.0;
    private static final double CAST_TARGET_MAX_DIST = 8.0;
    private static final int CAST_POOL_SCAN_CAP = 512;
    private static final int CAST_FAR_ATTEMPTS = 6;
    private static final int CAST_NEAR_ATTEMPTS = 4;
    private static final int CAST_SIM_MAX_TICKS = 60;
    private static final float CAST_PITCH_UP = -40.0F;
    private static final float CAST_PITCH_DOWN = 70.0F;
    private static final float CAST_PITCH_STEP = 2.5F;
    // Vanilla FishingHook flight: gravity per tick, then drag after the move.
    private static final double HOOK_GRAVITY = 0.03;
    private static final double HOOK_DRAG = 0.92;
    // A bobber that has not reached water this long after the cast never will.
    private static final int HOOK_SETTLE_TICKS = 60;
    private static final int MAX_CAST_MISFIRES = 3;

    private record CastPlan(BlockPos target, float yaw, float pitch) {}

    /**
     * Pick a cast into the pond that holds {@code nearWaterPos}, with an arc that
     * really lands there from where the villager stands. Prefers water 3-8 blocks
     * out; on a small pond, falls back to water closer in. Null when no arc
     * from this stand reaches the pond.
     */
    private static @Nullable CastPlan townstead$planCast(ServerLevel level, VillagerEntityMCA villager, BlockPos nearWaterPos) {
        if (!FishingWaterIndex.isOpenSurfaceWater(level, nearWaterPos)) return null;
        ServerPlayer actor = getFishingActor(level, villager);
        double eyeHeight = actor != null ? actor.getEyeHeight() : 1.62;
        java.util.Set<Long> pond = townstead$castablePond(level, villager, nearWaterPos);
        for (BlockPos target : townstead$castTargets(level, villager, nearWaterPos, pond)) {
            CastPlan plan = townstead$aimAt(level, villager, eyeHeight, target, pond);
            if (plan != null) return plan;
        }
        return null;
    }

    /** Open surface water joined to {@code start} on the same level, within cast range. */
    private static java.util.Set<Long> townstead$castablePond(ServerLevel level, VillagerEntityMCA villager, BlockPos start) {
        double maxDistSq = (CAST_TARGET_MAX_DIST + 1.0) * (CAST_TARGET_MAX_DIST + 1.0);
        java.util.Set<Long> pond = new java.util.HashSet<>();
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>();
        pond.add(start.asLong());
        queue.add(start);
        while (!queue.isEmpty() && pond.size() < CAST_POOL_SCAN_CAP) {
            BlockPos cur = queue.poll();
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                BlockPos next = cur.relative(dir);
                if (pond.contains(next.asLong())) continue;
                if (townstead$horizDistSq(villager, next) > maxDistSq) continue;
                if (!FishingWaterIndex.isOpenSurfaceWater(level, next)) continue;
                pond.add(next.asLong());
                queue.add(next);
            }
        }
        return pond;
    }

    private static List<BlockPos> townstead$castTargets(ServerLevel level, VillagerEntityMCA villager,
                                                        BlockPos nearWaterPos, java.util.Set<Long> pond) {
        double minDistSq = CAST_TARGET_MIN_DIST * CAST_TARGET_MIN_DIST;
        double maxDistSq = CAST_TARGET_MAX_DIST * CAST_TARGET_MAX_DIST;
        List<BlockPos> far = new java.util.ArrayList<>();
        List<BlockPos> near = new java.util.ArrayList<>();
        for (long key : pond) {
            BlockPos p = BlockPos.of(key);
            double distSq = townstead$horizDistSq(villager, p);
            if (distSq > maxDistSq) continue;
            (distSq >= minDistSq ? far : near).add(p);
        }
        java.util.Comparator<BlockPos> fartherFirst = java.util.Comparator.comparingDouble(
                (BlockPos p) -> townstead$horizDistSq(villager, p)).reversed();
        // Random pick from the farther half of open water, then closer water as a fallback.
        far.sort(fartherFirst);
        List<BlockPos> farHalf = new java.util.ArrayList<>(far.subList(0, Math.max(far.isEmpty() ? 0 : 1, far.size() / 2)));
        for (int i = farHalf.size() - 1; i > 0; i--) {
            java.util.Collections.swap(farHalf, i, level.random.nextInt(i + 1));
        }
        near.sort(fartherFirst);
        List<BlockPos> targets = new java.util.ArrayList<>(
                farHalf.subList(0, Math.min(CAST_FAR_ATTEMPTS, farHalf.size())));
        targets.addAll(near.subList(0, Math.min(CAST_NEAR_ATTEMPTS, near.size())));
        if (!targets.contains(nearWaterPos)) targets.add(nearWaterPos);
        return targets;
    }

    /**
     * Sweep launch pitches toward {@code target} and keep the one whose simulated
     * landing is closest to it. Downward pitches are tried first, so ties go to
     * the flatter, more direct cast.
     */
    private static @Nullable CastPlan townstead$aimAt(ServerLevel level, VillagerEntityMCA villager, double eyeHeight,
                                                      BlockPos target, java.util.Set<Long> pond) {
        double dx = (target.getX() + 0.5) - villager.getX();
        double dz = (target.getZ() + 0.5) - villager.getZ();
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        CastPlan best = null;
        double bestErr = Double.MAX_VALUE;
        for (float pitch = CAST_PITCH_DOWN; pitch >= CAST_PITCH_UP; pitch -= CAST_PITCH_STEP) {
            BlockPos landed = townstead$simulateCast(level, villager, eyeHeight, yaw, pitch);
            if (landed == null || !pond.contains(landed.asLong())) continue;
            double ex = landed.getX() - target.getX();
            double ez = landed.getZ() - target.getZ();
            double err = ex * ex + ez * ez;
            if (err < bestErr) {
                bestErr = err;
                best = new CastPlan(landed, yaw, pitch);
                if (err == 0) break;
            }
        }
        return best;
    }

    /**
     * Fly a bobber the way vanilla FishingHook launches and moves it, and return
     * the water block it first enters. Null when it strikes a block first (a
     * wall, the deck, the bank) or never comes down within range.
     */
    /** Room left around the simulated bobber, wider than vanilla's own box to absorb its spread. */
    private static final double CAST_MARGIN = 0.4;

    private static @Nullable BlockPos townstead$simulateCast(ServerLevel level, VillagerEntityMCA villager,
                                                             double eyeHeight, float yaw, float pitch) {
        float yawRad = -yaw * ((float) Math.PI / 180F) - (float) Math.PI;
        float pitchRad = -pitch * ((float) Math.PI / 180F);
        float f2 = net.minecraft.util.Mth.cos(yawRad);
        float f3 = net.minecraft.util.Mth.sin(yawRad);
        float f4 = -net.minecraft.util.Mth.cos(pitchRad);
        float f5 = net.minecraft.util.Mth.sin(pitchRad);
        Vec3 eye = new Vec3(villager.getX(), villager.getY() + eyeHeight, villager.getZ());
        Vec3 pos = new Vec3(villager.getX() - f3 * 0.3, eye.y, villager.getZ() - f2 * 0.3);
        if (townstead$clip(level, villager, eye, pos, net.minecraft.world.level.ClipContext.Fluid.NONE) != null) {
            return null;
        }
        Vec3 vel = new Vec3(-f3, net.minecraft.util.Mth.clamp(-(f5 / f4), -5.0F, 5.0F), -f2);
        vel = vel.scale(0.6 / vel.length() + 0.5);
        for (int tick = 0; tick < CAST_SIM_MAX_TICKS; tick++) {
            vel = vel.add(0.0, -HOOK_GRAVITY, 0.0);
            Vec3 next = pos.add(vel);
            // The real bobber has width and some spread: a line that only just clears a fence post,
            // or passes someone standing by the water, is not a clear cast.
            net.minecraft.world.phys.AABB margin = net.minecraft.world.phys.AABB.ofSize(next, CAST_MARGIN, CAST_MARGIN, CAST_MARGIN);
            if (!level.noCollision(margin)
                    || !level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, margin,
                            other -> other != villager && other.isAlive()).isEmpty()) {
                return null;
            }
            BlockPos hit = townstead$clip(level, villager, pos, next, net.minecraft.world.level.ClipContext.Fluid.ANY);
            if (hit != null) {
                return level.getFluidState(hit).is(net.minecraft.tags.FluidTags.WATER)
                        && level.getBlockState(hit).getCollisionShape(level, hit).isEmpty()
                        ? hit.immutable() : null;
            }
            pos = next;
            vel = vel.scale(HOOK_DRAG);
        }
        return null;
    }

    private static @Nullable BlockPos townstead$clip(ServerLevel level, VillagerEntityMCA villager, Vec3 from, Vec3 to,
                                                     net.minecraft.world.level.ClipContext.Fluid fluid) {
        net.minecraft.world.phys.BlockHitResult hit = level.clip(new net.minecraft.world.level.ClipContext(
                from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, fluid, villager));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? null : hit.getBlockPos();
    }

    private static double townstead$horizDistSq(VillagerEntityMCA villager, BlockPos p) {
        double dx = (p.getX() + 0.5) - villager.getX();
        double dz = (p.getZ() + 0.5) - villager.getZ();
        return dx * dx + dz * dz;
    }

    /** The bobber sits in water, allowing for its bob carrying it just over the surface block. */
    private static boolean townstead$hookInWater(ServerLevel level, FishingHook hook) {
        BlockPos at = hook.blockPosition();
        return level.getFluidState(at).is(net.minecraft.tags.FluidTags.WATER)
                || level.getFluidState(at.below()).is(net.minecraft.tags.FluidTags.WATER);
    }

    /**
     * The bobber came to rest out of the water, or no arc reaches the pond. Recast a few
     * times; past that, or with {@code giveUp}, drop the stand and look for another.
     */
    private void townstead$castMisfire(ServerLevel level, VillagerEntityMCA villager, long gameTime, boolean giveUp) {
        discardHook(level);
        if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
            LOGGER.info("[Fisherman] cast misfire #{} giveUp={} stand={} water={}",
                    castMisfires + 1, giveUp,
                    currentWaterSpot == null ? "?" : currentWaterSpot.standPos(),
                    currentWaterSpot == null ? "?" : currentWaterSpot.waterPos());
        }
        if (giveUp || ++castMisfires >= MAX_CAST_MISFIRES || currentWaterSpot == null) {
            if (currentWaterSpot != null) {
                targetFailures.recordFailure(currentWaterSpot.standPos(), gameTime, 1, TARGET_BLACKLIST_TICKS);
            }
            releaseCurrentWaterSpot(level, villager);
            castMisfires = 0;
            nextCastReadyTick = gameTime + CAST_COOLDOWN_TICKS;
            enterPhase(Phase.IDLE, gameTime);
            return;
        }
        enterPhase(Phase.AIM, gameTime);
    }

    /**
     * Tell tracking clients that this hook should render its line from the
     * given villager's rod hand. Unlinking is handled lazily on the client
     * (FishermanLineRenderer skips dead hooks and evicts their entries), so
     * we only need to broadcast on link. Failures are swallowed: the line
     * is purely cosmetic.
     */
    private static void townstead$broadcastHookLink(ServerLevel level, FishingHook hook, VillagerEntityMCA villager) {
        townstead$broadcastHookLink(level, hook, villager, hook.getX(), hook.getY(), hook.getZ());
    }

    private static void townstead$broadcastHookLink(ServerLevel level, FishingHook hook, VillagerEntityMCA villager,
                                                    double visualX, double visualY, double visualZ) {
        try {
            int hookEntityId = hook.getId();
            int villagerEntityId = villager.getId();
            FishermanHookLinkPayload payload = new FishermanHookLinkPayload(
                    hookEntityId, villagerEntityId, visualX, visualY, visualZ);
            //? if neoforge {
            PacketDistributor.sendToPlayersTrackingEntity(hook, payload);
            PacketDistributor.sendToPlayersTrackingEntity(villager, payload);
            //?} else if forge {
            /*TownsteadNetwork.sendToTrackingEntity(hook, payload);
            TownsteadNetwork.sendToTrackingEntity(villager, payload);
            *///?}
        } catch (Throwable ignored) {
        }
    }

    /**
     * Refresh FakePlayer position + rod between ticks while a hook is active.
     * Vanilla FishingHook.shouldStopFishing() self-discards the hook if the owner
     * isn't within 32 blocks or doesn't have a rod in hand, so we keep those stats
     * current. Safe to call every tick.
     */
    private void maintainFakePlayerForHook(ServerLevel level, VillagerEntityMCA villager) {
        if (currentRod == null || currentRod.isEmpty()) return;
        ServerPlayer fakePlayer = getFishingActor(level, villager);
        if (fakePlayer == null) return;
        fakePlayer.setPos(villager.getX(), villager.getEyeY(), villager.getZ());
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, townstead$vanillaRodProxy());
        FishingHook hook = currentHook == null ? null : currentHook.get();
        if (hook != null && hook.isAlive()) TENDED_HOOKS.put(hook, level.getGameTime());
        if (hook != null && hook.isAlive() && level.getGameTime() >= nextHookLinkSyncTick) {
            townstead$broadcastHookLink(level, hook, villager);
            nextHookLinkSyncTick = level.getGameTime() + HOOK_LINK_REFRESH_TICKS;
        }
    }

    /**
     * Plain vanilla fishing rod stack used in the FakePlayer's hand so
     * vanilla FishingHook.shouldStopFishing passes its {@code is(Items.FISHING_ROD)}
     * check — modded rods (Starcatcher, etc.) would otherwise fail that
     * check and vanilla would discard the hook every tick.
     */
    private static ItemStack townstead$vanillaRodProxy() {
        return new ItemStack(Items.FISHING_ROD);
    }

    private void tickWaitForBite(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        // Keep FakePlayer fresh so vanilla doesn't self-despawn our hook mid-wait.
        maintainFakePlayerForHook(level, villager);
        townstead$holdPosition(villager);

        FishingHook hook = currentHook == null ? null : currentHook.get();
        if (hook == null || !hook.isAlive() || hook.level() != level) {
            // Hook went away (chunk unload, vanilla cleanup, owner distance). Respawn
            // without resetting biteDeadline — the villager's wait continues.
            CastPlan plan = currentWaterSpot == null ? null
                    : townstead$planCast(level, villager, currentWaterSpot.waterPos());
            if (plan == null) {
                townstead$castMisfire(level, villager, gameTime, true);
                return;
            }
            spawnHook(level, villager, plan);
            hook = currentHook == null ? null : currentHook.get();
            if (hook == null) {
                // Couldn't respawn (no FakePlayer, no rod). Don't bail the phase —
                // just wait; the reel finds no bobber in the water and catches nothing.
                if (gameTime >= biteDeadline) enterPhase(Phase.REEL, gameTime);
                return;
            }
        }

        if (townstead$hookInWater(level, hook)) {
            castMisfires = 0;
        } else if (hook.onGround() || gameTime - hookSpawnedTick > HOOK_SETTLE_TICKS) {
            // Landed on the deck, the bank, or snagged on something: no fish there.
            townstead$castMisfire(level, villager, gameTime, false);
            return;
        }

        Vec3 hookPos = hook.position();
        long ticksUntilBite = biteDeadline - gameTime;
        boolean nibbling = ticksUntilBite <= NIBBLE_LEAD_TICKS;

        if (nibbling) {
            // Lean-in: look slightly below the bobber so the head tilts forward.
            villager.getLookControl().setLookAt(hookPos.x, hookPos.y - 0.35, hookPos.z);
            if (!nibbleTriggered) {
                nibbleTriggered = true;
                level.playSound(null, hookPos.x, hookPos.y, hookPos.z,
                        net.minecraft.sounds.SoundEvents.FISHING_BOBBER_SPLASH,
                        net.minecraft.sounds.SoundSource.NEUTRAL,
                        0.35F, 1.1F + level.random.nextFloat() * 0.2F);
            }
        } else {
            tickAmbientLooks(level, villager, gameTime, hookPos);
        }

        if (gameTime >= biteDeadline) {
            enterPhase(Phase.REEL, gameTime);
        }
    }

    /**
     * Subtle look variations during the long bite wait so the villager reads
     * as alive. Base gaze tracks the bobber; every AMBIENT_LOOK_INTERVAL_TICKS
     * we nudge it slightly off to simulate a small head shift, and every
     * AMBIENT_GLANCE_INTERVAL_TICKS we briefly look at a nearby entity.
     */
    private void tickAmbientLooks(ServerLevel level, VillagerEntityMCA villager, long gameTime, Vec3 hookPos) {
        if (gameTime >= nextAmbientGlanceTick) {
            nextAmbientGlanceTick = gameTime + AMBIENT_GLANCE_INTERVAL_TICKS
                    + level.random.nextInt(AMBIENT_GLANCE_INTERVAL_TICKS);
            var others = level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                    villager.getBoundingBox().inflate(AMBIENT_GLANCE_RADIUS),
                    e -> e != villager && e.isAlive());
            if (!others.isEmpty()) {
                var target = others.get(level.random.nextInt(others.size()));
                villager.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ());
                return;
            }
        }
        if (gameTime >= nextAmbientLookTick) {
            nextAmbientLookTick = gameTime + AMBIENT_LOOK_INTERVAL_TICKS
                    + level.random.nextInt(AMBIENT_LOOK_INTERVAL_TICKS);
            double yawJitter = (level.random.nextDouble() - 0.5) * 1.5;
            double pitchJitter = (level.random.nextDouble() - 0.5) * 0.6;
            villager.getLookControl().setLookAt(
                    hookPos.x + yawJitter, hookPos.y + pitchJitter, hookPos.z + yawJitter);
            return;
        }
        villager.getLookControl().setLookAt(hookPos.x, hookPos.y, hookPos.z);
    }

    private void tickReel(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        FishingHook hook = currentHook == null ? null : currentHook.get();
        ItemStack rod = currentRod;
        if (rod == null || rod.isEmpty()) {
            discardHook(level);
            enterPhase(Phase.FETCH_ROD, gameTime);
            return;
        }
        // Fish come from the water the bobber sits in, never from the deck or the bank.
        if (hook == null || !hook.isAlive() || !townstead$hookInWater(level, hook)) {
            townstead$castMisfire(level, villager, gameTime, false);
            return;
        }

        ItemStack rodCopy = rod.copy();

        Vec3 origin = hook.position();

        level.playSound(null, villager.getX(), villager.getY(), villager.getZ(),
                net.minecraft.sounds.SoundEvents.FISHING_BOBBER_RETRIEVE,
                net.minecraft.sounds.SoundSource.NEUTRAL,
                0.5F, 0.4F / (level.random.nextFloat() * 0.4F + 0.8F));

        List<ItemStack> loot = rollCatch(level, villager, hook, rod, rodCopy, origin);
        townstead$depositFishingLoot(level, villager, loot);
        awardCatch(villager, loot, gameTime);

        if (townstead$dockDoubleCatchTriggers(level)) {
            List<ItemStack> bonus = rollCatch(level, villager, hook, rod, rodCopy, origin);
            townstead$depositFishingLoot(level, villager, bonus);
            awardCatch(villager, bonus, gameTime);
            if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
                LOGGER.info("[Fisherman] wharf double-catch (tier {}) yielded {} extra item(s)",
                        currentDock.tier(), bonus.size());
            }
        }

        // Damage the rod. Signature differs between versions.
        //? if >=1.21 {
        rod.hurtAndBreak(1, level, (ServerPlayer) null, itm -> {});
        //?} else {
        /*rod.hurtAndBreak(1, villager, v -> {});
        *///?}

        if (rod.isEmpty() || rod.getDamageValue() >= rod.getMaxDamage()) {
            // Rod broke. Clear cache; next tick will re-enter FETCH_ROD.
            currentRod = null;
        }

        villager.swing(InteractionHand.MAIN_HAND);
        discardHook(level);

        nextCastReadyTick = gameTime + CAST_COOLDOWN_TICKS;
        enterPhase(Phase.IDLE, gameTime);
    }

    /** Every reel that lands something is one catch on the Fisherman career record. */
    private static void awardCatch(VillagerEntityMCA villager, List<ItemStack> loot, long gameTime) {
        if (loot == null || loot.isEmpty()) return;
        com.aetherianartificer.townstead.profession.career.CareerProgression.completeWork(
                villager, com.aetherianartificer.townstead.profession.career.Careers.FISHERMAN,
                PlayerFishingEvents.XP_CATCH, gameTime, "townstead:fished", null, null,
                PlayerFishingEvents.XP_CATCH, null, loot.get(0));
    }

    private void tickReturnToBarrel(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (stationAnchor == null) {
            enterPhase(Phase.IDLE, gameTime);
            return;
        }

        if (storageTarget == null) {
            storageTarget = FishermanSupplyManager.findCatchDestination(level, villager, stationAnchor);
        }
        if (storageTarget == null) {
            townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NO_STORAGE);
            enterPhase(Phase.IDLE, gameTime);
            return;
        }

        BlockPos stand = WorkPathing.nearestStandCandidate(level, villager, storageTarget, null);
        BlockPos target = stand != null ? stand : storageTarget;

        // We only need to be beside the chosen container, not precisely on the
        // nav-chosen stand block. Checking against the storage block with a generous radius
        // rescues the villager from limbo
        // when they're standing at a not-quite-on-the-stand spot and the
        // pathfinder can't plot a tiny path from there to the stand.
        double axd = villager.getX() - (storageTarget.getX() + 0.5);
        double azd = villager.getZ() - (storageTarget.getZ() + 0.5);
        if (axd * axd + azd * azd <= RETURN_TO_STORAGE_ARRIVAL_RADIUS_SQ) {
            targetProgress.reset();
            townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NONE);
            enterPhase(Phase.DEPOSIT, gameTime);
            return;
        }

        WorkNavigationResult result = WorkMovement.tickMoveToTarget(
                villager,
                WorkTarget.zonePoint(target, storageTarget, "storage"),
                WALK_SPEED,
                CLOSE_ENOUGH,
                ARRIVAL_DISTANCE_SQ,
                targetProgress,
                targetFailures,
                gameTime,
                TARGET_STUCK_TICKS,
                PATHFAIL_MAX_RETRIES,
                TARGET_BLACKLIST_TICKS
        );
        if (result == WorkNavigationResult.ARRIVED) {
            targetProgress.reset();
            enterPhase(Phase.DEPOSIT, gameTime);
            return;
        }
        if (result == WorkNavigationResult.BLOCKED) {
            if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
                double ddx = villager.getX() - (target.getX() + 0.5);
                double ddy = villager.getY() - target.getY();
                double ddz = villager.getZ() - (target.getZ() + 0.5);
                double dist = Math.sqrt(ddx * ddx + ddy * ddy + ddz * ddz);
                LOGGER.info("[Fisherman] RETURN_TO_STORAGE blocked: villager@({},{},{}) stand={} storage={} distToTarget={}",
                        villager.getX(), villager.getY(), villager.getZ(),
                        stand, storageTarget, dist);
            }
            targetProgress.reset();
            townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.UNREACHABLE);
            enterPhase(Phase.IDLE, gameTime);
        }
    }

    private void tickDeposit(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (stationAnchor == null) {
            enterPhase(Phase.IDLE, gameTime);
            return;
        }
        boolean moved = storageTarget != null
                && FishermanSupplyManager.depositCatchesAt(level, villager, storageTarget);
        if (countNonRodItems(villager.getInventory()) == 0) {
            townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NONE);
            storageTarget = null;
            enterPhase(Phase.IDLE, gameTime);
            return;
        }
        if (!moved) {
            townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NO_STORAGE);
            // stay in deposit briefly, then back to idle to re-evaluate
            if (gameTime - phaseEnteredTick > IDLE_BACKOFF_TICKS) {
                enterPhase(Phase.IDLE, gameTime);
            }
        } else {
            storageTarget = null;
            enterPhase(Phase.IDLE, gameTime);
        }
    }

    // ── Helpers ──

    private void enterPhase(Phase next, long gameTime) {
        this.phase = next;
        this.phaseEnteredTick = gameTime;
        if (next == Phase.IDLE) storageTarget = null;
    }

    /** Each cast hook and the last tick its fisherman tended it. */
    private static final java.util.Map<FishingHook, Long> TENDED_HOOKS = new java.util.WeakHashMap<>();
    private static final long UNTENDED_HOOK_TICKS = 100L;

    /**
     * Reels in hooks no fisherman tends any more. A fisherman who dies or unloads mid-cast never
     * stops the task, and the hook's stand-in owner would keep it out for good.
     */
    public static void sweepUntendedHooks(MinecraftServer server) {
        if (TENDED_HOOKS.isEmpty() || server.overworld().getGameTime() % 20L != 0L) return;
        var it = TENDED_HOOKS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            FishingHook hook = entry.getKey();
            if (hook.isRemoved()) {
                it.remove();
            } else if (hook.level() instanceof ServerLevel level
                    && level.getGameTime() - entry.getValue() > UNTENDED_HOOK_TICKS) {
                it.remove();
                townstead$broadcastHookUnlink(level, hook, hook.getId());
                hook.discard();
            }
        }
    }

    private void discardHook(ServerLevel level) {
        if (currentHook != null) {
            FishingHook hook = currentHook.get();
            if (hook != null) {
                townstead$broadcastHookUnlink(level, hook, hook.getId());
            }
            if (hook != null && hook.isAlive()) {
                hook.discard();
            }
            currentHook = null;
        }
    }

    private static void townstead$broadcastHookUnlink(ServerLevel level, FishingHook hook, int hookEntityId) {
        try {
            FishermanHookLinkPayload payload = new FishermanHookLinkPayload(
                    hookEntityId, -1, hook.getX(), hook.getY(), hook.getZ());
            //? if neoforge {
            PacketDistributor.sendToPlayersTrackingEntity(hook, payload);
            PacketDistributor.sendToPlayersTrackingEntity(hook.getOwner(), payload);
            for (ServerPlayer player : level.players()) {
                if (player.distanceToSqr(hook) <= 4096.0D) {
                    PacketDistributor.sendToPlayer(player, payload);
                }
            }
            //?} else if forge {
            /*TownsteadNetwork.sendToTrackingEntity(hook, payload);
            if (hook.getOwner() != null) {
                TownsteadNetwork.sendToTrackingEntity(hook.getOwner(), payload);
            }
            for (ServerPlayer player : level.players()) {
                if (player.distanceToSqr(hook) <= 4096.0D) {
                    TownsteadNetwork.sendToPlayer(player, payload);
                }
            }
            *///?}
        } catch (Throwable ignored) {
            // Cosmetic cleanup only; stale client links also clear on disconnect.
        }
    }

    private static boolean inventoryContains(SimpleContainer inv, ItemStack stack) {
        if (inv == null || stack == null) return false;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i) == stack) return true;
        }
        return false;
    }

    private static int countNonRodItems(SimpleContainer inv) {
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            if (FishermanSupplyManager.isFishingRod(stack)) continue;
            total += stack.getCount();
        }
        return total;
    }

    /** Compact per-slot inventory summary for the debug overlay. */
    private static String townstead$summarizeInventory(SimpleContainer inv) {
        if (inv == null) return "null";
        StringBuilder sb = new StringBuilder();
        int shown = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            if (shown++ > 0) sb.append(",");
            //? if >=1.21 {
            String key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            //?} else {
            /*String key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            *///?}
            sb.append(key).append("x").append(stack.getCount());
            if (shown >= 6) { sb.append(",..."); break; }
        }
        return shown == 0 ? "empty" : sb.toString();
    }

    private int townstead$waterSearchRadius() {
        return Math.max(4, Switchboard.get(TownsteadConfig.FISHERMAN_WATER_SEARCH_RADIUS));
    }

    private int townstead$waterFallbackRadius() {
        // When nothing is available near the barrel, cast a wider net so the fisherman
        // can still find water somewhere in the area. Cap at 48 to bound scan cost.
        int primary = townstead$waterSearchRadius();
        return Math.min(48, Math.max(primary + 8, primary * 3));
    }

    private boolean acquireUnclaimedWaterSpot(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (stationAnchor == null) return false;
        long untilTick = gameTime + MAX_DURATION + 20L;
        if (tryAcquireIndexedDockWaterSpot(level, villager, untilTick)) {
            return true;
        }

        FishingWaterIndex.FishingSpot spot = FishingWaterIndex.availableSpot(
                level, villager, stationAnchor,
                townstead$waterSearchRadius(),
                WATER_VERTICAL_RADIUS_DOWN,
                WATER_VERTICAL_RADIUS_UP,
                townstead$waterFallbackRadius());
        if (spot == null) {
            return false;
        }
        if (!FishingSpotClaims.tryClaim(level, villager.getUUID(), spot.waterPos(), untilTick)) {
            return false;
        }
        currentWaterSpot = spot;
        currentDock = null;
        return true;
    }

    private boolean tryAcquireIndexedDockWaterSpot(ServerLevel level, VillagerEntityMCA villager, long untilTick) {
        List<Dock> nearbyDocks = new java.util.ArrayList<>(
                DockLocationIndex.nearby(level, villager.blockPosition(), townstead$waterFallbackRadius()));
        nearbyDocks.sort(java.util.Comparator.comparingDouble(dock -> townstead$distanceToDockSqr(villager, dock)));
        for (Dock dock : nearbyDocks) {
            if (dock == null || dock.bounds() == null) continue;
            if (!DockBerthClaims.tryClaim(level, dock, villager.getUUID(), untilTick)) continue;
            boolean keepDockClaim = false;
            try {
                FishingWaterIndex.FishingSpot dockSpot = FishingWaterIndex.availableSpotWithStandInBounds(
                        level, villager, stationAnchor,
                        townstead$waterSearchRadius(),
                        WATER_VERTICAL_RADIUS_DOWN,
                        WATER_VERTICAL_RADIUS_UP,
                        townstead$waterFallbackRadius(),
                        dock.bounds());
                if (dockSpot != null && FishingSpotClaims.tryClaim(level, villager.getUUID(), dockSpot.waterPos(), untilTick)) {
                    currentWaterSpot = dockSpot;
                    currentDock = dock;
                    keepDockClaim = true;
                    return true;
                }
            } finally {
                if (!keepDockClaim) {
                    DockBerthClaims.release(level, dock, villager.getUUID());
                }
            }
        }
        return false;
    }

    private static double townstead$distanceToDockSqr(VillagerEntityMCA villager, Dock dock) {
        net.minecraft.world.level.levelgen.structure.BoundingBox bb = dock.bounds();
        double dx = townstead$axisDistance(villager.getX(), bb.minX(), bb.maxX());
        double dy = townstead$axisDistance(villager.getY(), bb.minY(), bb.maxY());
        double dz = townstead$axisDistance(villager.getZ(), bb.minZ(), bb.maxZ());
        return dx * dx + dy * dy + dz * dz;
    }

    private static double townstead$axisDistance(double value, int min, int max) {
        if (value < min) return min - value;
        if (value > max) return value - max;
        return 0.0D;
    }

    private void releaseCurrentWaterSpot(ServerLevel level, VillagerEntityMCA villager) {
        castMisfires = 0;
        if (currentWaterSpot != null) {
            FishingSpotClaims.release(level, villager.getUUID(), currentWaterSpot.waterPos());
            currentWaterSpot = null;
        }
        if (currentDock != null) {
            DockBerthClaims.release(level, currentDock, villager.getUUID());
            currentDock = null;
        }
    }

    private @Nullable BlockPos townstead$resolveBarrelAnchor(ServerLevel level, VillagerEntityMCA villager) {
        // Prefer the vanilla-assigned job site when MCA has populated it.
        Optional<GlobalPos> jobSite = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        if (jobSite.isPresent()) {
            GlobalPos pos = jobSite.get();
            if (pos.dimension().equals(level.dimension())) {
                BlockPos anchor = pos.pos();
                if (level.getBlockState(anchor).is(Blocks.BARREL)) return anchor.immutable();
            }
        }
        // Fallback: keep the last known barrel as long as the block still exists. The villager
        // may be at water, stuck short of the barrel, or otherwise outside the scan radius when
        // this resolver runs; expiring a valid anchor by time alone makes the barrel look missing.
        long gameTime = level.getGameTime();
        if (cachedBarrelAnchor != null) {
            if (level.getBlockState(cachedBarrelAnchor).is(Blocks.BARREL)) return cachedBarrelAnchor;
            cachedBarrelAnchor = null;
        }
        // "No barrel anywhere" is an answer worth remembering too. This resolver runs from the
        // brain's start checks every tick, and the scan below reads ~21k block states — the TTL
        // was being written and never consulted, so a fisherman with no barrel paid that cost
        // every single tick. That was the villager everyone's frame time was going to.
        if (gameTime < cachedBarrelUntilTick) return null;
        BlockPos center = villager.blockPosition();
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(
                center.offset(-BARREL_SEARCH_RADIUS, -BARREL_SEARCH_VERTICAL, -BARREL_SEARCH_RADIUS),
                center.offset(BARREL_SEARCH_RADIUS, BARREL_SEARCH_VERTICAL, BARREL_SEARCH_RADIUS))) {
            if (!level.getBlockState(p).is(Blocks.BARREL)) continue;
            double d = villager.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
            if (d < bestDistSq) {
                bestDistSq = d;
                best = p.immutable();
            }
        }
        cachedBarrelAnchor = best;
        cachedBarrelUntilTick = gameTime + BARREL_CACHE_TTL_TICKS;
        return best;
    }

    private static Activity townstead$getCurrentScheduleActivity(VillagerEntityMCA self) {
        long dayTime = self.level().getDayTime() % 24000L;
        return self.getBrain().getSchedule().getActivityAt((int) dayTime);
    }

    private static boolean townstead$isFatigueGated(VillagerEntityMCA villager) {
        if (!TownsteadConfig.isVillagerFatigueEnabled()) return false;
        TownsteadVillager.Needs needs = TownsteadVillagers.get(villager).needs();
        return needs.gated() || needs.fatigue() >= FatigueData.DROWSY_THRESHOLD;
    }

    // ── FakePlayer + fishing loot ──

    private static @Nullable ServerPlayer getFishingActor(ServerLevel level, VillagerEntityMCA villager) {
        if (level == null || villager == null) return null;
        try {
            return FakePlayerFactory.get(level, fishingProfileFor(villager));
        } catch (Throwable t) {
            return null;
        }
    }

    private static int townstead$fishingLuckLevel(ServerLevel level, ItemStack rod) {
        if (rod == null || rod.isEmpty()) return 0;
        //? if >=1.21 {
        var registry = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        Optional<Holder.Reference<Enchantment>> luckHolder = registry.getHolder(Enchantments.LUCK_OF_THE_SEA);
        return luckHolder.map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, rod)).orElse(0);
        //?} else {
        /*return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FISHING_LUCK, rod);
        *///?}
    }

    /**
     * Whether the villager is actively casting from inside a dock's bounds.
     * All dock-tier bonuses (luck, lure, bite speed, double-catch) gate on
     * this — a fisherman who fell back to a shoreline spot because the dock
     * was crowded or unavailable gets none.
     */
    private boolean townstead$dockBonusActive() {
        return currentDock != null
                && currentWaterSpot != null
                && currentDock.contains(currentWaterSpot.standPos());
    }

    /** Pier (tier 2) and Wharf (tier 3) each add +1 to Luck of the Sea. */
    private int townstead$dockLuckBonus() {
        return townstead$dockBonusActive() && currentDock.tier() >= 2 ? 1 : 0;
    }

    /** Wharf (tier 3) adds +1 Lure on top of any Pier bonus. */
    private int townstead$dockLureBonus() {
        return townstead$dockBonusActive() && currentDock.tier() >= 3 ? 1 : 0;
    }

    /** Pier (tier 2) and above: bite wait scales to {@link #PIER_BITE_SPEED_PCT}%. */
    private boolean townstead$dockBiteSpeedActive() {
        return townstead$dockBonusActive() && currentDock.tier() >= 2;
    }

    /**
     * Wharf (tier 3): chance per reel to pull a bonus loot roll. Uses the
     * level's shared random so nothing distinguishes it from any other
     * fishing-rng tick.
     */
    private boolean townstead$dockDoubleCatchTriggers(ServerLevel level) {
        return townstead$dockBonusActive()
                && currentDock.tier() >= 3
                && level.random.nextFloat() < WHARF_DOUBLE_CATCH_CHANCE;
    }

    private static int townstead$fishingSpeedLevel(ServerLevel level, ItemStack rod) {
        if (rod == null || rod.isEmpty()) return 0;
        //? if >=1.21 {
        var registry = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        Optional<Holder.Reference<Enchantment>> lureHolder = registry.getHolder(Enchantments.LURE);
        return lureHolder.map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, rod)).orElse(0);
        //?} else {
        /*return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FISHING_SPEED, rod);
        *///?}
    }

    /**
     * Move rolled fishing loot into the villager's inventory, spilling overflow
     * into nearby storage (via the existing station-anchor fallback) when the
     * inventory is full. Extracted so the Wharf double-catch path can reuse
     * the same deposit logic without duplicating the spill handler.
     */
    private void townstead$depositFishingLoot(ServerLevel level, VillagerEntityMCA villager, List<ItemStack> loot) {
        if (loot.isEmpty()) return;
        SimpleContainer inv = villager.getInventory();
        for (ItemStack item : loot) {
            if (item == null || item.isEmpty()) continue;
            ItemStack copy = item.copy();
            ItemStack remainder = inv.addItem(copy);
            if (!remainder.isEmpty() && stationAnchor != null) {
                FishermanSupplyManager.depositCatches(
                        level, villager, stationAnchor,
                        STORAGE_DEPOSIT_RADIUS, STORAGE_DEPOSIT_VERTICAL);
                remainder = inv.addItem(remainder);
            }
            if (!remainder.isEmpty()) {
                net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(
                        level, villager.getX(), villager.getY() + 0.25, villager.getZ(), remainder.copy());
                drop.setPickUpDelay(0);
                level.addFreshEntity(drop);
            }
        }
    }

    /**
     * Dispatch the catch roll based on which kind of rod the villager is
     * holding. Starcatcher rods route through {@link StarcatcherCompat} so
     * villagers actually award Starcatcher fish; everything else (vanilla
     * rod, other modded rods that participate in vanilla loot) falls
     * through to {@link #rollFishingLoot}.
     *
     * If the Starcatcher path returns no items (nothing legal for this
     * biome/elevation/bait combination, or the reflective bridge failed),
     * we fall back to vanilla loot rather than have the villager catch
     * nothing — same gracefulness as the player would get.
     */
    private List<ItemStack> rollCatch(ServerLevel level, VillagerEntityMCA villager,
                                      @Nullable FishingHook hook, ItemStack rod,
                                      ItemStack rodCopy, Vec3 origin) {
        if (StarcatcherCompat.isStarcatcherRod(rod)) {
            ServerPlayer fakePlayer = getFishingActor(level, villager);
            if (fakePlayer != null) {
                List<ItemStack> sc = StarcatcherCompat.rollStarcatcherCatch(level, rod, hook, fakePlayer);
                if (!sc.isEmpty()) return sc;
            }
        }
        return rollFishingLoot(level, hook, villager, rodCopy, origin);
    }

    private static List<ItemStack> rollFishingLoot(ServerLevel level, @Nullable FishingHook hook,
                                                    VillagerEntityMCA villager, ItemStack rodCopy, Vec3 origin) {
        LootParams.Builder builder = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, origin)
                .withParameter(LootContextParams.TOOL, rodCopy);
        if (hook != null) {
            builder.withParameter(LootContextParams.THIS_ENTITY, hook);
        } else {
            builder.withParameter(LootContextParams.THIS_ENTITY, villager);
        }
        LootParams params = builder.create(LootContextParamSets.FISHING);

        LootTable table;
        //? if >=1.21 {
        table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
        //?} else {
        /*table = level.getServer().getLootData().getLootTable(BuiltInLootTables.FISHING);
        *///?}
        if (table == null) return List.of();
        try {
            return table.getRandomItems(params);
        } catch (Throwable t) {
            LOGGER.debug("Fisherman loot roll failed: {}", t.toString());
            return List.of();
        }
    }

    // ── Request chat + NBT sync ──

    private void townstead$setBlockedReason(ServerLevel level, VillagerEntityMCA villager,
                                            HungerData.FishermanBlockedReason reason) {
        if (blockedReason == reason) return;
        blockedReason = reason;

        TownsteadVillager.Needs needs = TownsteadVillagers.get(villager).needs();
        if (needs.fishermanBlockedReason() != reason) {
            needs.setFishermanBlockedReason(reason);
        }
        //? if neoforge {
        PacketDistributor.sendToPlayersTrackingEntity(villager, new FishermanStatusSyncPayload(villager.getId(), reason.id()));
        //?} else if forge {
        /*TownsteadNetwork.sendToTrackingEntity(villager, new FishermanStatusSyncPayload(villager.getId(), reason.id()));
        *///?}
        if (reason == HungerData.FishermanBlockedReason.NONE) {
            nextRequestTick = 0;
        } else {
            long soonest = level.getGameTime() + REQUEST_INITIAL_DELAY_TICKS;
            if (nextRequestTick < soonest) nextRequestTick = soonest;
        }
    }

    private void townstead$maybeAnnounceRequest(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (!com.aetherianartificer.townstead.work.feedback.WorkFeedbackTicker
                .repeatedRequestsEnabled()) return;
        if (blockedReason == HungerData.FishermanBlockedReason.NONE) return;
        if (townstead$suppressStaleRequest(level, villager, gameTime)) return;
        if (gameTime < nextRequestTick) return;
        if (!townstead$isNearBarrel(villager)) {
            nextRequestTick = gameTime + 200;
            return;
        }
        if (level.getNearestPlayer(villager, REQUEST_RANGE) == null) {
            nextRequestTick = gameTime + 200;
            return;
        }

        String state = switch (blockedReason) {
            case NO_ROD -> "no_rod";
            case NO_WATER -> "no_water";
            case NO_STORAGE -> "no_storage";
            case UNREACHABLE -> "unreachable";
            case NO_BARREL, NONE -> null;
        };
        if (state == null) return;
        if (!com.aetherianartificer.townstead.work.feedback.WorkFeedbackTicker.send(
                villager, PROFESSION, state, gameTime)) return;
        villager.getLongTermMemory().remember("townstead.fisherman_request.any");
        villager.getLongTermMemory().remember("townstead.fisherman_request." + blockedReason.id());

        nextRequestTick = gameTime
                + com.aetherianartificer.townstead.work.feedback.WorkFeedbackTicker
                .effectiveInterval(PROFESSION);
    }

    private boolean townstead$suppressStaleRequest(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        boolean stale = switch (blockedReason) {
            case NO_ROD -> townstead$rodAvailable(level, villager);
            case NO_WATER -> currentWaterSpot != null || townstead$waterAvailable(level, villager);
            case NO_STORAGE -> townstead$storageAvailable(level, villager);
            case NO_BARREL -> townstead$resolveBarrelAnchor(level, villager) != null;
            case NONE, UNREACHABLE -> false;
        };
        if (stale) {
            townstead$setBlockedReason(level, villager, HungerData.FishermanBlockedReason.NONE);
            nextRequestTick = gameTime + 200;
        }
        return stale;
    }

    private boolean townstead$rodAvailable(ServerLevel level, VillagerEntityMCA villager) {
        if (FishermanSupplyManager.findRodInInventory(villager.getInventory()) != null) return true;
        if (stationAnchor == null) return false;
        return FishermanSupplyManager.rodAvailableInStorage(
                level, villager, stationAnchor);
    }

    private boolean townstead$waterAvailable(ServerLevel level, VillagerEntityMCA villager) {
        if (stationAnchor == null) return false;
        return FishingWaterIndex.availableSpot(
                level, villager, stationAnchor,
                townstead$waterSearchRadius(),
                WATER_VERTICAL_RADIUS_DOWN,
                WATER_VERTICAL_RADIUS_UP,
                townstead$waterFallbackRadius()) != null;
    }

    private boolean townstead$storageAvailable(ServerLevel level, VillagerEntityMCA villager) {
        if (stationAnchor == null || countNonRodItems(villager.getInventory()) <= 0) return true;
        return FishermanSupplyManager.catchStorageAvailable(level, villager, stationAnchor);
    }

    private void townstead$depositCatchAtShiftEnd(ServerLevel level, VillagerEntityMCA villager) {
        if (countNonRodItems(villager.getInventory()) <= 0) return;
        BlockPos anchor = stationAnchor != null ? stationAnchor : townstead$resolveBarrelAnchor(level, villager);
        if (anchor == null) return;
        FishermanSupplyManager.depositCatches(
                level, villager, anchor,
                STORAGE_DEPOSIT_RADIUS, STORAGE_DEPOSIT_VERTICAL);
    }

    private boolean townstead$isNearBarrel(VillagerEntityMCA villager) {
        if (stationAnchor == null) return false;
        double dx = villager.getX() - (stationAnchor.getX() + 0.5);
        double dz = villager.getZ() - (stationAnchor.getZ() + 0.5);
        return dx * dx + dz * dz <= RETURN_TO_STORAGE_ARRIVAL_RADIUS_SQ;
    }

    /**
     * Key under which each villager records that they've acknowledged fishing
     * from a dock at least once. Persisted forever via MCA's LongTermMemory,
     * which round-trips through NBT — survives save/load so the chat line
     * never fires twice for the same villager.
     */
    private static final String MEMORY_FIRST_DOCK_USE = "townstead.fisherman_dock_first_use";

    /**
     * One-shot "first time ever" chat on successful cast from inside a dock.
     * Gated by {@link #townstead$dockBonusActive} so shoreline fallbacks don't
     * consume the milestone, and by the universal feedback policy + player-proximity
     * check so we don't send translation keys into an empty scene.
     */
    private void townstead$maybeAnnounceFirstDockUse(ServerLevel level, VillagerEntityMCA villager) {
        if (!townstead$dockBonusActive()) return;
        if (villager.getLongTermMemory().hasMemory(MEMORY_FIRST_DOCK_USE)) return;
        if (level.getNearestPlayer(villager, REQUEST_RANGE) == null) return;
        if (!com.aetherianartificer.townstead.work.feedback.WorkFeedbackTicker.send(
                villager, PROFESSION, "dock_first_use", level.getGameTime())) return;
        villager.getLongTermMemory().remember(MEMORY_FIRST_DOCK_USE);
        // Small, personal ack effect on the villager — MAJOR/GRAND are reserved
        // for structural dock milestones and fire from building recognition instead.
        RecognitionEffects.play(level, villager.position().add(0, 1.0, 0),
                RecognitionEffects.Tier.MINOR);
    }

    // ── Debug ──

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
        String anchor = stationAnchor == null ? "none" : stationAnchor.getX() + "," + stationAnchor.getY() + "," + stationAnchor.getZ();
        FishingHook hookRef = currentHook == null ? null : currentHook.get();
        String hookInfo;
        if (hookRef == null) {
            hookInfo = "none";
        } else {
            String water = currentWaterSpot == null ? "?"
                    : currentWaterSpot.waterPos().getX() + "," + currentWaterSpot.waterPos().getY() + "," + currentWaterSpot.waterPos().getZ();
            hookInfo = "id=" + hookRef.getId()
                    + " pos=" + String.format("%.1f,%.1f,%.1f", hookRef.getX(), hookRef.getY(), hookRef.getZ())
                    + " inWater=" + hookRef.isInWater()
                    + " onGround=" + hookRef.onGround()
                    + " dead=" + !hookRef.isAlive()
                    + " water=" + water;
        }
        int invNonRod = countNonRodItems(villager.getInventory());
        int invThreshold = Math.max(1, Switchboard.get(TownsteadConfig.FISHERMAN_INVENTORY_FULL_THRESHOLD));
        String invSummary = townstead$summarizeInventory(villager.getInventory());
        String dockInfo;
        if (currentDock == null) {
            dockInfo = "none";
        } else {
            boolean inBounds = currentWaterSpot != null && currentDock.contains(currentWaterSpot.standPos());
            int occupancy = DockBerthClaims.occupancy(level, currentDock);
            dockInfo = "t" + currentDock.tier() + "(" + currentDock.plankCount() + "p)"
                    + (inBounds ? "*" : "")
                    + "[" + occupancy + "/" + currentDock.tier() + "]";
        }
        player.sendSystemMessage(Component.literal("[FishermanDBG:" + name + "#" + id + "] phase=" + phase.name()
                + " anchor=" + anchor
                + " target=" + (target == null ? "none" : target.describe())
                + " blocked=" + blockedReason.name()
                + " rod=" + (currentRod == null ? "none" : (currentRod.getDamageValue() + "/" + currentRod.getMaxDamage()))
                + " site=" + (site == null ? "none" : site.describe())
                + " hook=" + hookInfo
                + " dock=" + dockInfo
                + " inv=" + invNonRod + "/" + invThreshold + " (" + invSummary + ")"
                + " nav=" + navSnapshot.snapshotRebuilds() + "/" + navSnapshot.pathAttempts()
                + "/" + navSnapshot.pathSuccesses() + "/" + navSnapshot.pathFailures()));
        nextDebugTick = gameTime + 100L;
    }

    // ── WorkTaskAdapter ──

    @Override
    public @Nullable WorkSiteView activeWorkSite(ServerLevel level, VillagerEntityMCA villager) {
        return stationAnchor == null ? null : WorkSiteView.zone(
                stationAnchor, townstead$waterSearchRadius(), VERTICAL_RADIUS,
                com.aetherianartificer.townstead.work.site.Worksites.of(level, stationAnchor));
    }

    @Override
    public @Nullable WorkTarget activeWorkTarget(ServerLevel level, VillagerEntityMCA villager) {
        if (stationAnchor == null) return null;
        return switch (phase) {
            case GO_TO_WATER -> currentWaterSpot == null ? null
                    : WorkTarget.zonePoint(currentWaterSpot.standPos(), stationAnchor, "water");
            case RETURN_TO_BARREL -> storageTarget == null ? null
                    : WorkTarget.zonePoint(storageTarget, storageTarget, "storage");
            default -> null;
        };
    }

    @Override
    public float navigationWalkSpeed(ServerLevel level, VillagerEntityMCA villager) {
        return WALK_SPEED;
    }

    @Override
    public int navigationCloseEnough(ServerLevel level, VillagerEntityMCA villager) {
        return CLOSE_ENOUGH;
    }

    @Override
    public double navigationArrivalDistanceSq(ServerLevel level, VillagerEntityMCA villager) {
        return ARRIVAL_DISTANCE_SQ;
    }

    @Override
    public String navigationState(ServerLevel level, VillagerEntityMCA villager) {
        return phase.name();
    }

    @Override
    public String navigationBlockedState(ServerLevel level, VillagerEntityMCA villager) {
        return blockedReason.name();
    }
}
