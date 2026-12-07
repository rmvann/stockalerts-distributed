package com.rv.stockalerts.evaluation.condition;

import com.rv.stockalerts.evaluation.rule.ConditionType;
import org.springframework.stereotype.Component;

// PATTERN: Factory — the one place that picks the right condition strategy for a rule's condition type
@Component
public class ConditionStrategyFactory {

    private final ConditionStrategy priceAbove = new PriceAboveCondition();
    private final ConditionStrategy priceBelow = new PriceBelowCondition();
    private final ConditionStrategy percentChange = new PercentChangeCondition();

    public ConditionStrategy forType(ConditionType type) {
        if (type == null) {
            throw new IllegalArgumentException("Condition type is required");
        }
        return switch (type) {
            case PRICE_ABOVE -> priceAbove;
            case PRICE_BELOW -> priceBelow;
            case PERCENT_CHANGE -> percentChange;
        };
    }
}
