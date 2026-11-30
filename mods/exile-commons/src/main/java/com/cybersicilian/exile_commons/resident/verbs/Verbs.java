package com.cybersicilian.exile_commons.resident.verbs;

import com.cybersicilian.exile_commons.economy.Market;
import com.cybersicilian.exile_commons.economy.ShopLots;
import com.cybersicilian.exile_commons.resident.ResidentDefinition;
import com.cybersicilian.exile_commons.town.Mood;
import com.cybersicilian.exile_commons.town.Townsperson;
import com.cybersicilian.exile_commons.world.SettlementData;
import com.cybersicilian.exile_commons.world.TownspersonEntity;
import com.cybersicilian.exile_core.cue.Cue;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

/**
 * The verbs specialists can have, by id. Other mods add theirs with {@link #register}; a specialist names one in its
 * JSON ({@code "verb": {"id": "exile_commons:mend", ...}}). An unknown id does nothing, so the shop opens as before.
 */
public final class Verbs {
    private static final Map<String, Verb> VERBS = new HashMap<>();
    /** Who last talked to whom and when: a click within {@link #VISIT} ticks of the last is the same visit. */
    private static final Map<UUID, Talk> TALKS = new HashMap<>();
    static final long VISIT = 1200;

    private record Talk(UUID to, long at) {
    }

    static {
        register("exile_commons:guide", new Guide());
        register("exile_commons:mend", new Mend());
        register("exile_commons:study", new Study());
        register("exile_commons:fish_request", new FishRequest());
        register("exile_commons:read_air", new ReadAir());
        register("exile_commons:buy_critters", new BuyCritters());
    }

    private Verbs() {
    }

    public static void register(String id, Verb verb) {
        VERBS.put(id, verb);
    }

    /** Runs a specialist's verb for one click; PASS when they have none. */
    public static Verb.Result run(ServerPlayer player, SettlementData.Town town, Townsperson person,
                                  TownspersonEntity entity, ResidentDefinition definition, InteractionHand hand) {
        ResidentDefinition.VerbSpec spec = definition.verb().orElse(null);
        Verb verb = spec == null ? null : VERBS.get(spec.id());
        if (verb == null) return Verb.Result.PASS;
        long now = player.serverLevel().getGameTime();
        Talk last = TALKS.put(player.getUUID(), new Talk(entity.getUUID(), now));
        boolean fresh = last == null || !last.to().equals(entity.getUUID()) || now - last.at() > VISIT;
        return verb.act(new Verb.Context(player, player.serverLevel(), town, person, entity, definition, spec, hand, fresh));
    }

    /** A specialist's line, in their speech bubble. */
    static void say(Verb.Context c, String key, Object... args) {
        Cue.say(c.entity(), Component.translatable(key, args));
    }

    /** A price in copper after the market's price level and the speaker's mood, at least 1. */
    static long price(Verb.Context c, long copper) {
        return ShopLots.warePrice(copper, Market.priceLevel(), Mood.priceFactor(c.person().needs.mood()));
    }

    /** Pays the player from the town treasury; false when it can't cover it. The coins move, none are made. */
    static boolean payFromTreasury(Verb.Context c, long copper) {
        Market market = c.town().settlement.market;
        if (copper <= 0 || market.treasury() < copper) return false;
        market.addTreasury(-copper);
        com.cybersicilian.exile_core.purse.Purse.add(c.player(), copper);
        SettlementData.get(c.level().getServer()).setDirty();
        return true;
    }
}
