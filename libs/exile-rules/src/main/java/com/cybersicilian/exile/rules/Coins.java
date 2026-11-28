package com.cybersicilian.exile.rules;

/** Terraria-style coins: 100 copper = 1 silver, 100 silver = 1 gold, 100 gold = 1 platinum. */
public final class Coins {
    public record Purse(long platinum, int gold, int silver, int copper) {
        public long totalCopper() {
            return ((platinum * 100 + gold) * 100 + silver) * 100 + copper;
        }
    }

    private Coins() {}

    public static Purse split(long copper) {
        if (copper < 0) throw new IllegalArgumentException("negative money");
        int c = (int) (copper % 100);
        long rest = copper / 100;
        int s = (int) (rest % 100);
        rest /= 100;
        int g = (int) (rest % 100);
        return new Purse(rest / 100, g, s, c);
    }

    /** The top coin each act trades in (design bible: progression map). */
    public static String topCoinForAct(int act) {
        if (act <= 1) return "copper";
        if (act <= 4) return "silver";
        if (act <= 7) return "gold";
        return "platinum";
    }
}
