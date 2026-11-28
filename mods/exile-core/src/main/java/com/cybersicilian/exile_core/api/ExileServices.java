package com.cybersicilian.exile_core.api;

import com.cybersicilian.exile.rules.JudgeService;

/**
 * The live shared services every Exile mod uses, one instance each: the judge and stockpile access. Other mods call
 * these instead of defining their own interfaces (the one-mod rule, #49).
 */
public final class ExileServices {
    private static volatile JudgeService judge = JudgeService.NONE;
    private static volatile StockpileAccess stockpiles = StockpileAccess.NONE;

    private ExileServices() {}

    public static JudgeService judge() { return judge; }

    public static StockpileAccess stockpiles() { return stockpiles; }

    /** Set by Exile Core when the server starts with a key (judge) and when stockpiles ship (#16). */
    public static void install(JudgeService j, StockpileAccess s) {
        if (j != null) judge = j;
        if (s != null) stockpiles = s;
    }
}
