package com.cybersicilian.exile.rules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Stockpiles (design bible: Storage): a floor area marked by two stakes at opposite corners, where placeable blocks
 * are stored as real blocks, a few high. How big a stockpile may be comes from a table keyed by Construction level
 * (Exile Core loads it from {@code data/<ns>/exile/stockpiles/*.json}; {@link #DEFAULT_SIZES} is the fallback).
 */
public final class Stockpiles {
    private Stockpiles() {}

    /** From Construction level {@code minLevel} on, a stockpile may be up to {@code maxSide} by {@code maxSide} and {@code maxHeight} high. */
    public record Size(int minLevel, int maxSide, int maxHeight) {
        public Size {
            if (maxSide < 1 || maxHeight < 1) throw new IllegalArgumentException("stockpile size must be at least 1");
        }
    }

    /** Act 0 is 5 x 5, 2 high; Act 1 (Construction 5) 3 high. Later rows are provisional until storehouses land. */
    public static final List<Size> DEFAULT_SIZES = List.of(
            new Size(0, 5, 2),
            new Size(5, 7, 3),
            new Size(15, 9, 3),
            new Size(30, 11, 4));

    /** Craft-from-nearby reach by act (design bible: Storage). Acts between rows keep the last one. */
    private static final int[][] CRAFT_RADIUS = {{0, 4}, {1, 6}, {3, 10}};

    /** The largest size the table allows at {@code level}; the smallest row if the level is below every row. */
    public static Size sizeFor(List<Size> table, int level) {
        List<Size> sorted = new ArrayList<>(table.isEmpty() ? DEFAULT_SIZES : table);
        sorted.sort(Comparator.comparingInt(Size::minLevel));
        Size best = sorted.get(0);
        for (Size s : sorted) if (s.minLevel() <= level) best = s;
        return best;
    }

    /** Whether stakes at these two corners make a stockpile of this size: same height, footprint within the limit. */
    public static boolean fits(Pos a, Pos b, Size size) {
        if (a.y() != b.y() || a.equals(b)) return false;
        return Math.abs(a.x() - b.x()) + 1 <= size.maxSide() && Math.abs(a.z() - b.z()) + 1 <= size.maxSide();
    }

    /** Blocks within this many blocks of a station count for crafting from nearby storage. */
    public static int craftRadius(int act) {
        int r = CRAFT_RADIUS[0][1];
        for (int[] row : CRAFT_RADIUS) if (row[0] <= act) r = row[1];
        return r;
    }

    /**
     * How many cells of a column, from the floor up, hold stored blocks: the unbroken run of occupied cells starting
     * at the floor. {@code column[i]} is whether the cell {@code i} above the floor holds a solid block.
     */
    public static int storedRun(boolean[] column) {
        int i = 0;
        while (i < column.length && column[i]) i++;
        return i;
    }

    /**
     * The clear height of one column, at most {@code cap}: up to its ceiling, the first occupied cell above an empty
     * one. A block resting on the floor or on a stored block is stored; one with air under it is a roof.
     */
    public static int clearance(boolean[] column, int cap) {
        int top = Math.min(cap, column.length);
        for (int i = storedRun(column) + 1; i < top; i++) if (column[i]) return i;
        return cap;
    }

    /**
     * A stockpile's live height (Ian, 29 Nov 2026: it follows the space it is in): the clear space from the floor to
     * the lowest ceiling over the footprint, at most {@code cap} (the marker's Construction allowance), at least 1.
     */
    public static int liveHeight(int cap, boolean[][] columns) {
        int h = Math.max(1, cap);
        for (boolean[] c : columns) h = Math.min(h, clearance(c, cap));
        return Math.max(1, h);
    }

    /** Stored blocks left above {@code newHeight} when a stockpile drops from {@code oldHeight}; they stop counting. */
    public static int orphaned(boolean[][] columns, int oldHeight, int newHeight) {
        int n = 0;
        for (boolean[] c : columns) n += Math.max(0, Math.min(storedRun(c), oldHeight) - newHeight);
        return n;
    }

    /**
     * A stockpile's volume: the footprint between two stakes (inclusive) from the stakes' height up {@code height}
     * blocks. The stake cells themselves hold nothing.
     */
    public record Area(int minX, int minZ, int maxX, int maxZ, int y, int height, Pos stakeA, Pos stakeB) {
        public static Area between(Pos a, Pos b, int height) {
            return new Area(Math.min(a.x(), b.x()), Math.min(a.z(), b.z()), Math.max(a.x(), b.x()),
                    Math.max(a.z(), b.z()), a.y(), height, a, b);
        }

        public int topY() { return y + height - 1; }

        public boolean isStake(int x, int yy, int z) {
            return (stakeA.x() == x && stakeA.y() == yy && stakeA.z() == z) || (stakeB.x() == x && stakeB.y() == yy && stakeB.z() == z);
        }

        /** Whether the cell is storage (inside the volume and not a stake). */
        public boolean holds(int x, int yy, int z) {
            return x >= minX && x <= maxX && z >= minZ && z <= maxZ && yy >= y && yy <= topY() && !isStake(x, yy, z);
        }

        /** Storage cells: the whole volume less the two stake cells. */
        public int capacity() {
            return (maxX - minX + 1) * (maxZ - minZ + 1) * height - 2;
        }

        /** Whether the volume touches the box from {@code lo} to {@code hi}, inclusive. */
        public boolean touches(Pos lo, Pos hi) {
            return maxX >= lo.x() && minX <= hi.x() && topY() >= lo.y() && y <= hi.y() && maxZ >= lo.z() && minZ <= hi.z();
        }

        /** Storage cells inside the box, bottom layer first: the order blocks are stacked in. */
        public List<Pos> cellsIn(Pos lo, Pos hi) {
            List<Pos> out = new ArrayList<>();
            for (int yy = Math.max(y, lo.y()); yy <= Math.min(topY(), hi.y()); yy++)
                for (int z = Math.max(minZ, lo.z()); z <= Math.min(maxZ, hi.z()); z++)
                    for (int x = Math.max(minX, lo.x()); x <= Math.min(maxX, hi.x()); x++)
                        if (!isStake(x, yy, z)) out.add(new Pos(x, yy, z));
            return out;
        }
    }
}
