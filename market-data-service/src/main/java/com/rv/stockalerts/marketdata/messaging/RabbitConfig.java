package com.rv.stockalerts.marketdata.messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * This service only publishes, so it declares the exchange but no queues (and has no message listener).
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "stock-alerts";
    public static final String PRICE_UPDATED = "price.updated";

    @Bean
    public TopicExchange stockAlertsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
