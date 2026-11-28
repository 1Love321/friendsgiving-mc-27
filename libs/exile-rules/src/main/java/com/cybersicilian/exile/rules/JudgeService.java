package com.cybersicilian.exile.rules;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * The pack's one judge (Jev), used sparingly: naming a room the rules could not type, and later the dynamic content
 * hooks. There is one interface, here; Exile Core holds the live instance ({@code ExileServices.judge()}) and every
 * mod asks through it. Asynchronous, cached by question, server-only: the key (TYPESAFE_API_KEY, from the server
 * environment) never leaves the server and is never in the pack or the repo. An empty answer means "use the rules".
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
