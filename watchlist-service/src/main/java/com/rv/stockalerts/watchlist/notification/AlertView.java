package com.rv.stockalerts.watchlist.notification;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * An alert as returned by the Notification Service's REST API.
 */
public record AlertView(Long id, Long ruleId, String username, String symbol, String condition,
                        BigDecimal threshold, BigDecimal price, Instant triggeredAt) {
}
