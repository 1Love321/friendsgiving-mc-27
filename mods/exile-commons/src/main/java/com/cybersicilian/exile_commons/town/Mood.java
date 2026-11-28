package com.cybersicilian.exile_commons.town;

/** What mood (0 to 100) does to prices, work and staying. */
public final class Mood {
    public static final double STRIKE_BELOW = 20;
    public static final double LEAVE_BELOW = 30;
    public static final double GROW_AT_LEAST = 40;

    private Mood() {
    }

    public enum Band { MISERABLE, UNHAPPY, CONTENT, HAPPY, JOYFUL }

    public static Band band(double mood) {
        if (mood < 20) return Band.MISERABLE;
        if (mood < 40) return Band.UNHAPPY;
        if (mood < 60) return Band.CONTENT;
        if (mood < 80) return Band.HAPPY;
        return Band.JOYFUL;
    }

    /** Price factor for players: 0.8 at mood 100, 1.0 at 50, 1.2 at 0. */
    public static double priceFactor(double mood) {
        return 1.0 + (50.0 - Needs.clamp(mood)) / 250.0;
    }

    /** Work output factor: 0 on strike, else 0.5 at mood 20 up to 1.5 at mood 100. */
    public static double outputFactor(double mood) {
        if (mood < STRIKE_BELOW) {
            return 0;
        }
        return 0.5 + (Needs.clamp(mood) - 20) / 80.0;
    }
}
