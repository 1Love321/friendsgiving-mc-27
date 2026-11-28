package com.cybersicilian.exile.rules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CraftGridTest {
    @Test
    void startsAtTwoByTwoAndGrowsByNeighbours() {
        CraftGrid g = new CraftGrid(3);
        assertEquals(4, g.size());
        assertEquals(2, g.ring());
        assertFalse(g.canBuy(2, 2), "the corner touches no owned cell yet");
        assertTrue(g.buy(0, 2));
        assertTrue(g.buy(1, 2));
        assertTrue(g.buy(2, 2) || g.buy(2, 1));
        assertFalse(g.canBuy(0, 3), "ring 4 is past a stump's cap");
    }

    @Test
    void playerGridIsOneCell() {
        CraftGrid g = new CraftGrid(1);
        assertEquals(1, g.size());
        assertTrue(g.fits(new String[]{"L"}));
        assertFalse(g.fits(new String[]{"PP"}));
        assertTrue(g.buyable().isEmpty());
    }

    @Test
    void theCellsYouBuyDecideTheShapes() {
        CraftGrid row = new CraftGrid(3);
        row.buy(0, 2); // a third column on top: 3 wide in row 0
        assertFalse(row.fits(new String[]{"III", " S ", " S "}), "the pickaxe needs a third row");
        assertTrue(row.fits(new String[]{"PPP"}));
        CraftGrid col = new CraftGrid(3);
        col.buy(2, 0);
        assertFalse(col.fits(new String[]{"PPP"}));
        assertTrue(col.fits(new String[]{"P", "P", "P"}));
    }

    @Test
    void mirroredShapesFit() {
        CraftGrid g = new CraftGrid(3);
        g.buy(2, 1); // an L: rows 0-1 full, plus (2,1)
        String[] hook = {"XX", "X ", "X "};
        assertTrue(g.fits(new String[]{"XX", " X", " X"}) || g.fits(hook));
        assertNotNull(g.fit(new String[]{"XX", "XX", " X"}));
    }

    @Test
    void ringsHoldOddCounts() {
        int total = 0;
        for (int n = 1; n <= 6; n++) total += CraftGrid.cellsInRing(n);
        assertEquals(36, total);
        assertEquals(3, CraftGrid.ringOf(2, 0));
        assertEquals(6, CraftGrid.ringOf(0, 5));
    }
}
