package com.cybersicilian.exile.rules;

/**
 * The one character level, 1 to 100, fed by every skill as in Skyrim (Skills and perks tab). Each time a skill gains a
 * level you gain character XP equal to that skill's new level; going from L to L+1 costs 12.5 x L + 62.5.
 */
public final class CharacterLevel {
    public static final int MAX_LEVEL = 100;

    private CharacterLevel() {}

    /** Character XP needed to go from {@code level} to {@code level + 1}. */
    public static double costToNext(int level) {
        return 12.5 * level + 62.5;
    }

    /** Total character XP needed to reach {@code level} from level 1. */
    public static double xpForLevel(int level) {
        int l = Math.max(1, Math.min(MAX_LEVEL, level)) - 1;
        // sum_{k=1}^{l} (12.5k + 62.5) = 12.5 l(l+1)/2 + 62.5 l
        return 6.25 * l * (l + 1) + 62.5 * l;
    }

    public static int levelForXp(double xp) {
        int level = 1;
        while (level < MAX_LEVEL && xp >= xpForLevel(level + 1)) level++;
        return level;
    }

    /** Character XP gained when a skill reaches {@code newSkillLevel}. */
    public static int xpForSkillLevelUp(int newSkillLevel) {
        return Math.max(0, newSkillLevel);
    }
}
