package com.cybersicilian.exile.rules.judge;

import com.cybersicilian.exile.rules.JudgeService;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Jev, TypeSafe System One, as the pack's {@link JudgeService} (design bible: Jev, the one judge). Exile Core installs
 * one on the server. Asynchronous and never throwing: every failure (no key, over budget, timeout, HTTP error,
 * an answer outside the schema) completes with an empty answer, which means "use the rules".
 *
 * <p>Pictures are sent as images ({@link JevProtocol}). If System One turns the images down (HTTP 400, 413, 415 or
 * 422) the same question is asked once more as text only, if the budget allows.
 *
 * <p>The key comes from {@code keySource} on every call (in the mod: {@code System.getenv("TYPESAFE_API_KEY")}); it
 * is only ever put in the Authorization header, never logged or stored.
 */
public final class JevJudge implements JudgeService, AutoCloseable {
    private final JevConfig config;
    private final Supplier<String> keySource;
    private final HttpClient http;
    private final AnswerCache cache;
    private final DailyBudget budget;
    private final Consumer<String> log;
    private final Map<String, CompletableFuture<Optional<Map<String, String>>>> inFlight = new ConcurrentHashMap<>();

    /**
     * @param keySource returns the API key, or null/blank when there is none
     * @param log       one-line notes on failures (status codes and reasons only, never the key)
     */
    public JevJudge(JevConfig config, Supplier<String> keySource, HttpClient http, LongSupplier clockMs,
                    Consumer<String> log) {
        this.config = config;
        this.keySource = keySource;
        this.http = http;
        this.cache = new AnswerCache(config.cacheSize(), config.cacheTtlMs(), clockMs);
        this.budget = new DailyBudget(config.dailyBudget(), clockMs);
        this.log = log == null ? s -> {} : log;
    }

    /** The production judge: system clock, the environment's key, a fresh HTTP client. */
    public static JevJudge fromEnvironment(JevConfig config, Consumer<String> log) {
        HttpClient http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(config.connectTimeoutMs()))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        return new JevJudge(config, () -> System.getenv(JevConfig.KEY_ENV), http, System::currentTimeMillis, log);
    }

    /** True when the environment holds a key (it is not read further). */
    public static boolean keyPresent() {
        String k = System.getenv(JevConfig.KEY_ENV);
        return k != null && !k.isBlank();
    }

    @Override
    public CompletableFuture<Optional<Map<String, String>>> ask(String question, String summary,
                                                               Map<String, Set<String>> schema) {
        return ask(question, summary, schema, List.of());
    }

    @Override
    public CompletableFuture<Optional<Map<String, String>>> ask(String question, String summary,
                                                               Map<String, Set<String>> schema, List<View> views) {
        try {
            List<View> pics = config.sendImages() && views != null ? List.copyOf(views) : List.of();
            String key = JevProtocol.cacheKey(question, summary, schema, pics);
            Optional<Map<String, String>> cached = cache.get(key);
            if (cached != null) {
                return CompletableFuture.completedFuture(cached);
            }
            CompletableFuture<Optional<Map<String, String>>> running = inFlight.get(key);
            if (running != null) {
                return running;
            }
            String apiKey = keySource.get();
            if (apiKey == null || apiKey.isBlank()) {
                return CompletableFuture.completedFuture(Optional.empty());
            }
            Optional<JevProtocol.Body> body = JevProtocol.build(config.model(), question, summary, schema, pics);
            if (body.isEmpty()) {
                return CompletableFuture.completedFuture(Optional.empty());
            }
            CompletableFuture<Optional<Map<String, String>>> call = new CompletableFuture<>();
            CompletableFuture<Optional<Map<String, String>>> other = inFlight.putIfAbsent(key, call);
            if (other != null) {
                return other;
            }
            send(apiKey.strip(), body.get(), question, summary, schema)
                    .exceptionally(t -> {
                        log.accept("Jev call failed: " + t.getClass().getSimpleName());
                        return null;
                    })
                    .thenAccept(answer -> {
                        // null = no usable reply (network, HTTP error, budget): not cached, asked again later.
                        if (answer != null) {
                            cache.put(key, answer);
                        }
                        inFlight.remove(key);
                        call.complete(answer == null ? Optional.empty() : answer);
                    });
            return call;
        } catch (RuntimeException e) {
            log.accept("Jev request not built: " + e.getClass().getSimpleName());
            return CompletableFuture.completedFuture(Optional.empty());
        }
    }

    public int usedToday() {
        return budget.usedToday();
    }

    /** Stops the HTTP client; calls still running complete empty. */
    @Override
    public void close() {
        http.shutdownNow();
    }

    public int dailyBudget() {
        return budget.cap();
    }

    /** Completes with the parsed answer, or null when there was no usable reply. */
    private CompletableFuture<Optional<Map<String, String>>> send(String apiKey, JevProtocol.Body body, String question,
                                                                 String summary, Map<String, Set<String>> schema) {
        if (!budget.tryTake()) {
            log.accept("Jev daily budget spent (" + budget.cap() + ")");
            return CompletableFuture.completedFuture(null);
        }
        HttpRequest.Builder req = HttpRequest.newBuilder(config.endpoint())
                .timeout(Duration.ofMillis(config.timeoutMs()))
                .header("Authorization", "Bearer " + apiKey)
                .header("Accept", "application/json")
                .header("Content-Type", body.contentType())
                .POST(HttpRequest.BodyPublishers.ofByteArray(body.bytes()));
        if (body.images() > 0) {
            req.header(JevProtocol.IMAGES_HEADER, "true");
        }
        return http.sendAsync(req.build(), HttpResponse.BodyHandlers.ofString())
                .orTimeout(config.timeoutMs() + 1_000, TimeUnit.MILLISECONDS)
                .thenCompose(res -> {
                    int code = res.statusCode();
                    if (code == 200) {
                        return CompletableFuture.completedFuture(
                                JevProtocol.parse(res.body(), schema, config.minConfidence()));
                    }
                    log.accept("Jev answered HTTP " + code + (body.images() > 0 ? " (with images)" : ""));
                    if (body.images() > 0 && (code == 400 || code == 413 || code == 415 || code == 422)) {
                        Optional<JevProtocol.Body> text = JevProtocol.build(config.model(), question, summary, schema,
                                List.of());
                        return text.isPresent() ? send(apiKey, text.get(), question, summary, schema)
                                : CompletableFuture.completedFuture(null);
                    }
                    return CompletableFuture.completedFuture(null);
                });
    }
}
