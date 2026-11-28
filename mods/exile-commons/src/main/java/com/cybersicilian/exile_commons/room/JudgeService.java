package com.cybersicilian.exile_commons.room;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Commons' side of the pack-wide judge (Jev). Exile Core implements it in
 * {@code com.cybersicilian.exile_core.api.JudgeService}; a compat class adapts that one to this when Core is
 * present. Server-only; the key never leaves the server. An empty answer means "use the rules".
 */
public interface JudgeService {
    /**
     * @param question  question type, e.g. "room_type"
     * @param summary   compact JSON
     * @param schema    allowed answer fields and, per field, the allowed values (empty set = free text)
     */
    CompletableFuture<Optional<Map<String, String>>> ask(String question, String summary, Map<String, Set<String>> schema);

    /** No judge: always empty. Used when Core or the key is missing. */
    JudgeService NONE = (q, s, schema) -> CompletableFuture.completedFuture(Optional.empty());

    final class Active {
        private static JudgeService service = NONE;

        private Active() {
        }

        public static JudgeService get() {
            return service;
        }

        public static void set(JudgeService s) {
            service = s == null ? NONE : s;
        }
    }
}
