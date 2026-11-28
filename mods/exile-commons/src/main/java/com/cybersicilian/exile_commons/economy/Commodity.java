package com.cybersicilian.exile_commons.economy;

import java.util.Objects;

/**
 * A good a settlement counts in its stockpile. Items map to commodities by tag (data, loaded by the mod).
 *
 * @param id            e.g. "grain", "meals", "create_parts"
 * @param baseValue     price in copper when stock is exactly at target
 * @param dailyUse      units one townsperson uses per day (0 for goods only some jobs consume)
 * @param food          true when townspeople can eat it
 * @param minTier       the settlement tier from which towns want it
 */
public record Commodity(String id, long baseValue, double dailyUse, boolean food, Tier minTier) {
    public Commodity {
        Objects.requireNonNull(id);
        Objects.requireNonNull(minTier);
        if (baseValue <= 0) {
            throw new IllegalArgumentException("base value must be positive: " + id);
        }
    }
}
