package com.cybersicilian.exile.rules.knapping;

import com.cybersicilian.exile.rules.forging.ForgeQuality;

/**
 * Whittling and carving: {@link KnapGrid}'s 8x8 grid worked with a knife instead of a hammerstone. Two differences
 * from stone:
 * <ul>
 *   <li><b>A cut into the piece nicks it rather than ruining it.</b> Each nick costs a grade; {@link #SPLIT_AT} nicks
 *       split the piece.</li>
 *   <li><b>Wood has a grain</b> (rows, west to east). A cut into a cell with wood still on both sides along the grain
 *       tears the next cell east off with it. Cut from the ends of the grain inward and nothing tears. A tear outside
 *       the piece costs nothing but a clean grade; a tear into it is a nick. Bone has no grain.</li>
 * </ul>
 * The piece is done when nothing outside its pattern is left. Its grade: {@link ForgeQuality#SUPERIOR} for a clean
 * piece (no nick and no tear), {@link ForgeQuality#FINE} with tears but no nick, then a grade down per nick.
 */
public final class CarveGrid {
    /** Nicks that split the piece. */
    public static final int SPLIT_AT = 3;

    /** What a cut did; {@code tore} is whether the grain tore a second cell off. */
    public record Cut(KnapGrid.Outcome outcome, long chips, int nicks, boolean tore) {
    }

    private CarveGrid() {
    }

    /**
     * Cuts the cell at (x, y).
     *
     * @param nicks the nicks the piece already has
     * @param grain whether the stock has a grain along its rows (wood)
     */
    public static Cut cut(long chips, long pattern, int x, int y, int nicks, boolean grain) {
        if (!KnapGrid.has(chips, x, y)) {
            return new Cut(KnapGrid.Outcome.EMPTY, chips, nicks, false);
        }
        long after = KnapGrid.remove(chips, x, y);
        int n = nicks + (inPattern(pattern, x, y) ? 1 : 0);
        boolean tore = grain && KnapGrid.has(chips, x - 1, y) && KnapGrid.has(chips, x + 1, y);
        if (tore) {
            after = KnapGrid.remove(after, x + 1, y);
            n += inPattern(pattern, x + 1, y) ? 1 : 0;
        }
        if (n >= SPLIT_AT) {
            return new Cut(KnapGrid.Outcome.RUINED, after, n, tore);
        }
        boolean done = (after & ~pattern) == 0;
        return new Cut(done ? KnapGrid.Outcome.DONE : KnapGrid.Outcome.CHIPPED, after, n, tore);
    }

    /** Whether a cell is part of the finished piece. */
    public static boolean inPattern(long pattern, int x, int y) {
        return KnapGrid.has(pattern, x, y);
    }

    /**
     * The grade of a finished piece.
     *
     * @param nicks      cuts and tears that went into the piece
     * @param clean      no tear at all, outside the piece or in it
     * @param masterwork whether the carver's masterwork chance came up (only a clean piece takes it)
     */
    public static ForgeQuality grade(int nicks, boolean clean, boolean masterwork) {
        if (nicks <= 0) {
            if (!clean) {
                return ForgeQuality.FINE;
            }
            return masterwork ? ForgeQuality.MASTERWORK : ForgeQuality.SUPERIOR;
        }
        return nicks == 1 ? ForgeQuality.PLAIN : ForgeQuality.ROUGH;
    }
}
