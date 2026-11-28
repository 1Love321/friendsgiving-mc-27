package com.cybersicilian.exile_commons.town;

import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Where an unhappy townsperson goes: the best nearby settlement with a free bedroom and a better life. */
public final class Migration {
    /** Settlements this close (blocks) trade and swap people by road. */
    public static final double ROAD_RANGE = 512;
    /** A Create train line between two stations doubles it. */
    public static final double RAIL_RANGE = 1024;
    /** The destination must be at least this much happier. */
    public static final double MOOD_MARGIN = 10;

    /** A settlement as migration sees it: where it is and how life is there. */
    public record Place(UUID id, double x, double z, double mood, int freeBedrooms) {
    }

    private Migration() {
    }

    public static Optional<Place> destination(Place from, Collection<Place> others, Set<UUID> railLinked) {
        return others.stream()
                .filter(p -> !p.id().equals(from.id()))
                .filter(p -> p.freeBedrooms() > 0)
                .filter(p -> p.mood() >= from.mood() + MOOD_MARGIN)
                .filter(p -> distance(from, p) <= (railLinked.contains(p.id()) ? RAIL_RANGE : ROAD_RANGE))
                .max(Comparator.comparingDouble(Place::mood));
    }

    public static double distance(Place a, Place b) {
        return Math.hypot(a.x() - b.x(), a.z() - b.z());
    }
}
