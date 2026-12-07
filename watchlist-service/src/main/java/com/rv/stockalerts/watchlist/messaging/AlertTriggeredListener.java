package com.rv.stockalerts.watchlist.messaging;

import com.rv.stockalerts.messaging.AlertTriggeredEvent;
import com.rv.stockalerts.messaging.BaseMessageListener;
import com.rv.stockalerts.watchlist.rule.RuleService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// PATTERN: Observer (Publish-Subscribe) — second subscriber of alert.triggered; marks the rule TRIGGERED
@Component
public class AlertTriggeredListener extends BaseMessageListener<AlertTriggeredEvent> {

    private final RuleService ruleService;

    public AlertTriggeredListener(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @RabbitListener(queues = RabbitConfig.ALERTS_QUEUE)
    public void receive(AlertTriggeredEvent event) {
        process(event);
    }

    @Override
    protected void handle(AlertTriggeredEvent event) {
        ruleService.markTriggered(event.ruleId());
    }
}
