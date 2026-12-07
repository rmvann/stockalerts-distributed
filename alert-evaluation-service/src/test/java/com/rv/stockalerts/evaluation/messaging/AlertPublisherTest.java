package com.rv.stockalerts.evaluation.messaging;

import com.rv.stockalerts.messaging.AlertTriggeredEvent;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AlertPublisherTest {

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final AlertPublisher publisher = new AlertPublisher(rabbitTemplate);
    private final AlertTriggeredEvent event = new AlertTriggeredEvent(1L, "alice", "AAPL", "PRICE_BELOW",
            BigDecimal.TEN, BigDecimal.ONE, Instant.now());

    @Test
    void publishSendsAlertTriggered() {
        publisher.publish(event);

        verify(rabbitTemplate).convertAndSend("stock-alerts", "alert.triggered", event);
    }

    @Test
    void publishFailurePropagates() {
        doThrow(new AmqpException("down")).when(rabbitTemplate).convertAndSend("stock-alerts", "alert.triggered", event);

        assertThatThrownBy(() -> publisher.publish(event)).isInstanceOf(AmqpException.class);
    }
}
