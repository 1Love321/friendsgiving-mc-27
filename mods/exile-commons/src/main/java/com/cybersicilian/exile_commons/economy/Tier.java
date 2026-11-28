package com.cybersicilian.exile_commons.economy;

import java.util.Set;

/**
 * Settlement size. Each tier needs a population and tech-gated buildings, and keeps more chunks loaded.
 */
public enum Tier {
    HAMLET(0, Set.of(), 0, -1),
    VILLAGE(6, Set.of(), 1, 0),
    TOWN(15, Set.of("mill", "smithy"), 2, 0),
    CITY(30, Set.of("mill", "smithy", "train_station", "powered_workshop"), 3, 1);

    /** Smallest population for this tier. */
    public final int population;
    /** Building features the town must have (reported by the world glue). */
    public final Set<String> features;
    /** Chunk radius the town keeps loaded around its hall: 0 = none, 1 = 3x3, 2 = 5x5, 3 = 7x7. */
    public final int townKeepRadius;
    /** Chunk radius around each outpost it keeps: -1 = cannot keep outposts, 0 = 1 chunk, 1 = 3x3. */
    public final int outpostKeepRadius;

    Tier(int population, Set<String> features, int townKeepRadius, int outpostKeepRadius) {
        this.population = population;
        this.features = features;
        this.townKeepRadius = townKeepRadius;
        this.outpostKeepRadius = outpostKeepRadius;
    }

    /** The highest tier a settlement qualifies for. */
    public static Tier of(int population, Set<String> features) {
        Tier best = HAMLET;
        for (Tier t : values()) {
            if (population >= t.population && features.containsAll(t.features)) {
                best = t;
            }
        }
        return best;
    }

    /** Side length of the town's kept square, in chunks (0 when it keeps none). */
    public int townKeepSide() {
        return this == HAMLET ? 0 : townKeepRadius * 2 + 1;
    }
}
