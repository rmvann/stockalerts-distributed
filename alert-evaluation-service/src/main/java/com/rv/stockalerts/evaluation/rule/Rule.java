package com.rv.stockalerts.evaluation.rule;

import java.math.BigDecimal;

/**
 * This service's in-memory copy of a rule owned by the Watchlist Service.
 */
public record Rule(Long id, String username, String symbol, ConditionType condition,
                   BigDecimal threshold, RuleStatus status) {

    public Rule withStatus(RuleStatus newStatus) {
        return new Rule(id, username, symbol, condition, threshold, newStatus);
    }

    public boolean isActive() {
        return status == RuleStatus.ACTIVE;
    }
}
