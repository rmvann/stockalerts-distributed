package com.rv.stockalerts.watchlist.rule;

import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

/**
 * Builds rules with an id for unit tests (the id is normally set by the database).
 */
public final class TestRules {

    private TestRules() {
    }

    public static Rule rule(Long id, String username, String symbol, RuleStatus status) {
        Rule rule = new Rule(username, symbol, Condition.PRICE_BELOW, new BigDecimal("180.00"));
        ReflectionTestUtils.setField(rule, "id", id);
        ReflectionTestUtils.setField(rule, "status", status);
        return rule;
    }
}
