package com.cybersicilian.exile_frontier.room;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The minimum a room needs before anyone can live in it: enclosed, a door, a light, a bed, and a size between
 * {@code minVolume} and {@code maxVolume} with at least {@code minHeight} blocks of headroom. A resident may add
 * one more need (their work block). Each failed rule is reported, so the Ledger can say what to fix.
 */
public record RoomRules(int minVolume, int maxVolume, int minHeight) {
    public static final RoomRules DEFAULT = new RoomRules(24, 750, 2);

    public <S> List<String> problems(RoomScan.Result<S> result, Predicate<S> isLight, Predicate<S> isBed) {
        List<String> problems = new ArrayList<>();
        if (!result.enclosed()) {
            problems.add("not_enclosed");
            return problems;
        }
        if (result.volume() < minVolume) {
            problems.add("too_small");
        }
        if (result.height() < minHeight) {
            problems.add("too_low");
        }
        if (result.doors() == 0) {
            problems.add("no_door");
        }
        if (result.states().stream().noneMatch(isLight)) {
            problems.add("no_light");
        }
        if (result.states().stream().noneMatch(isBed)) {
            problems.add("no_bed");
        }
        return problems;
    }
}
