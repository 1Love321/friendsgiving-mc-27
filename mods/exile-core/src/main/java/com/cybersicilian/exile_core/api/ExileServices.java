package com.cybersicilian.exile_core.api;

import com.cybersicilian.exile.rules.JudgeService;

/**
 * The live shared services every Exile mod uses, one instance each: the judge and stockpile access. Other mods call
 * these instead of defining their own interfaces (the one-mod rule, #49).
 */
public final class ExileServices {
    private static volatile JudgeService judge = JudgeService.NONE;
    private static volatile StockpileAccess stockpiles = StockpileAccess.NONE;
    private static volatile TrophyWards trophyWards = TrophyWards.NONE;

    private ExileServices() {}

    /** Mounted hunt trophies (#299); {@link TrophyWards#NONE} until Exile Commons installs its settlements' wards. */
    public static TrophyWards trophyWards() { return trophyWards; }

    public static void installTrophyWards(TrophyWards w) {
        trophyWards = w == null ? TrophyWards.NONE : w;
    }

    public static JudgeService judge() { return judge; }

    public static StockpileAccess stockpiles() { return stockpiles; }

    /** Sets the judge; null or {@link JudgeService#NONE} turns it off. Exile Core's JevSetup calls it on server start and stop (#62). */
    public static void installJudge(JudgeService j) {
        judge = j == null ? JudgeService.NONE : j;
    }

    /** Set by Exile Core when the server starts with a key (judge) and when stockpiles ship (#16). */
    public static void install(JudgeService j, StockpileAccess s) {
        if (j != null) judge = j;
        if (s != null) stockpiles = s;
    }
}
