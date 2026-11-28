package com.cybersicilian.exile.rules;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class ProgressTest {
    static Perks.Constellation mining() {
        Perks.Node root = Perks.Constellation.standardRoot(Skill.MINING, "Miner", "+10% flat bonus per rank");
        Perks.Node keen = new Perks.Node("mining.keen_eye", Skill.MINING, "Keen Eye", "", "prospector", null, new int[] {15}, false);
        Perks.Node assay = new Perks.Node("mining.assayer", Skill.MINING, "Assayer", "", "prospector", "mining.keen_eye", new int[] {30}, false);
        return new Perks.Constellation(Skill.MINING, List.of(root, keen, assay));
    }

    @Test
    void characterLevelCurveIsSkyrims() {
        assertEquals(75, CharacterLevel.costToNext(1));
        assertEquals(0, CharacterLevel.xpForLevel(1));
        assertEquals(75, CharacterLevel.xpForLevel(2));
        assertEquals(75 + 87.5, CharacterLevel.xpForLevel(3));
        for (int l = 1; l < CharacterLevel.MAX_LEVEL; l++) {
            assertEquals(CharacterLevel.xpForLevel(l) + CharacterLevel.costToNext(l), CharacterLevel.xpForLevel(l + 1), 1e-9);
            assertEquals(l, CharacterLevel.levelForXp(CharacterLevel.xpForLevel(l)));
        }
        assertEquals(100, CharacterLevel.levelForXp(1e9));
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
        assertEquals(1, p.perkPointsFree());
        assertEquals(1, p.attributePicksFree());
    }

    @Test
    void everySkillAt99PassesTheCap() {
        Progress p = new Progress();
        for (Skill s : Skill.values()) p.addXp(s, XpCurve.xpForLevel(99));
        assertEquals(100, p.characterLevel());
        assertEquals(99, p.perkPointsEarned());
        assertEquals(18, Skill.values().length);
        for (Skill.Area a : Skill.Area.values()) assertEquals(6, a.skills().size());
    }

    @Test
    void nodesNeedSkillLevelPreviousNodeAndPoints() {
        Progress p = new Progress();
        Perks.Constellation c = mining();
        Perks.Node keen = c.node("mining.keen_eye").orElseThrow();
        Perks.Node assay = c.node("mining.assayer").orElseThrow();
        Perks.Node root = c.root().orElseThrow();
        assertEquals(Perks.TakeResult.NO_POINTS, p.check(root));
        p.addXp(Skill.BLADES, XpCurve.xpForLevel(30)); // plenty of character XP
        assertTrue(p.perkPointsFree() >= 4);
        assertEquals(Perks.TakeResult.SKILL_TOO_LOW, p.check(keen));
        assertEquals(Perks.TakeResult.NEEDS_PREVIOUS, p.check(assay));
        assertEquals(Perks.TakeResult.OK, p.take(root));
        assertEquals(Perks.TakeResult.SKILL_TOO_LOW, p.check(root)); // rank 2 needs 20
        p.addXp(Skill.MINING, XpCurve.xpForLevel(30));
        assertEquals(Perks.TakeResult.OK, p.take(keen));
        assertEquals(Perks.TakeResult.MAXED, p.check(keen));
        assertEquals(Perks.TakeResult.OK, p.take(assay));
        assertEquals(Perks.TakeResult.OK, p.take(root));
        assertEquals(2, p.rootRanks(Skill.MINING));
    }

    @Test
    void boostsNeverCountForRingsOrPerks() {
        Progress p = new Progress();
        p.addXp(Skill.MINING, XpCurve.xpForLevel(18));
        p.boost(new SkillRules.Boost(Skill.MINING, 3, SkillRules.BoostSource.DISH, 1000), 0);
        assertEquals(21, p.effectiveLevel(Skill.MINING, 10));
        assertEquals(18, p.effectiveLevel(Skill.MINING, 1000));
        assertEquals(3, p.ringCap(Skill.MINING));
        assertThrows(IllegalArgumentException.class, () -> new SkillRules.Boost(Skill.BLADES, 2, SkillRules.BoostSource.DISH, 1));
        assertThrows(IllegalArgumentException.class, () -> new SkillRules.Boost(Skill.COOKING, 2, SkillRules.BoostSource.FLASK, 1));
        assertFalse(p.boost(new SkillRules.Boost(Skill.MINING, 1, SkillRules.BoostSource.DISH, 2000), 10));
    }

    @Test
    void legendaryResetsTo15RefundsPerksAndKeepsCharacterXp() {
        Progress p = new Progress();
        Perks.Constellation c = mining();
        p.addXp(Skill.MINING, XpCurve.xpForLevel(99));
        p.take(c.root().orElseThrow());
        p.take(c.node("mining.keen_eye").orElseThrow());
        double charXp = p.characterXp();
        int free = p.perkPointsFree();
        assertTrue(p.makeLegendary(Skill.MINING, c));
        assertEquals(15, p.level(Skill.MINING));
        assertEquals(free + 2, p.perkPointsFree());
        assertEquals(charXp, p.characterXp());
        assertEquals(1, p.legendary(Skill.MINING));
        assertFalse(p.makeLegendary(Skill.MINING, c));
        p.addXp(Skill.MINING, XpCurve.xpForLevel(16) - p.xp(Skill.MINING));
        assertEquals(charXp + 16, p.characterXp());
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
        assertFalse(p.buyOffFlaw());
        assertEquals(5.0, p.first("make:minecraft:bread"));
        assertEquals(1.0, p.first("make:minecraft:bread"));
        assertEquals(3, SkillRules.ringCap(19));
        assertEquals(4, SkillRules.ringCap(20));
        assertEquals(5, SkillRules.ringCap(45));
        assertEquals(6, SkillRules.ringCap(70));
        assertEquals(0.0, FlatBonus.scale(1, 0));
        assertEquals(1.0, FlatBonus.scale(99, 0), 1e-9);
        assertEquals(1.5, FlatBonus.scale(99, 5), 1e-9);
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
}
