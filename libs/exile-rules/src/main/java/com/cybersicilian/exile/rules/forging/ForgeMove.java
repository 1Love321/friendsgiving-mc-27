package com.cybersicilian.exile.rules.forging;

import java.util.Locale;
import java.util.Optional;

/**
 * A hammer move on the anvil and how far it pushes the work bar (TerraFirmaCraft-style, design doc "Forging that feels
 * like blacksmithing"). Negative moves thin and lengthen the piece, positive ones thicken and gather it. The anvil's
 * face is split into one zone per move, in this order from the player's left to right.
 */
public enum ForgeMove {
    DRAW(-15),
    HIT(-6),
    PUNCH(2),
    BEND(7),
    UPSET(13);

    private final int delta;

    ForgeMove(int delta) {
        this.delta = delta;
    }

    public int delta() {
        return delta;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The move whose zone holds {@code along}, a position across the anvil face from 0 (left) to 1 (right). */
    public static ForgeMove atZone(double along) {
        ForgeMove[] all = values();
        int i = (int) Math.floor(Math.max(0.0, Math.min(0.999999, along)) * all.length);
        return all[i];
    }

    public static Optional<ForgeMove> byId(String id) {
        for (ForgeMove move : values()) {
            if (move.id().equals(id)) {
                return Optional.of(move);
            }
        }
        return Optional.empty();
    }
}
