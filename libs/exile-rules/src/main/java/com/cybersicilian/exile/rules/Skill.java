package com.cybersicilian.exile.rules;

/** Every skill in the pack (design bible: skills table, combat skills, Agility). */
public enum Skill {
    MINING, SMITHING, ENGINEERING, ARCANA, COOKING, FARMING, FISHING, CONSTRUCTION, EXPLORATION, AGILITY,
    BLADES, BLUNT, POLEARMS, ARCHERY, DEFENSE;

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public boolean isCombat() {
        return this == BLADES || this == BLUNT || this == POLEARMS || this == ARCHERY || this == DEFENSE;
    }
}
