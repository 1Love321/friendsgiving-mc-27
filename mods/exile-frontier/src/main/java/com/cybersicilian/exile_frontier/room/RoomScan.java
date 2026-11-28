package com.cybersicilian.exile_frontier.room;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Pure flood fill over a {@link RoomGrid}. It has no Minecraft types in it, so it is unit tested on plain grids.
 *
 * <p>The fill starts at one interior cell and spreads through every {@link RoomGrid.Cell#OPEN} cell (six
 * neighbours). Walls and doors stop it and are recorded as the room's shell. If the fill grows past
 * {@code maxVolume} the space is not enclosed (it leaks outside or is too big to be a room).
 *
 * <p>This is a stand-in for Exile Core's room scanner. Exile Core's scanner adds furniture value and room type;
 * when it ships, {@link RoomSource} switches to it and this class stays as the test double.
 */
public final class RoomScan {
    private static final int[][] NEIGHBOURS = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    private RoomScan() {
    }

    public static <S> Result<S> scan(RoomGrid<S> grid, int x, int y, int z, int maxVolume) {
        if (grid.cellAt(x, y, z) != RoomGrid.Cell.OPEN) {
            return Result.notEnclosed(0);
        }
        Set<Long> seen = new HashSet<>();
        Set<Long> shell = new HashSet<>();
        Set<S> states = new LinkedHashSet<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{x, y, z});
        seen.add(key(x, y, z));
        int doors = 0;
        int minX = x, minY = y, minZ = z, maxX = x, maxY = y, maxZ = z;

        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            S here = grid.stateAt(p[0], p[1], p[2]);
            if (here != null) {
                states.add(here);
            }
            minX = Math.min(minX, p[0]);
            minY = Math.min(minY, p[1]);
            minZ = Math.min(minZ, p[2]);
            maxX = Math.max(maxX, p[0]);
            maxY = Math.max(maxY, p[1]);
            maxZ = Math.max(maxZ, p[2]);
            for (int[] d : NEIGHBOURS) {
                int nx = p[0] + d[0], ny = p[1] + d[1], nz = p[2] + d[2];
                long k = key(nx, ny, nz);
                if (seen.contains(k) || shell.contains(k)) {
                    continue;
                }
                RoomGrid.Cell cell = grid.cellAt(nx, ny, nz);
                if (cell == RoomGrid.Cell.OPEN) {
                    seen.add(k);
                    if (seen.size() > maxVolume) {
                        return Result.notEnclosed(seen.size());
                    }
                    queue.add(new int[]{nx, ny, nz});
                } else {
                    shell.add(k);
                    if (cell == RoomGrid.Cell.DOOR) {
                        doors++;
                    }
                    S s = grid.stateAt(nx, ny, nz);
                    if (s != null) {
                        states.add(s);
                    }
                }
            }
        }
        return new Result<>(true, seen.size(), doors, maxY - minY + 1, states,
                new int[]{minX, minY, minZ, maxX, maxY, maxZ});
    }

    /** Packs a position into a long the same way regardless of sign (21 bits per axis is plenty for a room). */
    static long key(int x, int y, int z) {
        return ((long) (x & 0x1FFFFF) << 42) | ((long) (y & 0x1FFFFF) << 21) | (z & 0x1FFFFF);
    }

    /**
     * What a scan found.
     *
     * @param enclosed true when the fill stopped inside {@code maxVolume}
     * @param volume   open cells inside the room
     * @param doors    door cells in the shell
     * @param height   interior height in blocks
     * @param states   every non-empty state inside the room or in its shell (furniture, lights, work blocks)
     * @param bounds   interior bounds as minX, minY, minZ, maxX, maxY, maxZ
     */
    public record Result<S>(boolean enclosed, int volume, int doors, int height, Set<S> states, int[] bounds) {
        static <S> Result<S> notEnclosed(int volume) {
            return new Result<>(false, volume, 0, 0, Set.of(), new int[6]);
        }
    }
}
