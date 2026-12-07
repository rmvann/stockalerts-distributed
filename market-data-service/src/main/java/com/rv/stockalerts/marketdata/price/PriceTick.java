package com.rv.stockalerts.marketdata.price;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * The system's own price format, independent of Finnhub.
 */
public record PriceTick(String symbol, BigDecimal price, BigDecimal previousClose, Instant timestamp) {
}
