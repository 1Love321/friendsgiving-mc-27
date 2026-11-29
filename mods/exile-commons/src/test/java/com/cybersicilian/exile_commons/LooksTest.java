package com.cybersicilian.exile_commons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cybersicilian.exile_commons.look.Looks;
import com.cybersicilian.exile_commons.town.DayPlan;
import com.cybersicilian.exile_commons.town.TownNames;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Townsfolk looks (the generated table), the day plan, and the names of towns founded from villages. */
class LooksTest {
    private static Looks table() throws Exception {
        try (var in = LooksTest.class.getResourceAsStream("/assets/exile_commons/exile_looks/townsfolk.json")) {
            return Looks.parse(JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject());
        }
    }

    @Test
    void aPersonAlwaysLooksTheSameAndTheirBuildMatchesTheirSex() throws Exception {
        Looks looks = table();
        Random r = new Random(7);
        int female = 0;
        for (int i = 0; i < 400; i++) {
            UUID id = new UUID(r.nextLong(), r.nextLong());
            Looks.Look a = looks.pick(id, "farmer"), b = looks.pick(id, "farmer");
            assertEquals(a, b);
            assertTrue(a.body().isPresent() && a.hair().isPresent() && a.outfit().isPresent());
            String sex = a.female() ? "_female" : "_male";
            assertTrue(a.body().get().endsWith(sex + ".png"), a.body().get());
            assertEquals(a.female(), a.outfit().get().endsWith("_slim.png"));
            if (a.female()) {
                female++;
                assertFalse(a.hair().get().endsWith("beard.png"), "no beards on women");
            }
        }
        assertTrue(female > 150 && female < 250, "about half are women: " + female);
    }

    @Test
    void commonFolkWearCommonClothesAndUnknownTradesFallBackToThem() throws Exception {
        Looks looks = table();
        UUID id = UUID.randomUUID();
        assertTrue(looks.pick(id, "").outfit().get().contains("commoner_"));
        assertEquals(looks.pick(id, ""), looks.pick(id, "no_such_trade"));
        assertTrue(looks.pick(id, "smith").outfit().get().contains("smith"));
    }

    @Test
    void tablesMergeSoAnotherModCanAddOutfits() throws Exception {
        Looks more = Looks.parse(JsonParser.parseString(
                "{\"outfits\": {\"merchant\": [{\"texture\": \"x:a.png\", \"slim\": \"x:a_slim.png\"}]}}").getAsJsonObject());
        Looks merged = table().merge(more);
        assertTrue(merged.pick(UUID.randomUUID(), "merchant").outfit().get().startsWith("x:a"));
        assertEquals(table().bodies().size(), merged.bodies().size());
    }

    @Test
    void theDayRunsWorkThenMarketThenBed() {
        assertEquals(DayPlan.Phase.WORK, DayPlan.at(4000, 0));
        assertEquals(DayPlan.Phase.MARKET, DayPlan.at(10000, 0));
        assertEquals(DayPlan.Phase.SLEEP, DayPlan.at(18000, 0));
        assertEquals(DayPlan.Phase.SLEEP, DayPlan.at(18000 + 24000 * 5, 0));
        assertEquals(DayPlan.Phase.WAKE, DayPlan.at(500, 0));
        assertEquals(DayPlan.Phase.SLEEP, DayPlan.at(12400, -200), "an early sleeper is abed before the bell");
        Set<Integer> offsets = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            int o = DayPlan.offset(UUID.randomUUID());
            assertTrue(Math.abs(o) <= DayPlan.MAX_OFFSET);
            offsets.add(o);
        }
        assertTrue(offsets.size() > 30, "people keep different hours");
    }

    @Test
    void foundedTownsGetFreshSettlerNames() {
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            String name = TownNames.pick(i * 31L, taken);
            assertFalse(taken.contains(name), name);
            assertTrue(Character.isUpperCase(name.charAt(0)));
            taken.add(name);
        }
        assertEquals(TownNames.pick(42, List.of()), TownNames.pick(42, List.of()));
        assertNotEquals(TownNames.pick(42, List.of()), TownNames.pick(43, List.of()));
    }
}
