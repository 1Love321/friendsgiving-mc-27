package com.cybersicilian.exile.rules;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The pack's 21 skills, three areas of seven as in Skyrim (design document, Skills and perks tab, third draft): Settle,
 * Make, Fight. Every action trains exactly one of them.
 */
public enum Skill {
    MINING(Area.SETTLE), LOGGING(Area.SETTLE), FARMING(Area.SETTLE), FISHING(Area.SETTLE), EXPLORATION(Area.SETTLE),
    TRADE(Area.SETTLE), AGILITY(Area.SETTLE),
    SMITHING(Area.MAKE), ENGINEERING(Area.MAKE), ARCANA(Area.MAKE), ALCHEMY(Area.MAKE), COOKING(Area.MAKE),
    CONSTRUCTION(Area.MAKE), TAILORING(Area.MAKE),
    BLADES(Area.FIGHT), BLUNT(Area.FIGHT), POLEARMS(Area.FIGHT), ARCHERY(Area.FIGHT), CHANNELING(Area.FIGHT),
    SUMMONING(Area.FIGHT), DEFENSE(Area.FIGHT);

    /** Settle: gathering, exploring, trading, moving. Make: crafting, cooking, brewing, building, sewing. Fight: weapons, spells, constructs, armour. */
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

    /** The seven Fight skills (weapons, spells, constructs, armour): the ones monster level gaps scale. */
    public boolean isCombat() { return area == Area.FIGHT; }

    public static Optional<Skill> byId(String id) {
        try {
            return Optional.of(valueOf(id.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
