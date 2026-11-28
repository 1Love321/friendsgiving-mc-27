package com.cybersicilian.exile.rules;

import java.util.List;

/**
 * A starting background, picked once at Landfall (Skills and perks tab): two skills start at level 5, one good trait
 * and one flaw, both recorded on the character. The flaw can be bought off later for three perk points. The list
 * itself is data (Exile Core's backgrounds table).
 */
public record Background(String id, String name, List<Skill> headStart, String trait, String traitText, String flaw,
                         String flawText) {
    public Background {
        headStart = List.copyOf(headStart);
        if (headStart.size() != 2) throw new IllegalArgumentException(id + ": a background gives two skills a head start");
    }
}
