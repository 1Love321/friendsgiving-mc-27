package com.cybersicilian.exile.rules.assembly;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cybersicilian.exile.rules.forging.ForgeQuality;
import com.cybersicilian.exile.rules.knapping.CarveGrid;
import com.cybersicilian.exile.rules.knapping.KnapGrid;
import java.util.List;
import org.junit.jupiter.api.Test;

class AssemblyRulesTest {
    private static final ForgeQuality R = ForgeQuality.ROUGH;
    private static final ForgeQuality P = ForgeQuality.PLAIN;
    private static final ForgeQuality F = ForgeQuality.FINE;
    private static final ForgeQuality S = ForgeQuality.SUPERIOR;
    private static final ForgeQuality M = ForgeQuality.MASTERWORK;

    @Test
    void seatTakesTheSway() {
        Fitting.Joint j = Fitting.strike(Fitting.Joint.fresh(3), Fitting.Side.MIDDLE, 0.0, false);
        assertTrue(j.seated());
        assertEquals(0, j.tilt());
        assertEquals(3, Fitting.strike(Fitting.Joint.fresh(3), Fitting.Side.MIDDLE, 1.0, false).tilt());
        assertEquals(-2, Fitting.strike(Fitting.Joint.fresh(3), Fitting.Side.LEFT, -0.6, false).tilt());
    }

    @Test
    void blowsPushAwayFromTheirSide() {
        Fitting.Joint seated = new Fitting.Joint(true, 2, 0, 3);
        assertEquals(1, Fitting.strike(seated, Fitting.Side.RIGHT, 0.0, false).tilt());
        assertEquals(3, Fitting.strike(seated, Fitting.Side.LEFT, 0.0, false).tilt());
        assertEquals(2, Fitting.strike(seated, Fitting.Side.MIDDLE, 0.0, false).tilt());
        assertEquals(1, Fitting.strike(seated, Fitting.Side.MIDDLE, 0.0, false).driven());
    }

    @Test
    void lateInTheSwayWobblesUnlessSteady() {
        Fitting.Joint seated = new Fitting.Joint(true, 0, 0, 3);
        assertEquals(1, Fitting.strike(seated, Fitting.Side.MIDDLE, 0.9, false).tilt());
        assertEquals(-1, Fitting.strike(seated, Fitting.Side.MIDDLE, -0.95, false).tilt());
        assertEquals(0, Fitting.strike(seated, Fitting.Side.MIDDLE, 0.9, true).tilt());
    }

    @Test
    void theLastDriveLocksAndAWorstSeatCanBeSaved() {
        Fitting.Joint j = Fitting.strike(Fitting.Joint.fresh(3), Fitting.Side.MIDDLE, 1.0, false);
        assertEquals(3, j.tilt());
        for (int i = 0; i < 3; i++) {
            assertFalse(j.locked());
            j = Fitting.strike(j, Fitting.Side.RIGHT, 0.0, false);
        }
        assertTrue(j.locked());
        assertEquals(0, j.tilt());
        assertEquals(M, Fitting.grade(j.tilt()));
        assertEquals(j, Fitting.strike(j, Fitting.Side.LEFT, 0.0, false));
    }

    @Test
    void leanCostsAGradePerStep() {
        assertEquals(M, Fitting.grade(0));
        assertEquals(S, Fitting.grade(-1));
        assertEquals(F, Fitting.grade(2));
        assertEquals(P, Fitting.grade(-3));
        assertEquals(R, Fitting.grade(4));
        assertEquals(R, Fitting.grade(9));
        assertEquals(2, Fitting.drivesFor(1));
    }

    @Test
    void swayIsPeriodic() {
        assertEquals(Fitting.sway(3, 7), Fitting.sway(3 + Fitting.SWAY_PERIOD, 7), 1e-9);
        assertEquals(0.0, Fitting.sway(0, 0), 1e-9);
        assertEquals(Fitting.Side.RIGHT, Fitting.Side.of(0.3));
        assertEquals(Fitting.Side.MIDDLE, Fitting.Side.of(-0.05));
        assertEquals(Fitting.Side.LEFT, Fitting.Side.of(-0.3));
    }

    @Test
    void toolGradeIsHalfPartsHalfFit() {
        assertEquals(M, ToolGrade.of(List.of(M, M, M), M));
        assertEquals(S, ToolGrade.of(List.of(M, M, S), S));
        assertEquals(M, ToolGrade.of(List.of(M, M, S), M));   // 3.67 and 4: 3.83 rounds up
        assertEquals(F, ToolGrade.of(List.of(M, M), R));        // a sloppy fit spoils good parts
        assertEquals(P, ToolGrade.of(List.of(P, P), P));
        assertEquals(S, ToolGrade.of(List.of(S, P), M));        // 2.5 and 4: 3.25
        assertEquals(F, ToolGrade.of(List.of(F), S));           // 2.5 rounds half down
        assertEquals(P, ToolGrade.of(List.of(), P));
        assertEquals(F, ToolGrade.ofParts(List.of(S, P)));
        assertEquals(P, ToolGrade.ofParts(List.of(F, P)));     // 1.5 rounds half down
        assertEquals(S, ToolGrade.ofParts(List.of(M, F)));
    }

    private static long rows(String... rows) {
        return KnapGrid.parse(List.of(rows));
    }

    @Test
    void cuttingFromTheEndsTearsNothing() {
        long pattern = rows("...##...");   // two cells of row 0 kept
        long chips = KnapGrid.FULL;
        for (int x : new int[]{0, 1, 2}) {
            CarveGrid.Cut c = CarveGrid.cut(chips, pattern, x, 0, 0, true);
            assertFalse(c.tore(), "cut " + x);
            chips = c.chips();
        }
        CarveGrid.Cut end = CarveGrid.cut(chips, pattern, 7, 0, 0, true);
        assertFalse(end.tore());
    }

    @Test
    void cuttingIntoTheGrainTearsEast() {
        long pattern = rows("...##...");
        CarveGrid.Cut c = CarveGrid.cut(KnapGrid.FULL, pattern, 2, 0, 0, true);
        assertTrue(c.tore());
        assertEquals(1, c.nicks());   // the tear took (3, 0), a kept cell
        assertFalse(KnapGrid.has(c.chips(), 3, 0));
        CarveGrid.Cut bone = CarveGrid.cut(KnapGrid.FULL, pattern, 2, 0, 0, false);
        assertFalse(bone.tore());
        assertEquals(0, bone.nicks());
    }

    @Test
    void nicksGradeAndSplit() {
        long pattern = rows("...##...");
        CarveGrid.Cut c = CarveGrid.cut(KnapGrid.FULL, pattern, 3, 0, 2, false);
        assertEquals(KnapGrid.Outcome.RUINED, c.outcome());
        assertEquals(ForgeQuality.SUPERIOR, CarveGrid.grade(0, true, false));
        assertEquals(ForgeQuality.MASTERWORK, CarveGrid.grade(0, true, true));
        assertEquals(ForgeQuality.FINE, CarveGrid.grade(0, false, true));
        assertEquals(ForgeQuality.PLAIN, CarveGrid.grade(1, false, false));
        assertEquals(ForgeQuality.ROUGH, CarveGrid.grade(2, true, false));
    }

    @Test
    void doneWhenNothingOutsideIsLeft() {
        long pattern = KnapGrid.FULL & ~KnapGrid.bit(0, 0);
        CarveGrid.Cut c = CarveGrid.cut(KnapGrid.FULL, pattern, 0, 0, 0, true);
        assertEquals(KnapGrid.Outcome.DONE, c.outcome());
        assertEquals(0, c.nicks());
    }
}
