package com.cybersicilian.exile_wilderness.world.landmark;

import java.util.List;
import net.minecraft.util.RandomSource;

/**
 * Names built from syllables, one set per culture of the world's story, so a place's name says who built it:
 * <ul>
 * <li>ARTIFICER: the old order who built the Foundry and tuned the world's Resonance. Clipped, brassy, Latinate.</li>
 * <li>STARWATCH: the astronomers and pilgrims who followed the Starfall. Long vowels, light consonants.</li>
 * <li>SETTLER: the survivors who came after. Plain, earthy compounds.</li>
 * </ul>
 */
public final class LandmarkNames {
    public enum Culture { ARTIFICER, STARWATCH, SETTLER }

    private static final List<String> ART_START = List.of("Aur", "Vel", "Cass", "Tor", "Brax", "Hel", "Ostr", "Var", "Quel", "Desm", "Cor", "Ith");
    private static final List<String> ART_MID = List.of("a", "e", "i", "o", "an", "er", "is", "ul", "or");
    private static final List<String> ART_END = List.of("ium", "ara", "ex", "ant", "ion", "us", "ith", "orum", "ae", "ent");

    private static final List<String> STAR_START = List.of("Ael", "Ser", "Lum", "Ys", "Ori", "Sel", "Nae", "Thal", "Ves", "Eir", "Caer", "Ama");
    private static final List<String> STAR_MID = List.of("a", "e", "ia", "ae", "il", "en", "ar", "ou");
    private static final List<String> STAR_END = List.of("wen", "is", "ion", "eth", "ara", "ys", "ael", "iel", "or", "une");

    private static final List<String> SET_START = List.of("Ash", "Cold", "Brack", "Fen", "Holl", "Stone", "Thorn", "Wether", "Grey", "Mill", "Rook", "Elder");
    private static final List<String> SET_END = List.of("ford", "holm", "wick", "stead", "mere", "by", "ridge", "fall", "hollow", "watch", "cote", "ley");

    private LandmarkNames() {
    }

    public static String name(Culture culture, RandomSource rnd) {
        return switch (culture) {
            case ARTIFICER -> word(rnd, ART_START, ART_MID, ART_END, 0.55f);
            case STARWATCH -> word(rnd, STAR_START, STAR_MID, STAR_END, 0.45f);
            case SETTLER -> pick(rnd, SET_START) + pick(rnd, SET_END);
        };
    }

    /** A person's name in the same culture: a founder, an astronomer, the last keeper. */
    public static String person(Culture culture, RandomSource rnd) {
        String given = switch (culture) {
            case ARTIFICER -> word(rnd, ART_START, ART_MID, List.of("a", "o", "us", "en", "ix"), 0.3f);
            case STARWATCH -> word(rnd, STAR_START, STAR_MID, List.of("a", "e", "wen", "is", "iel"), 0.3f);
            case SETTLER -> pick(rnd, List.of("Ada", "Bram", "Cole", "Edda", "Hale", "Ivo", "Maud", "Odo", "Rhea", "Tam", "Wren", "Yara"));
        };
        return given + " " + (culture == Culture.SETTLER ? pick(rnd, SET_START) + pick(rnd, SET_END) : name(culture, rnd));
    }

    private static String word(RandomSource rnd, List<String> start, List<String> mid, List<String> end, float midChance) {
        String w = pick(rnd, start) + (rnd.nextFloat() < midChance ? pick(rnd, mid) : "") + pick(rnd, end);
        return w.replaceAll("([aeiouy])\\1\\1", "$1$1");
    }

    static String pick(RandomSource rnd, List<String> list) {
        return list.get(rnd.nextInt(list.size()));
    }
}
