package com.cybersicilian.exile.rules.alchemy;

import java.util.Locale;
import java.util.Optional;

/**
 * Three brews, one job each (Alchemy tab): flasks for the fight (charges refilled by kills), draughts for minutes of
 * utility (tolerance-limited), coatings for a number of weapon hits.
 */
public enum BrewKind {
    FLASK, DRAUGHT, COATING;

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Optional<BrewKind> byId(String id) {
        try {
            return Optional.of(valueOf(id.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
