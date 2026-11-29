package com.cybersicilian.exile_commons;

import static org.junit.jupiter.api.Assertions.*;

import com.cybersicilian.exile_commons.economy.Tier;
import com.cybersicilian.exile_commons.keeping.ChunkKeeping;
import com.cybersicilian.exile_commons.keeping.ChunkKeeping.Claim;
import com.cybersicilian.exile_commons.keeping.ChunkKeeping.Status;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class KeepingTest {
    private final Map<UUID, Long> purses = new HashMap<>();
    private final ChunkKeeping.Purse purse = (who, fee) -> {
        long have = purses.getOrDefault(who, 0L);
        if (have < fee) return false;
        purses.put(who, have - fee);
        return true;
    };

    @Test
    void deedsNeedAVillageWithAScribeAndStanding() {
        assertFalse(ChunkKeeping.canBindDeed(Tier.HAMLET, 50, true));
        assertFalse(ChunkKeeping.canBindDeed(Tier.VILLAGE, 50, false));
        assertFalse(ChunkKeeping.canBindDeed(Tier.VILLAGE, 10, true));
        assertTrue(ChunkKeeping.canBindDeed(Tier.VILLAGE, 25, true));
    }

    @Test
    void unpaidWarnsThenUnloads() {
        UUID town = UUID.randomUUID();
        UUID player = UUID.randomUUID();
        Claim deed = new Claim(UUID.randomUUID(), town, player, true, 10, 10, 0, 1);
        deed.keeperPresent = true;
        purses.put(player, 2 * ChunkKeeping.OUTPOST_FEE_PER_CHUNK);
        assertEquals(Status.KEPT, ChunkKeeping.upkeep(List.of(deed), purse, 100).get(0).status());
        assertEquals(Status.KEPT, ChunkKeeping.upkeep(List.of(deed), purse, 100).get(0).status());
        assertEquals(Status.WARNED, ChunkKeeping.upkeep(List.of(deed), purse, 100).get(0).status());
        assertEquals(Status.UNLOADED, ChunkKeeping.upkeep(List.of(deed), purse, 100).get(0).status());
        purses.put(player, 1_000_000L);
        assertEquals(Status.KEPT, ChunkKeeping.upkeep(List.of(deed), purse, 100).get(0).status());
    }

    @Test
    void halfOfEachFeeIsSunk() {
        UUID town = UUID.randomUUID();
        Claim ground = new Claim(UUID.randomUUID(), town, town, false, 0, 0, 1, 0);
        purses.put(town, 1_000_000L);
        ChunkKeeping.Outcome o = ChunkKeeping.upkeep(List.of(ground), purse, 100).get(0);
        assertEquals(9 * ChunkKeeping.TOWN_FEE_PER_CHUNK, o.paid());
        assertEquals(o.paid() / 2, o.sunk());
    }

    @Test
    void keeperMustStayAndServerCapHolds() {
        UUID town = UUID.randomUUID();
        UUID player = UUID.randomUUID();
        purses.put(town, 1_000_000L);
        purses.put(player, 1_000_000L);
        Claim ground = new Claim(UUID.randomUUID(), town, town, false, 0, 0, 3, 0); // 49 chunks
        Claim old = new Claim(UUID.randomUUID(), town, player, true, 50, 50, 1, 1); // 9
        Claim young = new Claim(UUID.randomUUID(), town, player, true, 80, 80, 1, 5); // 9
        Claim abandoned = new Claim(UUID.randomUUID(), town, player, true, 90, 90, 0, 2);
        old.keeperPresent = true;
        young.keeperPresent = true;
        abandoned.keeperPresent = true;
        abandoned.keeperMood = 5;
        abandoned.keeperRelationship = 0;
        List<ChunkKeeping.Outcome> out = ChunkKeeping.upkeep(List.of(young, abandoned, old, ground), purse, 60);
        Map<Claim, Status> s = new HashMap<>();
        out.forEach(o -> s.put(o.claim(), o.status()));
        assertEquals(Status.KEPT, s.get(ground));
        assertEquals(Status.KEPT, s.get(old));
        assertEquals(Status.OVER_CAP, s.get(young));
        assertEquals(Status.KEEPER_LEFT, s.get(abandoned));
        abandoned.keeperRelationship = 40; // a friend stays through a bad patch
        assertTrue(ChunkKeeping.keeperStays(abandoned));
    }
}
