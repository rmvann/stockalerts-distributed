package com.rv.stockalerts.notification.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "stock-alerts";
    public static final String ALERTS_QUEUE = "notification.alerts";
    public static final String ALERT_TRIGGERED = "alert.triggered";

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
     * Events are JSON. The target type comes from the listener method's parameter,
     * so this service does not depend on the publisher's Java classes.
     */
    @Bean
    public MessageConverter messageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
