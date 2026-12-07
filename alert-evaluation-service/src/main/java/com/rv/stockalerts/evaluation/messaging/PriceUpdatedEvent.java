package com.rv.stockalerts.evaluation.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Event {@code price.updated}, published by the Market Data Service.
 */
public record PriceUpdatedEvent(String symbol, BigDecimal price, BigDecimal previousClose, Instant timestamp) {
}
