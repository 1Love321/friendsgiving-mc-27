package com.cybersicilian.exile.rules;

/** Inventory slots by the best pack frame owned (design bible: Inventory). Index = frame tier 0..4. */
public final class Inventory {
    public static final int[] SLOTS_BY_FRAME = {18, 27, 36, 45, 54};
    public static final int[] FRAME_ACT = {0, 1, 4, 7, 9};

    private Inventory() {}

    public static int slots(int frameTier) {
        return SLOTS_BY_FRAME[Math.max(0, Math.min(SLOTS_BY_FRAME.length - 1, frameTier))];
    }
}
