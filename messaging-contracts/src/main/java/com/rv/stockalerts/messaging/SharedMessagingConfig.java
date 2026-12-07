package com.rv.stockalerts.messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJacksonJavaTypeMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

import static com.rv.stockalerts.messaging.MessagingConstants.ALERT_TRIGGERED;
import static com.rv.stockalerts.messaging.MessagingConstants.EXCHANGE;
import static com.rv.stockalerts.messaging.MessagingConstants.PRICE_UPDATED;
import static com.rv.stockalerts.messaging.MessagingConstants.RULE_CHANGED;
import static com.rv.stockalerts.messaging.MessagingConstants.RULE_DELETED;

/**
 * RabbitMQ setup shared by every service. Import it into a service's own configuration,
 * which then only declares that service's queues and bindings.
 */
@Configuration
public class SharedMessagingConfig {

    @Bean
    public TopicExchange stockAlertsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    /**
     * Events are JSON. Each event carries its routing key as type id (instead of a Java class name).
     * A listener with one method receives its parameter type; a listener with several handlers
     * (rule.changed and rule.deleted on one queue) is picked by the type id.
     */
    @Bean
    public MessageConverter messageConverter() {
        DefaultJacksonJavaTypeMapper typeMapper = new DefaultJacksonJavaTypeMapper();
        typeMapper.setIdClassMapping(Map.of(
                RULE_CHANGED, RuleChangedEvent.class,
                RULE_DELETED, RuleDeletedEvent.class,
                PRICE_UPDATED, PriceUpdatedEvent.class,
                ALERT_TRIGGERED, AlertTriggeredEvent.class));
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setJavaTypeMapper(typeMapper);
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
