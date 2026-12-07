package com.rv.stockalerts.evaluation.condition;

import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;

import java.math.BigDecimal;

// PATTERN: Strategy — each condition type is its own class with one isMet method, so new conditions don't change existing code
public interface ConditionStrategy {

    /**
     * @param price     a valid price update (price present and greater than 0)
     * @param threshold the rule's threshold
     */
    boolean isMet(PriceUpdatedEvent price, BigDecimal threshold);
}
