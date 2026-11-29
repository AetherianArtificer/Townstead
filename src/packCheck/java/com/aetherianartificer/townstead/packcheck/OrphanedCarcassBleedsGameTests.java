package com.aetherianartificer.townstead.packcheck;

import com.aetherianartificer.townstead.compat.butchery.OrphanedCarcassBleeds;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A carcass still bleeding after a load has lost Butchery's in-memory drain and is unblocked. One
 * that Townstead is draining, or that Butchery 5.3 is timing, keeps its flag. The pack-check data tags a barrel as a carcass,
 * because Butchery is not in the dev runtime.
 */
@GameTestHolder("townstead_pack_check")
@PrefixGameTestTemplate(false)
public final class OrphanedCarcassBleedsGameTests {

    @GameTest(template = "empty")
    public static void orphanedBleedIsClearedOnLoad(GameTestHelper h) {
        BlockEntity orphaned = carcass(h, new BlockPos(0, 1, 0), false);
        BlockEntity draining = carcass(h, new BlockPos(2, 1, 0), true);
        BlockEntity timed = carcass(h, new BlockPos(4, 1, 0), false);
        timed.getPersistentData().putDouble("Timer", 140.0);
        OrphanedCarcassBleeds.onChunkLoad(h.getLevel().getChunkAt(orphaned.getBlockPos()));
        OrphanedCarcassBleeds.onChunkLoad(h.getLevel().getChunkAt(draining.getBlockPos()));
        OrphanedCarcassBleeds.onChunkLoad(h.getLevel().getChunkAt(timed.getBlockPos()));
        if (orphaned.getPersistentData().getBoolean("isBleeding")) {
            h.fail("orphaned bleeding carcass kept its flag");
            return;
        }
        if (!draining.getPersistentData().getBoolean("isBleeding")) {
            h.fail("a carcass Townstead is draining lost its flag");
            return;
        }
        if (!timed.getPersistentData().getBoolean("isBleeding")) {
            h.fail("a carcass Butchery is timing lost its flag");
            return;
        }
        h.succeed();
    }

    private static BlockEntity carcass(GameTestHelper h, BlockPos relative, boolean townsteadDrain) {
        h.setBlock(relative, Blocks.BARREL);
        BlockEntity entity = h.getBlockEntity(relative);
        entity.getPersistentData().putBoolean("isBleeding", true);
        if (townsteadDrain) entity.getPersistentData().putLong("townstead_drainReadyTick", 1L);
        return entity;
    }
}
