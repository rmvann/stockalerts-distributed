package com.rv.stockalerts.evaluation.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Event {@code alert.triggered}, consumed by the Notification and Watchlist services.
 */
public record AlertTriggeredEvent(Long ruleId, String username, String symbol, String condition,
                                  BigDecimal threshold, BigDecimal price, Instant triggeredAt) {
}
