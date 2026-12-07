package com.rv.stockalerts.messaging;

import java.math.BigDecimal;

/**
 * Event {@code rule.changed}: a rule was created, paused, resumed or re-activated.
 * Published by the Watchlist Service, consumed by the Alert Evaluation Service.
 */
public record RuleChangedEvent(Long ruleId, String username, String symbol, String condition,
                               BigDecimal threshold, String status) implements RuleEvent {
}
