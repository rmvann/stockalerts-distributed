package com.rv.stockalerts.evaluation.chain;

import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;
import com.rv.stockalerts.evaluation.rule.Rule;

// PATTERN: Chain of Responsibility — a price update passes through ordered checks; any check can stop it, and a new check is one new class
public abstract class EvaluationCheck {

    private EvaluationCheck next;

    /**
     * Sets the next check and returns it, so a chain can be built as {@code a.linkWith(b).linkWith(c)}.
     */
    public EvaluationCheck linkWith(EvaluationCheck next) {
        this.next = next;
        return next;
    }

    /**
     * @return true if this check and every check after it pass
     */
    public final boolean passes(PriceUpdatedEvent price, Rule rule) {
        if (!check(price, rule)) {
            return false;
        }
        return next == null || next.passes(price, rule);
    }

    protected abstract boolean check(PriceUpdatedEvent price, Rule rule);
}
