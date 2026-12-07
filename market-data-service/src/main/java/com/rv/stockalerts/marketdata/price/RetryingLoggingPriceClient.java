package com.rv.stockalerts.marketdata.price;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

// PATTERN: Decorator — wraps any PriceClient to add retrying and logging without changing the wrapped client
public class RetryingLoggingPriceClient implements PriceClient {

    private static final Logger log = LoggerFactory.getLogger(RetryingLoggingPriceClient.class);

    private final PriceClient delegate;
    private final int maxAttempts;
    private final Duration retryDelay;

    public RetryingLoggingPriceClient(PriceClient delegate, int maxAttempts, Duration retryDelay) {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be at least 1");
        }
        this.delegate = delegate;
        this.maxAttempts = maxAttempts;
        this.retryDelay = retryDelay;
    }

    @Override
    public PriceTick fetchPrice(String symbol) {
        for (int attempt = 1; ; attempt++) {
            long start = System.nanoTime();
            try {
                PriceTick tick = delegate.fetchPrice(symbol);
                log.info("Fetched {} = {} (previous close {}) in {} ms", symbol, tick.price(), tick.previousClose(),
                        elapsedMillis(start));
                return tick;
            } catch (PriceFetchException e) {
                boolean tryAgain = e.isRetryable() && attempt < maxAttempts;
                log.warn("Fetching {} failed (attempt {}/{}): {}{}", symbol, attempt, maxAttempts, e.getMessage(),
                        tryAgain ? " — retrying" : "");
                if (!tryAgain) {
                    throw e;
                }
                pause();
            }
        }
    }

    private void pause() {
        try {
            Thread.sleep(retryDelay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static long elapsedMillis(long startNanos) {
        return Duration.ofNanos(System.nanoTime() - startNanos).toMillis();
    }
}
