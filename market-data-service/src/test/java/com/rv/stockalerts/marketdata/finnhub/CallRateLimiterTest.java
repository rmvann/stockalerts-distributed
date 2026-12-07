package com.rv.stockalerts.marketdata.finnhub;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class CallRateLimiterTest {

    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-07T15:00:00Z"));
    private final CallRateLimiter limiter = new CallRateLimiter(3, Duration.ofMinutes(1), clock);

    @Test
    void allowsCallsUpToTheLimit() {
        assertThat(limiter.tryAcquire()).isTrue();
        assertThat(limiter.tryAcquire()).isTrue();
        assertThat(limiter.tryAcquire()).isTrue();
    }

    @Test
    void blocksCallsOverTheLimitUntilTheWindowMoves() {
        limiter.tryAcquire();
        clock.advance(Duration.ofSeconds(30));
        limiter.tryAcquire();
        limiter.tryAcquire();

        assertThat(limiter.tryAcquire()).isFalse();

        clock.advance(Duration.ofSeconds(30));
        assertThat(limiter.tryAcquire()).isTrue();
        assertThat(limiter.tryAcquire()).isFalse();
    }
}
