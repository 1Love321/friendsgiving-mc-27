package com.cybersicilian.exile.rules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A character's progress (Skills and perks tab): skill XP on the RuneScape curve, the one character level fed by
 * skill level-ups, perk ranks, attribute picks, the background, Legendary skills, firsts and temporary boosts.
 * Pure state and rules; Exile Core keeps one per player and saves it.
 */
public final class Progress {
    /** What a skill XP gain did. {@code skillLevels} lists each new level reached (usually none or one). */
    public record Gain(Skill skill, long xp, List<Integer> skillLevels, int characterLevelsGained) {
        public boolean leveled() { return !skillLevels.isEmpty(); }
    }

    private final EnumMap<Skill, Long> xp = new EnumMap<>(Skill.class);
    private final EnumMap<Skill, Integer> legendary = new EnumMap<>(Skill.class);
    private final EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
    private final Map<String, Integer> perkRanks = new LinkedHashMap<>();
    private final Set<String> firsts = new HashSet<>();
    private final EnumMap<Skill, SkillRules.Boost> boosts = new EnumMap<>(Skill.class);
    private double characterXp;
    private String background;
    private boolean flawBoughtOff;

    // --- skills ---

    public long xp(Skill s) { return xp.getOrDefault(s, 0L); }

    /** The base level, 1..99. Boosts never count here. */
    public int level(Skill s) { return XpCurve.levelForXp(xp(s)); }

    /** The level with an active boost, for checks that allow boosts (never grid rings or character XP). */
    public int effectiveLevel(Skill s, long now) {
        SkillRules.Boost b = boosts.get(s);
        return level(s) + (b != null && b.untilTick() > now ? b.amount() : 0);
    }

    /** Adds skill XP; each skill level reached gives character XP equal to the new level. */
    public Gain addXp(Skill s, long amount) {
        if (amount <= 0) return new Gain(s, 0, List.of(), 0);
        int before = level(s);
        xp.merge(s, amount, Long::sum);
        return afterGain(s, amount, before);
    }

    /** Raises a skill one level directly (a treatise, read once): bypasses the multiplier and calories. */
    public Gain grantLevel(Skill s) {
        int before = level(s);
        if (before >= XpCurve.MAX_LEVEL) return new Gain(s, 0, List.of(), 0);
        long need = XpCurve.xpForLevel(before + 1) - xp(s);
        xp.put(s, XpCurve.xpForLevel(before + 1));
        return afterGain(s, need, before);
    }

    private Gain afterGain(Skill s, long amount, int before) {
        int after = level(s);
        List<Integer> reached = new ArrayList<>();
        int charBefore = characterLevel();
        for (int l = before + 1; l <= after; l++) {
            reached.add(l);
            characterXp += CharacterLevel.xpForSkillLevelUp(l);
        }
        return new Gain(s, amount, List.copyOf(reached), characterLevel() - charBefore);
    }

    /** The grid ring cap at this skill's stations, from the base level. */
    public int ringCap(Skill s) { return SkillRules.ringCap(level(s)); }

    // --- character level, points and attributes ---

    public double characterXp() { return characterXp; }

    public int characterLevel() { return CharacterLevel.levelForXp(characterXp); }

    /** One perk point per character level past the first. */
    public int perkPointsEarned() { return characterLevel() - 1; }

    public int perkPointsSpent() {
        int spent = perkRanks.values().stream().mapToInt(Integer::intValue).sum();
        return spent + (flawBoughtOff ? Perks.FLAW_BUYOFF_POINTS : 0);
    }

    public int perkPointsFree() { return perkPointsEarned() - perkPointsSpent(); }

    public int attribute(Attribute a) { return attributes.getOrDefault(a, 0); }

