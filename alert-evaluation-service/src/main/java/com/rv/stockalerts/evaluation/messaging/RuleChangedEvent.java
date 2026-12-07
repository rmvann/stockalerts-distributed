package com.rv.stockalerts.evaluation.messaging;

import java.math.BigDecimal;

/**
 * Event {@code rule.changed}, published by the Watchlist Service.
 */
public record RuleChangedEvent(Long ruleId, String username, String symbol, String condition,
                               BigDecimal threshold, String status) implements RuleEvent {
}
