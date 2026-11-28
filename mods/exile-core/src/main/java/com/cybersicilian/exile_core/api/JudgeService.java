package com.cybersicilian.exile_core.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * The pack's one call out to a language model (design bible: Integration pass, "one judge service"), used
 * sparingly: naming a town room the rules could not classify, and later the dynamic content hooks (#17).
 * Always asynchronous, always cached by question, and always with a rule-based fallback, so the game never waits
 * on it and plays the same with it switched off. The key comes from the server's environment only
 * (TYPESAFE_API_KEY, set by the host launch script); it is never in the pack, the repo or a config file.
 */
public interface JudgeService {
    /** Picks one of {@code choices} for {@code summary}; completes with {@code fallback} when unavailable. */
    CompletableFuture<String> choose(String question, RoomSummary summary, List<String> choices, String fallback);

    boolean available();

    /** The default: never available, always the fallback. */
    JudgeService OFF = new JudgeService() {
        @Override
        public CompletableFuture<String> choose(String q, RoomSummary s, List<String> c, String fallback) {
            return CompletableFuture.completedFuture(fallback);
        }

        @Override
        public boolean available() { return false; }
    };
}
