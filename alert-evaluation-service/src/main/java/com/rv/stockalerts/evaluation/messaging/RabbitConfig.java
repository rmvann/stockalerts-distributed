package com.rv.stockalerts.evaluation.messaging;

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
    public static final String PRICE_UPDATED = "price.updated";
    public static final String ALERT_TRIGGERED = "alert.triggered";
    public static final String RULES_QUEUE = "alert-evaluation.rules";
    public static final String PRICES_QUEUE = "alert-evaluation.prices";

    @Bean
    public TopicExchange stockAlertsExchange() {
        return new TopicExchange(EXCHANGE);
    }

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
        return BindingBuilder.bind(rulesQueue).to(stockAlertsExchange).with("rule.*");
    }

    @Bean
    public Binding pricesBinding(Queue pricesQueue, TopicExchange stockAlertsExchange) {
        return BindingBuilder.bind(pricesQueue).to(stockAlertsExchange).with(PRICE_UPDATED);
    }

    /**
     * Events are JSON. Rule events carry their routing key as type id, which picks the record class here.
     * Other events are converted to the listener method's parameter type.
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
