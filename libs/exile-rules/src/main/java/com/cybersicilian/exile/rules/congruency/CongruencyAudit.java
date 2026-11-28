package com.cybersicilian.exile.rules.congruency;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Congruency (Ian, 28 Nov 2026): every piece works with every system that the other pieces of its type work with,
 * unless there is a documented reason. A family is a set of siblings (all logs, all ingots, all ores...). Each member
 * has traits: its tags, the recipe types it feeds, whether it burns, composts, trains a skill, scores as furniture
 * and so on. A trait most siblings share is expected of all of them; a member missing it is a gap. Nothing here is
 * hand-listed per item, so new content (a new wood, a new metal) is checked the moment it joins a family.
 */
public final class CongruencyAudit {
    /** A trait held by at least this share of a family is expected of every member. */
    public static final double DEFAULT_THRESHOLD = 0.6;
    /** Families smaller than this are too small to say what is normal. */
    public static final int MIN_FAMILY = 4;

    private CongruencyAudit() {}

    /** One missing trait. {@code share} is how many siblings have it (0..1). */
    public record Gap(String family, String member, String trait, double share) {}

    /**
     * A documented exception: {@code member} may lack {@code trait} in {@code family}. Each of the three is a glob,
     * where {@code *} matches any run of characters ("*" alone matches anything, "minecraft:*crimson*" every
     * crimson block, "block_tag:minecraft:incorrect_for_*" every tool-tier tag).
     */
    public record Exception(String family, String member, String trait, String reason) {
        public Exception {
            if (reason == null || reason.isBlank()) throw new IllegalArgumentException("an exception needs its reason");
        }

        boolean covers(String f, String m, String t) {
            return glob(family, f) && glob(member, m) && glob(trait, t);
        }
    }

    /** {@code *} matches any run of characters; everything else is literal. */
    static boolean glob(String pattern, String s) {
        if (pattern.equals("*")) return true;
        if (pattern.indexOf('*') < 0) return pattern.equals(s);
        String[] parts = pattern.split("\\*", -1);
        int at = 0;
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (i == 0) {
                if (!s.startsWith(part)) return false;
                at = part.length();
            } else if (i == parts.length - 1) {
                return s.length() - part.length() >= at && s.endsWith(part);
            } else {
                int k = s.indexOf(part, at);
                if (k < 0) return false;
                at = k + part.length();
            }
        }
        return true;
    }

    /**
     * The gaps in one family.
     *
     * @param traits   each member's traits
     * @param ignore   traits that never count (the family's own defining tag, say)
     */
    public static List<Gap> audit(String family, Map<String, Set<String>> traits, Set<String> ignore,
                                  Collection<Exception> exceptions, double threshold) {
        List<Gap> gaps = new ArrayList<>();
        int n = traits.size();
        if (n < MIN_FAMILY) return gaps;
        Map<String, Integer> counts = new HashMap<>();
        for (Set<String> ts : traits.values()) for (String t : ts) if (!ignore.contains(t)) counts.merge(t, 1, Integer::sum);
        Map<String, Double> expected = new TreeMap<>();
        counts.forEach((t, c) -> {
            double share = c / (double) n;
            if (share >= threshold && c < n) expected.put(t, share);
        });
        for (Map.Entry<String, Set<String>> m : new TreeMap<>(traits).entrySet()) {
            for (Map.Entry<String, Double> t : expected.entrySet()) {
                if (m.getValue().contains(t.getKey())) continue;
                boolean excused = exceptions.stream().anyMatch(x -> x.covers(family, m.getKey(), t.getKey()));
                if (!excused) gaps.add(new Gap(family, m.getKey(), t.getKey(), t.getValue()));
            }
        }
        return gaps;
    }

    public static List<Gap> audit(String family, Map<String, Set<String>> traits, Collection<Exception> exceptions) {
        return audit(family, traits, Set.of(), exceptions, DEFAULT_THRESHOLD);
    }
}
