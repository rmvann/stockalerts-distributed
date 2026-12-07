package com.rv.stockalerts.watchlist.rule;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A rule as returned by the REST API.
 */
public record RuleResponse(Long id, String username, String symbol, Condition condition,
                           BigDecimal threshold, RuleStatus status, Instant createdAt) {

    public static RuleResponse from(Rule rule) {
        return new RuleResponse(rule.getId(), rule.getUsername(), rule.getSymbol(), rule.getCondition(),
                rule.getThreshold(), rule.getStatus(), rule.getCreatedAt());
    }
}
