package com.aetherianartificer.townstead.profession;

import com.aetherianartificer.townstead.pheno.condition.Conditions;
import com.aetherianartificer.townstead.profession.def.JobSiteProvider;
import com.aetherianartificer.townstead.profession.def.ProfessionDef;
import com.aetherianartificer.townstead.profession.def.ProgressionTrack;
import com.aetherianartificer.townstead.profession.def.RetrainingPolicy;
import com.aetherianartificer.townstead.profession.def.UnlockModel;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Careers with a job block hire by it, and their workers do not swap jobs. */
class BlockHiringTest {

    private static final ResourceLocation SMITH = ResourceLocation.tryParse("test:smith");
    private static final JobSiteProvider FORGE = new JobSiteProvider.Building(List.of("test:forge"));
    private static final JobSiteProvider FURNACE = block(null, 1);
    private static final UUID A = new UUID(0, 1);
    private static final UUID B = new UUID(0, 2);

    @Test
    void onlyCareersWithAPlainBlockOfTheirOwnHireByIt() {
        assertTrue(BlockHiring.hires(def(FURNACE, FORGE)));
        assertTrue(BlockHiring.hires(def(FORGE, FURNACE)), "the order of the entries does not matter");
        assertFalse(BlockHiring.hires(def(FORGE)), "a cook or a baker has no block and keeps the seats");
        assertFalse(BlockHiring.hires(def(FORGE, block(null, 8))), "shared stations keep the seats");
        assertFalse(BlockHiring.hires(def(FORGE, FURNACE, block(null, 8))));
        assertFalse(BlockHiring.hires(def(FORGE, block("other:smith", 1))),
                "a block claimed through another profession is not this career's own");
        assertFalse(BlockHiring.hires(def(FURNACE)), "plain block jobs were always vanilla's");
        assertFalse(BlockHiring.hires(null));
    }

    @Test
    void aBuildingOffersTheLargerOfItsSeatsAndItsBlocks() {
        for (int seats = 0; seats <= 3; seats++) {
            for (int blocks = 0; blocks <= 4; blocks++) {
                assertEquals(Math.max(seats, blocks),
                        blocks + BlockHiring.seatsBeyondBlocks(seats, blocks));
            }
        }
    }

    @Test
    void aBuildingThatLostTheBlockItNeedsOffersNoSeatForIt() {
        assertEquals(0, open(1, 1, 1, 0), "the block is the job");
        assertEquals(0, open(1, 0, 1, 0), "a broken block leaves no seat behind");
        assertEquals(1, open(1, 0, 0, 0), "a building that never asked for the block keeps its seat");
        assertEquals(1, open(1, 0, 1, 1), "another block does the same work");
        assertEquals(0, open(3, 2, 3, 0), "one of three broken");
        assertEquals(1, open(2, 1, 1, 0), "a seat beyond the blocks it needs is a real one");
        assertEquals(1, open(2, 0, 1, 0));
        assertEquals(0, open(1, 2, 1, 0));
    }

    private static int open(int seats, int blocks, int required, int others) {
        return BlockHiring.seatsBeyondBlocks(seats, BlockHiring.jobsOfBlocks(blocks, required, others));
    }

    @Test
    void newcomersLeaveBlocksForWorkersWhoAreOwedOne() {
        assertTrue(BlockHiring.newcomerMayTake(1, 0));
        assertFalse(BlockHiring.newcomerMayTake(1, 1));
        assertTrue(BlockHiring.newcomerMayTake(2, 1));
        assertFalse(BlockHiring.newcomerMayTake(0, 0));
    }

    @Test
    void aWorkerWithABlockTakesNoSeat() {
        SeatRoll roll = new SeatRoll();
        roll.enroll(A, SMITH, null, 100, 7L);

        assertEquals(-1, roll.seatOf(A, seats(1), List.of(FORGE)));
        assertEquals(0, roll.seatIfHired(B, SMITH, null, seats(1), List.of(FORGE)));
        assertEquals(0, roll.withoutPlace(List.of(), List.of(FORGE), null));
    }

    @Test
    void losingABlockNeverUnseatsAnotherWorker() {
        SeatRoll roll = new SeatRoll();
        roll.enroll(A, SMITH, null, 100, 7L);
        roll.enroll(B, SMITH, null, 500);

        roll.enroll(A, SMITH, null, 900, null);

        assertEquals(0, roll.seatOf(B, seats(1), List.of(FORGE)));
        assertEquals(-1, roll.seatOf(A, seats(1), List.of(FORGE)));
        assertEquals(1, roll.withoutPlace(seats(1), List.of(FORGE), null));
    }

