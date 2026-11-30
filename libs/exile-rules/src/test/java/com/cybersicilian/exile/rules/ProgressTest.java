package com.cybersicilian.exile.rules;

import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ProgressTest {
    static List<String[]> branch(String prefix) {
        List<String[]> out = new java.util.ArrayList<>();
        for (int i = 1; i <= 5; i++) out.add(new String[] {prefix + i, prefix + " " + i, "a verb"});
        return out;
    }

    static Perks.Constellation mining() {
        Map<String, List<String[]>> branches = new LinkedHashMap<>();
        branches.put("prospector", branch("p"));
        branches.put("delver", branch("d"));
        branches.put("hewer", branch("h"));
        return Perks.Constellation.standard(Skill.MINING, "Mining", "names Mining as a skill you're working at", branches);
    }

    static final List<String> FEAT_IDS = List.of("second_wind", "night_eyes", "iron_stomach");

    @Test
    void characterLevelCurveIsSkyrims() {
        assertEquals(75, CharacterLevel.costToNext(1));
        assertEquals(0, CharacterLevel.xpForLevel(1));
        assertEquals(75, CharacterLevel.xpForLevel(2));
        assertEquals(75 + 87.5, CharacterLevel.xpForLevel(3));
        for (int l = 1; l < 300; l++) {
            assertEquals(CharacterLevel.xpForLevel(l) + CharacterLevel.costToNext(l), CharacterLevel.xpForLevel(l + 1), 1e-9);
            assertEquals(l, CharacterLevel.levelForXp(CharacterLevel.xpForLevel(l)));
        }
        assertTrue(CharacterLevel.levelForXp(1e9) > 100, "no cap at 100");
        assertEquals(149, CharacterLevel.levelForXp(CharacterLevel.xpForLevel(150) - 0.5));
        assertEquals(12, Feats.earned(125));
    }

    @Test
    void skillLevelUpsGiveCharacterXpEqualToTheNewLevel() {
        Progress p = new Progress();
        Progress.Gain g = p.addXp(Skill.MINING, XpCurve.xpForLevel(4));
        assertEquals(List.of(2, 3, 4), g.skillLevels());
        assertEquals(2 + 3 + 4, p.characterXp());
        assertEquals(1, p.characterLevel());
        p.addXp(Skill.COOKING, XpCurve.xpForLevel(10));
        // 9 + (2..10) = 9 + 54 = 63 < 75
        assertEquals(63, p.characterXp());
        p.addXp(Skill.BLADES, XpCurve.xpForLevel(5));
        assertEquals(63 + 14, p.characterXp());
        assertEquals(2, p.characterLevel());
        assertEquals(1, p.draftsPending());
    }

    @Test
    void everySkillAt99GoesPastTheOldCapOf100() {
        Progress p = new Progress();
        for (Skill s : Skill.values()) p.addXp(s, XpCurve.xpForLevel(99));
        assertEquals(124, p.characterLevel());
        assertEquals(123, p.draftsEarned());
        assertEquals(12, Feats.earned(p.characterLevel()));
    }

    @Test
    void twentyOneSkillsInThreeAreasOfSeven() {
        assertEquals(21, Skill.values().length);
        for (Skill.Area a : Skill.Area.values()) assertEquals(7, a.skills().size());
        assertEquals(List.of(Skill.MINING, Skill.LOGGING, Skill.FARMING, Skill.FISHING, Skill.EXPLORATION, Skill.TRADE,
                Skill.AGILITY), Skill.Area.SETTLE.skills());
        assertEquals(List.of(Skill.SMITHING, Skill.ENGINEERING, Skill.ARCANA, Skill.ALCHEMY, Skill.COOKING,
                Skill.CONSTRUCTION, Skill.TAILORING), Skill.Area.MAKE.skills());
        assertEquals(List.of(Skill.BLADES, Skill.BLUNT, Skill.POLEARMS, Skill.ARCHERY, Skill.CHANNELING,
                Skill.SUMMONING, Skill.DEFENSE), Skill.Area.FIGHT.skills());
        for (Skill s : Skill.values()) assertEquals(s.area() == Skill.Area.FIGHT, s.isCombat(), s.id());
        assertEquals(Skill.CHANNELING, Skill.byId("channeling").orElseThrow());
    }

    @Test
    void backgroundsFirstsRingsAndBonus() {
        Progress p = new Progress();
        Background smith = new Background("smiths_apprentice", "Smith's apprentice", List.of(Skill.SMITHING, Skill.MINING),
                "wide_quench", "", "burn_scarred", "");
        assertTrue(p.chooseBackground(smith));
        assertFalse(p.chooseBackground(smith));
        assertEquals(5, p.level(Skill.SMITHING));
        assertEquals(0, p.characterXp());
        assertFalse(p.buyOffFlaw(), "no offer to spend at character level 1");
        assertEquals(5.0, p.first("make:minecraft:bread"));
        assertEquals(1.0, p.first("make:minecraft:bread"));
        assertEquals(3, SkillRules.ringCap(19));
        assertEquals(4, SkillRules.ringCap(20));
        assertEquals(5, SkillRules.ringCap(45));
        assertEquals(6, SkillRules.ringCap(70));
        assertEquals(0.0, FlatBonus.scale(1));
        assertEquals(0.5, FlatBonus.scale(50), 1e-9);
        assertEquals(1.0, FlatBonus.scale(99), 1e-9);
        assertEquals(1.0, FlatBonus.scale(150), 1e-9, "nothing lifts it past the 99 figure");
        assertEquals(0.25, FlatBonus.at(0.5, 50), 1e-9);
        assertEquals(1.0, SkillRules.levelGapFactor(30, 30));
        assertTrue(SkillRules.levelGapFactor(5, 60) < 0.2);
        assertTrue(SkillRules.levelGapFactor(60, 40) > 1.5);
        Progress q = new Progress();
        q.grantLevel(Skill.TRADE);
        assertEquals(2, q.level(Skill.TRADE));
        assertEquals(2, q.characterXp());
    }

    @Test
    void fellingPaysPerTreeWithACap() {
        assertEquals(5 * 4, SkillRules.fellingXp(5, 4));
        assertTrue(SkillRules.fellingXp(100, 4) > SkillRules.fellingXp(16, 4));
        assertEquals(SkillRules.fellingXp(400, 4), SkillRules.fellingXp(5000, 4));
        assertTrue(SkillRules.fellingXp(5000, 4) < 4 * 100);
    }

    @Test
    void focusPicksGrowTheOneBar() {
        Progress p = new Progress();
        assertEquals(0, p.focusCapacity());
        p.restoreAttribute(Attribute.FOCUS, 3);
        p.restoreAttribute(Attribute.STAMINA, 2);
        assertEquals(3 * (Attribute.FOCUS.mana + Attribute.FOCUS.resonance), p.focusCapacity());
        assertEquals(p.manaBonus() + p.resonanceBonus(), p.focusCapacity());
    }
}
