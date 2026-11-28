package com.cybersicilian.exile.rules;

import java.util.Locale;
import java.util.Optional;

/**
 * The attribute pick every character level gives (Skills and perks tab). Attributes are only health, stamina, carry
 * weight, mana and Resonance capacity; damage, crit and armour come from combat skills, never from attributes.
 */
public enum Attribute {
    /** +1 health to every limb. */
    VITALITY(1, 0, 0, 0, 0),
    /** +10 stamina and +5 carry weight. */
    STAMINA(0, 10, 5, 0, 0),
    /** +10 mana and a little more Resonance capacity. */
    FOCUS(0, 0, 0, 10, 5);

    public final int limbHealth;
    public final int stamina;
    public final int carry;
    public final int mana;
    public final int resonance;

    Attribute(int limbHealth, int stamina, int carry, int mana, int resonance) {
        this.limbHealth = limbHealth;
        this.stamina = stamina;
        this.carry = carry;
        this.mana = mana;
        this.resonance = resonance;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Optional<Attribute> byId(String id) {
        try {
            return Optional.of(valueOf(id.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
