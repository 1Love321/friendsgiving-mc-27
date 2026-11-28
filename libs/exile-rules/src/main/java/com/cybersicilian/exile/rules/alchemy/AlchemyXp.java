package com.cybersicilian.exile.rules.alchemy;

import com.cybersicilian.exile.rules.SkillRules;
import java.util.Set;

/**
 * Alchemy XP (Alchemy tab, "The Alchemy skill"; Skills and perks tab): steering a new brew by hand gives full XP,
 * repeating a recipe card by hand a little, machines none; finishing gives a little. The first time a node is
 * brewed it goes into the Ledger and pays the pack's first-time multiplier. The amount returned is the base XP
 * handed to ExileXp.award, which applies meals and home.
 */
public final class AlchemyXp {
    /** How the brew was made. */
    public enum Source { HAND, RECIPE_CARD, MACHINE }

    private AlchemyXp() {}

    /**
     * XP for a finished brew.
     *
     * @param ledger node ids this brewer has brewed before (not yet including this brew's)
     */
    public static double brew(AlchemyBrew brew, AlchemyMap map, Set<String> ledger, Source source, AlchemyConfig cfg) {
        if (source == Source.MACHINE) return 0;
        double share = source == Source.RECIPE_CARD ? cfg.recipeCardShare() : 1;
        if (brew.sludge()) return cfg.sludgeXp() * share;
        double xp = 0;
        for (AlchemyBrew.Effect e : brew.effects()) {
            double node = map.node(e.id()).map(AlchemyMap.Node::xp).orElse(0.0);
            boolean first = source == Source.HAND && !ledger.contains(e.id());
            xp += node * (first ? SkillRules.FIRST_MULTIPLIER : 1);
        }
        return xp * share;
    }

    /** XP for one finish added at the rack. */
    public static double finish(AlchemyConfig cfg) { return cfg.finishXp(); }
}
