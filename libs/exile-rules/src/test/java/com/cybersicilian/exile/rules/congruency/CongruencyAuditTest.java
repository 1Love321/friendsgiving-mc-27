package com.cybersicilian.exile.rules.congruency;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CongruencyAuditTest {
    static final Set<String> WOOD = Set.of("tag:minecraft:logs_that_burn", "fuel", "recipe_in:minecraft:crafting_shapeless",
            "skill_xp:logging", "recipe_in:create:cutting");

    @Test
    void aNewLogMissingWhatItsSiblingsHaveIsAGap() {
        Map<String, Set<String>> logs = Map.of(
                "minecraft:oak_log", WOOD, "minecraft:birch_log", WOOD, "minecraft:spruce_log", WOOD,
                "minecraft:jungle_log", WOOD,
                "exile_wilderness:redwood_log", Set.of("fuel", "skill_xp:logging"));
        List<CongruencyAudit.Gap> gaps = CongruencyAudit.audit("logs", logs, List.of());
        assertEquals(3, gaps.size());
        assertTrue(gaps.stream().allMatch(g -> g.member().equals("exile_wilderness:redwood_log")));
        assertTrue(gaps.stream().anyMatch(g -> g.trait().equals("recipe_in:create:cutting") && g.share() == 0.8));
    }

    @Test
    void documentedExceptionsExcuseAGapAndNeedAReason() {
        Map<String, Set<String>> logs = Map.of(
                "a", WOOD, "b", WOOD, "c", WOOD, "d", WOOD,
                "minecraft:crimson_stem", Set.of("recipe_in:minecraft:crafting_shapeless", "skill_xp:logging", "recipe_in:create:cutting"));
        var ex = new CongruencyAudit.Exception("logs", "minecraft:crimson_stem", "tag:minecraft:logs_that_burn", "Nether wood does not burn");
        var ex2 = new CongruencyAudit.Exception("*", "minecraft:crimson_stem", "fuel", "Nether wood does not burn");
        assertTrue(CongruencyAudit.audit("logs", logs, List.of(ex, ex2)).isEmpty());
        assertEquals(2, CongruencyAudit.audit("logs", logs, List.of()).size());
        assertThrows(IllegalArgumentException.class, () -> new CongruencyAudit.Exception("logs", "x", "*", " "));
    }

    @Test
    void minorityTraitsAndSmallFamiliesAreNotExpected() {
        Map<String, Set<String>> f = Map.of("a", Set.of("x", "rare"), "b", Set.of("x"), "c", Set.of("x"), "d", Set.of("x"), "e", Set.of());
        List<CongruencyAudit.Gap> gaps = CongruencyAudit.audit("f", f, List.of());
        assertEquals(1, gaps.size());
        assertEquals("e", gaps.get(0).member());
        assertTrue(CongruencyAudit.audit("tiny", Map.of("a", Set.of("x"), "b", Set.of()), List.of()).isEmpty());
        assertTrue(CongruencyAudit.audit("f", f, Set.of("x"), List.of(), 0.6).isEmpty());
    }

    @Test
    void exceptionsMatchByGlob() {
        assertTrue(CongruencyAudit.glob("*", "anything"));
        assertTrue(CongruencyAudit.glob("minecraft:*crimson*", "minecraft:stripped_crimson_hyphae"));
        assertFalse(CongruencyAudit.glob("minecraft:*crimson*", "minecraft:oak_log"));
        assertTrue(CongruencyAudit.glob("block_tag:minecraft:incorrect_for_*", "block_tag:minecraft:incorrect_for_gold_tool"));
        assertTrue(CongruencyAudit.glob("a*b*c", "aXbYc"));
        assertFalse(CongruencyAudit.glob("a*b*c", "aXcYb"));
        assertFalse(CongruencyAudit.glob("ab*ba", "aba"));
        Map<String, Set<String>> logs = Map.of("a", WOOD, "b", WOOD, "c", WOOD, "d", WOOD,
                "minecraft:warped_hyphae", Set.of("skill_xp:logging", "recipe_in:create:cutting", "recipe_in:minecraft:crafting_shapeless"));
        var fuel = new CongruencyAudit.Exception("*", "minecraft:*warped*", "fuel", "Nether wood does not burn");
        var tag = new CongruencyAudit.Exception("logs", "minecraft:*warped*", "tag:*_that_burn", "Nether wood does not burn");
        assertEquals(1, CongruencyAudit.audit("logs", logs, List.of(fuel)).size());
        assertTrue(CongruencyAudit.audit("logs", logs, List.of(fuel, tag)).isEmpty());
    }
}
