package com.rv.stockalerts.marketdata.finnhub;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Allows at most {@code maxCalls} calls in any sliding window (NFR-6: Finnhub's free tier allows 60 per minute).
 */
public class CallRateLimiter {

    private final int maxCalls;
    private final Duration window;
    private final Clock clock;
    private final Deque<Instant> recentCalls = new ArrayDeque<>();

    public CallRateLimiter(int maxCalls, Duration window, Clock clock) {
        this.maxCalls = maxCalls;
        this.window = window;
        this.clock = clock;
    }

    /**
     * Records a call if one is allowed now.
     *
     * @return false if the call would go over the limit
     */
    public synchronized boolean tryAcquire() {
        Instant now = clock.instant();
        Instant windowStart = now.minus(window);
        while (!recentCalls.isEmpty() && !recentCalls.peekFirst().isAfter(windowStart)) {
            recentCalls.pollFirst();
        }
        if (recentCalls.size() >= maxCalls) {
            return false;
        }
        recentCalls.addLast(now);
        return true;
    }
}
