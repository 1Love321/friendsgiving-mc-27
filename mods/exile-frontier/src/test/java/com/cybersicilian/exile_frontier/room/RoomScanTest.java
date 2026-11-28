package com.cybersicilian.exile_frontier.room;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RoomScanTest {
    /** A box of walls with an open inside; anything not set is open air outside the world's walls. */
    static final class Box implements RoomGrid<String> {
        final Map<Long, Cell> cells = new HashMap<>();
        final Map<Long, String> states = new HashMap<>();

        Box(int w, int h, int d) {
            for (int x = 0; x < w; x++)
                for (int y = 0; y < h; y++)
                    for (int z = 0; z < d; z++) {
                        boolean edge = x == 0 || y == 0 || z == 0 || x == w - 1 || y == h - 1 || z == d - 1;
                        cells.put(RoomScan.key(x, y, z), edge ? Cell.WALL : Cell.OPEN);
                    }
        }

        Box set(int x, int y, int z, Cell c, String s) {
            cells.put(RoomScan.key(x, y, z), c);
            if (s != null) states.put(RoomScan.key(x, y, z), s);
            return this;
        }

        @Override
        public Cell cellAt(int x, int y, int z) {
            return cells.getOrDefault(RoomScan.key(x, y, z), Cell.OPEN);
        }

        @Override
        public String stateAt(int x, int y, int z) {
            return states.get(RoomScan.key(x, y, z));
        }
    }

    private static List<String> problems(Box box) {
        var result = RoomScan.scan(box, 2, 1, 2, 750);
        return RoomRules.DEFAULT.problems(result, "lamp"::equals, "bed"::equals);
    }

    @Test
    void furnishedRoomIsValid() {
        // 7x5x7 outer box: 5x3x5 = 75 open cells inside.
        Box box = new Box(7, 5, 7)
                .set(0, 1, 3, RoomGrid.Cell.DOOR, "door")
                .set(0, 2, 3, RoomGrid.Cell.DOOR, "door")
                .set(3, 4, 3, RoomGrid.Cell.WALL, "lamp")
                .set(4, 1, 4, RoomGrid.Cell.OPEN, "bed");
        var result = RoomScan.scan(box, 2, 1, 2, 750);
        assertTrue(result.enclosed());
        assertEquals(75, result.volume());
        assertEquals(2, result.doors());
        assertEquals(3, result.height());
        assertEquals(List.of(), problems(box));
    }

    @Test
    void holeInWallLeaks() {
        Box box = new Box(7, 5, 7).set(6, 2, 3, RoomGrid.Cell.OPEN, null);
        var result = RoomScan.scan(box, 2, 1, 2, 750);
        assertFalse(result.enclosed());
        assertEquals(List.of("not_enclosed"), problems(box));
    }

    @Test
    void reportsEveryMissingNeed() {
        Box box = new Box(7, 5, 7);
        assertEquals(List.of("no_door", "no_light", "no_bed"), problems(box));
    }

    @Test
    void tinyRoomIsTooSmallAndLow() {
        // 3x3x3 outer box: a single open cell.
        Box box = new Box(3, 3, 3)
                .set(0, 1, 1, RoomGrid.Cell.DOOR, "door")
                .set(1, 2, 1, RoomGrid.Cell.WALL, "lamp");
        var result = RoomScan.scan(box, 1, 1, 1, 750);
        var p = RoomRules.DEFAULT.problems(result, "lamp"::equals, "bed"::equals);
        assertEquals(List.of("too_small", "too_low", "no_bed"), p);
    }

    @Test
    void startingInsideAWallFindsNothing() {
        Box box = new Box(7, 5, 7);
        assertFalse(RoomScan.scan(box, 0, 0, 0, 750).enclosed());
    }

    @Test
    void negativeCoordinatesWork() {
        Box box = new Box(7, 5, 7);
        // Same box shifted: the key packing must not collide across zero.
        assertTrue(RoomScan.key(-1, 0, 0) != RoomScan.key(1, 0, 0));
        assertTrue(RoomScan.key(0, -64, 0) != RoomScan.key(0, 64, 0));
    }
}
