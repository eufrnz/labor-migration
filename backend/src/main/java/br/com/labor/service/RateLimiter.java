package br.com.labor.service;

import br.com.labor.exception.BusinessException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * In-memory sliding-window limiter keyed by an arbitrary string (e.g. {@code login:email|ip}).
 * Mirrors Laravel's RateLimiter used by the worker login, now applied to the company login
 * (FIX S10) and to the public field validation endpoint (FIX S16).
 */
@Component
public class RateLimiter {

    private final Clock clock;
    private final Map<String, Deque<Instant>> hits = new ConcurrentHashMap<>();

    public RateLimiter(Clock clock) {
        this.clock = clock;
    }

    /** Throws 429 when {@code key} already reached {@code maxHits} within {@code window}. */
    public void check(String key, int maxHits, Duration window, String messagePrefix) {
        Deque<Instant> queue = hits.get(normalize(key));
        if (queue == null) {
            return;
        }
        synchronized (queue) {
            evictOld(queue, window);
            if (queue.size() >= maxHits) {
                long seconds = Math.max(1, Duration.between(clock.instant(), queue.peekFirst().plus(window)).toSeconds());
                throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS,
                        messagePrefix + " Por favor, tente novamente em " + seconds + " segundos.");
            }
        }
    }

    public void hit(String key, Duration window) {
        Deque<Instant> queue = hits.computeIfAbsent(normalize(key), ignored -> new ArrayDeque<>());
        synchronized (queue) {
            evictOld(queue, window);
            queue.addLast(clock.instant());
        }
    }

    /** Checks and records in one step, for endpoints where every call counts. */
    public void consume(String key, int maxHits, Duration window, String messagePrefix) {
        check(key, maxHits, window, messagePrefix);
        hit(key, window);
    }

    public void reset(String key) {
        hits.remove(normalize(key));
    }

    @Scheduled(fixedDelayString = "PT5M")
    void purgeIdleKeys() {
        Instant threshold = clock.instant().minus(Duration.ofHours(1));
        hits.entrySet().removeIf(entry -> {
            synchronized (entry.getValue()) {
                return entry.getValue().isEmpty() || entry.getValue().peekLast().isBefore(threshold);
            }
        });
    }

    private void evictOld(Deque<Instant> queue, Duration window) {
        Instant threshold = clock.instant().minus(window);
        while (!queue.isEmpty() && queue.peekFirst().isBefore(threshold)) {
            queue.pollFirst();
        }
    }

    private static String normalize(String key) {
        return key.toLowerCase(Locale.ROOT).trim();
    }
}
