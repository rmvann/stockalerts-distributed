package com.rv.stockalerts.marketdata.messaging;

import com.rv.stockalerts.marketdata.price.PriceTick;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// PATTERN: Observer (Publish-Subscribe) — publishes price.updated without knowing who evaluates it
@Component
public class PricePublisher {

    private final RabbitTemplate rabbitTemplate;

    public PricePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(PriceTick tick) {
        PriceUpdatedEvent event = new PriceUpdatedEvent(tick.symbol(), tick.price(), tick.previousClose(),
                tick.timestamp());
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.PRICE_UPDATED, event);
    }
}
