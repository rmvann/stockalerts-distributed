package com.rv.stockalerts.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Event {@code price.updated}. Published by the Market Data Service, consumed by the Alert Evaluation Service.
 */
public record PriceUpdatedEvent(String symbol, BigDecimal price, BigDecimal previousClose, Instant timestamp) {
}
