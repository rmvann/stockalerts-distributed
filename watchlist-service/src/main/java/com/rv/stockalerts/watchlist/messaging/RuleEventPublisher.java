package com.rv.stockalerts.watchlist.messaging;

import com.rv.stockalerts.messaging.MessagingConstants;
import com.rv.stockalerts.messaging.RuleChangedEvent;
import com.rv.stockalerts.messaging.RuleDeletedEvent;
import com.rv.stockalerts.watchlist.rule.Rule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// PATTERN: Observer (Publish-Subscribe) — announces rule changes to the exchange without knowing which services listen
@Component
public class RuleEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RuleEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public RuleEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishRuleChanged(Rule rule) {
        RuleChangedEvent event = new RuleChangedEvent(rule.getId(), rule.getUsername(), rule.getSymbol(),
                rule.getCondition().name(), rule.getThreshold(), rule.getStatus().name());
        rabbitTemplate.convertAndSend(MessagingConstants.EXCHANGE, MessagingConstants.RULE_CHANGED, event);
        log.info("Published {}", event);
    }

    public void publishRuleDeleted(Long ruleId) {
        RuleDeletedEvent event = new RuleDeletedEvent(ruleId);
        rabbitTemplate.convertAndSend(MessagingConstants.EXCHANGE, MessagingConstants.RULE_DELETED, event);
        log.info("Published {}", event);
    }
}
