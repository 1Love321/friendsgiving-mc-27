package com.cybersicilian.exile.rules;

/**
 * Spoilage that never breaks stacking (design bible: Calories and cuisine, food spoils). A food stack carries one
 * whole number, its batch day: the in-game day it was made, pushed later by cold storage. Items from the same
 * batch stack. Stacking two batches always succeeds and keeps the older batch day, so merging costs a little
 * freshness, never a slot. Storage adjusts the batch day in whole days when a stack leaves it, so stacks that went
 * in together come out together.
 */
public final class Spoilage {
    public enum Stage {
        FRESH(1.0), GOOD(0.85), STALE(0.6), SPOILING(0.3), ROTTEN(0.0);

        private final double quality;

        Stage(double quality) { this.quality = quality; }

        /** The share of a food's nutrients a meal at this stage gives (the stomach's quality argument). */
        public double quality() { return quality; }
    }

    /** How fast food ages where it is kept: 1.0 in a warm room, less when cold. */
    public enum Storage {
        HOT(1.5), WARM(1.0), CELLAR(0.5), ICEBOX(0.25), COLD_ROOM(0.1), SEALED(0.0);

        private final double rate;

        Storage(double rate) { this.rate = rate; }

        public double rate() { return rate; }
    }

    private Spoilage() {}

    /** The stage after {@code ageDays} for a food that is rotten at {@code spoilDays}; 0 means it never spoils. */
    public static Stage stage(long ageDays, double spoilDays) {
        if (spoilDays <= 0 || ageDays <= 0) return Stage.FRESH;
        double f = ageDays / spoilDays;
        if (f < 0.25) return Stage.FRESH;
        if (f < 0.5) return Stage.GOOD;
        if (f < 0.75) return Stage.STALE;
        if (f < 1.0) return Stage.SPOILING;
        return Stage.ROTTEN;
    }

    /** The batch day of a merged stack: the older one, so stacking never refuses. */
    public static long merge(long batchDayA, long batchDayB) { return Math.min(batchDayA, batchDayB); }

    /**
     * The batch day of a stack leaving storage: it aged only {@code rate} of the days it spent there, so the batch
     * day moves later by the rest, rounded down to whole days.
     */
    public static long leaveStorage(long batchDay, long daysStored, Storage storage) {
        if (storage.rate() > 1.0) {
            return batchDay - (long) Math.floor(daysStored * (storage.rate() - 1.0)); // heat ages it faster
        }
        return batchDay + (long) Math.floor(daysStored * (1.0 - storage.rate()));
    }

    /** Preserving multiplies the days a food lasts: salting x3, smoking or drying x4, pickling x6; canning seals. */
    public static double preserved(double spoilDays, double factor) { return spoilDays * factor; }
}
