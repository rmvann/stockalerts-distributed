package com.rv.stockalerts.watchlist.messaging;

import java.math.BigDecimal;

/**
 * Event {@code rule.changed}: a rule was created, paused, resumed or re-activated.
 */
public record RuleChangedEvent(Long ruleId, String username, String symbol, String condition,
                               BigDecimal threshold, String status) {
}
