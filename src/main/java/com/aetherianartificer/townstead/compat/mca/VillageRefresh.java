package com.aetherianartificer.townstead.compat.mca;

import com.aetherianartificer.townstead.decoration.DecorationRecognizer;
import com.aetherianartificer.townstead.recognition.OptionalBuildingRecognition;
import net.conczin.mca.server.world.data.Village;
import net.conczin.mca.server.world.data.VillageManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The Blueprint's Refresh: the village-wide search for open-air buildings and decorations reads a
 * copy of the world on a worker thread, so the server keeps running while it looks. What it found
 * is registered back on the server thread, then the village is reconciled and sent to the player.
 */
public final class VillageRefresh {
    private static final Logger LOG = LoggerFactory.getLogger("Townstead/VillageRefresh");
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Townstead village refresh");
        thread.setDaemon(true);
        return thread;
    });
    /** Villages with a refresh under way; a second click waits for the first. */
    private static final Set<Integer> RUNNING = ConcurrentHashMap.newKeySet();

    private VillageRefresh() {}

    /** Starts a refresh of {@code village}. Server thread. {@code player} may be null. */
    public static void start(ServerLevel level, Village village, @Nullable ServerPlayer player) {
        int villageId = village.getId();
        if (!RUNNING.add(villageId)) return;
        long started = System.nanoTime();
        OptionalBuildingRecognition.Refresh sites;
        DecorationRecognizer.Import decorations;
        try {
            sites = OptionalBuildingRecognition.prepareRefresh(level, village, true);
            decorations = DecorationRecognizer.prepareImport(level, village, true);
        } catch (RuntimeException e) {
            RUNNING.remove(villageId);
            throw e;
        }
        long prepareNanos = System.nanoTime() - started;
        MinecraftServer server = level.getServer();
        UUID playerId = player == null ? null : player.getUUID();
        long[] computeNanos = new long[1];
        CompletableFuture.runAsync(() -> {
            long computeStart = System.nanoTime();
            if (sites != null) sites.compute();
            if (decorations != null) decorations.compute();
            computeNanos[0] = System.nanoTime() - computeStart;
        }, WORKER).whenComplete((ignored, error) -> server.execute(() -> {
            RUNNING.remove(villageId);
            if (error != null) LOG.error("Village refresh scan failed for village {}; scanning in place", villageId, error);
            finish(level, villageId, playerId, sites, decorations, error != null, prepareNanos, computeNanos[0]);
        }));
    }

    public static boolean running(int villageId) {
        return RUNNING.contains(villageId);
    }

    private static void finish(ServerLevel level, int villageId, @Nullable UUID playerId,
                               @Nullable OptionalBuildingRecognition.Refresh sites,
                               @Nullable DecorationRecognizer.Import decorations, boolean failed,
                               long prepareNanos, long computeNanos) {
        Village village = VillageManager.get(level).getOrEmpty(villageId).orElse(null);
        if (village == null) return;
        ServerPlayer player = playerId == null ? null : level.getServer().getPlayerList().getPlayer(playerId);
        long applyStart = System.nanoTime();
        OptionalBuildingRecognition.RefreshResult refreshed;
        int imported;
        if (failed) {
            // A block whose shape needs the live world can fail on a copy; the old pass still works.
            refreshed = OptionalBuildingRecognition.reconcileVillage(level, village);
            imported = DecorationRecognizer.reconcileVillage(level, village);
        } else {
            refreshed = sites == null ? new OptionalBuildingRecognition.RefreshResult(0, 0) : sites.apply(level, village);
            imported = decorations == null ? 0 : decorations.apply(level);
        }
        if (player != null) {
            var catalog = com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload.snapshot(level, village);
            //? if neoforge {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, catalog);
            //?} else if forge {
            /*com.aetherianartificer.townstead.TownsteadNetwork.sendToPlayer(player, catalog);
            *///?}
            BuildingReportReconciler.reconcileAfterRefresh(level, player, village, LOG);
            McaFloorCompat.pushVillageResponse(player);
        } else {
            BuildingReportReconciler.reconcile(level, new net.minecraft.core.BlockPos(village.getCenter().getX(),
                    village.getCenter().getY(), village.getCenter().getZ()), village, LOG, sites == null);
        }
        long applyNanos = System.nanoTime() - applyStart;
        LOG.info("Village refresh imported {} open-air buildings, refreshed {}, and imported {} decorations"
                        + " (server thread {} ms + {} ms, worker {} ms)",
                refreshed.created(), refreshed.refreshed(), imported,
                prepareNanos / 1_000_000, applyNanos / 1_000_000, computeNanos / 1_000_000);
    }
}
