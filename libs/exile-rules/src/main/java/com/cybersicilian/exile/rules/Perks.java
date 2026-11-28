package com.cybersicilian.exile.rules;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Perk constellations (Skills and perks tab). Each skill has one: a five-rank root node (skill 0, 20, 40, 60, 80, each
 * rank +10% to the skill's flat bonus) and three branches whose nodes need the node before them and a skill level
 * (15, 30, 50, 70, 90; the 90s are capstones, all three takeable). Perks change how you work; they never unlock a
 * recipe or a grid ring. The node list comes from Exile Core's skills table; these are the rules over it.
 */
public final class Perks {
    public static final int[] ROOT_RANK_LEVELS = {0, 20, 40, 60, 80};
    public static final double ROOT_BONUS_PER_RANK = 0.10;
    /** Buying off a background's flaw costs this many perk points. */
    public static final int FLAW_BUYOFF_POINTS = 3;

    private Perks() {}

    /**
     * One star in a constellation.
     *
     * @param id       globally unique, e.g. "mining.keen_eye"; the root is "mining.root"
     * @param requires the node that must have at least one rank first, or null (root, or a branch's first node)
     * @param levels   the skill level each rank needs (length = ranks)
     */
    public record Node(String id, Skill skill, String name, String text, String branch, String requires, int[] levels,
                       boolean capstone) {
        public Node {
            if (levels.length == 0) throw new IllegalArgumentException(id + ": a node has at least one rank");
            levels = levels.clone();
        }

        public int ranks() { return levels.length; }

        public boolean isRoot() { return branch == null; }

        /** Skill level needed for rank {@code rank} (1-based). */
        public int levelFor(int rank) { return levels[Math.max(1, Math.min(rank, levels.length)) - 1]; }

        @Override
        public int[] levels() { return levels.clone(); }
    }

    /** All of one skill's nodes, root first. */
    public record Constellation(Skill skill, List<Node> nodes) {
        public Constellation {
            nodes = List.copyOf(nodes);
            Map<String, Node> seen = new LinkedHashMap<>();
            for (Node n : nodes) {
                if (n.skill() != skill) throw new IllegalArgumentException(n.id() + " is not a " + skill.id() + " node");
                if (seen.put(n.id(), n) != null) throw new IllegalArgumentException("duplicate node " + n.id());
            }
            for (Node n : nodes) {
                if (n.requires() != null && !seen.containsKey(n.requires())) {
                    throw new IllegalArgumentException(n.id() + " requires missing node " + n.requires());
                }
            }
        }

        public Optional<Node> node(String id) {
            return nodes.stream().filter(n -> n.id().equals(id)).findFirst();
        }

        public Optional<Node> root() { return nodes.stream().filter(Node::isRoot).findFirst(); }

        public List<String> branches() {
            List<String> out = new ArrayList<>();
            for (Node n : nodes) if (n.branch() != null && !out.contains(n.branch())) out.add(n.branch());
            return out;
        }

        /** Rank points the whole constellation can absorb. */
        public int totalRanks() { return nodes.stream().mapToInt(Node::ranks).sum(); }

        /** A root node with the standard five ranks. */
        public static Node standardRoot(Skill skill, String name, String text) {
            return new Node(skill.id() + ".root", skill, name, text, null, null, ROOT_RANK_LEVELS, false);
        }
    }

    public enum TakeResult { OK, NO_POINTS, SKILL_TOO_LOW, NEEDS_PREVIOUS, MAXED, UNKNOWN }

    /**
     * Whether one more rank of {@code node} can be taken.
     *
     * @param skillLevel the skill's base level (boosts never count)
     * @param ranks      the ranks already held, by node id
     */
    public static TakeResult check(Node node, int skillLevel, Map<String, Integer> ranks, int freePoints) {
        int have = ranks.getOrDefault(node.id(), 0);
        if (have >= node.ranks()) return TakeResult.MAXED;
        if (node.requires() != null && ranks.getOrDefault(node.requires(), 0) <= 0) return TakeResult.NEEDS_PREVIOUS;
        if (skillLevel < node.levelFor(have + 1)) return TakeResult.SKILL_TOO_LOW;
        if (freePoints <= 0) return TakeResult.NO_POINTS;
        return TakeResult.OK;
    }
}
