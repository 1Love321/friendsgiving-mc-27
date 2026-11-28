package com.cybersicilian.exile.rules.judge;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongSupplier;

/**
 * The judge's answer cache (design bible: Jev, cached by question): least recently used answers drop first, and an
 * answer older than its time to live is asked again. Keys come from {@link JevProtocol#cacheKey}. Thread-safe.
 */
public final class AnswerCache {
    private record Entry(Optional<Map<String, String>> answer, long at) {}

    private final int capacity;
    private final long ttlMs;
    private final LongSupplier clock;
    private final LinkedHashMap<String, Entry> map;

    public AnswerCache(int capacity, long ttlMs, LongSupplier clockMs) {
        this.capacity = capacity;
        this.ttlMs = ttlMs;
        this.clock = clockMs;
        this.map = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Entry> eldest) {
                return size() > AnswerCache.this.capacity;
            }
        };
    }

    /** The cached answer (which may itself be empty: Jev answered, but nothing valid), or null when not cached. */
    public synchronized Optional<Map<String, String>> get(String key) {
        Entry e = map.get(key);
        if (e == null) {
            return null;
        }
        if (clock.getAsLong() - e.at() > ttlMs) {
            map.remove(key);
            return null;
        }
        return e.answer();
    }

    public synchronized void put(String key, Optional<Map<String, String>> answer) {
        if (capacity > 0) {
            map.put(key, new Entry(answer, clock.getAsLong()));
        }
    }

    public synchronized int size() {
        return map.size();
    }
}
