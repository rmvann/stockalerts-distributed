package com.rv.stockalerts.notification.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Event {@code alert.triggered}, published by the Alert Evaluation Service.
 */
public record AlertTriggeredEvent(Long ruleId, String username, String symbol, String condition,
                                  BigDecimal threshold, BigDecimal price, Instant triggeredAt) {
}
