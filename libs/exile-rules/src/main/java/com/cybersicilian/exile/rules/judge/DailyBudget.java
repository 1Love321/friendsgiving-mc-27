package com.cybersicilian.exile.rules.judge;

import java.util.function.LongSupplier;

/**
 * The judge's call budget, a fixed number of HTTP calls per UTC day (HANDOFF decision of 2026-11-28: about 50 a
 * day). Cache hits never spend it. Thread-safe.
 */
public final class DailyBudget {
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private final int cap;
    private final LongSupplier clock;
    private long day = Long.MIN_VALUE;
    private int used;

    public DailyBudget(int cap, LongSupplier clockMs) {
        this.cap = cap;
        this.clock = clockMs;
    }

    /** Spends one call if any is left today. */
    public synchronized boolean tryTake() {
        roll();
        if (used >= cap) {
            return false;
        }
        used++;
        return true;
    }

    public synchronized int usedToday() {
        roll();
        return used;
    }

    public int cap() {
        return cap;
    }

    private void roll() {
        long d = Math.floorDiv(clock.getAsLong(), DAY_MS);
        if (d != day) {
            day = d;
            used = 0;
        }
    }
}
