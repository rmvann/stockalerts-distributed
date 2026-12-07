package com.rv.stockalerts.marketdata.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Event {@code price.updated}.
 */
public record PriceUpdatedEvent(String symbol, BigDecimal price, BigDecimal previousClose, Instant timestamp) {
}
