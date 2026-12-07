package com.rv.stockalerts.evaluation.chain;

import com.rv.stockalerts.evaluation.condition.ConditionStrategyFactory;
import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;
import com.rv.stockalerts.evaluation.rule.Rule;

/**
 * Asks the rule's condition strategy whether the price meets the threshold.
 */
public class ConditionMetCheck extends EvaluationCheck {

    private final ConditionStrategyFactory strategyFactory;

    public ConditionMetCheck(ConditionStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    @Override
    protected boolean check(PriceUpdatedEvent price, Rule rule) {
        return strategyFactory.forType(rule.condition()).isMet(price, rule.threshold());
    }
}
