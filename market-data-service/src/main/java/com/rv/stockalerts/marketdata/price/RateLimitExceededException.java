package com.rv.stockalerts.marketdata.price;

/**
 * Thrown when another call would go over Finnhub's limit. Never retried.
 */
public class RateLimitExceededException extends PriceFetchException {

    public RateLimitExceededException(String message) {
        super(message, false, null);
    }
}
