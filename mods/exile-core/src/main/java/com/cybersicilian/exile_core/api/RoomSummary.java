package com.cybersicilian.exile_core.api;

import com.cybersicilian.exile.rules.RoomScan;
import java.util.Map;
import java.util.TreeMap;

/**
 * What the room scanner hands to everyone else: homes (Core), town rooms (Exile Commons' room-type rules) and,
 * sparingly, the judge service. Counts by furniture category and by room hint, plus the shell.
 */
public record RoomSummary(boolean enclosed, int volume, int floorArea, int doors, int windows, int lights,
                          Map<String, Integer> categories, Map<String, Integer> hints, double score) {
    public static RoomSummary of(RoomScan.Room room, double score) {
        Map<String, Integer> cats = new TreeMap<>();
        Map<String, Integer> hints = new TreeMap<>();
        for (RoomScan.Placed p : room.furniture()) {
            cats.merge(p.spec().category(), 1, Integer::sum);
            hints.merge(p.spec().roomHint(), 1, Integer::sum);
        }
        return new RoomSummary(room.enclosed(), room.volume(), room.floorArea(), room.doors().size(),
                room.windows(), room.lights(), cats, hints, score);
    }
}