    public int attributePicksFree() {
        return characterLevel() - 1 - attributes.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** Spends an attribute pick. Attributes are permanent. */
    public boolean pickAttribute(Attribute a) {
        if (attributePicksFree() <= 0) return false;
        attributes.merge(a, 1, Integer::sum);
        return true;
    }

    public int limbHealthBonus() { return sum(a -> a.limbHealth); }
    public int staminaBonus() { return sum(a -> a.stamina); }
    public int carryBonus() { return sum(a -> a.carry); }
    public int manaBonus() { return sum(a -> a.mana); }
    public int resonanceBonus() { return sum(a -> a.resonance); }

    private int sum(java.util.function.ToIntFunction<Attribute> f) {
        int total = 0;
        for (Map.Entry<Attribute, Integer> e : attributes.entrySet()) total += f.applyAsInt(e.getKey()) * e.getValue();
        return total;
    }

    // --- perks ---

    public int ranks(String nodeId) { return perkRanks.getOrDefault(nodeId, 0); }

    public boolean has(String nodeId) { return ranks(nodeId) > 0; }

    public Map<String, Integer> perkRanks() { return Collections.unmodifiableMap(perkRanks); }

    public Perks.TakeResult check(Perks.Node node) {
        return Perks.check(node, level(node.skill()), perkRanks, perkPointsFree());
    }

    public Perks.TakeResult take(Perks.Node node) {
        Perks.TakeResult r = check(node);
        if (r == Perks.TakeResult.OK) perkRanks.merge(node.id(), 1, Integer::sum);
        return r;
    }

    /** Root node ranks for a skill (they raise its flat bonus). */
    public int rootRanks(Skill s) { return ranks(s.id() + ".root"); }

    /** The flat bonus share for a skill (0..1.5): base level and root ranks. */
    public double flatBonusScale(Skill s) { return FlatBonus.scale(level(s), rootRanks(s)); }

    /** Clears a constellation and refunds its points (a Scribe's reset, or Legendary). Returns points refunded. */
    public int resetConstellation(Perks.Constellation c) {
        int refunded = 0;
        for (Perks.Node n : c.nodes()) {
            Integer r = perkRanks.remove(n.id());
            if (r != null) refunded += r;
        }
        return refunded;
    }

    // --- Legendary ---

    public int legendary(Skill s) { return legendary.getOrDefault(s, 0); }

    public boolean canMakeLegendary(Skill s) { return level(s) >= XpCurve.MAX_LEVEL; }

    /** At 99: back to 15, perk points refunded, a star kept. Character XP already earned stays. */
    public boolean makeLegendary(Skill s, Perks.Constellation c) {
        if (!canMakeLegendary(s) || c.skill() != s) return false;
        resetConstellation(c);
        xp.put(s, XpCurve.xpForLevel(SkillRules.LEGENDARY_RESET_LEVEL));
        legendary.merge(s, 1, Integer::sum);
        return true;
    }

    // --- background ---

    public String background() { return background; }

    /** Picks the background once: its two skills start at level 5 (no character XP for the head start). */
    public boolean chooseBackground(Background b) {
        if (background != null) return false;
        background = b.id();
        for (Skill s : b.headStart()) {
            long start = XpCurve.xpForLevel(SkillRules.HEAD_START_LEVEL);
            if (xp(s) < start) xp.put(s, start);
        }
        return true;
    }

    public boolean flawBoughtOff() { return flawBoughtOff; }

    public boolean buyOffFlaw() {
        if (background == null || flawBoughtOff || perkPointsFree() < Perks.FLAW_BUYOFF_POINTS) return false;
        flawBoughtOff = true;
        return true;
    }

    // --- firsts ---

    /** Records a first (e.g. "make:minecraft:bread"); returns 5 the first time, then 1. */
    public double first(String key) { return firsts.add(key) ? SkillRules.FIRST_MULTIPLIER : 1.0; }

    public boolean seen(String key) { return firsts.contains(key); }

    public Set<String> firsts() { return Collections.unmodifiableSet(firsts); }

    // --- boosts ---

    /** Applies a boost; a weaker or equal one never replaces a stronger active one. */
    public boolean boost(SkillRules.Boost b, long now) {
        SkillRules.Boost old = boosts.get(b.skill());
        if (old != null && old.untilTick() > now && old.amount() > b.amount()) return false;
        boosts.put(b.skill(), b);
        return true;
    }

    public Map<Skill, SkillRules.Boost> boosts() { return Collections.unmodifiableMap(boosts); }

    // --- restore (persistence) ---

    public void restoreXp(Skill s, long v) { xp.put(s, Math.max(0, v)); }
    public void restoreLegendary(Skill s, int v) { if (v > 0) legendary.put(s, v); }
    public void restoreAttribute(Attribute a, int v) { if (v > 0) attributes.put(a, v); }
    public void restoreRanks(String id, int v) { if (v > 0) perkRanks.put(id, v); }
    public void restoreFirst(String key) { firsts.add(key); }
    public void restoreBoost(SkillRules.Boost b) { boosts.put(b.skill(), b); }
    public void restoreCharacterXp(double v) { characterXp = Math.max(0, v); }
    public void restoreBackground(String id, boolean flawOff) { background = id; flawBoughtOff = flawOff; }
}
