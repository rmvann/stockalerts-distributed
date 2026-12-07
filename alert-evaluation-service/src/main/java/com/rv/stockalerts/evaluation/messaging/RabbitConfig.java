package com.rv.stockalerts.evaluation.messaging;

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
 * This service's queues and bindings. The exchange and JSON converter come from {@link SharedMessagingConfig}.
 */
@Configuration
@Import(SharedMessagingConfig.class)
public class RabbitConfig {

    public static final String RULES_QUEUE = "alert-evaluation.rules";
    public static final String PRICES_QUEUE = "alert-evaluation.prices";

    /**
     * rule.changed and rule.deleted share one queue, so a create followed by a delete is never processed out of order.
     */
    @Bean
    public Queue rulesQueue() {
        return new Queue(RULES_QUEUE);
    }

    @Bean
    public Queue pricesQueue() {
        return new Queue(PRICES_QUEUE);
    }

    @Bean
    public Binding rulesBinding(Queue rulesQueue, TopicExchange stockAlertsExchange) {
        return BindingBuilder.bind(rulesQueue).to(stockAlertsExchange).with(MessagingConstants.ALL_RULE_EVENTS);
    }

    @Bean
    public Binding pricesBinding(Queue pricesQueue, TopicExchange stockAlertsExchange) {
        return BindingBuilder.bind(pricesQueue).to(stockAlertsExchange).with(MessagingConstants.PRICE_UPDATED);
    }
}
