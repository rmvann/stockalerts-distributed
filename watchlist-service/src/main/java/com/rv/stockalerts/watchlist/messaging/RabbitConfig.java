package com.rv.stockalerts.watchlist.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJacksonJavaTypeMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "stock-alerts";
    public static final String RULE_CHANGED = "rule.changed";
    public static final String RULE_DELETED = "rule.deleted";
    public static final String ALERT_TRIGGERED = "alert.triggered";
    public static final String ALERTS_QUEUE = "watchlist.alerts";

    @Bean
    public TopicExchange stockAlertsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue alertsQueue() {
        return new Queue(ALERTS_QUEUE);
    }

    @Bean
    public Binding alertsBinding(Queue alertsQueue, TopicExchange stockAlertsExchange) {
        return BindingBuilder.bind(alertsQueue).to(stockAlertsExchange).with(ALERT_TRIGGERED);
    }

    /**
     * Events are JSON. Rule events carry their routing key as type id (instead of a Java class name),
     * so consumers can tell rule.changed and rule.deleted apart without sharing classes.
     * Incoming events are converted to the listener method's parameter type.
     */
    @Bean
    public MessageConverter messageConverter() {
        DefaultJacksonJavaTypeMapper typeMapper = new DefaultJacksonJavaTypeMapper();
        typeMapper.setIdClassMapping(Map.of(
                RULE_CHANGED, RuleChangedEvent.class,
                RULE_DELETED, RuleDeletedEvent.class));
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setJavaTypeMapper(typeMapper);
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
