package com.cybersicilian.exile.rules;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Room and home scores and the home half of the XP multiplier (design bible: Content design spec, Skill XP).
 * Furniture value has diminishing returns per category: the k-th piece of a category counts value * 0.5^k.
 */
public final class HomeScore {
    private HomeScore() {}

    /** A valid room is enclosed, has a door, some light, and at least one bed or seat. */
    public static boolean valid(RoomScan.Room room) {
        if (!room.enclosed() || room.doors().isEmpty()) return false;
        boolean restful = room.furniture().stream()
                .anyMatch(p -> p.spec().category().equals("bed") || p.spec().category().equals("seat"));
        return restful && (room.lights() > 0 || room.windows() > 0);
    }

    /** Score of one room: diminishing furniture value x size factor x light factor, minus garbage. */
    public static double roomScore(RoomScan.Room room, int garbageItems) {
        if (!valid(room)) return 0;
        Map<String, List<Double>> byCat = new HashMap<>();
        for (RoomScan.Placed p : room.furniture()) {
            byCat.computeIfAbsent(p.spec().category(), k -> new java.util.ArrayList<>()).add(p.spec().value());
        }
        double furniture = 0;
        for (List<Double> values : byCat.values()) {
            values.sort(Comparator.reverseOrder());
            for (int k = 0; k < values.size(); k++) furniture += values.get(k) * Math.pow(0.5, k);
        }
        double size = Math.min(1.25, 0.5 + room.floorArea() / 48.0);
        double light = Math.min(1.0, 0.6 + 0.1 * (room.lights() + room.windows()));
        return Math.max(0, furniture * size * light - 2.0 * garbageItems);
    }

    /** A home's score: its best three rooms, the best counted fully, the next two at half. */
    public static double homeScore(List<Double> roomScores) {
        List<Double> sorted = roomScores.stream().sorted(Comparator.reverseOrder()).toList();
        double s = 0;
        for (int i = 0; i < Math.min(3, sorted.size()); i++) s += sorted.get(i) * (i == 0 ? 1.0 : 0.5);
        return s;
    }

    /** The home multiplier: 1.0 with no valid room, rising toward homeMax with a saturating curve. */
    public static double homeMultiplier(double homeScore, RulesConfig cfg) {
        if (homeScore <= 0) return 1.0;
        return 1.0 + (cfg.homeMax() - 1.0) * homeScore / (homeScore + cfg.homeHalfScore());
    }
}
