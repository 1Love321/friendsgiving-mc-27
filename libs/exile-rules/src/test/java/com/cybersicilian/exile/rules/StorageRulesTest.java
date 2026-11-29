package com.cybersicilian.exile.rules;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class StorageRulesTest {
    @Test
    void actZeroIsHotbarPlusTheRowAboveIt() {
        assertEquals(1, Inventory.mainRows(0));
        assertEquals(18, Inventory.openSlots(Inventory.START_ROWS));
        for (int s = 0; s < 9; s++) assertTrue(Inventory.isOpen(s, 1), "hotbar " + s);
        for (int s = 27; s < 36; s++) assertTrue(Inventory.isOpen(s, 1), "row above hotbar " + s);
        for (int s = 9; s < 27; s++) assertFalse(Inventory.isOpen(s, 1), "locked " + s);
        assertArrayEquals(java.util.stream.IntStream.range(9, 27).toArray(), Inventory.lockedSlots(1));
    }

    @Test
    void rowsOpenUpwardAndArmourIsNeverLocked() {
        assertTrue(Inventory.isOpen(18, 2));
        assertFalse(Inventory.isOpen(17, 2));
        assertEquals(0, Inventory.lockedSlots(3).length);
        assertEquals(27, Inventory.lockedSlots(0).length);
        for (int s = 36; s <= 40; s++) assertTrue(Inventory.isOpen(s, 0));
        assertEquals(3, Inventory.mainRows(4));
        assertEquals(2, Inventory.mainRows(1));
        assertEquals(3, Inventory.clampRows(9));
        assertEquals(0, Inventory.clampRows(-1));
    }

    @Test
    void stockpileSizeFollowsConstruction() {
        assertEquals(new Stockpiles.Size(0, 5, 2), Stockpiles.sizeFor(Stockpiles.DEFAULT_SIZES, 0));
        assertEquals(3, Stockpiles.sizeFor(Stockpiles.DEFAULT_SIZES, 7).maxHeight());
        assertEquals(5, Stockpiles.sizeFor(List.of(), 0).maxSide());
        assertEquals(5, Stockpiles.sizeFor(List.of(new Stockpiles.Size(10, 9, 9), new Stockpiles.Size(3, 5, 2)), 1).maxSide());
    }

    @Test
    void stakesMustShareAHeightAndFit() {
        Stockpiles.Size s = Stockpiles.sizeFor(Stockpiles.DEFAULT_SIZES, 0);
        assertTrue(Stockpiles.fits(new Pos(0, 64, 0), new Pos(4, 64, 4), s));
        assertTrue(Stockpiles.fits(new Pos(0, 64, 0), new Pos(0, 64, 3), s));
        assertFalse(Stockpiles.fits(new Pos(0, 64, 0), new Pos(5, 64, 0), s));
        assertFalse(Stockpiles.fits(new Pos(0, 64, 0), new Pos(2, 65, 2), s));
        assertFalse(Stockpiles.fits(new Pos(1, 64, 1), new Pos(1, 64, 1), s));
    }

    @Test
    void areaSkipsStakesAndFillsBottomFirst() {
        Stockpiles.Area a = Stockpiles.Area.between(new Pos(2, 64, 2), new Pos(0, 64, 0), 2);
        assertEquals(3 * 3 * 2 - 2, a.capacity());
        assertFalse(a.holds(0, 64, 0));
        assertTrue(a.holds(0, 65, 0));
        assertFalse(a.holds(0, 66, 0));
        List<Pos> cells = a.cellsIn(new Pos(-10, 0, -10), new Pos(10, 255, 10));
        assertEquals(a.capacity(), cells.size());
        assertEquals(64, cells.get(0).y());
        assertEquals(65, cells.get(cells.size() - 1).y());
        assertTrue(a.touches(new Pos(2, 60, 2), new Pos(6, 64, 6)));
        assertFalse(a.touches(new Pos(3, 60, 3), new Pos(6, 70, 6)));
        assertEquals(1, a.cellsIn(new Pos(2, 65, 2), new Pos(9, 99, 9)).size());
    }

    @Test
    void craftRadiusGrowsWithTheActs() {
        assertEquals(4, Stockpiles.craftRadius(0));
        assertEquals(6, Stockpiles.craftRadius(2));
        assertEquals(10, Stockpiles.craftRadius(5));
    }
}
