package com.cybersicilian.exile.rules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FireRulesTest {
    @Test
    void energyIsBurnTimeTimesTheFactor() {
        assertEquals(300, FireRules.energy(300, 1.0));
        assertEquals(150, FireRules.energy(300, 0.5));
        assertEquals(0, FireRules.energy(0, 1.0));
        assertEquals(0, FireRules.energy(-5, 1.0));
    }

    @Test
    void theOldRecipeStillFillsADefaultKiln() {
        int sticksAndLogs = 4 * 100 + 4 * 300;
        assertEquals(FireRules.KILN_DEFAULT_ENERGY, sticksAndLogs);
        assertTrue(FireRules.kilnReady(sticksAndLogs, FireRules.KILN_DEFAULT_ENERGY, 1, FireRules.KILN_MIN_KINDLING));
        assertTrue(FireRules.kilnReady(1600, FireRules.KILN_DEFAULT_ENERGY, 1, 1), "one charcoal does it too");
    }

    @Test
    void kindlingIsNeededToCatch() {
        assertFalse(FireRules.kilnReady(5000, 1600, 0, 1));
        assertEquals(2, FireRules.kilnStage(5000, 1600, 0, 1));
        assertFalse(FireRules.kilnReady(5000, 1600, 0, 0), "never fewer than one piece");
    }

    @Test
    void kilnStagesFollowTheFraction() {
        assertEquals(0, FireRules.kilnStage(0, 1600, 0, 1));
        assertEquals(1, FireRules.kilnStage(50, 1600, 1, 1));
        assertEquals(1, FireRules.kilnStage(799, 1600, 1, 1));
        assertEquals(2, FireRules.kilnStage(800, 1600, 1, 1));
        assertEquals(3, FireRules.kilnStage(1600, 1600, 1, 1));
    }

    @Test
    void percentRoundsDownAndClamps() {
        assertEquals(60, FireRules.percent(960, 1600));
        assertEquals(100, FireRules.percent(4000, 1600));
        assertEquals(0, FireRules.percent(0, 1600));
    }

    @Test
    void storesClampAtTheCap() {
        assertTrue(FireRules.accepts(1500, 300, 1600));
        assertEquals(1600, FireRules.add(1500, 300, 1600));
        assertFalse(FireRules.accepts(1600, 300, 1600));
        assertFalse(FireRules.accepts(0, 0, 1600));
    }

    @Test
    void aFreshLightBurnsAboutTwoMinutes() {
        assertEquals(120, FireRules.secondsLeft(FireRules.CAMPFIRE_LIGHT_ENERGY, FireRules.CAMPFIRE_TICKS_PER_UNIT));
        assertEquals(75, FireRules.secondsLeft(300, FireRules.CAMPFIRE_TICKS_PER_UNIT), "a log");
    }

    @Test
    void campfireBands() {
        assertEquals(0, FireRules.campfireBand(0));
        assertEquals(0, FireRules.campfireBand(100));
        assertEquals(1, FireRules.campfireBand(FireRules.CAMPFIRE_LIGHT_ENERGY), "a fresh light burns low");
        assertEquals(2, FireRules.campfireBand(1200));
        assertEquals(3, FireRules.campfireBand(FireRules.CAMPFIRE_MAX_ENERGY));
    }
}
