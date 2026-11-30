package com.cybersicilian.exile_commons.resident.verbs;

import com.cybersicilian.exile_core.cue.Cue;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * The Zoologist's verb ({@code exile_commons:buy_critters}): buys a caught critter. Hand them one of the
 * {@code items} (a jar or a cage) with a creature in it and they keep the creature, give the container back empty
 * and pay {@code copper} from the town treasury, up to {@code per_day} a day for the town. A container holds a
 * creature when it carries an item component about one (its id mentions a mob or an entity), as Supplementaries'
 * jars and cages do; a jar of honey is not a critter.
 */
final class BuyCritters implements Verb {
    @Override
    public Result act(Context c) {
        ItemStack held = c.held();
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(held.getItem());
        if (held.isEmpty() || !c.spec().items().contains(id) || !holdsCreature(held)) return Result.PASS;
        String key = c.tally(false);
        if (c.used(key) >= Math.max(1, c.spec().perDay())) {
            Verbs.say(c, "exile_commons.verb.buy_critters.full");
            return Result.SPOKE;
        }
        long copper = Verbs.price(c, c.spec().copper());
        if (!Verbs.payFromTreasury(c, copper)) {
            Cue.no(c.player(), c.entity());
            Verbs.say(c, "exile_commons.verb.buy_critters.broke");
            return Result.SPOKE;
        }
        c.use(key);
        ItemStack empty = new ItemStack(held.getItem());
        held.shrink(1);
        if (!c.player().addItem(empty)) c.player().drop(empty, false);
        Cue.done(c.level(), c.entity().blockPosition());
        Verbs.say(c, "exile_commons.verb.buy_critters.thanks");
        return Result.DONE;
    }

    static boolean holdsCreature(ItemStack stack) {
        for (var part : stack.getComponentsPatch().entrySet()) {
            if (part.getValue().isEmpty()) continue;
            ResourceLocation type = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(part.getKey());
            String path = type == null ? "" : type.getPath().toLowerCase(Locale.ROOT);
            if (path.contains("mob") || path.contains("entity") || path.contains("critter")) return true;
        }
        return false;
    }
}
