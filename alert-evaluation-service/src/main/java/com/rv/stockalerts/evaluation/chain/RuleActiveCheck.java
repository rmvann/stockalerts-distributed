package com.rv.stockalerts.evaluation.chain;

import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;
import com.rv.stockalerts.evaluation.rule.Rule;

/**
 * Only ACTIVE rules are evaluated; PAUSED and TRIGGERED rules are skipped.
 */
public class RuleActiveCheck extends EvaluationCheck {

    @Override
    protected boolean check(PriceUpdatedEvent price, Rule rule) {
        return rule.isActive();
    }
}
