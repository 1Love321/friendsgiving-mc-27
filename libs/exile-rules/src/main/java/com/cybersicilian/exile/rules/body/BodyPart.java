package com.cybersicilian.exile.rules.body;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * The six body parts (Design tab: The body: limbs that matter): head, torso, two arms, two legs. Each part is
 * covered by its own armour slots only; the torso is the one part that is fatal at zero.
 */
public enum BodyPart {
    HEAD(Kind.HEAD, Side.NONE, EnumSet.of(ArmorSlot.HEAD)),
    TORSO(Kind.TORSO, Side.NONE, EnumSet.of(ArmorSlot.CHEST)),
    LEFT_ARM(Kind.ARM, Side.LEFT, EnumSet.of(ArmorSlot.CHEST)),
    RIGHT_ARM(Kind.ARM, Side.RIGHT, EnumSet.of(ArmorSlot.CHEST)),
    LEFT_LEG(Kind.LEG, Side.LEFT, EnumSet.of(ArmorSlot.LEGS, ArmorSlot.FEET)),
    RIGHT_LEG(Kind.LEG, Side.RIGHT, EnumSet.of(ArmorSlot.LEGS, ArmorSlot.FEET));

    public enum Kind { HEAD, TORSO, ARM, LEG }

    public enum Side { NONE, LEFT, RIGHT }

    /** The four armour slots; a piece only protects the parts it covers. */
    public enum ArmorSlot { HEAD, CHEST, LEGS, FEET }

    public final Kind kind;
    public final Side side;
    private final Set<ArmorSlot> armor;

    BodyPart(Kind kind, Side side, Set<ArmorSlot> armor) {
        this.kind = kind;
        this.side = side;
        this.armor = armor;
    }

    /** Whether armour worn in {@code slot} protects this part (armour covers only its part). */
    public boolean coveredBy(ArmorSlot slot) { return armor.contains(slot); }

    public Set<ArmorSlot> armorSlots() { return EnumSet.copyOf(armor); }

    public boolean fatalAtZero() { return kind == Kind.TORSO; }

    public boolean isArm() { return kind == Kind.ARM; }

    public boolean isLeg() { return kind == Kind.LEG; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Optional<BodyPart> byId(String id) {
        try {
            return Optional.of(valueOf(id.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public static BodyPart arm(Side side) { return side == Side.LEFT ? LEFT_ARM : RIGHT_ARM; }

    public static BodyPart leg(Side side) { return side == Side.LEFT ? LEFT_LEG : RIGHT_LEG; }
}
