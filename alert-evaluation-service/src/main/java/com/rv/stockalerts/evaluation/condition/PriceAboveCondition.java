package com.rv.stockalerts.evaluation.condition;

import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;

import java.math.BigDecimal;

/**
 * Met when the price is greater than or equal to the threshold.
 */
public class PriceAboveCondition implements ConditionStrategy {

    @Override
    public boolean isMet(PriceUpdatedEvent price, BigDecimal threshold) {
        return price.price().compareTo(threshold) >= 0;
    }
}
