package com.rv.stockalerts.marketdata.messaging;

import com.rv.stockalerts.marketdata.price.PriceTick;
import com.rv.stockalerts.messaging.PriceUpdatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PricePublisherTest {

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final PricePublisher publisher = new PricePublisher(rabbitTemplate);
    private final Instant time = Instant.parse("2026-12-07T15:00:00Z");

    @Test
    void publishSendsPriceUpdated() {
        publisher.publish(new PriceTick("AAPL", new BigDecimal("179.5"), new BigDecimal("181"), time));

        verify(rabbitTemplate).convertAndSend("stock-alerts", "price.updated",
                new PriceUpdatedEvent("AAPL", new BigDecimal("179.5"), new BigDecimal("181"), time));
    }

    @Test
    void publishFailurePropagates() {
        doThrow(new AmqpException("down")).when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

        assertThatThrownBy(() -> publisher.publish(new PriceTick("AAPL", BigDecimal.ONE, null, time)))
                .isInstanceOf(AmqpException.class);
    }
}
