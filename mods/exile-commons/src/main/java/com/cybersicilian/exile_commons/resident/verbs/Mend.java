package com.cybersicilian.exile_commons.resident.verbs;

import com.cybersicilian.exile_core.body.ExileBody;
import com.cybersicilian.exile_core.cue.Cue;
import com.cybersicilian.exile_core.purse.Purse;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The Mender's verb ({@code exile_commons:mend}): heals for coin, like Terraria's Nurse. The first click names the
 * fee (the coins it takes show over them); a second click within ten seconds pays it from your purse and loose
 * coins, and every part is healed in full with what only a healer cures cured ({@link ExileBody#mend}). The fee is
 * {@code copper} a point of health missing and ten times that a sickness, by the price level and their mood; the
 * coins go to the town. Hale players just get the shop.
 */
final class Mend implements Verb {
    private static final long HOLD = 200;
    private final Map<UUID, Quote> quotes = new HashMap<>();

    private record Quote(UUID mender, long copper, long until) {
    }

    @Override
    public Result act(Context c) {
        ExileBody.Ailing ailing = ExileBody.ailing(c.player());
        UUID who = c.player().getUUID();
        if (ailing.well()) {
            quotes.remove(who);
            return Result.PASS;
        }
        long now = c.level().getGameTime();
        Quote quote = quotes.remove(who);
        if (quote != null && quote.mender().equals(c.entity().getUUID()) && now <= quote.until()) {
            if (!Purse.pay(c.player(), quote.copper())) {
                Cue.no(c.player(), c.entity());
                Verbs.say(c, "exile_commons.verb.mend.short");
                return Result.SPOKE;
            }
            c.town().settlement.market.addTreasury(quote.copper());
            ExileBody.mend(c.player());
            Verbs.say(c, "exile_commons.verb.mend.done");
            return Result.DONE;
        }
        long perHealth = c.spec().copper() > 0 ? c.spec().copper() : 2;
        long fee = Verbs.price(c, VerbRules.mendFee(ailing.missing(), ailing.sicknesses().size(), perHealth));
        quotes.put(who, new Quote(c.entity().getUUID(), fee, now + HOLD));
        Cue.want(c.player(), c.entity().blockPosition().above(2), Purse.asCoins(fee).toArray(new net.minecraft.world.item.ItemStack[0]));
        Verbs.say(c, "exile_commons.verb.mend.quote");
        return Result.DONE;
    }
}
