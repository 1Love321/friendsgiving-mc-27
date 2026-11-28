package com.cybersicilian.exile.rules;

/**
 * RuneScape's skill curve: level 99 takes 13,034,431 XP and level 92 is about half of that.
 * xp(L) = floor( sum_{l=1}^{L-1} floor(l + 300 * 2^(l/7)) / 4 ).
 */
public final class XpCurve {
    public static final int MAX_LEVEL = 99;
    private static final long[] TABLE = new long[MAX_LEVEL + 2];

    static {
        long points = 0;
        TABLE[1] = 0;
        for (int level = 1; level <= MAX_LEVEL; level++) {
            points += (long) Math.floor(level + 300.0 * Math.pow(2.0, level / 7.0));
            TABLE[level + 1] = points / 4;
        }
    }

    private XpCurve() {}

    /** Total XP needed to reach {@code level} (1..99). */
    public static long xpForLevel(int level) {
        if (level <= 1) return 0;
        return TABLE[Math.min(level, MAX_LEVEL)];
    }

    /** The level reached with {@code xp} total XP. */
    public static int levelForXp(long xp) {
        int level = 1;
        while (level < MAX_LEVEL && xp >= TABLE[level + 1]) level++;
        return level;
    }

    /** XP still needed from {@code xp} to the next level; 0 at the cap. */
    public static long xpToNext(long xp) {
        int level = levelForXp(xp);
        return level >= MAX_LEVEL ? 0 : TABLE[level + 1] - xp;
    }
}
