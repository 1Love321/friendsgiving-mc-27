package com.cybersicilian.exile.rules;

/**
 * The flat bonus every skill's raw level gives its own work (Skills and perks tab). It is the same for everyone at a
 * level, grows evenly from nothing at level 1 to the table's figure at 99, and the root perk node adds 10% of it per
 * rank. Boosts don't count: the base level sets it.
 */
public final class FlatBonus {
    private FlatBonus() {}

    /** The share of the level-99 figure reached at {@code level}, times the root node's ranks. */
    public static double scale(int level, int rootRanks) {
        double grown = Math.max(0, Math.min(XpCurve.MAX_LEVEL, level) - 1) / (double) (XpCurve.MAX_LEVEL - 1);
        return grown * (1.0 + Perks.ROOT_BONUS_PER_RANK * Math.max(0, rootRanks));
    }

    /** The bonus at a level, given its value at 99 (0.5 for +50%). */
    public static double at(double at99, int level, int rootRanks) {
        return at99 * scale(level, rootRanks);
    }
}
