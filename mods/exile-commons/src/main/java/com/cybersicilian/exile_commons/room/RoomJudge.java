package com.cybersicilian.exile_commons.room;

import com.cybersicilian.exile.rules.RoomSummary;
import com.cybersicilian.exile.rules.JudgeService;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;

/**
 * Types rooms: rules first, then one cached judge call for a close call. Never blocks: while a judge answer
 * is pending, or when the judge is off, over budget or returns junk, the rules' best guess stands.
 */
public final class RoomJudge {
    public static final String QUESTION = "room_type";
    /** A room must sit unchanged this long (ms) before it may be sent to the judge. */
    public static final long DEBOUNCE_MS = 60_000;
    public static final int DEFAULT_DAILY_CAP = 50;
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    /** A room's type and where it came from. */
    public record Typed(RoomType type, RoomType second, String reason, String name, Source source) {
    }

    public enum Source { RULES, JUDGE, PENDING }

    private final JudgeService judge;
    private final LongSupplier clock;
    private final int dailyCap;
    private final Map<String, Typed> cache = new ConcurrentHashMap<>();
    private final Set<String> inFlight = ConcurrentHashMap.newKeySet();
    private final Set<String> contested = new HashSet<>();
    private long budgetDay = -1;
    private int usedToday;

    public RoomJudge(JudgeService judge, LongSupplier clockMs, int dailyCap) {
        this.judge = judge;
        this.clock = clockMs;
        this.dailyCap = dailyCap;
    }

    /**
     * Types a room.
     *
     * @param lastChangeMs when the room's blocks last changed
     */
    public Typed type(RoomSummary room, long lastChangeMs) {
        RoomTypeRules.Verdict rules = RoomTypeRules.classify(room);
        Typed fromRules = new Typed(rules.best(), rules.second(), "rules", null, Source.RULES);
        if (rules.confident()) {
            return fromRules;
        }
        String key = room.fingerprint();
        Typed cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        if (inFlight.contains(key)) {
            return pending(fromRules);
        }
        if (clock.getAsLong() - lastChangeMs < DEBOUNCE_MS || !takeBudget()) {
            return fromRules;
        }
        send(room, key, rules);
        return pending(fromRules);
    }

    /** A player disputes a room's type: one more judge call, once per room change. */
    public boolean contest(RoomSummary room) {
        String key = room.fingerprint();
        if (!contested.add(key) || inFlight.contains(key) || !takeBudget()) {
            return false;
        }
        cache.remove(key);
        send(room, key, RoomTypeRules.classify(room));
        return true;
    }

    public int usedToday() {
        rollDay();
        return usedToday;
    }

    public int dailyCap() {
        return dailyCap;
    }

    private static Typed pending(Typed rules) {
        return new Typed(rules.type(), rules.second(), rules.reason(), null, Source.PENDING);
    }

    private synchronized boolean takeBudget() {
        rollDay();
        if (usedToday >= dailyCap) {
            return false;
        }
        usedToday++;
        return true;
    }

    private synchronized void rollDay() {
        long day = clock.getAsLong() / DAY_MS;
        if (day != budgetDay) {
            budgetDay = day;
            usedToday = 0;
        }
    }

    private void send(RoomSummary room, String key, RoomTypeRules.Verdict rules) {
        inFlight.add(key);
        Set<String> allowed = EnumSet.complementOf(EnumSet.of(RoomType.UNKNOWN)).stream()
                .map(RoomType::id).collect(Collectors.toUnmodifiableSet());
        Map<String, Set<String>> schema = new HashMap<>();
        schema.put("type", allowed);
        schema.put("second", allowed);
        schema.put("reason", Set.of());
        schema.put("name", Set.of());
        String summary = "{\"room\":" + room.toJson() + ",\"rules_guess\":" + "\"" + rules.best().id() + "\""
                + ",\"rules_second\":" + "\"" + rules.second().id() + "\"" + "}";
        judge.ask(QUESTION, summary, schema)
                .exceptionally(t -> Optional.empty())
                .thenAccept(answer -> {
                    answer.flatMap(RoomJudge::validate).ifPresent(t -> cache.put(key, t));
                    inFlight.remove(key);
                });
    }

    /** Accepts only a type from the allowed list; trims free text. */
    static Optional<Typed> validate(Map<String, String> a) {
        RoomType type = a.get("type") == null ? null : RoomType.byId(a.get("type"));
        if (type == null || type == RoomType.UNKNOWN) {
            return Optional.empty();
        }
        RoomType second = a.get("second") == null ? null : RoomType.byId(a.get("second"));
        return Optional.of(new Typed(type, second == null ? RoomType.UNKNOWN : second, trim(a.get("reason"), 120),
                trim(a.get("name"), 40), Source.JUDGE));
    }

    private static String trim(String s, int max) {
        if (s == null) {
            return null;
        }
        String clean = s.replaceAll("[\\p{Cntrl}]", " ").strip();
        return clean.length() > max ? clean.substring(0, max) : clean;
    }
}
