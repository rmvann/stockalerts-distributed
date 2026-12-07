package com.rv.stockalerts.evaluation.messaging;

import com.rv.stockalerts.messaging.AlertTriggeredEvent;
import com.rv.stockalerts.messaging.MessagingConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// PATTERN: Observer (Publish-Subscribe) — publishes alert.triggered without knowing that Notification and Watchlist both listen
@Component
public class AlertPublisher {

    private static final Logger log = LoggerFactory.getLogger(AlertPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public AlertPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(AlertTriggeredEvent event) {
        rabbitTemplate.convertAndSend(MessagingConstants.EXCHANGE, MessagingConstants.ALERT_TRIGGERED, event);
        log.info("Published {}", event);
    }
}
