package com.cybersicilian.exile.rules;

import java.util.List;
import java.util.function.Predicate;

/**
 * Dedicated ammo slots: worn slots that hold ammunition outside the 18-slot bag ({@link Inventory}), so a full pack never
 * leaves a bow dry. Every player starts with {@link #BASE}; each perk in {@link #GROWTH_PERKS} opens one more, up to
 * {@link #MAX}. The two perks are the design's own promises of ammo carried outside the bag: Leatherworker's Quivers
 * and Outfitter's Pouches (Skills and perks tab, Tailoring).
 *
 * <p>A launcher draws from them in this order: ammo held in a hand (a deliberate pick) first, then the ammo slots in
 * order, then the bag. Picked-up ammo tops up an ammo slot that already holds the same item before it goes in the bag,
 * so an empty slot never fills itself: what goes there is the player's choice.
 */
public final class Ammo {
    /** The slot type's id (Curios' {@code ammo} slot; its item tag is {@code #curios:ammo}). */
    public static final String SLOT = "ammo";
    /** Ammo slots every player has. */
    public static final int BASE = 1;
    /** Ammo slots at most. */
    public static final int MAX = 3;
    /** Perk node ids that each open one more ammo slot. */
    public static final List<String> GROWTH_PERKS = List.of("tailoring.quivers", "tailoring.pouches");

    private Ammo() {}

    /** Ammo slots for a player who has the perks {@code hasPerk} accepts. */
    public static int slots(Predicate<String> hasPerk) {
        int n = BASE;
        for (String perk : GROWTH_PERKS) if (hasPerk.test(perk)) n++;
        return Math.min(MAX, n);
    }

    /** Slots the worn slot type must gain over its data-pack size {@code base} to reach {@code wanted}. */
    public static int bonus(int wanted, int base) {
        return Math.max(0, Math.min(MAX, wanted) - base);
    }

    /** How many of {@code incoming} a slot already holding {@code held} of a stack of at most {@code max} takes. */
    public static int room(int held, int max, int incoming) {
        if (held <= 0) return 0;                      // an empty ammo slot never fills itself
        return Math.max(0, Math.min(incoming, max - held));
    }
}
