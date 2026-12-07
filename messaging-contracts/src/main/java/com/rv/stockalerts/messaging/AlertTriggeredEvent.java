package com.rv.stockalerts.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Event {@code alert.triggered}. Published by the Alert Evaluation Service,
 * consumed by the Notification Service (stores the alert) and the Watchlist Service (marks the rule TRIGGERED).
 */
public record AlertTriggeredEvent(Long ruleId, String username, String symbol, String condition,
                                  BigDecimal threshold, BigDecimal price, Instant triggeredAt) {
}
