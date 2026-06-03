package com.aiusage.tracking.service;

import com.aiusage.tracking.domain.exception.QuotaExceededException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
/**
 * Optional in-process cap on tokens consumed within a sliding wall-clock window per application.
 * Disabled when the configured maximum is zero. Intended for single-node deployments.
 */
public class SlidingWindowTokenLimiter implements TokenRateLimiter {

    private final ConcurrentHashMap<UUID, Window> windows = new ConcurrentHashMap<>();

    @Override
    public void enforce(UUID applicationId, long additionalTokens, long maxTokensPerWindow, Duration window) {
        if (maxTokensPerWindow <= 0 || additionalTokens <= 0) {
            return;
        }
        if (window.isZero() || window.isNegative()) {
            return;
        }
        Window w = windows.computeIfAbsent(applicationId, k -> new Window());
        synchronized (w) {
            Instant now = Instant.now();
            Instant cutoff = now.minus(window);
            while (!w.events.isEmpty() && w.events.peekFirst().at().isBefore(cutoff)) {
                TokenEvent removed = w.events.removeFirst();
                w.sum -= removed.tokens();
            }
            if (w.sum + additionalTokens > maxTokensPerWindow) {
                throw new QuotaExceededException(
                        "Token usage rate limit exceeded for the current window. Try again shortly.");
            }
            w.events.addLast(new TokenEvent(now, additionalTokens));
            w.sum += additionalTokens;
        }
    }

    private static final class Window {
        private final Deque<TokenEvent> events = new ArrayDeque<>();
        private long sum;
    }

    private record TokenEvent(Instant at, long tokens) {}
}
