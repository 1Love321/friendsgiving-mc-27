package com.cybersicilian.exile.rules;

/**
 * The flat bonus every skill's raw level gives its own work (Skills and perks tab). It is the same for everyone at a
 * level and grows evenly from nothing at level 1 to the table's figure at 99. It is the only number a skill raises:
 * perks add verbs, never a bigger bonus, and nothing boosts the level it reads.
 */
public final class FlatBonus {
    private FlatBonus() {}

    /** The share of the level-99 figure reached at {@code level} (0 at 1, 1 at 99). */
    public static double scale(int level) {
        return Math.max(0, Math.min(XpCurve.MAX_LEVEL, level) - 1) / (double) (XpCurve.MAX_LEVEL - 1);
    }

    /** The bonus at a level, given its value at 99 (0.5 for +50%). */
    public static double at(double at99, int level) {
        return at99 * scale(level);
    }
}
