package com.cybersicilian.exile.rules.alchemy;

import java.util.List;
import java.util.SplittableRandom;

/**
 * A finished brew as it leaves the cauldron (Alchemy tab): its kind, its effects with their grades, and whether it
 * is sludge or a masterwork. Bottling fills vials with it; finishing changes the bottled vials.
 */
public record AlchemyBrew(String mapId, BrewKind kind, List<Effect> effects, boolean sludge, boolean masterwork) {
    /** The effect id a sludge vial carries until it is drunk. */
    public static final String SLUDGE_ID = "sludge";

    /** One brewed effect: the node's effect id, its grade (I to V) and how close to the centre it landed. */
    public record Effect(String id, int grade, double accuracy) {
        public Effect {
            if (grade < 1) throw new IllegalArgumentException("grade starts at 1");
        }
    }

    public AlchemyBrew {
        effects = List.copyOf(effects);
    }

    static AlchemyBrew sludge(String mapId) {
        return new AlchemyBrew(mapId, BrewKind.DRAUGHT, List.of(new Effect(SLUDGE_ID, 1, 0)), true, false);
    }

    /**
     * Sludge gives one random effect from the map when drunk, good or bad (Alchemy tab, Sludge). Picked from the
     * map's draught and flask nodes by a seed, so the same vial always holds the same surprise.
     */
    public static AlchemyMap.Node sludgeEffect(AlchemyMap map, long seed) {
        List<AlchemyMap.Node> pool = map.nodes().stream().filter(n -> n.kind() != BrewKind.COATING).toList();
        if (pool.isEmpty()) pool = map.nodes();
        if (pool.isEmpty()) throw new IllegalStateException(map.id() + " has no nodes");
        return pool.get(new SplittableRandom(seed).nextInt(pool.size()));
    }
}
