package com.aetherianartificer.townstead.profession;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobRetentionTest {

    private static final long GONE = JobRetention.BLOCK_GONE_TICKS;
    private static final long SEAT = JobRetention.SEAT_GRACE_TICKS;

    @Test
    void anUntradedWorkerLosesTheJobSoonAfterTheBlock() {
        assertFalse(JobRetention.losesJob(false, true, 500, 500 + GONE - 1),
                "a block put back at once is the same job");
        assertTrue(JobRetention.losesJob(false, true, 500, 500 + GONE));
        assertTrue(GONE <= 1200 - 400, "gone within a minute, counting two checks");
    }

    @Test
    void experienceKeepsTheJob() {
        assertFalse(JobRetention.losesJob(true, true, 0, GONE * 1000));
        assertFalse(JobRetention.losesJob(true, false, 0, SEAT * 1000));
    }

    @Test
    void onlyTradesCountAsExperience() {
        assertTrue(JobRetention.experienced(2));
        assertFalse(JobRetention.experienced(0), "a rank earned by work brings no trade experience");
    }

    @Test
    void aWorkerWhoOnlyHadASeatWaitsForTheRoom() {
        assertFalse(JobRetention.losesJob(false, false, 0, SEAT - 1));
        assertTrue(JobRetention.losesJob(false, false, 0, SEAT));
    }

    @Test
    void aForgottenBlockIsStillTheirsWhileItStands() {
        assertTrue(JobRetention.stillTheirs(true, true, false), "a failed walk costs nobody the job");
        assertTrue(JobRetention.stillTheirs(false, false, false), "an unloaded block cannot be judged");
        assertFalse(JobRetention.stillTheirs(true, true, true), "two held it and the other one won");
        assertFalse(JobRetention.stillTheirs(true, false, false));
    }

    @Test
    void professionsPageCountsDownOnlyForSeats() {
        JobRetention.Status seat = JobRetention.seatStatus(true, 1000, 1600);
        assertEquals(JobRetention.ENDING, seat.state());
        assertTrue(seat.seat());
        assertEquals(SEAT - 600, seat.endsInTicks());
        assertEquals(JobRetention.WORKING, JobRetention.seatStatus(false, 0, 1600).state());
    }

    @Test
    void countdownReadsAsMinutesAndSeconds() {
        var job = new com.aetherianartificer.townstead.village.VillageResidentClientStore.JobStatus(
                JobRetention.ENDING, 17200, false, "minecraft:composter");
        assertEquals("14:20", com.aetherianartificer.townstead.village.VillageResidentClientStore
                .JobStatus.clock(job.remainingTicks(0)));
        assertEquals("14:05", com.aetherianartificer.townstead.village.VillageResidentClientStore
                .JobStatus.clock(job.remainingTicks(300)));
        assertEquals("0:00", com.aetherianartificer.townstead.village.VillageResidentClientStore
                .JobStatus.clock(job.remainingTicks(99999)));
        assertEquals(-1, com.aetherianartificer.townstead.village.VillageResidentClientStore
                .JobStatus.WORKING.remainingTicks(40));
    }

    @Test
    void seatedWorkerWaitsForAMissingSeatBeforeRelease() {
        long grace = JobRetention.SEAT_GRACE_TICKS;
        assertFalse(JobRetention.seatGraceOver(1000, 1000));
        assertFalse(JobRetention.seatGraceOver(1000, 1000 + grace - 1),
                "a building rescanned for a moment costs nobody a job");
        assertTrue(JobRetention.seatGraceOver(1000, 1000 + grace));
    }
}
