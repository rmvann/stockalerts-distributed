package com.rv.stockalerts.evaluation.messaging;

import com.rv.stockalerts.evaluation.rule.ConditionType;
import com.rv.stockalerts.evaluation.rule.InMemoryRuleStore;
import com.rv.stockalerts.evaluation.rule.Rule;
import com.rv.stockalerts.evaluation.rule.RuleStatus;
import com.rv.stockalerts.messaging.BaseMessageListener;
import com.rv.stockalerts.messaging.RuleChangedEvent;
import com.rv.stockalerts.messaging.RuleDeletedEvent;
import com.rv.stockalerts.messaging.RuleEvent;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// PATTERN: Observer (Publish-Subscribe) — subscribes to rule.changed and rule.deleted to keep the in-memory rule copy up to date
@Component
@RabbitListener(queues = RabbitConfig.RULES_QUEUE)
public class RuleEventListener extends BaseMessageListener<RuleEvent> {

    private final InMemoryRuleStore ruleStore;

    public RuleEventListener(InMemoryRuleStore ruleStore) {
        this.ruleStore = ruleStore;
    }

    @RabbitHandler
    public void onRuleChanged(RuleChangedEvent event) {
        process(event);
    }

    @RabbitHandler
    public void onRuleDeleted(RuleDeletedEvent event) {
        process(event);
    }

    @Override
    protected void handle(RuleEvent event) {
        switch (event) {
            case RuleChangedEvent changed -> ruleStore.save(new Rule(changed.ruleId(), changed.username(),
                    changed.symbol(), ConditionType.valueOf(changed.condition()), changed.threshold(),
                    RuleStatus.valueOf(changed.status())));
            case RuleDeletedEvent deleted -> ruleStore.remove(deleted.ruleId());
        }
    }
}
