package com.rv.stockalerts.evaluation;

import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;
import com.rv.stockalerts.evaluation.rule.ConditionType;
import com.rv.stockalerts.evaluation.rule.Rule;
import com.rv.stockalerts.evaluation.rule.RuleStatus;

import java.math.BigDecimal;
import java.time.Instant;

public final class TestData {

    public static final Instant NOW = Instant.parse("2026-12-07T15:00:00Z");

    private TestData() {
    }

    public static PriceUpdatedEvent price(String symbol, String price, String previousClose) {
        return new PriceUpdatedEvent(symbol, price == null ? null : new BigDecimal(price),
                previousClose == null ? null : new BigDecimal(previousClose), NOW);
    }

    public static Rule rule(long id, String symbol, ConditionType condition, String threshold, RuleStatus status) {
        return new Rule(id, "alice", symbol, condition, new BigDecimal(threshold), status);
    }
}
