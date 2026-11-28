package com.cybersicilian.exile.rules;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * The built kitchen (food tab: Building a kitchen). Touching appliances, counters and cupboards join into one
 * kitchen around the Cook's Table, which reads all of them. A dish lists the appliance kinds it needs; a kitchen
 * missing one cannot make it at the table (you make that step by hand at its own station), and a kitchen with more
 * kinds cooks faster. Bigger dishes need a bigger grid ring, which comes with Cooking level.
 */
public final class Kitchen {
    /** What a flood fill from the Cook's Table found: each joined block's appliance kinds, and their union. */
    public record Layout(Map<Pos, Set<String>> blocks, Set<String> kinds) {
        public int size() { return blocks.size(); }

        public boolean has(String kind) { return kinds.contains(kind); }
    }

    /** Why the table can or cannot make a dish. */
    public enum Verdict { OK, MISSING_APPLIANCE, RING_TOO_SMALL }

    private Kitchen() {}

    /**
     * Joins every appliance that touches the table or another joined appliance (faces, edges and corners), up to
     * {@code maxBlocks}. {@code kindsAt} gives a position's appliance kinds, or null or empty when it is not one.
     */
    public static Layout scan(Pos table, Function<Pos, Set<String>> kindsAt, int maxBlocks) {
        Map<Pos, Set<String>> found = new LinkedHashMap<>();
        Set<Pos> seen = new HashSet<>();
        Deque<Pos> queue = new ArrayDeque<>();
        queue.add(table);
        seen.add(table);
        Set<String> all = new HashSet<>();
        while (!queue.isEmpty() && found.size() < maxBlocks) {
            Pos p = queue.poll();
            if (!p.equals(table)) {
                Set<String> k = kindsAt.apply(p);
                if (k == null || k.isEmpty()) continue;
                found.put(p, k);
                all.addAll(k);
            }
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++)
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        Pos n = p.offset(dx, dy, dz);
                        if (seen.add(n)) queue.add(n);
                    }
        }
        return new Layout(Collections.unmodifiableMap(found), Collections.unmodifiableSet(all));
    }

    /** Whether the table can make a dish needing {@code needs} at grid ring {@code ring}, for a cook at this base level. */
    public static Verdict check(Layout kitchen, Collection<String> needs, int ring, int baseCookingLevel) {
        for (String n : needs) if (!kitchen.has(n)) return Verdict.MISSING_APPLIANCE;
        if (ring > Cuisine.kitchenRing(baseCookingLevel)) return Verdict.RING_TOO_SMALL;
        return Verdict.OK;
    }

    /** The kinds a dish needs that the kitchen lacks. */
    public static Set<String> missing(Layout kitchen, Collection<String> needs) {
        Set<String> out = new HashSet<>();
        for (String n : needs) if (!kitchen.has(n)) out.add(n);
        return out;
    }

    /** How long the table takes over a dish: each appliance kind past the first cuts the time, down to a floor. */
    public static double cookSeconds(double baseSeconds, Layout kitchen, FoodConfig cfg) {
        int extra = Math.max(0, kitchen.kinds().size() - 1);
        double factor = Math.max(cfg.minTimeFactor(), 1.0 - cfg.speedPerAppliance() * extra);
        return baseSeconds * factor;
    }
}
