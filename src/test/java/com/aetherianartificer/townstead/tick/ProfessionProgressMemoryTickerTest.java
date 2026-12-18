package com.aetherianartificer.townstead.tick;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfessionProgressMemoryTickerTest {

    @Test
    void aJobTakenUpAgainBringsBackItsLevelAndTrades() {
        assertTrue(ProfessionProgressMemoryTicker.returns(2, 0, 1, 0), "a rank earned by work");
        assertTrue(ProfessionProgressMemoryTicker.returns(3, 40, 3, 40), "dismissed, and hired again as they were");
        assertTrue(ProfessionProgressMemoryTicker.returns(1, 2, 1, 2), "a novice who traded");
        assertTrue(ProfessionProgressMemoryTicker.returns(1, 0, 2, 0), "a level from another job does not come along");
    }

    @Test
    void aNoviceWhoNeverTradedGetsNewOffers() {
        assertFalse(ProfessionProgressMemoryTicker.returns(1, 0, 1, 0));
    }
}
