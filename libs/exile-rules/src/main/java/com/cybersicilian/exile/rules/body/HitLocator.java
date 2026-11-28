package com.cybersicilian.exile.rules.body;

import java.util.EnumMap;
import java.util.Map;

/**
 * Which part a hit lands on (Design tab: The body). A directional hit lands by the height it comes in at and the side
 * it comes from: high hits the head, the middle hits the torso or the arm on that side, low hits the leg on that
 * side. Falls land on both legs, starving hurts the torso, and a hit with no direction (fire, poison, magic) is spread
 * over the whole body by each part's size.
 */
public final class HitLocator {
    private HitLocator() {}

    /** What kind of hurt it is, which decides how it is placed. */
    public enum Kind { DIRECTIONAL, FALL, STARVATION, UNLOCATED }

    /**
     * One hit. {@code height} is where it comes in as a share of the body's height from the feet (0 to 1);
     * {@code side} is the side it comes from; {@code roll} is a uniform random number in [0, 1) that picks between
     * the torso and the arm in the middle band.
     */
    public record Hit(Kind kind, double height, BodyPart.Side side, double roll) {
        public static Hit fall() { return new Hit(Kind.FALL, 0, BodyPart.Side.NONE, 0); }

        public static Hit starvation() { return new Hit(Kind.STARVATION, 0.6, BodyPart.Side.NONE, 0); }

        public static Hit unlocated() { return new Hit(Kind.UNLOCATED, 0.5, BodyPart.Side.NONE, 0); }

        public static Hit at(double height, BodyPart.Side side, double roll) {
            return new Hit(Kind.DIRECTIONAL, height, side, roll);
        }
    }

    /** The share of the damage each part takes; the shares add up to 1. */
    public static Map<BodyPart, Double> locate(Hit hit, BodyHealth body, BodyConfig cfg) {
        Map<BodyPart, Double> out = new EnumMap<>(BodyPart.class);
        switch (hit.kind()) {
            case FALL -> {
                out.put(BodyPart.LEFT_LEG, 0.5);
                out.put(BodyPart.RIGHT_LEG, 0.5);
            }
            case STARVATION -> out.put(BodyPart.TORSO, 1.0);
            case UNLOCATED -> {
                double total = 0;
                for (BodyPart p : BodyPart.values()) total += body.max(p);
                for (BodyPart p : BodyPart.values()) out.put(p, body.max(p) / total);
            }
            case DIRECTIONAL -> out.put(directional(hit, cfg), 1.0);
        }
        return out;
    }

    /** The one part a directional hit lands on. A hit from straight ahead or behind picks a side by the roll. */
    public static BodyPart directional(Hit hit, BodyConfig cfg) {
        BodyPart.Side side = hit.side() != BodyPart.Side.NONE ? hit.side()
                : (hit.roll() < 0.5 ? BodyPart.Side.LEFT : BodyPart.Side.RIGHT);
        double h = Math.max(0, Math.min(1, hit.height()));
        if (h >= cfg.headLine()) return BodyPart.HEAD;
        if (h >= cfg.torsoLine()) {
            // the roll's own spread decides torso or arm, independent of the side pick above
            double r = hit.side() != BodyPart.Side.NONE ? hit.roll() : (hit.roll() * 2) % 1.0;
            return r < cfg.armShare() ? BodyPart.arm(side) : BodyPart.TORSO;
        }
        return BodyPart.leg(side);
    }

    /**
     * Which side a hit comes from, from the attacker's offset in the victim's own frame: {@code rightDot} is the dot
     * product of the offset with the victim's right-hand direction. Close to zero means straight ahead or behind.
     */
    public static BodyPart.Side sideOf(double rightDot) {
        if (Math.abs(rightDot) < 0.2) return BodyPart.Side.NONE;
        return rightDot > 0 ? BodyPart.Side.RIGHT : BodyPart.Side.LEFT;
    }
}
