package com.cybersicilian.exile_wilderness.world.landmark;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * The landmark kinds. Each has the culture that built it (its names come from that culture's syllables), how its
 * title reads, how far it reaches from its origin, and the builder that lays its blocks. The roster is in
 * docs/worldgen.md, "Landmarks"; a kind joins this list when it is built.
 */
public enum LandmarkKind {
    OBSERVATORY("observatory", LandmarkNames.Culture.STARWATCH, List.of("%s Observatory", "The Observatory at %s", "%s Starwatch"),
            16, 14, 26, ObservatoryBuilder::build);

    /** Lays the blocks. Called once per chunk the landmark touches; must be deterministic in its random source. */
    public interface Builder {
        void build(LandmarkPiece piece, Placer placer, RandomSource rnd);
    }

    final String id;
    final LandmarkNames.Culture culture;
    final List<String> titles;
    final int reach;
    final int below;
    final int above;
    final Builder builder;

    LandmarkKind(String id, LandmarkNames.Culture culture, List<String> titles, int reach, int below, int above, Builder builder) {
        this.id = id;
        this.culture = culture;
        this.titles = titles;
        this.reach = reach;
        this.below = below;
        this.above = above;
        this.builder = builder;
    }

    BoundingBox box(BlockPos o) {
        return new BoundingBox(o.getX() - reach, o.getY() - below, o.getZ() - reach, o.getX() + reach, o.getY() + above, o.getZ() + reach);
    }

    public String id() {
        return id;
    }

    static LandmarkKind byId(String id) {
        for (LandmarkKind k : values()) {
            if (k.id.equals(id)) {
                return k;
            }
        }
        return null;
    }
}
