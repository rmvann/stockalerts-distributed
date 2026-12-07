package com.rv.stockalerts.evaluation;

import com.rv.stockalerts.evaluation.chain.EvaluationCheck;
import com.rv.stockalerts.evaluation.messaging.AlertPublisher;
import com.rv.stockalerts.evaluation.messaging.AlertTriggeredEvent;
import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;
import com.rv.stockalerts.evaluation.rule.InMemoryRuleStore;
import com.rv.stockalerts.evaluation.rule.Rule;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks a price update against the rules for its symbol and triggers alerts (UC-7).
 */
@Service
public class EvaluationService {

    private final InMemoryRuleStore ruleStore;
    private final EvaluationCheck evaluationChain;
    private final AlertPublisher alertPublisher;

    public EvaluationService(InMemoryRuleStore ruleStore, EvaluationCheck evaluationChain,
                             AlertPublisher alertPublisher) {
        this.ruleStore = ruleStore;
        this.evaluationChain = evaluationChain;
        this.alertPublisher = alertPublisher;
    }

    /**
     * @return the alerts that were triggered (empty if none)
     */
    public List<AlertTriggeredEvent> evaluate(PriceUpdatedEvent price) {
        if (price == null || price.symbol() == null || price.symbol().isBlank()) {
            throw new IllegalArgumentException("Price update without a symbol: " + price);
        }
        List<AlertTriggeredEvent> triggered = new ArrayList<>();
        for (Rule rule : ruleStore.findBySymbol(price.symbol())) {
            // markTriggered is atomic, so a rule fires only once even if two updates arrive together
            if (evaluationChain.passes(price, rule) && ruleStore.markTriggered(rule)) {
                AlertTriggeredEvent alert = new AlertTriggeredEvent(rule.id(), rule.username(), rule.symbol(),
                        rule.condition().name(), rule.threshold(), price.price(), triggeredAt(price));
                alertPublisher.publish(alert);
                triggered.add(alert);
            }
        }
        return triggered;
    }

    private static Instant triggeredAt(PriceUpdatedEvent price) {
        return price.timestamp() != null ? price.timestamp() : Instant.now();
    }
}
