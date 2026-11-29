package com.cybersicilian.exile.rules.forging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cybersicilian.exile.rules.HeatLevel;
import org.junit.jupiter.api.Test;

class ForgingRulesTest {
    @Test
    void everyTargetCanBeFinishedWithEveryMove() {
        for (int target = WorkBar.TARGET_MIN; target <= WorkBar.TARGET_MAX; target++) {
            for (ForgeMove finish : ForgeMove.values()) {
                int min = WorkBar.minMoves(0, target, finish);
                assertTrue(min > 0, "target " + target + " finish " + finish);
                ForgeMove[] path = WorkBar.bestPath(0, target, finish);
                assertEquals(min, path.length);
                assertEquals(finish, path[path.length - 1]);
                int value = 0;
                for (ForgeMove move : path) {
                    value = WorkBar.apply(value, move);
                }
                assertTrue(WorkBar.done(value, target, path[path.length - 1], finish));
            }
        }
    }

    @Test
    void minMovesIsShortest() {
        // 0 -> 13 (upset) -> 26 -> 39 -> 52, then punch to 54: five strikes, finishing on punch.
        assertEquals(5, WorkBar.minMoves(0, 54, ForgeMove.PUNCH));
        assertEquals(1, WorkBar.minMoves(41, 54, ForgeMove.UPSET));
    }

    @Test
    void barClampsAtItsEnds() {
        assertEquals(0, WorkBar.apply(4, ForgeMove.DRAW));
        assertEquals(WorkBar.MAX, WorkBar.apply(WorkBar.MAX - 1, ForgeMove.UPSET));
    }

    @Test
    void targetsStayInRangeAndDependOnSeed() {
        int a = WorkBar.target(1L);
        int b = WorkBar.target(2L);
        for (long seed = -500; seed < 500; seed++) {
            int t = WorkBar.target(seed);
            assertTrue(t >= WorkBar.TARGET_MIN && t <= WorkBar.TARGET_MAX);
        }
        assertEquals(a, WorkBar.target(1L));
        assertTrue(a != b || WorkBar.target(3L) != a);
    }

    @Test
    void zonesRunLeftToRight() {
        assertEquals(ForgeMove.DRAW, ForgeMove.atZone(0.0));
        assertEquals(ForgeMove.HIT, ForgeMove.atZone(0.3));
        assertEquals(ForgeMove.PUNCH, ForgeMove.atZone(0.5));
        assertEquals(ForgeMove.BEND, ForgeMove.atZone(0.7));
        assertEquals(ForgeMove.UPSET, ForgeMove.atZone(1.0));
    }

    @Test
    void qualityFollowsEfficiencySkillAndCap() {
        assertEquals(ForgeQuality.SUPERIOR, ForgeQuality.grade(6, 6, 0, ForgeQuality.MASTERWORK, false));
        assertEquals(ForgeQuality.FINE, ForgeQuality.grade(6, 8, 0, ForgeQuality.MASTERWORK, false));
        assertEquals(ForgeQuality.PLAIN, ForgeQuality.grade(6, 12, 0, ForgeQuality.MASTERWORK, false));
        assertEquals(ForgeQuality.ROUGH, ForgeQuality.grade(6, 20, 0, ForgeQuality.MASTERWORK, false));
        // Smithing's bonus lifts whole grades, never past Superior on its own.
        assertEquals(ForgeQuality.FINE, ForgeQuality.grade(6, 20, 2.0, ForgeQuality.MASTERWORK, false));
        assertEquals(ForgeQuality.SUPERIOR, ForgeQuality.grade(6, 8, 1.4, ForgeQuality.MASTERWORK, false));
        // A stone anvil caps it.
        assertEquals(ForgeQuality.PLAIN, ForgeQuality.grade(6, 6, 0, ForgeQuality.PLAIN, false));
        // Masterwork: a perfect piece and the chance.
        assertEquals(ForgeQuality.MASTERWORK, ForgeQuality.grade(6, 6, 2.0, ForgeQuality.MASTERWORK, true));
        assertEquals(ForgeQuality.SUPERIOR, ForgeQuality.grade(6, 7, 2.0, ForgeQuality.MASTERWORK, true));
    }

    @Test
    void heatClimbsTowardsTheFireAndCoolsInAir() {
        double steelWork = 950;
        double onWood = ForgeHeat.ticksToHeat(ForgeHeat.AMBIENT, HeatLevel.FIRE.celsius(), steelWork);
        double onLava = ForgeHeat.ticksToHeat(ForgeHeat.AMBIENT, HeatLevel.HOT.celsius(), steelWork);
        assertTrue(onWood > 140 && onWood < 180, "wood " + onWood);
        assertTrue(onLava > 80 && onLava < 100, "lava " + onLava);
        assertEquals(-1, ForgeHeat.ticksToHeat(20, 900, 950));
        double heated = ForgeHeat.heated(ForgeHeat.AMBIENT, HeatLevel.FIRE.celsius(), onWood);
        assertEquals(steelWork, heated, 0.5);
        // A fire never cools a hotter piece.
        assertEquals(1300, ForgeHeat.heated(1300, HeatLevel.FIRE.celsius(), 100), 1e-9);
        double after = ForgeHeat.cooled(1100, 200, 0);
        assertTrue(after < 960 && after > 930, "cooled " + after);
        assertTrue(ForgeHeat.cooled(1100, 200, 0.25) > after);
    }

    @Test
    void temperFollowsQuenchHeat() {
        assertEquals(Temper.SOFT, Temper.at(700, 950));
        assertEquals(Temper.BLUE, Temper.at(740, 950));
        assertEquals(Temper.BRONZE, Temper.at(820, 950));
        assertEquals(Temper.STRAW, Temper.at(930, 950));
    }

    @Test
    void heatLevelsOrderAndParse() {
        assertTrue(HeatLevel.HOT.reaches(HeatLevel.FIRE));
        assertTrue(!HeatLevel.FIRE.reaches(HeatLevel.BLAZING));
        assertEquals(HeatLevel.BLAZING, HeatLevel.byId("Blazing").orElseThrow());
    }
}
