package com.rv.stockalerts.marketdata.price;

public class PriceFetchException extends RuntimeException {

    private final boolean retryable;

    public PriceFetchException(String message, boolean retryable, Throwable cause) {
        super(message, cause);
        this.retryable = retryable;
    }

    /**
     * True for temporary problems (network error, server error) where trying again may help.
     */
    public boolean isRetryable() {
        return retryable;
    }
}
