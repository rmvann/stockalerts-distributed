package com.rv.stockalerts.evaluation.chain;

import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;
import com.rv.stockalerts.evaluation.rule.Rule;

/**
 * FR-11: a price update with a missing or zero price is ignored.
 */
public class ValidPriceCheck extends EvaluationCheck {

    @Override
    protected boolean check(PriceUpdatedEvent price, Rule rule) {
        return price != null && price.price() != null && price.price().signum() > 0;
    }
}
