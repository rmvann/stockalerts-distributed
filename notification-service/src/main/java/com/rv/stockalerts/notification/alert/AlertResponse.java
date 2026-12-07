package com.rv.stockalerts.notification.alert;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * An alert as returned by the REST API.
 */
public record AlertResponse(Long id, Long ruleId, String username, String symbol, String condition,
                            BigDecimal threshold, BigDecimal price, Instant triggeredAt) {

    public static AlertResponse from(Alert alert) {
        return new AlertResponse(alert.getId(), alert.getRuleId(), alert.getUsername(), alert.getSymbol(),
                alert.getCondition(), alert.getThreshold(), alert.getPrice(), alert.getTriggeredAt());
    }
}
