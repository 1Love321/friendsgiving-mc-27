package com.cybersicilian.exile.rules;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The pack's 18 skills, three areas of six as in Skyrim (design document, Skills and perks tab): Settle, Make, Fight.
 * Every action trains exactly one of them.
 */
public enum Skill {
    MINING(Area.SETTLE), LOGGING(Area.SETTLE), FARMING(Area.SETTLE), FISHING(Area.SETTLE), EXPLORATION(Area.SETTLE), TRADE(Area.SETTLE),
    SMITHING(Area.MAKE), ENGINEERING(Area.MAKE), ARCANA(Area.MAKE), ALCHEMY(Area.MAKE), COOKING(Area.MAKE), CONSTRUCTION(Area.MAKE),
    BLADES(Area.FIGHT), BLUNT(Area.FIGHT), POLEARMS(Area.FIGHT), ARCHERY(Area.FIGHT), DEFENSE(Area.FIGHT), AGILITY(Area.FIGHT);

    /** Settle: gathering, exploring, trading. Make: crafting, cooking, brewing, building. Fight: weapons, armour, movement. */
    public enum Area {
        SETTLE, MAKE, FIGHT;

        public String id() { return name().toLowerCase(Locale.ROOT); }

        public List<Skill> skills() {
            List<Skill> out = new ArrayList<>();
            for (Skill s : Skill.values()) if (s.area == this) out.add(s);
            return out;
        }
    }

    private final Area area;

    Skill(Area area) { this.area = area; }

    public Area area() { return area; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    /** Weapon and armour skills, the ones monster level gaps scale (Agility is Fight but not combat XP). */
    public boolean isCombat() {
        return this == BLADES || this == BLUNT || this == POLEARMS || this == ARCHERY || this == DEFENSE;
    }

    public static Optional<Skill> byId(String id) {
        try {
            return Optional.of(valueOf(id.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
