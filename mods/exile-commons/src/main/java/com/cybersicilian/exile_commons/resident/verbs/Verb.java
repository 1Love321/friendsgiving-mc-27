package com.cybersicilian.exile_commons.resident.verbs;

import com.cybersicilian.exile_commons.resident.ResidentDefinition;
import com.cybersicilian.exile_commons.town.Townsperson;
import com.cybersicilian.exile_commons.world.SettlementData;
import com.cybersicilian.exile_commons.world.TownspersonEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * A specialist's one verb besides keeping shop (the Wayfinder names your next step, the Mender heals for coin), run
 * when a player right-clicks them. A specialist's JSON picks a verb by id and sets it up ({@link ResidentDefinition.VerbSpec}).
 */
@FunctionalInterface
public interface Verb {
    /** What the click came to: the verb did its thing; it only spoke (the shop opens next click); or it had nothing. */
    enum Result { DONE, SPOKE, PASS }

    /**
     * One click on a specialist. {@code fresh} is true on the player's first click on them in a while: verbs that
     * only talk do so then, so the click after opens the shop.
     */
    record Context(ServerPlayer player, ServerLevel level, SettlementData.Town town, Townsperson person,
                   TownspersonEntity entity, ResidentDefinition definition, ResidentDefinition.VerbSpec spec,
                   InteractionHand hand, boolean fresh) {
        public ItemStack held() { return player.getItemInHand(hand); }

        /** A key in the town's daily tally ({@code waresSold}) for this verb, per player when {@code perPlayer}. */
        public String tally(boolean perPlayer) {
            town.rollWares(town.settlement.day);
            return "verb:" + person.specialist + (perPlayer ? "#" + player.getUUID() : "");
        }

        public int used(String key) { return town.waresSold.getOrDefault(key, 0); }

        public void use(String key) { town.waresSold.merge(key, 1, Integer::sum); }
    }

    Result act(Context context);
}
