package com.cybersicilian.exile.rules.alchemy;

import java.util.ArrayList;
import java.util.List;

/**
 * A brewing ingredient's vector (Alchemy tab, the rig and the map): its path is a list of legs heading mostly toward
 * its properties. The mortar and pestle lengthen it: unground it moves the marker a short way, fully ground its
 * whole length. A fantasy element's reagent also carries that element, which opens its far region's nodes.
 *
 * @param legs    the fully ground path, as steps from wherever the path ends so far
 * @param element the fantasy element it carries (resonium, tensium, ...), or null
 */
public record AlchemyIngredient(String id, List<Vec2> legs, String element) {
    public AlchemyIngredient {
        legs = List.copyOf(legs);
        if (legs.isEmpty()) throw new IllegalArgumentException(id + ": an ingredient needs a path");
    }

    /** How much of the full path a grind level gives (0 unground .. 1 fully ground). */
    public static double scaleFor(double grind, AlchemyConfig cfg) {
        double g = Math.max(0, Math.min(1, grind));
        return cfg.ungroundScale() + (1 - cfg.ungroundScale()) * g;
    }

    /** The path's legs at this grind level. */
    public List<Vec2> path(double grind, AlchemyConfig cfg) {
        double k = scaleFor(grind, cfg);
        List<Vec2> out = new ArrayList<>(legs.size());
        for (Vec2 l : legs) out.add(l.scale(k));
        return out;
    }

    /** Where the full path ends, relative to its start. */
    public Vec2 end() {
        Vec2 p = Vec2.ZERO;
        for (Vec2 l : legs) p = p.plus(l);
        return p;
    }

    /** The next grind level after one more turn of the pestle. */
    public static double grindOnce(double grind, AlchemyConfig cfg) {
        return Math.min(1, Math.max(0, grind) + cfg.grindStep());
    }
}