    @Test
    void workersSeatedBeforeTheChangeAreOwedTheBlocksThatReplaceTheirSeats() {
        SeatRoll roll = new SeatRoll();
        roll.enroll(A, SMITH, null, 100);
        // Their forge has one seat and one furnace, so the furnace is now the job.
        int owed = roll.withoutPlace(seats(BlockHiring.seatsBeyondBlocks(1, 1)), List.of(FORGE), null);
        assertEquals(1, owed);
        assertFalse(BlockHiring.newcomerMayTake(1, owed), "nobody takes it while A is away");
    }

    @Test
    void moreVillagersThanBlocksChangesNobodysJob() {
        churn(12, 3, 1);
    }

    @Test
    void moreBlocksThanVillagersChangesNobodysJob() {
        churn(5, 9, 2);
    }

    /** Half the village loads each step. Blocks are taken by whoever reaches them, as the brain does. */
    private static void churn(int villagers, int blocks, int seatCount) {
        Random random = new Random(7);
        List<UUID> residents = new ArrayList<>();
        for (int i = 0; i < villagers; i++) residents.add(new UUID(1, i));
        Set<UUID> onBooks = new HashSet<>(residents);
        Map<UUID, Long> blockOf = new HashMap<>();
        Set<UUID> employed = new HashSet<>();
        List<ProfessionSites.Site> seats = seats(seatCount);
        List<JobSiteProvider> providers = List.of(FORGE);
        SeatRoll roll = new SeatRoll();
        int releases = 0;

        for (long step = 1; step <= 2000; step++) {
            if (step % 250 == 0) roll = reload(roll);
            List<UUID> shuffled = new ArrayList<>(residents);
            Collections.shuffle(shuffled, random);
            List<UUID> loaded = shuffled.subList(0, (villagers + 1) / 2);
            Map<UUID, SeatRoll.Present> working = new HashMap<>();
            for (UUID id : loaded) {
                if (employed.contains(id)) {
                    working.put(id, new SeatRoll.Present(SMITH, null, step, blockOf.get(id)));
                }
            }
            roll.sync(working, new HashSet<>(loaded), onBooks);
            for (UUID id : loaded) {
                int free = blocks - blockOf.size();
                if (employed.contains(id)) {
                    if (blockOf.containsKey(id) || roll.seatOf(id, seats, providers) >= 0) continue;
                    employed.remove(id);
                    roll.dismiss(id);
                    releases++;
                } else if (random.nextBoolean()
                        && BlockHiring.newcomerMayTake(free, roll.withoutPlace(seats, providers, null))) {
                    long block = 0;
                    while (blockOf.containsValue(block)) block++;
                    blockOf.put(id, block);
                    employed.add(id);
                    roll.enroll(id, SMITH, null, step, block);
                } else if (roll.seatIfHired(id, SMITH, null, seats, providers) >= 0) {
                    employed.add(id);
                    roll.enroll(id, SMITH, null, step);
                }
            }
            assertTrue(employed.size() <= blocks + seatCount, "one worker per workplace");
        }
        assertEquals(0, releases);
        assertEquals(Math.min(villagers, blocks + seatCount), employed.size(), "every workplace fills");
    }

    private static SeatRoll reload(SeatRoll roll) {
        SeatRoll copy = new SeatRoll();
        for (SeatRoll.Tenure row : roll.staff()) {
            copy.enroll(row.worker(), row.profession(), row.path(), row.since(), row.block());
        }
        return copy;
    }

    private static List<ProfessionSites.Site> seats(int count) {
        List<ProfessionSites.Site> sites = new ArrayList<>();
        for (int i = 0; i < count; i++) sites.add(new ProfessionSites.Site(null, null, 0));
        return sites;
    }

    private static JobSiteProvider block(String via, int sitesPerWorker) {
        return new JobSiteProvider.JobBlock(Set.of(ResourceLocation.tryParse("minecraft:blast_furnace")),
                via == null ? null : ResourceLocation.tryParse(via), sitesPerWorker);
    }

    private static ProfessionDef def(JobSiteProvider... sites) {
        return new ProfessionDef(SMITH, null, null,
                new ProgressionTrack(List.of(0), 0, 0), UnlockModel.EXPERIENTIAL, 1,
                RetrainingPolicy.FREE, List.of(), false, Conditions.ALWAYS, List.of(), List.of(sites));
    }
}
