package com.rv.stockalerts.notification.messaging;

import com.rv.stockalerts.messaging.MessagingConstants;
import com.rv.stockalerts.messaging.SharedMessagingConfig;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * This service's queue and binding. The exchange and JSON converter come from {@link SharedMessagingConfig}.
 */
@Configuration
@Import(SharedMessagingConfig.class)
public class RabbitConfig {

    public static final String ALERTS_QUEUE = "notification.alerts";

    @Bean
    public Queue alertsQueue() {
        return new Queue(ALERTS_QUEUE);
    }

    @Bean
    public Binding alertsBinding(Queue alertsQueue, TopicExchange stockAlertsExchange) {
        return BindingBuilder.bind(alertsQueue).to(stockAlertsExchange).with(MessagingConstants.ALERT_TRIGGERED);
    }
}
